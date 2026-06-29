package com.example.retry.client;

import com.example.retry.annotation.PostMethodIntercept;
import com.example.retry.model.Post;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.List;

@HttpExchange("https://jsonplaceholder.typicode.com/posts")
public interface PostClient {

    @PostMethodIntercept(handlerBean = "limitPostsHandler", value = {"1"})
    @GetExchange
    List<Post> getAll();
}
