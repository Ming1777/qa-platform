package com.example.qaplatform.dto;

import lombok.Data;

@Data
public class CreateCommentRequest {

    private Long userId;

    private String targetType;

    private Long targetId;

    private String content;

    private String image;
}
