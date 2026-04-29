package com.zumaiji.service;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zumaiji.common.Constants;
import com.zumaiji.common.ErrorCode;
import com.zumaiji.dto.NotificationSettingsDTO;
import com.zumaiji.dto.UserUpdateDTO;
import com.zumaiji.entity.Family;
import com.zumaiji.entity.User;
import com.zumaiji.entity.UserFamilyRelation;
import com.zumaiji.exception.BusinessException;
import com.zumaiji.mapper.FamilyMapper;
import com.zumaiji.mapper.UserFamilyRelationMapper;
import com.zumaiji.mapper.UserMapper;
import com.zumaiji.util.SensitiveUtil;
import com.zumaiji.vo.NotificationSettingsVO;
import com.zumaiji.vo.UserFamilyVO;
import com.zumaiji.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final UserFamilyRelationMapper userFamilyRelationMapper;
    private final FamilyMapper familyMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    public UserVO getCurrentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }

        List<UserFamilyRelation> relations = getUserFamilyRelations(userId);
        List<UserFamilyVO> familyVOList = new ArrayList<>();
        for (UserFamilyRelation relation : relations) {
            Family family = familyMapper.selectById(relation.getFamilyId());
            if (family != null && family.getStatus() == Constants.STATUS_ACTIVE) {
                UserFamilyVO vo = new UserFamilyVO();
                vo.setFamilyId(family.getId());
                vo.setFamilyName(family.getName());
                vo.setFamilyCode(family.getFamilyCode());
                vo.setRole(relation.getRole());
                vo.setMemberCount(family.getMemberCount());
                vo.setCoverImage(family.getCoverImage());
                vo.setIsDefault(false);
                familyVOList.add(vo);
            }
        }

        UserVO vo = new UserVO();
        vo.setUserId(user.getId());
        vo.setOpenid(user.getOpenid());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setGender(user.getGender());
        vo.setPhone(SensitiveUtil.maskPhone(user.getPhone()));
        vo.setEasyMode(user.getEasyMode() != null && user.getEasyMode());
        vo.setGuideCompleted(user.getGuideCompleted() != null && user.getGuideCompleted());

        if (user.getNotificationSettings() != null) {
            try {
                vo.setNotificationSettings(JSONUtil.toBean(user.getNotificationSettings(), NotificationSettingsVO.class));
            } catch (Exception e) {
                vo.setNotificationSettings(new NotificationSettingsVO());
            }
        } else {
            NotificationSettingsVO defaultSettings = new NotificationSettingsVO();
            defaultSettings.setReminderCycle("quarterly");
            defaultSettings.setPushEnabled(true);
            defaultSettings.setThatYearEnabled(true);
            defaultSettings.setPreferTime("20:00:00");
            vo.setNotificationSettings(defaultSettings);
        }

        vo.setFamilies(familyVOList);
        vo.setCurrentFamilyId(!familyVOList.isEmpty() ? familyVOList.get(0).getFamilyId() : null);

        return vo;
    }

    @Transactional
    public void updateUser(Long userId, UserUpdateDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }

        if (dto.getNickname() != null) {
            user.setNickname(dto.getNickname());
        }
        if (dto.getAvatarUrl() != null) {
            user.setAvatarUrl(dto.getAvatarUrl());
        }
        if (dto.getGender() != null) {
            user.setGender(dto.getGender());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getEasyMode() != null) {
            user.setEasyMode(dto.getEasyMode());
        }

        userMapper.updateById(user);
        log.info("更新用户信息: userId={}", userId);
    }

    public NotificationSettingsVO getNotificationSettings(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }

        if (user.getNotificationSettings() == null) {
            NotificationSettingsVO defaultSettings = new NotificationSettingsVO();
            defaultSettings.setReminderCycle("quarterly");
            defaultSettings.setPushEnabled(true);
            defaultSettings.setThatYearEnabled(true);
            defaultSettings.setPreferTime("20:00:00");
            return defaultSettings;
        }

        try {
            return JSONUtil.toBean(user.getNotificationSettings(), NotificationSettingsVO.class);
        } catch (Exception e) {
            NotificationSettingsVO defaultSettings = new NotificationSettingsVO();
            defaultSettings.setReminderCycle("quarterly");
            defaultSettings.setPushEnabled(true);
            defaultSettings.setThatYearEnabled(true);
            defaultSettings.setPreferTime("20:00:00");
            return defaultSettings;
        }
    }

    @Transactional
    public void updateNotificationSettings(Long userId, NotificationSettingsDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }

        user.setNotificationSettings(JSONUtil.toJsonStr(dto));
        userMapper.updateById(user);
        log.info("更新提醒设置: userId={}", userId);
    }

    @Transactional
    public String completeGuide(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }

        user.setGuideCompleted(true);
        userMapper.updateById(user);
        log.info("完成新手引导: userId={}", userId);

        return "记录达人";
    }

    public List<UserFamilyVO> getUserFamilies(Long userId) {
        List<UserFamilyRelation> relations = getUserFamilyRelations(userId);
        List<UserFamilyVO> voList = new ArrayList<>();

        for (UserFamilyRelation relation : relations) {
            Family family = familyMapper.selectById(relation.getFamilyId());
            if (family != null && family.getStatus() == Constants.STATUS_ACTIVE) {
                UserFamilyVO vo = new UserFamilyVO();
                vo.setFamilyId(family.getId());
                vo.setFamilyName(family.getName());
                vo.setFamilyCode(family.getFamilyCode());
                vo.setRole(relation.getRole());
                vo.setMemberCount(family.getMemberCount());
                vo.setCoverImage(family.getCoverImage());
                vo.setIsDefault(false);
                voList.add(vo);
            }
        }

        return voList;
    }

    @Transactional
    public void switchCurrentFamily(Long userId, Long familyId) {
        LambdaQueryWrapper<UserFamilyRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFamilyRelation::getUserId, userId)
                .eq(UserFamilyRelation::getFamilyId, familyId)
                .eq(UserFamilyRelation::getStatus, Constants.STATUS_ACTIVE);
        UserFamilyRelation relation = userFamilyRelationMapper.selectOne(wrapper);

        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        log.info("切换家族: userId={}, familyId={}", userId, familyId);
    }

    private List<UserFamilyRelation> getUserFamilyRelations(Long userId) {
        LambdaQueryWrapper<UserFamilyRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFamilyRelation::getUserId, userId)
                .eq(UserFamilyRelation::getStatus, Constants.STATUS_ACTIVE);
        return userFamilyRelationMapper.selectList(wrapper);
    }
}
