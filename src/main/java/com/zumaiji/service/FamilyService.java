package com.zumaiji.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zumaiji.common.Constants;
import com.zumaiji.common.ErrorCode;
import com.zumaiji.common.PageResult;
import com.zumaiji.dto.*;
import com.zumaiji.entity.*;
import com.zumaiji.exception.BusinessException;
import com.zumaiji.mapper.*;
import com.zumaiji.util.FamilyCodeUtil;
import com.zumaiji.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class FamilyService {

    private final FamilyMapper familyMapper;
    private final UserFamilyRelationMapper userFamilyRelationMapper;
    private final MemberMapper memberMapper;
    private final UserMapper userMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String REDIS_FAMILY_KEY = "family:";

    @Transactional
    public CreateFamilyVO createFamily(Long userId, CreateFamilyDTO dto) {
        if (dto.getName() == null || dto.getName().length() < 2 || dto.getName().length() > 20) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "家族名称需2-20字");
        }

        String familyCode = generateUniqueFamilyCode();

        Family family = new Family();
        family.setName(dto.getName());
        family.setSurname(dto.getSurname());
        family.setFamilyCode(familyCode);
        family.setCreatorId(userId);
        family.setCoverImage(dto.getCoverImage());
        family.setMemberCount(0);
        family.setAliveMemberCount(0);
        family.setDeceasedMemberCount(0);
        family.setStatus(Constants.STATUS_ACTIVE);
        family.setCreateTime(LocalDateTime.now());
        familyMapper.insert(family);

        UserFamilyRelation relation = new UserFamilyRelation();
        relation.setUserId(userId);
        relation.setFamilyId(family.getId());
        relation.setRole(Constants.ROLE_CREATOR);
        relation.setIsGuardian(false);
        relation.setJoinTime(LocalDateTime.now());
        relation.setStatus(Constants.STATUS_ACTIVE);
        userFamilyRelationMapper.insert(relation);

        log.info("创建家族成功: userId={}, familyId={}, familyCode={}", userId, family.getId(), familyCode);

        CreateFamilyVO vo = new CreateFamilyVO();
        vo.setFamilyId(family.getId());
        vo.setName(family.getName());
        vo.setFamilyCode(familyCode);
        vo.setInviteLink("https://api.zumaiji.com/invite/" + familyCode);
        vo.setCreatorId(userId);

        return vo;
    }

    public FamilyVO getFamilyDetail(Long userId, Long familyId) {
        String cacheKey = REDIS_FAMILY_KEY + familyId;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return (FamilyVO) cached;
        }

        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        FamilyVO vo = new FamilyVO();
        vo.setFamilyId(family.getId());
        vo.setName(family.getName());
        vo.setSurname(family.getSurname());
        vo.setFamilyCode(family.getFamilyCode());
        vo.setOldFamilyCode(family.getOldFamilyCode());
        vo.setOldCodeExpireTime(family.getOldCodeExpireTime());
        vo.setCoverImage(family.getCoverImage());
        vo.setMemberCount(family.getMemberCount());
        vo.setAliveMemberCount(family.getAliveMemberCount());
        vo.setDeceasedMemberCount(family.getDeceasedMemberCount());
        vo.setCreatorId(family.getCreatorId());
        vo.setCreateTime(family.getCreateTime());
        vo.setRole(relation.getRole());

        List<GuardianVO> guardians = getGuardians(familyId);
        vo.setGuardians(guardians);

        List<AdminVO> admins = getAdmins(familyId);
        vo.setAdmins(admins);

        redisTemplate.opsForValue().set(cacheKey, vo, 30, TimeUnit.MINUTES);

        return vo;
    }

    @Transactional
    public void updateFamily(Long userId, Long familyId, UpdateFamilyDTO dto) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null || !isAdminOrCreator(relation.getRole())) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        if (dto.getName() != null && (dto.getName().length() < 2 || dto.getName().length() > 20)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "家族名称需2-20字");
        }

        if (dto.getName() != null) {
            family.setName(dto.getName());
        }
        if (dto.getSurname() != null) {
            family.setSurname(dto.getSurname());
        }
        if (dto.getCoverImage() != null) {
            family.setCoverImage(dto.getCoverImage());
        }

        familyMapper.updateById(family);
        clearFamilyCache(familyId);

        log.info("更新家族信息: familyId={}", familyId);
    }

    public FamilyCodeVO verifyFamilyCode(String familyCode) {
        LambdaQueryWrapper<Family> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Family::getFamilyCode, familyCode)
                .eq(Family::getStatus, Constants.STATUS_ACTIVE)
                .or(w -> w.eq(Family::getOldFamilyCode, familyCode)
                        .gt(Family::getOldCodeExpireTime, LocalDateTime.now()));

        Family family = familyMapper.selectOne(wrapper);
        if (family == null) {
            throw new BusinessException(ErrorCode.FAMILY_CODE_INVALID);
        }

        FamilyCodeVO vo = new FamilyCodeVO();
        vo.setFamilyId(family.getId());
        vo.setName(family.getName());
        vo.setMemberCount(family.getMemberCount());
        vo.setCreateTime(family.getCreateTime().toString().substring(0, 10));
        vo.setStatus(family.getStatus());

        return vo;
    }

    @Transactional
    public ApplyResultVO applyJoinFamily(Long userId, Long familyId, ApplyFamilyDTO dto) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation existingRelation = getUserFamilyRelation(userId, familyId);
        if (existingRelation != null) {
            if (existingRelation.getRole() == Constants.ROLE_PENDING) {
                throw new BusinessException(ErrorCode.APPLY_ALREADY_PENDING);
            } else {
                throw new BusinessException(ErrorCode.ALREADY_IN_FAMILY);
            }
        }

        UserFamilyRelation relation = new UserFamilyRelation();
        relation.setUserId(userId);
        relation.setFamilyId(familyId);
        relation.setRole(Constants.ROLE_PENDING);
        relation.setIsGuardian(false);
        relation.setJoinTime(LocalDateTime.now());
        relation.setApplyNote(dto.getApplyNote());
        relation.setStatus(Constants.STATUS_ACTIVE);
        userFamilyRelationMapper.insert(relation);

        log.info("用户申请加入家族: userId={}, familyId={}", userId, familyId);

        ApplyResultVO vo = new ApplyResultVO();
        vo.setApplyId(relation.getId());
        vo.setStatus("pending");
        vo.setMessage("申请已提交，请等待管理员审核");

        return vo;
    }

    public PageResult<ApplyListVO> getApplications(Long userId, Long familyId, Integer status, int page, int pageSize) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null || !isAdminOrCreator(relation.getRole())) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        LambdaQueryWrapper<UserFamilyRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFamilyRelation::getFamilyId, familyId)
                .eq(UserFamilyRelation::getRole, Constants.ROLE_PENDING)
                .orderByDesc(UserFamilyRelation::getJoinTime);

        Page<UserFamilyRelation> pageResult = userFamilyRelationMapper.selectPage(
                new Page<>(page, pageSize), wrapper);

        List<ApplyListVO> voList = new ArrayList<>();
        for (UserFamilyRelation r : pageResult.getRecords()) {
            User user = userMapper.selectById(r.getUserId());
            if (user != null) {
                ApplyListVO vo = new ApplyListVO();
                vo.setApplyId(r.getId());
                vo.setUserId(r.getUserId());
                vo.setNickname(user.getNickname());
                vo.setAvatarUrl(user.getAvatarUrl());
                vo.setApplyNote(r.getApplyNote());
                vo.setApplyTime(r.getJoinTime());
                vo.setAuditTime(r.getAuditTime());
                vo.setStatus(r.getRole() == Constants.ROLE_PENDING ? 1 : 2);
                voList.add(vo);
            }
        }

        return PageResult.of(voList, page, pageSize, pageResult.getTotal());
    }

    @Transactional
    public void auditApplication(Long userId, Long familyId, Long applyId, AuditApplyDTO dto) {
        UserFamilyRelation relation = userFamilyRelationMapper.selectById(applyId);
        if (relation == null || !familyId.equals(relation.getFamilyId())) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }

        if (relation.getRole() != Constants.ROLE_PENDING) {
            throw new BusinessException(ErrorCode.AUDIT_STATUS_INVALID);
        }

        UserFamilyRelation operatorRelation = getUserFamilyRelation(userId, familyId);
        if (operatorRelation == null || !isAdminOrCreator(operatorRelation.getRole())) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        relation.setAuditTime(LocalDateTime.now());
        relation.setAuditBy(userId);

        if ("approve".equalsIgnoreCase(dto.getAction())) {
            relation.setRole(Constants.ROLE_MEMBER);
            log.info("审核通过: applyId={}, userId={}", applyId, relation.getUserId());
        } else if ("reject".equalsIgnoreCase(dto.getAction())) {
            relation.setStatus(Constants.STATUS_INACTIVE);
            log.info("审核拒绝: applyId={}, userId={}", applyId, relation.getUserId());
        } else {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "无效的操作类型");
        }

        userFamilyRelationMapper.updateById(relation);
    }

    @Transactional
    public ResetCodeVO resetFamilyCode(Long userId, Long familyId) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null || !isAdminOrCreator(relation.getRole())) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        String oldCode = family.getFamilyCode();
        String newCode = generateUniqueFamilyCode();

        family.setOldFamilyCode(oldCode);
        family.setOldCodeExpireTime(LocalDateTime.now().plusHours(24));
        family.setFamilyCode(newCode);
        familyMapper.updateById(family);

        clearFamilyCache(familyId);

        log.info("重置家族码: familyId={}, oldCode={}, newCode={}", familyId, oldCode, newCode);

        ResetCodeVO vo = new ResetCodeVO();
        vo.setOldFamilyCode(oldCode);
        vo.setOldCodeExpireTime(family.getOldCodeExpireTime());
        vo.setNewFamilyCode(newCode);

        return vo;
    }

    @Transactional
    public void leaveFamily(Long userId, Long familyId) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NOT_IN_FAMILY);
        }

        if (relation.getRole() == Constants.ROLE_CREATOR) {
            throw new BusinessException(ErrorCode.CREATOR_CANNOT_LEAVE);
        }

        relation.setStatus(Constants.STATUS_INACTIVE);
        userFamilyRelationMapper.updateById(relation);

        clearFamilyCache(familyId);

        log.info("用户退出家族: userId={}, familyId={}", userId, familyId);
    }

    @Transactional
    public void transferFamily(Long userId, Long familyId, TransferFamilyDTO dto) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation currentRelation = getUserFamilyRelation(userId, familyId);
        if (currentRelation == null || currentRelation.getRole() != Constants.ROLE_CREATOR) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        UserFamilyRelation targetRelation = getUserFamilyRelation(dto.getToUserId(), familyId);
        if (targetRelation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        currentRelation.setRole(Constants.ROLE_MEMBER);
        userFamilyRelationMapper.updateById(currentRelation);

        targetRelation.setRole(Constants.ROLE_CREATOR);
        userFamilyRelationMapper.updateById(targetRelation);

        family.setCreatorId(dto.getToUserId());
        familyMapper.updateById(family);

        clearFamilyCache(familyId);

        log.info("转让家族: familyId={}, fromUserId={}, toUserId={}", familyId, userId, dto.getToUserId());
    }

    @Transactional
    public void setGuardians(Long userId, Long familyId, SetGuardiansDTO dto) {
        if (dto.getGuardianIds() == null || dto.getGuardianIds().size() > 2) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "守护人最多2位");
        }

        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null || relation.getRole() != Constants.ROLE_CREATOR) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        LambdaUpdateWrapper<UserFamilyRelation> clearWrapper = new LambdaUpdateWrapper<>();
        clearWrapper.eq(UserFamilyRelation::getFamilyId, familyId)
                .eq(UserFamilyRelation::getIsGuardian, true)
                .set(UserFamilyRelation::getIsGuardian, false);
        userFamilyRelationMapper.update(null, clearWrapper);

        for (Long guardianId : dto.getGuardianIds()) {
            UserFamilyRelation guardianRelation = getUserFamilyRelation(guardianId, familyId);
            if (guardianRelation != null) {
                guardianRelation.setIsGuardian(true);
                guardianRelation.setRole(Constants.ROLE_GUARDIAN);
                userFamilyRelationMapper.updateById(guardianRelation);
            }
        }

        clearFamilyCache(familyId);

        log.info("设置守护人: familyId={}, guardianIds={}", familyId, dto.getGuardianIds());
    }

    @Transactional
    public void dissolveFamily(Long userId, Long familyId, DissolveFamilyDTO dto) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null || relation.getRole() != Constants.ROLE_CREATOR) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        family.setStatus(2);
        family.setDeletedAt(LocalDateTime.now());
        familyMapper.updateById(family);

        clearFamilyCache(familyId);

        log.info("解散家族: familyId={}, userId={}", familyId, userId);
    }

    private String generateUniqueFamilyCode() {
        String code;
        int maxAttempts = 100;
        int attempts = 0;

        do {
            code = FamilyCodeUtil.generate();
            LambdaQueryWrapper<Family> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Family::getFamilyCode, code);
            boolean exists = familyMapper.selectOne(wrapper) != null;
            if (!exists) {
                break;
            }
            attempts++;
        } while (attempts < maxAttempts);

        return code;
    }

    private UserFamilyRelation getUserFamilyRelation(Long userId, Long familyId) {
        LambdaQueryWrapper<UserFamilyRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFamilyRelation::getUserId, userId)
                .eq(UserFamilyRelation::getFamilyId, familyId)
                .eq(UserFamilyRelation::getStatus, Constants.STATUS_ACTIVE);
        return userFamilyRelationMapper.selectOne(wrapper);
    }

    private boolean isAdminOrCreator(Integer role) {
        return role != null && (role == Constants.ROLE_CREATOR || role == Constants.ROLE_ADMIN);
    }

    private List<GuardianVO> getGuardians(Long familyId) {
        List<GuardianVO> list = new ArrayList<>();
        LambdaQueryWrapper<UserFamilyRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFamilyRelation::getFamilyId, familyId)
                .eq(UserFamilyRelation::getIsGuardian, true)
                .eq(UserFamilyRelation::getStatus, Constants.STATUS_ACTIVE);
        List<UserFamilyRelation> relations = userFamilyRelationMapper.selectList(wrapper);

        for (UserFamilyRelation relation : relations) {
            User user = userMapper.selectById(relation.getUserId());
            if (user != null) {
                GuardianVO vo = new GuardianVO();
                vo.setUserId(user.getId());
                vo.setNickname(user.getNickname());
                vo.setAvatarUrl(user.getAvatarUrl());
                list.add(vo);
            }
        }
        return list;
    }

    private List<AdminVO> getAdmins(Long familyId) {
        List<AdminVO> list = new ArrayList<>();
        LambdaQueryWrapper<UserFamilyRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFamilyRelation::getFamilyId, familyId)
                .eq(UserFamilyRelation::getRole, Constants.ROLE_ADMIN)
                .eq(UserFamilyRelation::getStatus, Constants.STATUS_ACTIVE);
        List<UserFamilyRelation> relations = userFamilyRelationMapper.selectList(wrapper);

        for (UserFamilyRelation relation : relations) {
            User user = userMapper.selectById(relation.getUserId());
            if (user != null) {
                AdminVO vo = new AdminVO();
                vo.setUserId(user.getId());
                vo.setNickname(user.getNickname());
                vo.setAvatarUrl(user.getAvatarUrl());
                list.add(vo);
            }
        }
        return list;
    }

    private void clearFamilyCache(Long familyId) {
        String cacheKey = REDIS_FAMILY_KEY + familyId;
        redisTemplate.delete(cacheKey);
    }
}
