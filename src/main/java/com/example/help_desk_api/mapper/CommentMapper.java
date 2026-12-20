package com.example.helpdesk.mapper;
import com.example.helpdesk.document.TicketComment;
import com.example.helpdesk.dto.response.CommentResponse;
import org.springframework.stereotype.Component;

@Component
public class CommentMapper {

    public CommentResponse toResponse(TicketComment comment) {

        return new CommentResponse(
                comment.getId(),
                comment.getTicketId(),
                comment.getAuthorId(),
                comment.getContent(),
                comment.getCreatedAt()
        );
    }
}