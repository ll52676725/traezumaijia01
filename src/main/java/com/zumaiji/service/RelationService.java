package com.zumaiji.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zumaiji.common.Constants;
import com.zumaiji.common.ErrorCode;
import com.zumaiji.dto.CreateRelationDTO;
import com.zumaiji.dto.UpdateRelationDTO;
import com.zumaiji.entity.*;
import com.zumaiji.exception.BusinessException;
import com.zumaiji.mapper.*;
import com.zumaiji.util.RelationTitleUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RelationService {

    private final RelationMapper relationMapper;
    private final MemberMapper memberMapper;
    private final UserFamilyRelationMapper userFamilyRelationMapper;
    private final FamilyMapper familyMapper;

    private static final Map<String, String> REVERSE_RELATION = new HashMap<>();
    static {
        REVERSE_RELATION.put("father", "son");
        REVERSE_RELATION.put("mother", "son");
        REVERSE_RELATION.put("son", "father");
        REVERSE_RELATION.put("daughter", "father");
        REVERSE_RELATION.put("sibling", "sibling");
        REVERSE_RELATION.put("spouse", "spouse");
        REVERSE_RELATION.put("sworn", "sworn");
        REVERSE_RELATION.put("adoptive", "adoptive");
    }

    @Transactional
    public Long createRelation(Long userId, Long familyId, CreateRelationDTO dto) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (!isAdminOrCreator(relation.getRole())) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        if (dto.getMemberAId().equals(dto.getMemberBId())) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "不能与自己建立关系");
        }

        Member memberA = memberMapper.selectById(dto.getMemberAId());
        Member memberB = memberMapper.selectById(dto.getMemberBId());

        if (memberA == null || !familyId.equals(memberA.getFamilyId())
                || memberA.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_EXISTS);
        }
        if (memberB == null || !familyId.equals(memberB.getFamilyId())
                || memberB.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_EXISTS);
        }

        LambdaQueryWrapper<Relation> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(Relation::getFamilyId, familyId)
                .and(w -> w.eq(Relation::getMemberAId, dto.getMemberAId())
                        .eq(Relation::getMemberBId, dto.getMemberBId())
                        .eq(Relation::getRelationType, dto.getRelationType())
                        .or()
                        .eq(Relation::getMemberAId, dto.getMemberBId())
                        .eq(Relation::getMemberBId, dto.getMemberAId())
                        .eq(Relation::getRelationType, dto.getRelationType()))
                .eq(Relation::getStatus, Constants.STATUS_ACTIVE);
        if (relationMapper.selectOne(checkWrapper) != null) {
            throw new BusinessException(ErrorCode.RELATION_CONFLICT);
        }

        boolean isBidirectional = dto.getIsBidirectional() != null ? dto.getIsBidirectional() :
                (dto.getRelationType() == Constants.RELATION_TYPE_BLOOD
                        || dto.getRelationType() == Constants.RELATION_TYPE_SPOUSE);

        Relation rel = new Relation();
        rel.setFamilyId(familyId);
        rel.setMemberAId(dto.getMemberAId());
        rel.setMemberBId(dto.getMemberBId());
        rel.setRelationType(dto.getRelationType());
        rel.setRelationLabel(dto.getRelationLabel());
        rel.setDisplayTitle(dto.getDisplayTitle());
        rel.setRelationNote(dto.getRelationNote());
        rel.setIsBidirectional(isBidirectional);
        rel.setCreatedBy(userId);
        rel.setCreateTime(LocalDateTime.now());
        rel.setStatus(Constants.STATUS_ACTIVE);

        relationMapper.insert(rel);

        if (isBidirectional) {
            Relation reverseRel = new Relation();
            reverseRel.setFamilyId(familyId);
            reverseRel.setMemberAId(dto.getMemberBId());
            reverseRel.setMemberBId(dto.getMemberAId());
            reverseRel.setRelationType(dto.getRelationType());
            reverseRel.setRelationLabel(getReverseRelationLabel(dto.getRelationLabel(), dto.getRelationType()));
            reverseRel.setDisplayTitle(dto.getDisplayTitle());
            reverseRel.setRelationNote(dto.getRelationNote());
            reverseRel.setIsBidirectional(true);
            reverseRel.setCreatedBy(userId);
            reverseRel.setCreateTime(LocalDateTime.now());
            reverseRel.setStatus(Constants.STATUS_ACTIVE);
            relationMapper.insert(reverseRel);
        }

        updateGeneration(memberA, memberB, dto.getRelationLabel(), dto.getRelationType());

        log.info("创建关系: familyId={}, memberAId={}, memberBId={}, relationType={}",
                familyId, dto.getMemberAId(), dto.getMemberBId(), dto.getRelationType());

        return rel.getId();
    }

    public Relation getRelation(Long userId, Long familyId, Long relationId) {
        Relation relation = relationMapper.selectById(relationId);
        if (relation == null || !familyId.equals(relation.getFamilyId())
                || relation.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }

        UserFamilyRelation userRelation = getUserFamilyRelation(userId, familyId);
        if (userRelation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        return relation;
    }

    @Transactional
    public void updateRelation(Long userId, Long familyId, Long relationId, UpdateRelationDTO dto) {
        Relation relation = relationMapper.selectById(relationId);
        if (relation == null || !familyId.equals(relation.getFamilyId())
                || relation.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }

        UserFamilyRelation userRelation = getUserFamilyRelation(userId, familyId);
        if (userRelation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (!isAdminOrCreator(userRelation.getRole())) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        if (dto.getDisplayTitle() != null) {
            relation.setDisplayTitle(dto.getDisplayTitle());
        }
        if (dto.getRelationNote() != null) {
            relation.setRelationNote(dto.getRelationNote());
        }
        if (dto.getIsBidirectional() != null) {
            relation.setIsBidirectional(dto.getIsBidirectional());
        }

        relationMapper.updateById(relation);

        log.info("更新关系: relationId={}", relationId);
    }

    @Transactional
    public void deleteRelation(Long userId, Long familyId, Long relationId) {
        Relation relation = relationMapper.selectById(relationId);
        if (relation == null || !familyId.equals(relation.getFamilyId())
                || relation.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }

        UserFamilyRelation userRelation = getUserFamilyRelation(userId, familyId);
        if (userRelation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (!isAdminOrCreator(userRelation.getRole())) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        relation.setStatus(Constants.STATUS_INACTIVE);
        relationMapper.updateById(relation);

        if (Boolean.TRUE.equals(relation.getIsBidirectional())) {
            LambdaQueryWrapper<Relation> reverseWrapper = new LambdaQueryWrapper<>();
            reverseWrapper.eq(Relation::getFamilyId, familyId)
                    .eq(Relation::getMemberAId, relation.getMemberBId())
                    .eq(Relation::getMemberBId, relation.getMemberAId())
                    .eq(Relation::getRelationType, relation.getRelationType())
                    .eq(Relation::getStatus, Constants.STATUS_ACTIVE);
            Relation reverseRelation = relationMapper.selectOne(reverseWrapper);
            if (reverseRelation != null) {
                reverseRelation.setStatus(Constants.STATUS_INACTIVE);
                relationMapper.updateById(reverseRelation);
            }
        }

        log.info("删除关系: relationId={}", relationId);
    }

    public Map<String, Object> getTitleSuggestions(Integer relationType, String relationLabel, Integer targetGender) {
        List<String> suggestions = RelationTitleUtil.getSuggestions(relationLabel, targetGender);
        String defaultTitle = !suggestions.isEmpty() ? suggestions.get(0) : RelationTitleUtil.getDefaultTitle(relationLabel);

        Map<String, Object> result = new HashMap<>();
        result.put("suggestions", suggestions);
        result.put("default", defaultTitle);
        return result;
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

    private String getReverseRelationLabel(String label, Integer type) {
        if (type == Constants.RELATION_TYPE_BLOOD) {
            if ("father".equals(label) || "mother".equals(label)) {
                return "son";
            } else if ("son".equals(label) || "daughter".equals(label)) {
                return "father";
            }
        }
        return REVERSE_RELATION.getOrDefault(label, label);
    }

    private void updateGeneration(Member memberA, Member memberB, String relationLabel, Integer relationType) {
        if (relationType != Constants.RELATION_TYPE_BLOOD) {
            return;
        }

        int genA = memberA.getGeneration() == null ? 0 : memberA.getGeneration();
        int genB = memberB.getGeneration() == null ? 0 : memberB.getGeneration();

        if ("father".equals(relationLabel) || "mother".equals(relationLabel)) {
            memberB.setGeneration(genA - 1);
            memberMapper.updateById(memberB);
        } else if ("son".equals(relationLabel) || "daughter".equals(relationLabel)) {
            memberB.setGeneration(genA + 1);
            memberMapper.updateById(memberB);
        }
    }
}
