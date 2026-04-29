package com.zumaiji.controller;

import com.zumaiji.common.Result;
import com.zumaiji.common.UserContext;
import com.zumaiji.dto.CurrentFamilyDTO;
import com.zumaiji.dto.NotificationSettingsDTO;
import com.zumaiji.dto.UserUpdateDTO;
import com.zumaiji.service.UserService;
import com.zumaiji.vo.NotificationSettingsVO;
import com.zumaiji.vo.UserFamilyVO;
import com.zumaiji.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public Result<UserVO> getCurrentUser() {
        Long userId = UserContext.getUserId();
        UserVO vo = userService.getCurrentUser(userId);
        return Result.success(vo);
    }

    @PutMapping("/me")
    public Result<Void> updateUser(@Valid @RequestBody UserUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        userService.updateUser(userId, dto);
        return Result.success();
    }

    @GetMapping("/notification-settings")
    public Result<NotificationSettingsVO> getNotificationSettings() {
        Long userId = UserContext.getUserId();
        NotificationSettingsVO vo = userService.getNotificationSettings(userId);
        return Result.success(vo);
    }

    @PutMapping("/notification-settings")
    public Result<Void> updateNotificationSettings(@Valid @RequestBody NotificationSettingsDTO dto) {
        Long userId = UserContext.getUserId();
        userService.updateNotificationSettings(userId, dto);
        return Result.success();
    }

    @PostMapping("/guide/complete")
    public Result<Map<String, String>> completeGuide() {
        Long userId = UserContext.getUserId();
        String title = userService.completeGuide(userId);
        Map<String, String> result = new HashMap<>();
        result.put("title", title);
        return Result.success(result);
    }

    @GetMapping("/families")
    public Result<List<UserFamilyVO>> getFamilies() {
        Long userId = UserContext.getUserId();
        List<UserFamilyVO> voList = userService.getUserFamilies(userId);
        return Result.success(voList);
    }

    @PostMapping("/families/current")
    public Result<Void> switchFamily(@Valid @RequestBody CurrentFamilyDTO dto) {
        Long userId = UserContext.getUserId();
        userService.switchCurrentFamily(userId, dto.getFamilyId());
        return Result.success();
    }
}
