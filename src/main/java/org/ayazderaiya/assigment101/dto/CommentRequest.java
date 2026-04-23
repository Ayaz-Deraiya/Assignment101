package org.ayazderaiya.assigment101.dto;

import lombok.Data;

@Data
public class CommentRequest {

    private Long authorId;
    private Long botId;
    private String content;
    private int depthLevel;
}
