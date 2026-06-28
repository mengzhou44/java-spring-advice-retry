package com.example.retry.advice;

import com.example.retry.annotation.LimitPosts;
import com.example.retry.model.Post;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.List;

@RestControllerAdvice
public class LimitPostsAdvice implements ResponseBodyAdvice<List<Post>> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return returnType.hasMethodAnnotation(LimitPosts.class);
    }

    @Override
    public List<Post> beforeBodyWrite(List<Post> body, MethodParameter returnType, MediaType selectedContentType,
                                      Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                      ServerHttpRequest request, ServerHttpResponse response) {
        int size = returnType.getMethodAnnotation(LimitPosts.class).size();
        if (body == null || body.size() <= size) {
            return body;
        }
        return body.subList(0, size);
    }
}
