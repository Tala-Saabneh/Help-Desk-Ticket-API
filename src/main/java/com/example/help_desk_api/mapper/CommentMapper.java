package com.example.help_desk_api.mapper;
import com.example.help_desk_api.document.TicketComment;
import com.example.help_desk_api.dto.response.CommentResponse;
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