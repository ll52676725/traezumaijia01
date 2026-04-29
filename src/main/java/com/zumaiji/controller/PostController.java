package com.zumaiji.controller;

import com.zumaiji.common.PageResult;
import com.zumaiji.common.Result;
import com.zumaiji.common.UserContext;
import com.zumaiji.dto.CreatePostDTO;
import com.zumaiji.dto.UpdatePostDTO;
import com.zumaiji.entity.Draft;
import com.zumaiji.entity.GuideQuestion;
import com.zumaiji.entity.Post;
import com.zumaiji.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/families/{familyId}/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public Result<Map<String, Long>> createPost(@PathVariable Long familyId,
                                                  @Valid @RequestBody CreatePostDTO dto) {
        Long userId = UserContext.getUserId();
        Long postId = postService.createPost(userId, familyId, dto);
        Map<String, Long> result = new HashMap<>();
        result.put("postId", postId);
        return Result.success(result);
    }

    @GetMapping
    public Result<PageResult<Post>> getPosts(
            @PathVariable Long familyId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String filterType,
            @RequestParam(required = false) Integer templateType,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        Long userId = UserContext.getUserId();
        PageResult<Post> result = postService.getPosts(
                userId, familyId, page, pageSize, filterType, templateType, tag, startDate, endDate);
        return Result.success(result);
    }

    @GetMapping("/{postId}")
    public Result<Post> getPostDetail(@PathVariable Long familyId,
                                        @PathVariable Long postId) {
        Long userId = UserContext.getUserId();
        Post post = postService.getPostDetail(userId, familyId, postId);
        return Result.success(post);
    }

    @PutMapping("/{postId}")
    public Result<Void> updatePost(@PathVariable Long familyId,
                                    @PathVariable Long postId,
                                    @Valid @RequestBody UpdatePostDTO dto) {
        Long userId = UserContext.getUserId();
        postService.updatePost(userId, familyId, postId, dto);
        return Result.success();
    }

    @DeleteMapping("/{postId}")
    public Result<Void> deletePost(@PathVariable Long familyId,
                                     @PathVariable Long postId) {
        Long userId = UserContext.getUserId();
        postService.deletePost(userId, familyId, postId);
        return Result.success();
    }

    @PostMapping("/draft")
    public Result<Map<String, Long>> saveDraft(@PathVariable Long familyId,
                                                 @Valid @RequestBody CreatePostDTO dto) {
        Long userId = UserContext.getUserId();
        Long draftId = postService.saveDraft(userId, familyId, dto);
        Map<String, Long> result = new HashMap<>();
        result.put("draftId", draftId);
        return Result.success(result);
    }

    @GetMapping("/draft")
    public Result<Draft> getDraft(@PathVariable Long familyId) {
        Long userId = UserContext.getUserId();
        Draft draft = postService.getDraft(userId, familyId);
        return Result.success(draft);
    }

    @DeleteMapping("/draft")
    public Result<Void> deleteDraft(@PathVariable Long familyId) {
        Long userId = UserContext.getUserId();
        postService.deleteDraft(userId, familyId);
        return Result.success();
    }

    @GetMapping("/guide-question")
    public Result<GuideQuestion> getGuideQuestion() {
        GuideQuestion question = postService.getCurrentGuideQuestion();
        return Result.success(question);
    }
}
