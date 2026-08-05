package com.example.qaplatform.controller;

import com.example.qaplatform.dto.CreateCommentRequest;
import com.example.qaplatform.entity.Article;
import com.example.qaplatform.entity.Comment;
import com.example.qaplatform.entity.User;
import com.example.qaplatform.mapper.ArticleMapper;
import com.example.qaplatform.mapper.CommentLikeMapper;
import com.example.qaplatform.mapper.CommentMapper;
import com.example.qaplatform.mapper.UserMapper;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CommentController {

    private final CommentMapper commentMapper;
    private final ArticleMapper articleMapper;
    private final CommentLikeMapper commentLikeMapper;
    private final UserMapper userMapper;

    public CommentController(CommentMapper commentMapper,
                             ArticleMapper articleMapper,
                             CommentLikeMapper commentLikeMapper,
                             UserMapper userMapper) {
        this.commentMapper = commentMapper;
        this.articleMapper = articleMapper;
        this.commentLikeMapper = commentLikeMapper;
        this.userMapper = userMapper;
    }

    @PostMapping("/comments")
    public String create(@RequestBody CreateCommentRequest request) {
        Comment comment = new Comment();
        comment.setUserId(request.getUserId());
        comment.setTargetType(request.getTargetType());
        comment.setTargetId(request.getTargetId());
        comment.setContent(request.getContent());
        comment.setImage(request.getImage());

        commentMapper.insert(comment);
        if ("ARTICLE".equalsIgnoreCase(request.getTargetType())) {
            articleMapper.increaseCommentCount(request.getTargetId());
        }

        return "comment created";
    }

    @GetMapping("/comments/{targetType}/{targetId}")
    public List<Comment> listByTarget(@PathVariable String targetType, @PathVariable Long targetId) {
        return commentMapper.findByTarget(targetType, targetId);
    }

    @PostMapping("/comments/{id}/like")
    public String like(@PathVariable Long id, @RequestParam Long userId) {
        Comment comment = commentMapper.findById(id);
        User user = userMapper.findById(userId);
        if (comment == null) {
            return "comment not found";
        }
        if (user == null) {
            return "forbidden";
        }

        if (commentLikeMapper.countByCommentIdAndUserId(id, userId) > 0) {
            commentLikeMapper.delete(id, userId);
            commentMapper.decreaseLikeCount(id);
            return "comment unliked";
        }

        commentLikeMapper.insert(id, userId);
        commentMapper.increaseLikeCount(id);
        return "comment liked";
    }

    @DeleteMapping("/comments/{id}")
    public String delete(@PathVariable Long id, @RequestParam Long userId) {
        Comment comment = commentMapper.findById(id);
        User user = userMapper.findById(userId);
        if (comment == null) {
            return "comment not found";
        }
        if (user == null) {
            return "forbidden";
        }

        boolean canDelete = isAdmin(user) || comment.getUserId().equals(userId);
        if ("ARTICLE".equalsIgnoreCase(comment.getTargetType())) {
            Article article = articleMapper.findById(comment.getTargetId());
            canDelete = canDelete || (article != null && article.getUserId().equals(userId));
        }
        if (!canDelete) {
            return "forbidden";
        }

        commentMapper.deleteById(id);
        if ("ARTICLE".equalsIgnoreCase(comment.getTargetType())) {
            articleMapper.decreaseCommentCount(comment.getTargetId());
        }
        return "comment deleted";
    }

    private boolean isAdmin(User user) {
        return user != null && "admin".equals(user.getUsername());
    }
}
