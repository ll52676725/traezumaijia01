package com.zumaiji.controller;

import com.zumaiji.common.PageResult;
import com.zumaiji.common.Result;
import com.zumaiji.common.UserContext;
import com.zumaiji.dto.CreateMemberDTO;
import com.zumaiji.dto.UpdateMemberDTO;
import com.zumaiji.entity.Member;
import com.zumaiji.entity.Relation;
import com.zumaiji.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/families/{familyId}/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    public Result<Map<String, Long>> createMember(@PathVariable Long familyId,
                                                    @Valid @RequestBody CreateMemberDTO dto) {
        Long userId = UserContext.getUserId();
        Long memberId = memberService.createMember(userId, familyId, dto);
        Map<String, Long> result = new HashMap<>();
        result.put("memberId", memberId);
        return Result.success(result);
    }

    @GetMapping("/{memberId}")
    public Result<Member> getMemberDetail(@PathVariable Long familyId,
                                            @PathVariable Long memberId) {
        Long userId = UserContext.getUserId();
        Member member = memberService.getMemberDetail(userId, familyId, memberId);
        return Result.success(member);
    }

    @PutMapping("/{memberId}")
    public Result<Void> updateMember(@PathVariable Long familyId,
                                      @PathVariable Long memberId,
                                      @Valid @RequestBody UpdateMemberDTO dto) {
        Long userId = UserContext.getUserId();
        memberService.updateMember(userId, familyId, memberId, dto);
        return Result.success();
    }

    @DeleteMapping("/{memberId}")
    public Result<Void> deleteMember(@PathVariable Long familyId,
                                       @PathVariable Long memberId,
                                       @RequestParam(required = false, defaultValue = "false") Boolean anonymize) {
        Long userId = UserContext.getUserId();
        memberService.deleteMember(userId, familyId, memberId, anonymize);
        return Result.success();
    }

    @GetMapping
    public Result<PageResult<Member>> getMembers(
            @PathVariable Long familyId,
            @RequestParam(required = false) String filter,
            @RequestParam(required = false) Integer generation,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();
        PageResult<Member> result = memberService.getMemberList(
                userId, familyId, filter, generation, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/{memberId}/relations")
    public Result<List<Relation>> getMemberRelations(@PathVariable Long familyId,
                                                       @PathVariable Long memberId) {
        Long userId = UserContext.getUserId();
        List<Relation> relations = memberService.getMemberRelations(userId, familyId, memberId);
        return Result.success(relations);
    }
}
