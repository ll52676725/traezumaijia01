package com.zumaiji.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zumaiji.common.Constants;
import com.zumaiji.common.ErrorCode;
import com.zumaiji.common.PageResult;
import com.zumaiji.entity.*;
import com.zumaiji.exception.BusinessException;
import com.zumaiji.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {

    private final SearchHistoryMapper searchHistoryMapper;
    private final MemberMapper memberMapper;
    private final PostMapper postMapper;
    private final EventMapper eventMapper;
    private final UserFamilyRelationMapper userFamilyRelationMapper;
    private final FamilyMapper familyMapper;

    public PageResult<Map<String, Object>> search(Long userId, Long familyId, 
                                                    String keyword, Integer searchType,
                                                    Integer page, Integer pageSize) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "搜索关键词必填");
        }

        final String searchKeyword = keyword.trim();

        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        saveSearchHistory(userId, searchKeyword, searchType);

        List<Map<String, Object>> results = new ArrayList<>();
        long total = 0;

        if (searchType == null || searchType == 1) {
            LambdaQueryWrapper<Member> mWrapper = new LambdaQueryWrapper<>();
            mWrapper.eq(Member::getFamilyId, familyId)
                    .eq(Member::getStatus, Constants.STATUS_ACTIVE)
                    .like(Member::getName, searchKeyword)
                    .or()
                    .like(Member::getProfession, searchKeyword)
                    .or()
                    .like(Member::getResidence, searchKeyword)
                    .or()
                    .like(Member::getBio, searchKeyword)
                    .orderByDesc(Member::getGeneration)
                    .orderByAsc(Member::getName);

            Page<Member> mPage = memberMapper.selectPage(new Page<>(page, pageSize), mWrapper);
            for (Member member : mPage.getRecords()) {
                Map<String, Object> item = new HashMap<>();
                item.put("type", "member");
                item.put("id", member.getId());
                item.put("name", member.getName());
                item.put("gender", member.getGender());
                item.put("birthDate", member.getBirthDate());
                item.put("deathDate", member.getDeathDate());
                item.put("isDeceased", member.getIsDeceased());
                item.put("profession", member.getProfession());
                item.put("residence", member.getResidence());
                item.put("photos", member.getPhotos());
                results.add(item);
            }
            total += mPage.getTotal();
        }

        if (searchType == null || searchType == 2) {
            LambdaQueryWrapper<Post> pWrapper = new LambdaQueryWrapper<>();
            pWrapper.eq(Post::getFamilyId, familyId)
                    .eq(Post::getStatus, Constants.STATUS_ACTIVE)
                    .and(w -> w.like(Post::getContent, searchKeyword)
                            .or().like(Post::getLocation, searchKeyword)
                            .or().like(Post::getTags, searchKeyword))
                    .orderByDesc(Post::getEventDate)
                    .orderByDesc(Post::getCreateTime);

            Page<Post> pPage = postMapper.selectPage(new Page<>(page, pageSize), pWrapper);
            for (Post post : pPage.getRecords()) {
                Map<String, Object> item = new HashMap<>();
                item.put("type", "post");
                item.put("id", post.getId());
                item.put("memberId", post.getMemberId());
                item.put("authorName", post.getAuthorName());
                item.put("authorAvatar", post.getAuthorAvatar());
                item.put("content", post.getContent());
                item.put("images", post.getImages());
                item.put("location", post.getLocation());
                item.put("eventDate", post.getEventDate());
                item.put("templateType", post.getTemplateType());
                item.put("createTime", post.getCreateTime());
                results.add(item);
            }
            total += pPage.getTotal();
        }

        if (searchType == null || searchType == 3) {
            LambdaQueryWrapper<Event> eWrapper = new LambdaQueryWrapper<>();
            eWrapper.eq(Event::getFamilyId, familyId)
                    .in(Event::getStatus, Constants.EVENT_STATUS_ONGOING, Constants.EVENT_STATUS_COMPLETED)
                    .and(w -> w.like(Event::getTitle, searchKeyword)
                            .or().like(Event::getDescription, searchKeyword)
                            .or().like(Event::getLocation, searchKeyword))
                    .orderByDesc(Event::getEventDate)
                    .orderByDesc(Event::getCreateTime);

            Page<Event> ePage = eventMapper.selectPage(new Page<>(page, pageSize), eWrapper);
            for (Event event : ePage.getRecords()) {
                Map<String, Object> item = new HashMap<>();
                item.put("type", "event");
                item.put("id", event.getId());
                item.put("title", event.getTitle());
                item.put("eventType", event.getEventType());
                item.put("eventDate", event.getEventDate());
                item.put("eventTime", event.getEventTime());
                item.put("location", event.getLocation());
                item.put("description", event.getDescription());
                item.put("images", event.getImages());
                item.put("status", event.getStatus());
                results.add(item);
            }
            total += ePage.getTotal();
        }

        return PageResult.of(results, page, pageSize, total);
    }

    public List<SearchHistory> getSearchHistory(Long userId) {
        LambdaQueryWrapper<SearchHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SearchHistory::getUserId, userId)
                .orderByDesc(SearchHistory::getCreateTime)
                .last("LIMIT 20");
        return searchHistoryMapper.selectList(wrapper);
    }

    public void clearSearchHistory(Long userId) {
        LambdaQueryWrapper<SearchHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SearchHistory::getUserId, userId);
        searchHistoryMapper.delete(wrapper);
        log.info("清除搜索历史: userId={}", userId);
    }

    private void saveSearchHistory(Long userId, String keyword, Integer searchType) {
        SearchHistory history = new SearchHistory();
        history.setUserId(userId);
        history.setKeyword(keyword);
        history.setSearchType(searchType);
        history.setCreateTime(LocalDateTime.now());
        searchHistoryMapper.insert(history);
    }

    private UserFamilyRelation getUserFamilyRelation(Long userId, Long familyId) {
        LambdaQueryWrapper<UserFamilyRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFamilyRelation::getUserId, userId)
                .eq(UserFamilyRelation::getFamilyId, familyId)
                .eq(UserFamilyRelation::getStatus, Constants.STATUS_ACTIVE);
        return userFamilyRelationMapper.selectOne(wrapper);
    }
}
