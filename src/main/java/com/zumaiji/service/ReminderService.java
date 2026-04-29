package com.zumaiji.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zumaiji.common.Constants;
import com.zumaiji.common.ErrorCode;
import com.zumaiji.common.PageResult;
import com.zumaiji.dto.CreateReminderDTO;
import com.zumaiji.dto.UpdateReminderDTO;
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
public class ReminderService {

    private final ReminderMapper reminderMapper;
    private final MemoryThisDayMapper memoryThisDayMapper;
    private final MemberMapper memberMapper;
    private final UserFamilyRelationMapper userFamilyRelationMapper;
    private final FamilyMapper familyMapper;

    @Transactional
    public Long createReminder(Long userId, Long familyId, CreateReminderDTO dto) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (dto.getMemberId() != null) {
            Member member = memberMapper.selectById(dto.getMemberId());
            if (member == null || !familyId.equals(member.getFamilyId())
                    || member.getStatus() != Constants.STATUS_ACTIVE) {
                throw new BusinessException(ErrorCode.MEMBER_NOT_EXISTS);
            }
        }

        if (dto.getReminderType() == null) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "提醒类型必填");
        }

        if (dto.getGregorianDate() == null) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "日期必填");
        }

        if (dto.getReminderText() == null || dto.getReminderText().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_MISSING, "提醒内容必填");
        }

        Reminder reminder = new Reminder();
        reminder.setFamilyId(familyId);
        reminder.setMemberId(dto.getMemberId());
        reminder.setReminderType(dto.getReminderType());
        reminder.setLunarDate(dto.getLunarDate());
        reminder.setGregorianDate(dto.getGregorianDate());
        reminder.setReminderText(dto.getReminderText());
        reminder.setAdvanceDays(dto.getAdvanceDays() != null ? dto.getAdvanceDays() : 0);
        reminder.setIsEnabled(dto.getIsEnabled() != null ? dto.getIsEnabled() : true);
        reminder.setPreferTime(dto.getPreferTime());
        reminder.setIsLunar(dto.getIsLunar() != null ? dto.getIsLunar() : false);
        reminder.setCreatedBy(userId);
        reminder.setCreateTime(LocalDateTime.now());
        reminder.setStatus(Constants.STATUS_ACTIVE);

        reminderMapper.insert(reminder);

        log.info("创建提醒: familyId={}, reminderId={}, type={}", 
                familyId, reminder.getId(), reminder.getReminderType());

        return reminder.getId();
    }

    public PageResult<Reminder> getReminders(Long userId, Long familyId, Integer page, Integer pageSize,
                                               Integer reminderType, Boolean isEnabled) {
        Family family = familyMapper.selectById(familyId);
        if (family == null || family.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.FAMILY_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        LambdaQueryWrapper<Reminder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reminder::getFamilyId, familyId)
                .eq(Reminder::getStatus, Constants.STATUS_ACTIVE);

        if (reminderType != null) {
            wrapper.eq(Reminder::getReminderType, reminderType);
        }
        if (isEnabled != null) {
            wrapper.eq(Reminder::getIsEnabled, isEnabled);
        }

        wrapper.orderByDesc(Reminder::getGregorianDate)
                .orderByDesc(Reminder::getCreateTime);

        Page<Reminder> pageResult = reminderMapper.selectPage(new Page<>(page, pageSize), wrapper);

        return PageResult.of(pageResult.getRecords(), page, pageSize, pageResult.getTotal());
    }

    public Reminder getReminderDetail(Long userId, Long familyId, Long reminderId) {
        Reminder reminder = reminderMapper.selectById(reminderId);
        if (reminder == null || !familyId.equals(reminder.getFamilyId())
                || reminder.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.REMINDER_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        return reminder;
    }

    @Transactional
    public void updateReminder(Long userId, Long familyId, Long reminderId, UpdateReminderDTO dto) {
        Reminder reminder = reminderMapper.selectById(reminderId);
        if (reminder == null || !familyId.equals(reminder.getFamilyId())
                || reminder.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.REMINDER_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (!isAdminOrCreator(relation.getRole()) && !reminder.getCreatedBy().equals(userId)) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        if (dto.getReminderType() != null) {
            reminder.setReminderType(dto.getReminderType());
        }
        if (dto.getLunarDate() != null) {
            reminder.setLunarDate(dto.getLunarDate());
        }
        if (dto.getGregorianDate() != null) {
            reminder.setGregorianDate(dto.getGregorianDate());
        }
        if (dto.getReminderText() != null) {
            reminder.setReminderText(dto.getReminderText());
        }
        if (dto.getAdvanceDays() != null) {
            reminder.setAdvanceDays(dto.getAdvanceDays());
        }
        if (dto.getIsEnabled() != null) {
            reminder.setIsEnabled(dto.getIsEnabled());
        }
        if (dto.getPreferTime() != null) {
            reminder.setPreferTime(dto.getPreferTime());
        }
        if (dto.getIsLunar() != null) {
            reminder.setIsLunar(dto.getIsLunar());
        }

        reminderMapper.updateById(reminder);

        log.info("更新提醒: reminderId={}", reminderId);
    }

    @Transactional
    public void deleteReminder(Long userId, Long familyId, Long reminderId) {
        Reminder reminder = reminderMapper.selectById(reminderId);
        if (reminder == null || !familyId.equals(reminder.getFamilyId())
                || reminder.getStatus() != Constants.STATUS_ACTIVE) {
            throw new BusinessException(ErrorCode.REMINDER_NOT_EXISTS);
        }

        UserFamilyRelation relation = getUserFamilyRelation(userId, familyId);
        if (relation == null) {
            throw new BusinessException(ErrorCode.NO_FAMILY_PERMISSION);
        }

        if (!isAdminOrCreator(relation.getRole()) && !reminder.getCreatedBy().equals(userId)) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED);
        }

        reminder.setStatus(Constants.STATUS_INACTIVE);
        reminderMapper.updateById(reminder);

        log.info("删除提醒: reminderId={}", reminderId);
    }

    public List<MemoryThisDay> getMemoryThisDay(Long userId, Long familyId) {
        LocalDate today = LocalDate.now();

        LambdaQueryWrapper<MemoryThisDay> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemoryThisDay::getFamilyId, familyId)
                .eq(MemoryThisDay::getTargetDate, today)
                .orderByDesc(MemoryThisDay::getCreateTime);

        List<MemoryThisDay> memories = memoryThisDayMapper.selectList(wrapper);

        if (memories.isEmpty()) {
            return generateMemoryThisDay(familyId, today);
        }

        return memories;
    }

    private List<MemoryThisDay> generateMemoryThisDay(Long familyId, LocalDate today) {
        List<MemoryThisDay> result = new ArrayList<>();

        LambdaQueryWrapper<Member> mWrapper = new LambdaQueryWrapper<>();
        mWrapper.eq(Member::getFamilyId, familyId)
                .eq(Member::getIsDeceased, true)
                .eq(Member::getStatus, Constants.STATUS_ACTIVE);
        List<Member> deceasedMembers = memberMapper.selectList(mWrapper);

        for (Member member : deceasedMembers) {
            if (member.getDeathDate() != null) {
                if (member.getDeathDate().getMonth() == today.getMonth()
                        && member.getDeathDate().getDayOfMonth() == today.getDayOfMonth()) {
                    MemoryThisDay memory = new MemoryThisDay();
                    memory.setFamilyId(familyId);
                    memory.setSourceType(1);
                    memory.setTargetDate(today);
                    memory.setSummary("缅怀 " + member.getName() + " 逝世" + 
                            (today.getYear() - member.getDeathDate().getYear()) + "周年");
                    memory.setCoverImage(getFirstPhoto(member.getPhotos()));
                    memory.setIsPushed(false);
                    memory.setCreateTime(LocalDateTime.now());
                    memoryThisDayMapper.insert(memory);
                    result.add(memory);
                }
            }

            if (member.getBirthDate() != null) {
                if (member.getBirthDate().getMonth() == today.getMonth()
                        && member.getBirthDate().getDayOfMonth() == today.getDayOfMonth()) {
                    MemoryThisDay memory = new MemoryThisDay();
                    memory.setFamilyId(familyId);
                    memory.setSourceType(1);
                    memory.setTargetDate(today);
                    memory.setSummary("缅怀 " + member.getName() + " 诞辰" + 
                            (today.getYear() - member.getBirthDate().getYear()) + "周年");
                    memory.setCoverImage(getFirstPhoto(member.getPhotos()));
                    memory.setIsPushed(false);
                    memory.setCreateTime(LocalDateTime.now());
                    memoryThisDayMapper.insert(memory);
                    result.add(memory);
                }
            }
        }

        return result;
    }

    private String getFirstPhoto(String photosJson) {
        if (photosJson == null || photosJson.isEmpty()) {
            return null;
        }
        try {
            return photosJson.substring(2, photosJson.indexOf("\","));
        } catch (Exception e) {
            return null;
        }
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
