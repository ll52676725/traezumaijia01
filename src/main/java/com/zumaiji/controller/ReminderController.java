package com.zumaiji.controller;

import com.zumaiji.common.PageResult;
import com.zumaiji.common.Result;
import com.zumaiji.common.UserContext;
import com.zumaiji.dto.CreateReminderDTO;
import com.zumaiji.dto.UpdateReminderDTO;
import com.zumaiji.entity.MemoryThisDay;
import com.zumaiji.entity.Reminder;
import com.zumaiji.service.ReminderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/families/{familyId}/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @PostMapping
    public Result<Map<String, Long>> createReminder(@PathVariable Long familyId,
                                                       @Valid @RequestBody CreateReminderDTO dto) {
        Long userId = UserContext.getUserId();
        Long reminderId = reminderService.createReminder(userId, familyId, dto);
        Map<String, Long> result = new HashMap<>();
        result.put("reminderId", reminderId);
        return Result.success(result);
    }

    @GetMapping
    public Result<PageResult<Reminder>> getReminders(
            @PathVariable Long familyId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Integer reminderType,
            @RequestParam(required = false) Boolean isEnabled) {
        Long userId = UserContext.getUserId();
        PageResult<Reminder> result = reminderService.getReminders(
                userId, familyId, page, pageSize, reminderType, isEnabled);
        return Result.success(result);
    }

    @GetMapping("/{reminderId}")
    public Result<Reminder> getReminderDetail(@PathVariable Long familyId,
                                                @PathVariable Long reminderId) {
        Long userId = UserContext.getUserId();
        Reminder reminder = reminderService.getReminderDetail(userId, familyId, reminderId);
        return Result.success(reminder);
    }

    @PutMapping("/{reminderId}")
    public Result<Void> updateReminder(@PathVariable Long familyId,
                                        @PathVariable Long reminderId,
                                        @Valid @RequestBody UpdateReminderDTO dto) {
        Long userId = UserContext.getUserId();
        reminderService.updateReminder(userId, familyId, reminderId, dto);
        return Result.success();
    }

    @DeleteMapping("/{reminderId}")
    public Result<Void> deleteReminder(@PathVariable Long familyId,
                                         @PathVariable Long reminderId) {
        Long userId = UserContext.getUserId();
        reminderService.deleteReminder(userId, familyId, reminderId);
        return Result.success();
    }

    @GetMapping("/memory-this-day")
    public Result<List<MemoryThisDay>> getMemoryThisDay(@PathVariable Long familyId) {
        Long userId = UserContext.getUserId();
        List<MemoryThisDay> memories = reminderService.getMemoryThisDay(userId, familyId);
        return Result.success(memories);
    }
}
