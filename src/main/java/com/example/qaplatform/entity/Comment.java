package com.example.qaplatform.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Comment {

    private Long id;

    private Long userId;

    private String username;

    private String nickname;

    private String avatar;

    private String targetType;

    private Long targetId;

    private String content;

    private String image;

    private Integer likeCount;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
