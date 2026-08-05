package com.example.qaplatform.controller;

import com.example.qaplatform.dto.CreateArticleRequest;
import com.example.qaplatform.entity.Article;
import com.example.qaplatform.entity.User;
import com.example.qaplatform.mapper.ArticleLikeMapper;
import com.example.qaplatform.mapper.ArticleMapper;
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
public class ArticleController {

    private final ArticleMapper articleMapper;
    private final ArticleLikeMapper articleLikeMapper;
    private final UserMapper userMapper;

    public ArticleController(ArticleMapper articleMapper, ArticleLikeMapper articleLikeMapper, UserMapper userMapper) {
        this.articleMapper = articleMapper;
        this.articleLikeMapper = articleLikeMapper;
        this.userMapper = userMapper;
    }

    @PostMapping("/articles")
    public String create(@RequestBody CreateArticleRequest request) {
        Article article = new Article();
        article.setUserId(request.getUserId());
        article.setTitle(request.getTitle());
        article.setSummary(request.getSummary());
        article.setContent(request.getContent());
        article.setCover(request.getCover());
        article.setTags(request.getTags());

        articleMapper.insert(article);
        return "article created";
    }

    @GetMapping("/articles")
    public List<Article> list(@RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return articleMapper.search(keyword.trim());
        }
        return articleMapper.findAll();
    }

    @GetMapping("/articles/recommended")
    public List<Article> recommended() {
        return articleMapper.findRecommended();
    }

    @GetMapping("/articles/{id}")
    public Article detail(@PathVariable Long id) {
        articleMapper.increaseViewCount(id);
        return articleMapper.findById(id);
    }

    @PostMapping("/articles/{id}/like")
    public String like(@PathVariable Long id, @RequestParam Long userId) {
        Article article = articleMapper.findById(id);
        User user = userMapper.findById(userId);
        if (article == null) {
            return "article not found";
        }
        if (user == null) {
            return "forbidden";
        }
        if (articleLikeMapper.countByArticleIdAndUserId(id, userId) > 0) {
            articleLikeMapper.delete(id, userId);
            articleMapper.decreaseLikeCount(id);
            return "article unliked";
        }

        articleLikeMapper.insert(id, userId);
        articleMapper.increaseLikeCount(id);
        return "article liked";
    }

    @PostMapping("/articles/{id}/recommend")
    public String recommend(@PathVariable Long id, @RequestParam Long userId) {
        Article article = articleMapper.findById(id);
        User user = userMapper.findById(userId);
        if (article == null) {
            return "article not found";
        }
        if (!isAdmin(user)) {
            return "forbidden";
        }

        if (Integer.valueOf(1).equals(article.getManualRecommend())) {
            articleMapper.cancelRecommended(id);
            return "article unrecommended";
        }

        articleMapper.markRecommended(id);
        return "article recommended";
    }

    @DeleteMapping("/articles/{id}")
    public String delete(@PathVariable Long id, @RequestParam Long userId) {
        Article article = articleMapper.findById(id);
        User currentUser = userMapper.findById(userId);
        if (article == null) {
            return "article not found";
        }
        if (currentUser == null) {
            return "forbidden";
        }
        if (!isAdmin(currentUser) && !article.getUserId().equals(userId)) {
            return "forbidden";
        }

        articleMapper.deleteById(id);
        return "article deleted";
    }

    private boolean isAdmin(User user) {
        return user != null && "admin".equals(user.getUsername());
    }
}
