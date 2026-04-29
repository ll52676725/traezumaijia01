package com.zumaiji.service;

import cn.hutool.json.JSONUtil;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventService {

    private final EventMapper eventMapper;
    private final EventParticipantMapper eventParticipantMapper;
    private final TombOfferingMapper tombOfferingMapper;
    private final MemberMapper memberMapper;
    private final UserFamilyRelationMapper userFamilyRelationMapper;
    private final FamilyMapper familyMapper;

    @Transactional
    public Long createEvent(Long userId, Long familyId, CreateEventDTO dto) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (dto.getEventDate() == null) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "活动日期必填");
        }
        if (dto.getTitle() == null || dto.getTitle().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "活动标题必填");
        }
        if (dto.getTitle().length() > 30) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "活动标题不能超过30字");
        }
        if (dto.getEventType() == null) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "活动类型必填");
        }
        if (dto.getParticipantIds() == null || dto.getParticipantIds().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "参与者必填");
        }

        Member creatorMember = memberMapper.selectById(dto.getMemberId());
        if (creatorMember == null || !familyId.equals(creatorMember.getFamilyId())
                || creatorMember.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_EXISTS);
        }

        Event event = new Event();
        event.setFamilyId(familyId);
        event.setEventType(dto.getEventType());
        event.setTitle(dto.getTitle());
        event.setEventDate(dto.getEventDate());
        event.setEventTime(dto.getEventTime());
        event.setLocation(dto.getLocation());
        event.setLatitude(dto.getLatitude());
        event.setLongitude(dto.getLongitude());
        event.setDescription(dto.getDescription());
        event.setAtmosphere(dto.getAtmosphere());
        event.setImages(dto.getImages() != null ? JSONUtil.toJsonStr(dto.getImages()) : null);
        event.setNoteMode(dto.getNoteMode());
        event.setCreatorMemberId(dto.getMemberId());
        event.setCreatedBy(userId);
        event.setCreateTime(LocalDateTime.now());
        event.setUpdateTime(LocalDateTime.now());
        event.setStatus(Constants.EVENT_STATUS_ONGOING);

        eventMapper.insert(event);

        for (String memberIdStr : dto.getParticipantIds()) {
            Long memberId = Long.parseLong(memberIdStr);
            Member member = memberMapper.selectById(memberId);
            if (member != null && familyId.equals(member.getFamilyId())
                    && member.getStatus() == Constants.STATUS_ACTIVE) {
                EventParticipant participant = new EventParticipant();
                participant.setEventId(event.getId());
                participant.setMemberId(memberId);
                participant.setUserId(member.getUserId());
                participant.setIsTombObject(false);
                participant.setIsCreator(memberId.equals(dto.getMemberId()));
                participant.setNoteVisibility(Constants.VISIBILITY_PUBLIC);
                participant.setCreateTime(LocalDateTime.now());
                participant.setStatus(Constants.STATUS_ACTIVE);
                eventParticipantMapper.insert(participant);
            }
        }

        if (dto.getTombObjectIds() != null && !dto.getTombObjectIds().isEmpty()) {
            for (Long tombObjId : dto.getTombObjectIds()) {
                LambdaQueryWrapper<EventParticipant> pWrapper = new LambdaQueryWrapper<>();
                pWrapper.eq(EventParticipant::getEventId, event.getId())
                        .eq(EventParticipant::getMemberId, tombObjId);
                EventParticipant p = eventParticipantMapper.selectOne(pWrapper);
                if (p != null) {
                    p.setIsTombObject(true);
                    eventParticipantMapper.updateById(p);
                }
            }
        }

        log.info("创建活动: familyId={}, eventId={}, title={}", familyId, event.getId(), event.getTitle());

        return event.getId();
    }

    public PageResult<Event> getEvents(Long userId, Long familyId, Integer page, Integer pageSize,
                                         Integer eventType, Integer status,
                                         LocalDate startDate, LocalDate endDate) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        LambdaQueryWrapper<Event> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Event::getFamilyId, familyId);

        if (eventType != null) {
            wrapper.eq(Event::getEventType, eventType);
        }
        if (status != null) {
            wrapper.eq(Event::getStatus, status);
        } else {
            wrapper.in(Event::getStatus, Constants.EVENT_STATUS_ONGOING, Constants.EVENT_STATUS_COMPLETED);
        }
        if (startDate != null) {
            wrapper.ge(Event::getEventDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(Event::getEventDate, endDate);
        }

        wrapper.orderByDesc(Event::getEventDate)
                .orderByDesc(Event::getCreateTime);

        Page<Event> pageResult = eventMapper.selectPage(new Page<>(page, pageSize), wrapper);

        return PageResult.of(pageResult.getRecords(), page, pageSize, pageResult.getTotal());
    }

    public Event getEventDetail(Long userId, Long familyId, Long eventId) {
        Event event = eventMapper.selectById(eventId);
        if (event == null || !familyId.equals(event.getFamilyId())) {
            throw new BusinessException(ErrorCode.EVENT_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        return event;
    }

    public List<EventParticipant> getEventParticipants(Long eventId) {
        LambdaQueryWrapper<EventParticipant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EventParticipant::getEventId, eventId)
                .eq(EventParticipant::getStatus, Constants.STATUS_ACTIVE);
        return eventParticipantMapper.selectList(wrapper);
    }

    @Transactional
    public void updateEvent(Long userId, Long familyId, Long eventId, UpdateEventDTO dto) {
        Event event = eventMapper.selectById(eventId);
        if (event == null || !familyId.equals(event.getFamilyId())) {
            throw new BusinessException(ErrorCode.EVENT_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (!event.getCreatedBy().equals(userId) && !isAdminOrCreator(relation.getRole())) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        if (dto.getEventType() != null) {
            event.setEventType(dto.getEventType());
        }
        if (dto.getTitle() != null) {
            if (dto.getTitle().length() > 30) {
                throw new BusinessException(ErrorCode.PARAM_INVALID, "活动标题不能超过30字");
            }
            event.setTitle(dto.getTitle());
        }
        if (dto.getEventDate() != null) {
            event.setEventDate(dto.getEventDate());
        }
        if (dto.getEventTime() != null) {
            event.setEventTime(dto.getEventTime());
        }
        if (dto.getLocation() != null) {
            event.setLocation(dto.getLocation());
        }
        if (dto.getLatitude() != null) {
            event.setLatitude(dto.getLatitude());
        }
        if (dto.getLongitude() != null) {
            event.setLongitude(dto.getLongitude());
        }
        if (dto.getDescription() != null) {
            event.setDescription(dto.getDescription());
        }
        if (dto.getAtmosphere() != null) {
            event.setAtmosphere(dto.getAtmosphere());
        }
        if (dto.getImages() != null) {
            event.setImages(JSONUtil.toJsonStr(dto.getImages()));
        }
        if (dto.getNoteMode() != null) {
            event.setNoteMode(dto.getNoteMode());
        }

        event.setUpdateTime(LocalDateTime.now());
        eventMapper.updateById(event);

        log.info("更新活动: eventId={}", eventId);
    }

    @Transactional
    public void deleteEvent(Long userId, Long familyId, Long eventId) {
        Event event = eventMapper.selectById(eventId);
        if (event == null || !familyId.equals(event.getFamilyId())) {
            throw new BusinessException(ErrorCode.EVENT_NOT_EXISTS);
        }

        if (!event.getCreatedBy().equals(userId)) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        event.setStatus(Constants.EVENT_STATUS_CANCELLED);
        eventMapper.updateById(event);

        LambdaUpdateWrapper<EventParticipant> pWrapper = new LambdaUpdateWrapper<>();
        pWrapper.eq(EventParticipant::getEventId, eventId)
                .set(EventParticipant::getStatus, Constants.STATUS_INACTIVE);
        eventParticipantMapper.update(null, pWrapper);

        log.info("删除活动: eventId={}", eventId);
    }

    @Transactional
    public void addParticipant(Long userId, Long familyId, Long eventId, AddParticipantDTO dto) {
        Event event = eventMapper.selectById(eventId);
        if (event == null || !familyId.equals(event.getFamilyId())) {
            throw new BusinessException(ErrorCode.EVENT_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (!isAdminOrCreator(relation.getRole()) && !event.getCreatedBy().equals(userId)) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        Member member = memberMapper.selectById(dto.getMemberId());
        if (member == null || !familyId.equals(member.getFamilyId())
                || member.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_EXISTS);
        }

        LambdaQueryWrapper<EventParticipant> pWrapper = new LambdaQueryWrapper<>();
        pWrapper.eq(EventParticipant::getEventId, eventId)
                .eq(EventParticipant::getMemberId, dto.getMemberId());
        if (eventParticipantMapper.selectOne(pWrapper) != null) {
            return;
        }

        EventParticipant participant = new EventParticipant();
        participant.setEventId(eventId);
        participant.setMemberId(dto.getMemberId());
        participant.setUserId(member.getUserId());
        participant.setIsTombObject(dto.getIsTombObject() != null && dto.getIsTombObject());
        participant.setIsCreator(false);
        participant.setNoteVisibility(Constants.VISIBILITY_PUBLIC);
        participant.setCreateTime(LocalDateTime.now());
        participant.setStatus(Constants.STATUS_ACTIVE);

        eventParticipantMapper.insert(participant);

        log.info("添加活动参与者: eventId={}, memberId={}", eventId, dto.getMemberId());
    }

    @Transactional
    public void removeParticipant(Long userId, Long familyId, Long eventId, Long memberId) {
        Event event = eventMapper.selectById(eventId);
        if (event == null || !familyId.equals(event.getFamilyId())) {
            throw new BusinessException(ErrorCode.EVENT_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (!isAdminOrCreator(relation.getRole()) && !event.getCreatedBy().equals(userId)) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        LambdaQueryWrapper<EventParticipant> pWrapper = new LambdaQueryWrapper<>();
        pWrapper.eq(EventParticipant::getEventId, eventId)
                .eq(EventParticipant::getMemberId, memberId);
        EventParticipant participant = eventParticipantMapper.selectOne(pWrapper);
        if (participant != null) {
            participant.setStatus(Constants.STATUS_INACTIVE);
            eventParticipantMapper.updateById(participant);
            log.info("移除活动参与者: eventId={}, memberId={}", eventId, memberId);
        }
    }

    @Transactional
    public void saveOfferings(Long userId, Long familyId, Long eventId, OfferingsDTO dto) {
        Event event = eventMapper.selectById(eventId);
        if (event == null || !familyId.equals(event.getFamilyId())) {
            throw new BusinessException(ErrorCode.EVENT_NOT_EXISTS);
        }

        LambdaQueryWrapper<TombOffering> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TombOffering::getEventId, eventId);
        TombOffering offering = tombOfferingMapper.selectOne(wrapper);

        if (offering == null) {
            offering = new TombOffering();
            offering.setEventId(eventId);
            offering.setCreateTime(LocalDateTime.now());
        }

        offering.setOfferingList(dto.getOfferingList() != null ? JSONUtil.toJsonStr(dto.getOfferingList()) : null);
        offering.setUpdateTime(LocalDateTime.now());

        if (offering.getId() == null) {
            tombOfferingMapper.insert(offering);
        } else {
            tombOfferingMapper.updateById(offering);
        }

        log.info("保存祭品记录: eventId={}", eventId);
    }

    @Transactional
    public void saveNote(Long userId, Long familyId, Long eventId, NoteDTO dto) {
        LambdaQueryWrapper<EventParticipant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EventParticipant::getEventId, eventId)
                .eq(EventParticipant::getMemberId, dto.getMemberId())
                .eq(EventParticipant::getStatus, Constants.STATUS_ACTIVE);
        EventParticipant participant = eventParticipantMapper.selectOne(wrapper);

        if (participant == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }

        if (dto.getContent() == null || dto.getContent().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "心得内容必填");
        }
        if (dto.getContent().length() > 200) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "心得内容不能超过200字");
        }

        participant.setNoteContent(dto.getContent());
        participant.setNoteVisibility(dto.getVisibility() != null ? dto.getVisibility() : Constants.VISIBILITY_FAMILY);
        eventParticipantMapper.updateById(participant);

        log.info("保存活动心得: eventId={}, memberId={}", eventId, dto.getMemberId());
    }

    @Transactional
    public void completeEvent(Long userId, Long familyId, Long eventId) {
        Event event = eventMapper.selectById(eventId);
        if (event == null || !familyId.equals(event.getFamilyId())) {
            throw new BusinessException(ErrorCode.EVENT_NOT_EXISTS);
        }

        event.setStatus(Constants.EVENT_STATUS_COMPLETED);
        event.setUpdateTime(LocalDateTime.now());
        eventMapper.updateById(event);

        log.info("完成活动: eventId={}", eventId);
    }

    public List<Member> getDeceasedMembers(Long familyId) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getFamilyId, familyId)
                .eq(Member::getIsDeceased, true)
                .eq(Member::getStatus, Constants.STATUS_ACTIVE)
                .orderByAsc(Member::getGeneration);
        return memberMapper.selectList(wrapper);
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
}
