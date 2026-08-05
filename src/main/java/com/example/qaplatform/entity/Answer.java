package com.example.qaplatform.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Answer {

    private Long id;

    private Long questionId;

    private Long userId;

    private String username;

    private String nickname;

    private String content;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
