
package com.example.help_desk_api.controller;

import com.example.help_desk_api.dto.request.AddCommentRequest;
import com.example.help_desk_api.dto.request.AssignTicketRequest;
import com.example.help_desk_api.dto.request.CreateTicketRequest;
import com.example.help_desk_api.dto.request.UpdateTicketStatusRequest;

import com.example.help_desk_api.dto.response.ActivityResponse;
import com.example.help_desk_api.dto.response.CommentResponse;
import com.example.help_desk_api.dto.response.TicketResponse;

import com.example.help_desk_api.mapper.ActivityMapper;
import com.example.help_desk_api.mapper.CommentMapper;
import com.example.help_desk_api.mapper.TicketMapper;

import com.example.help_desk_api.service.TicketService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import com.example.help_desk_api.dto.response.PageResponse;
import com.example.help_desk_api.enums.Priority;
import com.example.help_desk_api.enums.TicketStatus;
import org.springframework.data.domain.Page;
import com.example.help_desk_api.entity.Ticket;
import com.example.help_desk_api.dto.response.TicketResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
@RestController
@RequestMapping("/api/v1/tickets")
public class TicketController {

    // ==================== Dependencies ====================

    private final TicketService ticketService;
    private final TicketMapper ticketMapper;
    private final CommentMapper commentMapper;
    private final ActivityMapper activityMapper;

    // ==================== Constructor ====================

    public TicketController(TicketService ticketService,
                            TicketMapper ticketMapper,
                            CommentMapper commentMapper,
                            ActivityMapper activityMapper) {

        this.ticketService = ticketService;
        this.ticketMapper = ticketMapper;
        this.commentMapper = commentMapper;
        this.activityMapper = activityMapper;
    }

    // ==================== Create Ticket ====================

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody CreateTicketRequest request,
            @RequestHeader("X-Requester-Id") Long requesterId) {

        var ticket = ticketService.createTicket(request, requesterId);

        TicketResponse response = ticketMapper.toResponse(ticket);

        return ResponseEntity
                .created(URI.create("/api/v1/tickets/" + ticket.getId()))
                .body(response);
    }

    // ==================== Assign Ticket ====================

    @PutMapping("/{ticketId}/assign")
    public ResponseEntity<TicketResponse> assignTicket(
            @PathVariable Long ticketId,
            @Valid @RequestBody AssignTicketRequest request,
            @RequestHeader("X-Admin-Id") Long adminId) {

        var ticket = ticketService.assignTicket(
                ticketId,
                request.getAgentId(),
                adminId
        );

        return ResponseEntity.ok(ticketMapper.toResponse(ticket));
    }

    // ==================== Claim Ticket ====================

    @PatchMapping("/{ticketId}/claim")
    public ResponseEntity<TicketResponse> claimTicket(
            @PathVariable Long ticketId,
            @RequestHeader("X-Agent-Id") Long agentId) {

        var ticket = ticketService.claimTicket(ticketId, agentId);

        return ResponseEntity.ok(ticketMapper.toResponse(ticket));
    }

    // ==================== Update Ticket Status ====================

    @PutMapping("/{ticketId}/status")
    public ResponseEntity<TicketResponse> updateTicketStatus(
            @PathVariable Long ticketId,
            @Valid @RequestBody UpdateTicketStatusRequest request,
            @RequestHeader("X-Actor-Id") Long actorId) {

        var ticket = ticketService.updateTicketStatus(
                ticketId,
                request.getStatus(),
                actorId
        );

        return ResponseEntity.ok(ticketMapper.toResponse(ticket));
    }

    // ==================== Add Comment ====================

    @PostMapping("/{ticketId}/comments")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long ticketId,
            @Valid @RequestBody AddCommentRequest request,
            @RequestHeader("X-Actor-Id") Long actorId) {

        var comment = ticketService.addComment(
                ticketId,
                actorId,
                request
        );

        CommentResponse response = commentMapper.toResponse(comment);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ==================== Get Ticket Comments ====================

    @GetMapping("/{ticketId}/comments")
    public ResponseEntity<List<CommentResponse>> getTicketComments(
            @PathVariable Long ticketId) {

        List<CommentResponse> comments = ticketService
                .getTicketComments(ticketId)
                .stream()
                .map(commentMapper::toResponse)
                .toList();

        return ResponseEntity.ok(comments);
    }

    // ==================== Get Ticket Activity Timeline ====================

    @GetMapping("/{ticketId}/activities")
    public ResponseEntity<List<ActivityResponse>> getTicketActivities(
            @PathVariable Long ticketId) {

        List<ActivityResponse> activities = ticketService
                .getTicketActivities(ticketId)
                .stream()
                .map(activityMapper::toResponse)
                .toList();

        return ResponseEntity.ok(activities);
    }

    // ==================== Get Tickets with Filtering and Pagination ====================

    @GetMapping
    public ResponseEntity<PageResponse<TicketResponse>> getTickets(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(required = false) TicketStatus status,

            @RequestParam(required = false) Priority priority) {

        Page<TicketResponse> ticketPage = ticketService
                .getTickets(status, priority, page, size)
                .map(ticketMapper::toResponse);

        PageResponse<TicketResponse> response = new PageResponse<>(
                ticketPage.getContent(),
                ticketPage.getNumber(),
                ticketPage.getSize(),
                ticketPage.getTotalElements(),
                ticketPage.getTotalPages(),
                ticketPage.isLast()
        );

        return ResponseEntity.ok(response);
    }
// Gets a ticket by its ID.
@GetMapping("/{ticketId}")
public ResponseEntity<TicketResponse> getTicketById(
        @PathVariable Long ticketId) {

    Ticket ticket = ticketService.getTicketById(ticketId);

    return ResponseEntity.ok(ticketMapper.toResponse(ticket));
}
}
