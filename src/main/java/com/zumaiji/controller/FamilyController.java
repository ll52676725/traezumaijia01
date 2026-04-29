package com.zumaiji.controller;

import com.zumaiji.common.PageResult;
import com.zumaiji.common.Result;
import com.zumaiji.common.UserContext;
import com.zumaiji.dto.*;
import com.zumaiji.service.FamilyService;
import com.zumaiji.vo.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/families")
@RequiredArgsConstructor
public class FamilyController {

    private final FamilyService familyService;

    @PostMapping
    public Result<CreateFamilyVO> createFamily(@Valid @RequestBody CreateFamilyDTO dto) {
        Long userId = UserContext.getUserId();
        CreateFamilyVO vo = familyService.createFamily(userId, dto);
        return Result.success(vo);
    }

    @GetMapping("/{familyId}")
    public Result<FamilyVO> getFamilyDetail(@PathVariable Long familyId) {
        Long userId = UserContext.getUserId();
        FamilyVO vo = familyService.getFamilyDetail(userId, familyId);
        return Result.success(vo);
    }

    @PutMapping("/{familyId}")
    public Result<Void> updateFamily(@PathVariable Long familyId, 
                                      @Valid @RequestBody UpdateFamilyDTO dto) {
        Long userId = UserContext.getUserId();
        familyService.updateFamily(userId, familyId, dto);
        return Result.success();
    }

    @GetMapping("/code/verify")
    public Result<FamilyCodeVO> verifyFamilyCode(@RequestParam String familyCode) {
        FamilyCodeVO vo = familyService.verifyFamilyCode(familyCode);
        return Result.success(vo);
    }

    @PostMapping("/{familyId}/apply")
    public Result<ApplyResultVO> applyJoinFamily(@PathVariable Long familyId,
                                                    @Valid @RequestBody ApplyFamilyDTO dto) {
        Long userId = UserContext.getUserId();
        ApplyResultVO vo = familyService.applyJoinFamily(userId, familyId, dto);
        return Result.success(vo);
    }

    @GetMapping("/{familyId}/applications")
    public Result<PageResult<ApplyListVO>> getApplications(
            @PathVariable Long familyId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();
        PageResult<ApplyListVO> result = familyService.getApplications(userId, familyId, status, page, pageSize);
        return Result.success(result);
    }

    @PostMapping("/{familyId}/applications/{applyId}")
    public Result<Void> auditApplication(@PathVariable Long familyId,
                                           @PathVariable Long applyId,
                                           @Valid @RequestBody AuditApplyDTO dto) {
        Long userId = UserContext.getUserId();
        familyService.auditApplication(userId, familyId, applyId, dto);
        return Result.success();
    }

    @PostMapping("/{familyId}/code/reset")
    public Result<ResetCodeVO> resetFamilyCode(@PathVariable Long familyId) {
        Long userId = UserContext.getUserId();
        ResetCodeVO vo = familyService.resetFamilyCode(userId, familyId);
        return Result.success(vo);
    }

    @PostMapping("/{familyId}/leave")
    public Result<Void> leaveFamily(@PathVariable Long familyId) {
        Long userId = UserContext.getUserId();
        familyService.leaveFamily(userId, familyId);
        return Result.success();
    }

    @PostMapping("/{familyId}/transfer")
    public Result<Void> transferFamily(@PathVariable Long familyId,
                                         @Valid @RequestBody TransferFamilyDTO dto) {
        Long userId = UserContext.getUserId();
        familyService.transferFamily(userId, familyId, dto);
        return Result.success();
    }

    @PostMapping("/{familyId}/guardians")
    public Result<Void> setGuardians(@PathVariable Long familyId,
                                       @Valid @RequestBody SetGuardiansDTO dto) {
        Long userId = UserContext.getUserId();
        familyService.setGuardians(userId, familyId, dto);
        return Result.success();
    }

    @PostMapping("/{familyId}/dissolve")
    public Result<Void> dissolveFamily(@PathVariable Long familyId,
                                         @Valid @RequestBody DissolveFamilyDTO dto) {
        Long userId = UserContext.getUserId();
        familyService.dissolveFamily(userId, familyId, dto);
        return Result.success();
    }
}
