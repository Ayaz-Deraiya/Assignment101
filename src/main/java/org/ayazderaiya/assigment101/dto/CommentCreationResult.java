package org.ayazderaiya.assigment101.dto;


import org.ayazderaiya.assigment101.entity.Comment;

public record CommentCreationResult(
        Comment comment,
        CommentCreationStatus status,
        String message
) {
}
