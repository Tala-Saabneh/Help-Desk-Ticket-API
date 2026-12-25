
package com.example.help_desk_api.service;

import com.example.help_desk_api.document.ActivityEvent;
import com.example.help_desk_api.document.TicketComment;
import com.example.help_desk_api.dto.request.AddCommentRequest;
import com.example.help_desk_api.dto.request.CreateTicketRequest;
import com.example.help_desk_api.entity.Ticket;
import com.example.help_desk_api.entity.User;
import com.example.help_desk_api.enums.ActivityType;
import com.example.help_desk_api.enums.Priority;
import com.example.help_desk_api.enums.TicketStatus;
import com.example.help_desk_api.enums.UserRole;
import com.example.help_desk_api.event.TicketActivityEvent;
import com.example.help_desk_api.exception.BusinessRuleException;
import com.example.help_desk_api.exception.ResourceNotFoundException;
import com.example.help_desk_api.repository.ActivityRepository;
import com.example.help_desk_api.repository.TicketCommentRepository;
import com.example.help_desk_api.repository.TicketRepository;
import com.example.help_desk_api.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketService {

    // Dependencies
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketCommentRepository commentRepository;
    private final ActivityRepository activityRepository;
    private final ApplicationEventPublisher eventPublisher;

    // Constructor
    public TicketService(TicketRepository ticketRepository,
                         UserRepository userRepository,
                         TicketCommentRepository commentRepository,
                         ActivityRepository activityRepository,
                         ApplicationEventPublisher eventPublisher) {

        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
        this.activityRepository = activityRepository;
        this.eventPublisher = eventPublisher;
    }

    // ==================== Ticket Creation ====================

    // Creates a new ticket for an existing requester.
    @Transactional
    public Ticket createTicket(CreateTicketRequest request, Long requesterId) {

        User requester = userRepository.findById(requesterId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Requester not found"));

        if (requester.getRole() != UserRole.REQUESTER) {
            throw new BusinessRuleException(
                    "Only requesters can create tickets");
        }

        Ticket ticket = new Ticket();

        ticket.setTitle(request.getTitle());
        ticket.setDescription(request.getDescription());
        ticket.setPriority(request.getPriority());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setRequester(requester);
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setDueAt(calculateDueDate(request.getPriority()));

        Ticket savedTicket = ticketRepository.save(ticket);

        publishActivity(
                savedTicket.getId(),
                requesterId,
                ActivityType.TICKET_CREATED,
                "Ticket was created"
        );

        return savedTicket;
    }

    // Calculates the due date according to ticket priority.
    private LocalDateTime calculateDueDate(Priority priority) {

        LocalDateTime now = LocalDateTime.now();

        switch (priority) {
            case HIGH:
                return now.plusHours(4);
            case MEDIUM:
                return now.plusHours(24);
            case LOW:
                return now.plusHours(72);
            default:
                throw new BusinessRuleException("Invalid ticket priority");
        }
    }

    // ==================== Ticket Assignment ====================

    // Allows an administrator to assign an agent to a ticket.
    @Transactional
    public Ticket assignTicket(Long ticketId, Long agentId, Long adminId) {

        User admin = userRepository.findById(adminId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Admin not found"));

        if (admin.getRole() != UserRole.ADMIN) {
            throw new BusinessRuleException(
                    "Only administrators can assign tickets");
        }

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found"));

        User agent = userRepository.findById(agentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Agent not found"));

        if (agent.getRole() != UserRole.AGENT) {
            throw new BusinessRuleException(
                    "The assigned user must be an agent");
        }

        if (ticket.getAssignedAgent() != null) {
            throw new BusinessRuleException("Ticket is already assigned");
        }

        if (ticket.getStatus() != TicketStatus.OPEN) {
            throw new BusinessRuleException("Only open tickets can be assigned");
        }

        ticket.setAssignedAgent(agent);

        Ticket savedTicket = ticketRepository.save(ticket);

        publishActivity(
                ticketId,
                adminId,
                ActivityType.TICKET_ASSIGNED,
                "Ticket was assigned to agent " + agentId
        );

        return savedTicket;
    }

    // Allows an agent to claim an unassigned ticket.
    @Transactional
    public Ticket claimTicket(Long ticketId, Long agentId) {

        User agent = userRepository.findById(agentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Agent not found"));

        if (agent.getRole() != UserRole.AGENT) {
            throw new BusinessRuleException("Only agents can claim tickets");
        }

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found"));

        if (ticket.getAssignedAgent() != null) {
            throw new BusinessRuleException("Ticket is already assigned");
        }

        if (ticket.getStatus() != TicketStatus.OPEN) {
            throw new BusinessRuleException("Only open tickets can be claimed");
        }

        ticket.setAssignedAgent(agent);

        Ticket savedTicket = ticketRepository.save(ticket);

        publishActivity(
                ticketId,
                agentId,
                ActivityType.TICKET_CLAIMED,
                "Agent claimed the ticket"
        );

        return savedTicket;
    }

    // ==================== Ticket Status ====================

    // Changes the ticket status according to the allowed workflow.
    @Transactional
    public Ticket updateTicketStatus(Long ticketId,
                                     TicketStatus newStatus,
                                     Long actorId) {

        User actor = userRepository.findById(actorId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found"));

        TicketStatus currentStatus = ticket.getStatus();

        // Checks who is allowed to change the status.
        if (newStatus == TicketStatus.IN_PROGRESS ||
                newStatus == TicketStatus.RESOLVED) {

            if (actor.getRole() != UserRole.AGENT ||
                    ticket.getAssignedAgent() == null ||
                    !ticket.getAssignedAgent().getId().equals(actorId)) {

                throw new BusinessRuleException(
                        "Only the assigned agent can perform this action");
            }
        }

        if (newStatus == TicketStatus.CLOSED) {

            if (actor.getRole() != UserRole.REQUESTER ||
                    !ticket.getRequester().getId().equals(actorId)) {

                throw new BusinessRuleException(
                        "Only the ticket requester can close it");
            }
        }

        // Allows only the next step in the required workflow.
        boolean validTransition =
                (currentStatus == TicketStatus.OPEN &&
                        newStatus == TicketStatus.IN_PROGRESS)
                ||
                (currentStatus == TicketStatus.IN_PROGRESS &&
                        newStatus == TicketStatus.RESOLVED)
                ||
                (currentStatus == TicketStatus.RESOLVED &&
                        newStatus == TicketStatus.CLOSED);

        if (!validTransition) {
            throw new BusinessRuleException(
                    "Invalid ticket status transition");
        }

        ticket.setStatus(newStatus);

        Ticket savedTicket = ticketRepository.save(ticket);

        publishActivity(
                ticketId,
                actorId,
                ActivityType.STATUS_CHANGED,
                "Ticket status changed from " +
                        currentStatus + " to " + newStatus
        );

        return savedTicket;
    }

    // ==================== Ticket Comments ====================

    // Adds a comment to an existing ticket and saves it in MongoDB.
    @Transactional
    public TicketComment addComment(Long ticketId,
                                    Long actorId,
                                    AddCommentRequest request) {

        User actor = userRepository.findById(actorId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found"));

        // Only the requester or assigned agent can comment.
        boolean isRequester =
                ticket.getRequester().getId().equals(actorId);

        boolean isAssignedAgent =
                ticket.getAssignedAgent() != null &&
                ticket.getAssignedAgent().getId().equals(actorId);

        if (!isRequester && !isAssignedAgent) {
            throw new BusinessRuleException(
                    "You are not allowed to comment on this ticket");
        }

        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new BusinessRuleException(
                    "Cannot comment on a closed ticket");
        }

        TicketComment comment = new TicketComment(
                null,
                ticketId,
                actor.getId(),
                request.getContent(),
                LocalDateTime.now()
        );

        TicketComment savedComment = commentRepository.save(comment);

        publishActivity(
                ticketId,
                actorId,
                ActivityType.COMMENT_ADDED,
                "A new comment was added"
        );

        return savedComment;
    }

    // Returns all comments for an existing ticket.
    @Transactional(readOnly = true)
    public List<TicketComment> getTicketComments(Long ticketId) {

        ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found"));

        return commentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId);
    }

    // ==================== Activity Events ====================

    // Returns the activity timeline for an existing ticket.
    @Transactional(readOnly = true)
    public List<ActivityEvent> getTicketActivities(Long ticketId) {

        ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found"));

        return activityRepository.findByTicketIdOrderByCreatedAtAsc(ticketId);
    }

    // ==================== Get Tickets with Filtering and Pagination ====================

    // Returns tickets using optional filters and pagination.
    @Transactional(readOnly = true)
    public Page<Ticket> getTickets(TicketStatus status,
                                   Priority priority,
                                   int page,
                                   int size) {

        if (page < 0) {
            throw new BusinessRuleException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new BusinessRuleException(
                    "Page size must be between 1 and 100");
        }

        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return ticketRepository.findByFilters(
                status,
                priority,
                pageable
        );
    }

    // Publishes an event to be saved in MongoDB after SQL transaction commits.
    private void publishActivity(Long ticketId,
                                 Long actorId,
                                 ActivityType type,
                                 String description) {

        TicketActivityEvent event = new TicketActivityEvent(
                ticketId,
                actorId,
                type,
                description,
                LocalDateTime.now()
        );

        eventPublisher.publishEvent(event);
    }
    // Returns a ticket by its ID.
@Transactional(readOnly = true)
public Ticket getTicketById(Long ticketId) {

    return ticketRepository.findById(ticketId)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Ticket not found"));
}
}
