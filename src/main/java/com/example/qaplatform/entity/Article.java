package com.example.qaplatform.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Article {

    private Long id;

    private Long userId;

    private String username;

    private String nickname;

    private String avatar;

    private String title;

    private String summary;

    private String content;

    private String cover;

    private String tags;

    private Integer viewCount;

    private Integer commentCount;

    private Integer agreeCount;

    private Integer manualRecommend;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
