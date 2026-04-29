package com.zumaiji.controller;

import com.zumaiji.common.Result;
import com.zumaiji.common.UserContext;
import com.zumaiji.dto.LoginDTO;
import com.zumaiji.dto.RefreshTokenDTO;
import com.zumaiji.service.AuthService;
import com.zumaiji.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginVO vo = authService.login(dto.getCode(), dto.getNickName(), dto.getAvatarUrl());
        return Result.success(vo);
    }

    @PostMapping("/refresh")
    public Result<LoginVO> refresh(@Valid @RequestBody RefreshTokenDTO dto) {
        LoginVO vo = authService.refreshToken(dto.getRefreshToken());
        return Result.success(vo);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        Long userId = UserContext.getUserId();
        if (userId != null) {
            authService.logout(userId);
        }
        return Result.success();
    }
}
