package com.zumaiji.controller;

import com.zumaiji.common.Result;
import com.zumaiji.common.UserContext;
import com.zumaiji.dto.CreateRelationDTO;
import com.zumaiji.dto.UpdateRelationDTO;
import com.zumaiji.entity.Relation;
import com.zumaiji.service.RelationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/families/{familyId}/relations")
@RequiredArgsConstructor
public class RelationController {

    private final RelationService relationService;

    @PostMapping
    public Result<Map<String, Long>> createRelation(@PathVariable Long familyId,
                                                      @Valid @RequestBody CreateRelationDTO dto) {
        Long userId = UserContext.getUserId();
        Long relationId = relationService.createRelation(userId, familyId, dto);
        Map<String, Long> result = new HashMap<>();
        result.put("relationId", relationId);
        return Result.success(result);
    }

    @GetMapping("/{relationId}")
    public Result<Relation> getRelation(@PathVariable Long familyId,
                                          @PathVariable Long relationId) {
        Long userId = UserContext.getUserId();
        Relation relation = relationService.getRelation(userId, familyId, relationId);
        return Result.success(relation);
    }

    @PutMapping("/{relationId}")
    public Result<Void> updateRelation(@PathVariable Long familyId,
                                        @PathVariable Long relationId,
                                        @Valid @RequestBody UpdateRelationDTO dto) {
        Long userId = UserContext.getUserId();
        relationService.updateRelation(userId, familyId, relationId, dto);
        return Result.success();
    }

    @DeleteMapping("/{relationId}")
    public Result<Void> deleteRelation(@PathVariable Long familyId,
                                         @PathVariable Long relationId) {
        Long userId = UserContext.getUserId();
        relationService.deleteRelation(userId, familyId, relationId);
        return Result.success();
    }

    @GetMapping("/titles/suggestions")
    public Result<Map<String, Object>> getTitleSuggestions(
            @RequestParam Integer relationType,
            @RequestParam String relationLabel,
            @RequestParam Integer targetGender) {
        Map<String, Object> suggestions = relationService.getTitleSuggestions(
                relationType, relationLabel, targetGender);
        return Result.success(suggestions);
    }
}
