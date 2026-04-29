package com.zumaiji.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zumaiji.common.Constants;
import com.zumaiji.common.ErrorCode;
import com.zumaiji.entity.User;
import com.zumaiji.entity.UserFamilyRelation;
import com.zumaiji.exception.BusinessException;
import com.zumaiji.mapper.UserFamilyRelationMapper;
import com.zumaiji.mapper.UserMapper;
import com.zumaiji.util.JwtUtil;
import com.zumaiji.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final UserFamilyRelationMapper userFamilyRelationMapper;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;

    @Transactional
    public LoginVO login(String code, String nickName, String avatarUrl) {
        String openid = mockWechatLogin(code);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getOpenid, openid);
        User user = userMapper.selectOne(wrapper);

        boolean isNewUser = false;
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname(nickName != null ? nickName : "用户" + openid.substring(openid.length() - 6));
            user.setAvatarUrl(avatarUrl);
            user.setGender(0);
            user.setEasyMode(false);
            user.setGuideCompleted(false);
            user.setStatus(1);
            user.setCreateTime(LocalDateTime.now());
            user.setLastLoginTime(LocalDateTime.now());
            userMapper.insert(user);
            isNewUser = true;
            log.info("新用户注册: openid={}, userId={}", openid, user.getId());
        } else {
            user.setLastLoginTime(LocalDateTime.now());
            userMapper.updateById(user);
        }

        String accessToken = jwtUtil.generateAccessToken(user.getId(), openid);
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), openid);

        LambdaQueryWrapper<UserFamilyRelation> relationWrapper = new LambdaQueryWrapper<>();
        relationWrapper.eq(UserFamilyRelation::getUserId, user.getId())
                .eq(UserFamilyRelation::getStatus, Constants.STATUS_ACTIVE);
        List<UserFamilyRelation> relations = userFamilyRelationMapper.selectList(relationWrapper);
        boolean hasFamily = !relations.isEmpty();

        LoginVO vo = new LoginVO();
        vo.setToken(accessToken);
        vo.setRefreshToken(refreshToken);
        vo.setExpiresIn(jwtUtil.getAccessTokenExpire());
        vo.setUserId(user.getId());
        vo.setOpenid(openid);
        vo.setHasFamily(hasFamily);
        vo.setGuideCompleted(user.getGuideCompleted() != null && user.getGuideCompleted());

        return vo;
    }

    public LoginVO refreshToken(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        String tokenType = jwtUtil.getTokenType(refreshToken);
        if (!"refresh".equals(tokenType)) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        Long userId = jwtUtil.getUserId(refreshToken);
        String openid = jwtUtil.getOpenid(refreshToken);

        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        String newAccessToken = jwtUtil.generateAccessToken(userId, openid);
        String newRefreshToken = jwtUtil.generateRefreshToken(userId, openid);

        LambdaQueryWrapper<UserFamilyRelation> relationWrapper = new LambdaQueryWrapper<>();
        relationWrapper.eq(UserFamilyRelation::getUserId, userId)
                .eq(UserFamilyRelation::getStatus, Constants.STATUS_ACTIVE);
        List<UserFamilyRelation> relations = userFamilyRelationMapper.selectList(relationWrapper);
        boolean hasFamily = !relations.isEmpty();

        LoginVO vo = new LoginVO();
        vo.setToken(newAccessToken);
        vo.setRefreshToken(newRefreshToken);
        vo.setExpiresIn(jwtUtil.getAccessTokenExpire());
        vo.setUserId(userId);
        vo.setOpenid(openid);
        vo.setHasFamily(hasFamily);
        vo.setGuideCompleted(user.getGuideCompleted() != null && user.getGuideCompleted());

        return vo;
    }

    public void logout(Long userId) {
        log.info("用户登出: userId={}", userId);
    }

    private String mockWechatLogin(String code) {
        return "o" + System.currentTimeMillis() + "mock" + code.hashCode();
    }
}
