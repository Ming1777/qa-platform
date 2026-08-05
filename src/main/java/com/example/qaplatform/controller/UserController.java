package com.example.qaplatform.controller;

import com.example.qaplatform.dto.LoginRequest;
import com.example.qaplatform.dto.RegisterRequest;
import com.example.qaplatform.entity.User;
import com.example.qaplatform.mapper.UserMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class UserController {

    private final UserMapper userMapper;

    public UserController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @GetMapping("/user/{username}")
    public User findByUsername(@PathVariable String username) {
        return userMapper.findByUsername(username);
    }

    @PostMapping("/user/register")
    public String register(@RequestBody RegisterRequest request) {
        User existUser = userMapper.findByUsername(request.getUsername());
        if (existUser != null) {
            return "username already exists";
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());

        userMapper.insert(user);

        return "register success";
    }

    @PostMapping("/user/login")
    public String login(@RequestBody LoginRequest request) {
        User user = userMapper.findByUsername(request.getUsername());

        if (user == null) {
            return "user not found";
        }

        if (!user.getPassword().equals(request.getPassword())) {
            return "password error";
        }

        return "login success";
    }

    @PostMapping("/user/{id}/avatar")
    public String updateAvatar(@PathVariable Long id, @RequestBody Map<String, String> request) {
        User user = userMapper.findById(id);
        if (user == null) {
            return "user not found";
        }

        user.setAvatar(request.get("avatar"));
        userMapper.updateAvatar(user);
        return "avatar updated";
    }
}
