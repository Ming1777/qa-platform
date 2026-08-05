package com.example.qaplatform.dto;

import lombok.Data;

@Data
public class CreateArticleRequest {

    private Long userId;

    private String title;

    private String summary;

    private String content;

    private String cover;

    private String tags;
}
