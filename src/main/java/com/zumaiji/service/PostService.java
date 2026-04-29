package com.zumaiji.service;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zumaiji.common.Constants;
import com.zumaiji.common.ErrorCode;
import com.zumaiji.common.PageResult;
import com.zumaiji.dto.CreatePostDTO;
import com.zumaiji.dto.UpdatePostDTO;
import com.zumaiji.entity.*;
import com.zumaiji.exception.BusinessException;
import com.zumaiji.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostMapper postMapper;
    private final DraftMapper draftMapper;
    private final MemberMapper memberMapper;
    private final UserFamilyRelationMapper userFamilyRelationMapper;
    private final FamilyMapper familyMapper;
    private final GuideQuestionMapper guideQuestionMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String REDIS_POSTS_KEY = "family:%s:posts:page:%d:filter:%s";
    private static final String REDIS_GUIDE_QUESTION_KEY = "guide:question:current";

    @Transactional
    public Long createPost(Long userId, Long familyId, CreatePostDTO dto) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (dto.getMemberId() == null) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "成员ID必填");
        }

        Member member = memberMapper.selectById(dto.getMemberId());
        if (member == null || !familyId.equals(member.getFamilyId())
                || member.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_EXISTS);
        }

        if (dto.getContent() == null || dto.getContent().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "内容必填");
        }
        if (dto.getContent().length() > 300) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "内容不能超过300字");
        }
        if (dto.getEventDate() == null) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "事件日期必填");
        }
        if (dto.getTemplateType() == null) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "模板类型必填");
        }
        if (dto.getVisibility() == null) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "可见性必填");
        }

        Post post = new Post();
        post.setFamilyId(familyId);
        post.setMemberId(dto.getMemberId());
        post.setAuthorId(userId);
        post.setAuthorName(member.getName());
        post.setAuthorAvatar(getFirstPhoto(member.getPhotos()));
        post.setTemplateType(dto.getTemplateType());
        post.setTags(dto.getTags() != null ? JSONUtil.toJsonStr(dto.getTags()) : null);
        post.setContent(dto.getContent());
        post.setImages(dto.getImages() != null ? JSONUtil.toJsonStr(dto.getImages()) : null);
        post.setAudio(dto.getAudio());
        post.setAudioDuration(dto.getAudioDuration());
        post.setLocation(dto.getLocation());
        post.setWeather(dto.getWeather());
        post.setTemperature(dto.getTemperature());
        post.setEventDate(dto.getEventDate());
        post.setVisibility(dto.getVisibility());
        post.setCommentCount(0);
        post.setLikeCount(0);
        post.setCreateTime(LocalDateTime.now());
        post.setUpdateTime(LocalDateTime.now());
        post.setStatus(Constants.STATUS_ACTIVE);

        postMapper.insert(post);

        clearPostsCache(familyId);

        log.info("发布动态: familyId={}, postId={}, authorId={}", familyId, post.getId(), userId);

        return post.getId();
    }

    public PageResult<Post> getPosts(Long userId, Long familyId, Integer page, Integer pageSize,
                                       String filterType, Integer templateType, String tag,
                                       LocalDate startDate, LocalDate endDate) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getFamilyId, familyId)
                .eq(Post::getStatus, Constants.STATUS_ACTIVE);

        if (templateType != null) {
            wrapper.eq(Post::getTemplateType, templateType);
        }
        if (startDate != null) {
            wrapper.ge(Post::getEventDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(Post::getEventDate, endDate);
        }

        wrapper.orderByDesc(Post::getEventDate)
                .orderByDesc(Post::getCreateTime);

        Page<Post> pageResult = postMapper.selectPage(new Page<>(page, pageSize), wrapper);

        return PageResult.of(pageResult.getRecords(), page, pageSize, pageResult.getTotal());
    }

    public Post getPostDetail(Long userId, Long familyId, Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null || !familyId.equals(post.getFamilyId())
                || post.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.POST_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (post.getVisibility() != null && post.getVisibility() == Constants.VISIBILITY_PRIVATE) {
            if (!post.getAuthorId().equals(userId)) {
                throw new BusinessException(ErrorCode.PERMISSION_DENIED);
            }
        }

        return post;
    }

    @Transactional
    public void updatePost(Long userId, Long familyId, Long postId, UpdatePostDTO dto) {
        Post post = postMapper.selectById(postId);
        if (post == null || !familyId.equals(post.getFamilyId())
                || post.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.POST_NOT_EXISTS);
        }

        if (!post.getAuthorId().equals(userId)) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        if (dto.getTemplateType() != null) {
            post.setTemplateType(dto.getTemplateType());
        }
        if (dto.getTags() != null) {
            post.setTags(JSONUtil.toJsonStr(dto.getTags()));
        }
        if (dto.getContent() != null) {
            if (dto.getContent().length() > 300) {
                throw new BusinessException(ErrorCode.PARAM_INVALID, "内容不能超过300字");
            }
            post.setContent(dto.getContent());
        }
        if (dto.getImages() != null) {
            post.setImages(JSONUtil.toJsonStr(dto.getImages()));
        }
        if (dto.getAudio() != null) {
            post.setAudio(dto.getAudio());
        }
        if (dto.getAudioDuration() != null) {
            post.setAudioDuration(dto.getAudioDuration());
        }
        if (dto.getLocation() != null) {
            post.setLocation(dto.getLocation());
        }
        if (dto.getWeather() != null) {
            post.setWeather(dto.getWeather());
        }
        if (dto.getTemperature() != null) {
            post.setTemperature(dto.getTemperature());
        }
        if (dto.getEventDate() != null) {
            post.setEventDate(dto.getEventDate());
        }
        if (dto.getVisibility() != null) {
            post.setVisibility(dto.getVisibility());
        }

        post.setUpdateTime(LocalDateTime.now());
        postMapper.updateById(post);

        clearPostsCache(familyId);

        log.info("更新动态: postId={}", postId);
    }

    @Transactional
    public void deletePost(Long userId, Long familyId, Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null || !familyId.equals(post.getFamilyId())
                || post.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.POST_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (!post.getAuthorId().equals(userId) && !isAdminOrCreator(relation.getRole())) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        post.setStatus(Constants.STATUS_INACTIVE);
        post.setDeletedAt(LocalDateTime.now());
        postMapper.updateById(post);

        clearPostsCache(familyId);

        log.info("删除动态: postId={}", postId);
    }

    @Transactional
    public Long saveDraft(Long userId, Long familyId, CreatePostDTO dto) {
        LambdaQueryWrapper<Draft> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Draft::getUserId, userId)
                .eq(Draft::getFamilyId, familyId)
                .eq(Draft::getStatus, Constants.STATUS_ACTIVE);
        Draft existing = draftMapper.selectOne(wrapper);

        Draft draft;
        if (existing != null) {
            draft = existing;
        } else {
            draft = new Draft();
            draft.setUserId(userId);
            draft.setFamilyId(familyId);
            draft.setCreateTime(LocalDateTime.now());
            draft.setStatus(Constants.STATUS_ACTIVE);
        }

        draft.setMemberId(dto.getMemberId());
        draft.setTemplateType(dto.getTemplateType());
        draft.setContent(dto.getContent());
        draft.setImages(dto.getImages() != null ? JSONUtil.toJsonStr(dto.getImages()) : null);
        draft.setAudio(dto.getAudio());
        draft.setAudioDuration(dto.getAudioDuration());
        draft.setLocation(dto.getLocation());
        draft.setWeather(dto.getWeather());
        draft.setTemperature(dto.getTemperature());
        draft.setEventDate(dto.getEventDate());
        draft.setUpdateTime(LocalDateTime.now());
        draft.setExpireTime(LocalDateTime.now().plusDays(7));

        if (existing != null) {
            draftMapper.updateById(draft);
        } else {
            draftMapper.insert(draft);
        }

        log.info("保存草稿: userId={}, familyId={}, draftId={}", userId, familyId, draft.getId());

        return draft.getId();
    }

    public Draft getDraft(Long userId, Long familyId) {
        LambdaQueryWrapper<Draft> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Draft::getUserId, userId)
                .eq(Draft::getFamilyId, familyId)
                .eq(Draft::getStatus, Constants.STATUS_ACTIVE)
                .gt(Draft::getExpireTime, LocalDateTime.now());
        return draftMapper.selectOne(wrapper);
    }

    @Transactional
    public void deleteDraft(Long userId, Long familyId) {
        LambdaQueryWrapper<Draft> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Draft::getUserId, userId)
                .eq(Draft::getFamilyId, familyId);
        Draft draft = draftMapper.selectOne(wrapper);
        if (draft != null) {
            draft.setStatus(Constants.STATUS_INACTIVE);
            draftMapper.updateById(draft);
            log.info("删除草稿: draftId={}", draft.getId());
        }
    }

    public GuideQuestion getCurrentGuideQuestion() {
        Object cached = redisTemplate.opsForValue().get(REDIS_GUIDE_QUESTION_KEY);
        if (cached != null && cached instanceof GuideQuestion) {
            return (GuideQuestion) cached;
        }

        LambdaQueryWrapper<GuideQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideQuestion::getIsActive, true)
                .orderByAsc(GuideQuestion::getSortOrder)
                .last("LIMIT 1");
        GuideQuestion question = guideQuestionMapper.selectOne(wrapper);

        if (question != null) {
            redisTemplate.opsForValue().set(REDIS_GUIDE_QUESTION_KEY, question, 1, TimeUnit.DAYS);
        }

        return question;
    }

    private UserFamilyRelation getUserFamilyRelation(Long userId, Long familyId) {
        LambdaQueryWrapper<UserFamilyRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFamilyRelation::getUserId, userId)
                .eq(UserFamilyRelation::getFamilyId, familyId)
                .eq(UserFamilyRelation::getStatus, Constants.STATUS_ACTIVE);
        return userFamilyRelationMapper.selectOne(wrapper);
    }

    private boolean isAdminOrCreator(Integer role) {
        return role != null && (role == Constants.ROLE_CREATOR
                || role == Constants.ROLE_ADMIN
                || role == Constants.ROLE_GUARDIAN);
    }

    private String getFirstPhoto(String photosJson) {
        if (photosJson == null || photosJson.isEmpty()) {
            return null;
        }
        try {
            List<String> photos = JSONUtil.toList(photosJson, String.class);
            return !photos.isEmpty() ? photos.get(0) : null;
        } catch (Exception e) {
            return null;
        }
    }

    private void clearPostsCache(Long familyId) {
        String pattern = String.format("family:%d:posts:*", familyId);
        redisTemplate.delete(redisTemplate.keys(pattern));
    }
}
