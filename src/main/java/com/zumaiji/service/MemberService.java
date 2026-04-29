package com.zumaiji.service;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zumaiji.common.Constants;
import com.zumaiji.common.ErrorCode;
import com.zumaiji.common.PageResult;
import com.zumaiji.dto.CreateMemberDTO;
import com.zumaiji.dto.UpdateMemberDTO;
import com.zumaiji.entity.*;
import com.zumaiji.exception.BusinessException;
import com.zumaiji.mapper.*;
import com.zumaiji.util.SensitiveUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberMapper memberMapper;
    private final UserFamilyRelationMapper userFamilyRelationMapper;
    private final FamilyMapper familyMapper;
    private final RelationMapper relationMapper;
    private final UserMapper userMapper;

    @Transactional
    public Long createMember(Long userId, Long familyId, CreateMemberDTO dto) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (dto.getName() == null || dto.getName().isEmpty() || dto.getName().length() > 10) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "姓名需1-10字");
        }

        if (dto.getGender() == null || (dto.getGender() != 1 && dto.getGender() != 2)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "性别需为1(男)或2(女)");
        }

        if (!Boolean.TRUE.equals(dto.getIsDeceased()) && dto.getBirthDate() == null) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "在世成员出生日期必填");
        }

        if (dto.getPhotos() == null || dto.getPhotos().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "肖像照必填");
        }

        Member member = new Member();
        member.setFamilyId(familyId);
        member.setUserId(null);
        member.setName(dto.getName());
        member.setGender(dto.getGender());
        member.setBirthDate(dto.getBirthDate());
        member.setDeathDate(dto.getDeathDate());
        member.setIsDeceased(dto.getIsDeceased() != null && dto.getIsDeceased());
        member.setPhotos(dto.getPhotos() != null ? JSONUtil.toJsonStr(dto.getPhotos()) : null);
        member.setProfession(dto.getProfession());
        member.setContact(dto.getContact());
        member.setResidence(dto.getResidence());
        member.setBio(dto.getBio());
        member.setGeneration(0);
        member.setIsExternal(dto.getIsExternal() != null && dto.getIsExternal());
        member.setExternalFamilyLink(dto.getExternalFamilyLink());
        member.setTombPhoto(dto.getTombPhoto());
        member.setTombInscription(dto.getTombInscription());
        member.setVisibility(dto.getVisibility() != null ? dto.getVisibility() : Constants.VISIBILITY_PUBLIC);
        member.setCreatedBy(userId);
        member.setCreateTime(LocalDateTime.now());
        member.setUpdateTime(LocalDateTime.now());
        member.setStatus(Constants.STATUS_ACTIVE);

        memberMapper.insert(member);

        updateFamilyMemberCount(familyId, member.getIsDeceased(), 1);

        log.info("创建成员: familyId={}, memberId={}, name={}", familyId, member.getId(), member.getName());

        return member.getId();
    }

    public Member getMemberDetail(Long userId, Long familyId, Long memberId) {
        Member member = memberMapper.selectById(memberId);
        if (member == null || !familyId.equals(member.getFamilyId()) 
                || member.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (member.getVisibility() != null && member.getVisibility() == Constants.VISIBILITY_PRIVATE) {
            if (!isAdminOrCreator(relation.getRole()) && member.getUserId() != null 
                    && !member.getUserId().equals(userId)) {
                member.setContact(null);
            }
        }

        if (member.getContact() != null) {
            member.setContact(SensitiveUtil.maskPhone(member.getContact()));
        }

        return member;
    }

    @Transactional
    public void updateMember(Long userId, Long familyId, Long memberId, UpdateMemberDTO dto) {
        Member member = memberMapper.selectById(memberId);
        if (member == null || !familyId.equals(member.getFamilyId())
                || member.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (!isAdminOrCreator(relation.getRole())) {
            if (member.getUserId() == null || !member.getUserId().equals(userId)) {
                throw new BusinessException(ErrorCode.PERMISSION_DENIED);
            }
        }

        boolean wasDeceased = member.getIsDeceased() != null && member.getIsDeceased();

        if (dto.getName() != null) {
            if (dto.getName().isEmpty() || dto.getName().length() > 10) {
                throw new BusinessException(ErrorCode.PARAM_INVALID, "姓名需1-10字");
            }
            member.setName(dto.getName());
        }
        if (dto.getGender() != null) {
            if (dto.getGender() != 1 && dto.getGender() != 2) {
                throw new BusinessException(ErrorCode.PARAM_INVALID, "性别需为1(男)或2(女)");
            }
            member.setGender(dto.getGender());
        }
        if (dto.getBirthDate() != null) {
            member.setBirthDate(dto.getBirthDate());
        }
        if (dto.getDeathDate() != null) {
            member.setDeathDate(dto.getDeathDate());
        }
        if (dto.getIsDeceased() != null) {
            member.setIsDeceased(dto.getIsDeceased());
        }
        if (dto.getPhotos() != null) {
            member.setPhotos(JSONUtil.toJsonStr(dto.getPhotos()));
        }
        if (dto.getProfession() != null) {
            member.setProfession(dto.getProfession());
        }
        if (dto.getContact() != null) {
            member.setContact(dto.getContact());
        }
        if (dto.getResidence() != null) {
            member.setResidence(dto.getResidence());
        }
        if (dto.getBio() != null) {
            member.setBio(dto.getBio());
        }
        if (dto.getIsExternal() != null) {
            member.setIsExternal(dto.getIsExternal());
        }
        if (dto.getExternalFamilyLink() != null) {
            member.setExternalFamilyLink(dto.getExternalFamilyLink());
        }
        if (dto.getTombPhoto() != null) {
            member.setTombPhoto(dto.getTombPhoto());
        }
        if (dto.getTombInscription() != null) {
            member.setTombInscription(dto.getTombInscription());
        }
        if (dto.getVisibility() != null) {
            member.setVisibility(dto.getVisibility());
        }

        member.setUpdateTime(LocalDateTime.now());
        memberMapper.updateById(member);

        boolean isDeceased = member.getIsDeceased() != null && member.getIsDeceased();
        if (wasDeceased != isDeceased) {
            updateFamilyMemberCount(familyId, wasDeceased, -1);
            updateFamilyMemberCount(familyId, isDeceased, 1);
        }

        log.info("更新成员: memberId={}", memberId);
    }

    @Transactional
    public void deleteMember(Long userId, Long familyId, Long memberId, Boolean anonymize) {
        Member member = memberMapper.selectById(memberId);
        if (member == null || !familyId.equals(member.getFamilyId())
                || member.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (!isAdminOrCreator(relation.getRole())) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        boolean isDeceased = member.getIsDeceased() != null && member.getIsDeceased();

        if (Boolean.TRUE.equals(anonymize)) {
            member.setName("已删除");
            member.setPhotos(null);
            member.setContact(null);
            member.setBio(null);
            member.setUpdateTime(LocalDateTime.now());
            memberMapper.updateById(member);
        } else {
            member.setStatus(Constants.STATUS_INACTIVE);
            member.setDeletedAt(LocalDateTime.now());
            memberMapper.updateById(member);
        }

        updateFamilyMemberCount(familyId, isDeceased, -1);

        log.info("删除成员: memberId={}, anonymize={}", memberId, anonymize);
    }

    public PageResult<Member> getMemberList(Long userId, Long familyId, String filter, 
                                              Integer generation, int page, int pageSize) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getFamilyId, familyId)
                .eq(Member::getStatus, Constants.STATUS_ACTIVE);

        if ("alive".equals(filter)) {
            wrapper.eq(Member::getIsDeceased, false);
        } else if ("deceased".equals(filter)) {
            wrapper.eq(Member::getIsDeceased, true);
        }

        if (generation != null) {
            wrapper.eq(Member::getGeneration, generation);
        }

        wrapper.orderByAsc(Member::getGeneration)
                .orderByDesc(Member::getCreateTime);

        Page<Member> pageResult = memberMapper.selectPage(new Page<>(page, pageSize), wrapper);

        for (Member member : pageResult.getRecords()) {
            if (member.getContact() != null) {
                member.setContact(SensitiveUtil.maskPhone(member.getContact()));
            }
        }

        return PageResult.of(pageResult.getRecords(), page, pageSize, pageResult.getTotal());
    }

    public List<Relation> getMemberRelations(Long userId, Long familyId, Long memberId) {
        Member member = memberMapper.selectById(memberId);
        if (member == null || !familyId.equals(member.getFamilyId())
                || member.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        LambdaQueryWrapper<Relation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Relation::getFamilyId, familyId)
                .and(w -> w.eq(Relation::getMemberAId, memberId)
                        .or().eq(Relation::getMemberBId, memberId))
                .eq(Relation::getStatus, Constants.STATUS_ACTIVE);

        return relationMapper.selectList(wrapper);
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

    private void updateFamilyMemberCount(Long familyId, boolean isDeceased, int delta) {
        Family family = familyMapper.selectById(familyId);
        if (family != null) {
            family.setMemberCount(Math.max(0, (family.getMemberCount() == null ? 0 : family.getMemberCount()) + delta));
            if (isDeceased) {
                family.setDeceasedMemberCount(Math.max(0, (family.getDeceasedMemberCount() == null ? 0 : family.getDeceasedMemberCount()) + delta));
            } else {
                family.setAliveMemberCount(Math.max(0, (family.getAliveMemberCount() == null ? 0 : family.getAliveMemberCount()) + delta));
            }
            familyMapper.updateById(family);
        }
    }
}
