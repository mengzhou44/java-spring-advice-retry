package com.example.retry.controller;

import com.example.retry.annotation.Audit;
import com.example.retry.annotation.LimitPosts;
import com.example.retry.model.Post;
import com.example.retry.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @Audit
    @LimitPosts(size=5)
    @GetMapping
    public List<Post> getAll() {
        return postService.getAll();
    }
}
