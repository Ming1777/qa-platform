package com.example.qaplatform.controller;

import com.example.qaplatform.dto.CreateAnswerRequest;
import com.example.qaplatform.entity.Answer;
import com.example.qaplatform.entity.Question;
import com.example.qaplatform.entity.User;
import com.example.qaplatform.mapper.AnswerMapper;
import com.example.qaplatform.mapper.QuestionMapper;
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
public class AnswerController {

    private final AnswerMapper answerMapper;
    private final QuestionMapper questionMapper;
    private final UserMapper userMapper;

    public AnswerController(AnswerMapper answerMapper, QuestionMapper questionMapper, UserMapper userMapper) {
        this.answerMapper = answerMapper;
        this.questionMapper = questionMapper;
        this.userMapper = userMapper;
    }

    @PostMapping("/answers")
    public String create(@RequestBody CreateAnswerRequest request) {
        Answer answer = new Answer();
        answer.setQuestionId(request.getQuestionId());
        answer.setUserId(request.getUserId());
        answer.setContent(request.getContent());

        answerMapper.insert(answer);
        questionMapper.increaseAnswerCount(request.getQuestionId());
        return "answer created";
    }

    @GetMapping("/questions/{questionId}/answers")
    public List<Answer> listByQuestion(@PathVariable Long questionId) {
        return answerMapper.findByQuestionId(questionId);
    }

    @DeleteMapping("/answers/{id}")
    public String delete(@PathVariable Long id, @RequestParam Long userId) {
        Answer answer = answerMapper.findById(id);
        if (answer == null) {
            return "answer not found";
        }

        Question question = questionMapper.findById(answer.getQuestionId());
        User currentUser = userMapper.findById(userId);
        if (question == null || currentUser == null) {
            return "forbidden";
        }
        if (!isAdmin(currentUser) && !question.getUserId().equals(userId)) {
            return "forbidden";
        }

        answerMapper.deleteById(id);
        questionMapper.decreaseAnswerCount(answer.getQuestionId());
        return "answer deleted";
    }

    private boolean isAdmin(User user) {
        return user != null && "admin".equals(user.getUsername());
    }
}
