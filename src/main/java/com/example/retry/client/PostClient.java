package com.example.retry.client;

import com.example.retry.model.Post;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.List;

@HttpExchange("https://jsonplaceholder.typicode.com/posts")
public interface PostClient {

    @GetExchange
    List<Post> getAll();
}
