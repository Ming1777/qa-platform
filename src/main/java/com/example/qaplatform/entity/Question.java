package com.example.qaplatform.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Question {

    private Long id;

    private Long userId;

    private String title;

    private String content;

    private String tags;

    private Integer viewCount;

    private Integer answerCount;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}