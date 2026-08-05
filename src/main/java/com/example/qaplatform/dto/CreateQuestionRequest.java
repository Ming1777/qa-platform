package com.example.qaplatform.dto;

import lombok.Data;

@Data
public class CreateQuestionRequest {

    private Long userId;

    private String title;

    private String content;

    private String tags;
}
