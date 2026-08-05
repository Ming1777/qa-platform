package com.example.qaplatform.dto;

import lombok.Data;

@Data
public class CreateAnswerRequest {

    private Long questionId;

    private Long userId;

    private String content;
}
