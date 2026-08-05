package com.example.qaplatform.controller;

import com.example.qaplatform.dto.CreateQuestionRequest;
import com.example.qaplatform.entity.Question;
import com.example.qaplatform.mapper.QuestionMapper;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class QuestionController {

    private final QuestionMapper questionMapper;

    public QuestionController(QuestionMapper questionMapper) {
        this.questionMapper = questionMapper;
    }

    @PostMapping("/questions")
    public String create(@RequestBody CreateQuestionRequest request) {
        Question question = new Question();
        question.setUserId(request.getUserId());
        question.setTitle(request.getTitle());
        question.setContent(request.getContent());
        question.setTags(request.getTags());

        questionMapper.insert(question);
        return "question created";
    }

    @GetMapping("/questions")
    public List<Question> list() {
        return questionMapper.findAll();
    }

    @GetMapping("/questions/{id}")
    public Question detail(@PathVariable Long id) {
        questionMapper.increaseViewCount(id);
        return questionMapper.findById(id);
    }

    @DeleteMapping("/questions/{id}")
    public String delete(@PathVariable Long id, @RequestParam Long userId) {
        Question question = questionMapper.findById(id);
        if (question == null) {
            return "question not found";
        }
        if (!question.getUserId().equals(userId)) {
            return "forbidden";
        }

        questionMapper.deleteByIdAndUserId(id, userId);
        return "question deleted";
    }
}
