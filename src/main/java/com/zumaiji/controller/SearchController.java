package com.zumaiji.controller;

import com.zumaiji.common.PageResult;
import com.zumaiji.common.Result;
import com.zumaiji.common.UserContext;
import com.zumaiji.entity.SearchHistory;
import com.zumaiji.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/families/{familyId}/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public Result<PageResult<Map<String, Object>>> search(
            @PathVariable Long familyId,
            @RequestParam String keyword,
            @RequestParam(required = false) Integer searchType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();
        PageResult<Map<String, Object>> result = searchService.search(
                userId, familyId, keyword, searchType, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/history")
    public Result<List<SearchHistory>> getHistory() {
        Long userId = UserContext.getUserId();
        List<SearchHistory> history = searchService.getSearchHistory(userId);
        return Result.success(history);
    }

    @DeleteMapping("/history")
    public Result<Void> clearHistory() {
        Long userId = UserContext.getUserId();
        searchService.clearSearchHistory(userId);
        return Result.success();
    }
}
