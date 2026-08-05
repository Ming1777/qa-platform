# 在线问答与知识分享平台

这是一个基于 Spring Boot 的在线问答与知识分享平台毕业设计项目，支持用户注册登录、文章发布、文章搜索、文章点赞、评论互动、评论点赞、文章推荐、图片上传和管理员内容管理等功能。

## 技术栈

- 后端：Spring Boot
- 数据库：MySQL 8.0
- 持久层：MyBatis
- 前端：HTML、CSS、JavaScript
- 构建工具：Maven

## 主要功能

- 用户注册、登录、头像更换
- 发布文章、文章封面上传、正文图片插入
- 文章搜索、查看全文、点赞与取消点赞
- 评论发布、评论图片上传、评论点赞与取消点赞
- 评论排序：前 5 条按点赞数排序，其余按发布时间排序
- 推荐文章：点赞数达到 100 自动推荐，管理员可手动推荐或取消推荐
- 权限控制：普通用户只能删除自己的内容，管理员可进行内容管理

## 运行环境

- JDK 17
- Maven 3.x
- MySQL 8.0
- IntelliJ IDEA

## 数据库初始化

1. 创建数据库：

```sql
create database qa_platform character set utf8mb4 collate utf8mb4_0900_ai_ci;
```

2. 导入表结构：

```bash
mysql -u root -p qa_platform < database/schema.sql
```

3. 修改数据库配置：

打开 `src/main/resources/application.properties`，根据本机 MySQL 修改用户名和密码。

## 启动方式

在 IDEA 中打开项目，找到：

```text
src/main/java/com/example/qaplatform/QaPlatformApplication.java
```

右键运行 `QaPlatformApplication`，启动成功后访问：

```text
http://localhost:8080
```

## 管理员账号

项目默认使用用户名 `admin` 作为管理员判断依据。可在数据库中创建用户名为 `admin` 的用户，用于文章推荐、取消推荐和内容管理。
