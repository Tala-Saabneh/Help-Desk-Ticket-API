package com.example.help_desk_api.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "ticket_comments")
public class TicketComment {

    @Id
    private final String id;

    private final Long ticketId;
    private final Long authorId;
    private final String content;
    private final LocalDateTime createdAt;

    public TicketComment(String id, Long ticketId, Long authorId,
                         String content, LocalDateTime createdAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.authorId = authorId;
        this.content = content;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public Long getTicketId() { return ticketId; }
    public Long getAuthorId() { return authorId; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}