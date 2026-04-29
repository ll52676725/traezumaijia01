package com.zumaiji.controller;

import com.zumaiji.common.PageResult;
import com.zumaiji.common.Result;
import com.zumaiji.common.UserContext;
import com.zumaiji.dto.*;
import com.zumaiji.entity.Event;
import com.zumaiji.entity.EventParticipant;
import com.zumaiji.entity.Member;
import com.zumaiji.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/families/{familyId}/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @PostMapping
    public Result<Map<String, Long>> createEvent(@PathVariable Long familyId,
                                                   @Valid @RequestBody CreateEventDTO dto) {
        Long userId = UserContext.getUserId();
        Long eventId = eventService.createEvent(userId, familyId, dto);
        Map<String, Long> result = new HashMap<>();
        result.put("eventId", eventId);
        return Result.success(result);
    }

    @GetMapping
    public Result<PageResult<Event>> getEvents(
            @PathVariable Long familyId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Integer eventType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        Long userId = UserContext.getUserId();
        PageResult<Event> result = eventService.getEvents(
                userId, familyId, page, pageSize, eventType, status, startDate, endDate);
        return Result.success(result);
    }

    @GetMapping("/{eventId}")
    public Result<Event> getEventDetail(@PathVariable Long familyId,
                                          @PathVariable Long eventId) {
        Long userId = UserContext.getUserId();
        Event event = eventService.getEventDetail(userId, familyId, eventId);
        return Result.success(event);
    }

    @PutMapping("/{eventId}")
    public Result<Void> updateEvent(@PathVariable Long familyId,
                                     @PathVariable Long eventId,
                                     @Valid @RequestBody UpdateEventDTO dto) {
        Long userId = UserContext.getUserId();
        eventService.updateEvent(userId, familyId, eventId, dto);
        return Result.success();
    }

    @DeleteMapping("/{eventId}")
    public Result<Void> deleteEvent(@PathVariable Long familyId,
                                      @PathVariable Long eventId) {
        Long userId = UserContext.getUserId();
        eventService.deleteEvent(userId, familyId, eventId);
        return Result.success();
    }

    @GetMapping("/{eventId}/participants")
    public Result<List<EventParticipant>> getParticipants(@PathVariable Long familyId,
                                                            @PathVariable Long eventId) {
        List<EventParticipant> participants = eventService.getEventParticipants(eventId);
        return Result.success(participants);
    }

    @PostMapping("/{eventId}/participants")
    public Result<Void> addParticipant(@PathVariable Long familyId,
                                        @PathVariable Long eventId,
                                        @Valid @RequestBody AddParticipantDTO dto) {
        Long userId = UserContext.getUserId();
        eventService.addParticipant(userId, familyId, eventId, dto);
        return Result.success();
    }

    @DeleteMapping("/{eventId}/participants/{memberId}")
    public Result<Void> removeParticipant(@PathVariable Long familyId,
                                           @PathVariable Long eventId,
                                           @PathVariable Long memberId) {
        Long userId = UserContext.getUserId();
        eventService.removeParticipant(userId, familyId, eventId, memberId);
        return Result.success();
    }

    @PostMapping("/{eventId}/offerings")
    public Result<Void> saveOfferings(@PathVariable Long familyId,
                                        @PathVariable Long eventId,
                                        @Valid @RequestBody OfferingsDTO dto) {
        Long userId = UserContext.getUserId();
        eventService.saveOfferings(userId, familyId, eventId, dto);
        return Result.success();
    }

    @PostMapping("/{eventId}/notes")
    public Result<Void> saveNote(@PathVariable Long familyId,
                                   @PathVariable Long eventId,
                                   @Valid @RequestBody NoteDTO dto) {
        Long userId = UserContext.getUserId();
        eventService.saveNote(userId, familyId, eventId, dto);
        return Result.success();
    }

    @PostMapping("/{eventId}/complete")
    public Result<Void> completeEvent(@PathVariable Long familyId,
                                        @PathVariable Long eventId) {
        Long userId = UserContext.getUserId();
        eventService.completeEvent(userId, familyId, eventId);
        return Result.success();
    }

    @GetMapping("/deceased-members")
    public Result<List<Member>> getDeceasedMembers(@PathVariable Long familyId) {
        List<Member> members = eventService.getDeceasedMembers(familyId);
        return Result.success(members);
    }
}
