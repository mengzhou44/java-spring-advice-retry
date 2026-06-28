package com.example.retry.service;

import com.example.retry.client.PostClient;
import com.example.retry.model.Post;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostClient postClient;

    // Proxy intercepts this method: up to 3 attempts, backoff 1000ms * multiplier 2
    // attempt 1: immediate  → fail → wait 1000ms
    // attempt 2: +1000ms   → fail → wait 2000ms
    // attempt 3: +2000ms   → success (or falls through to @Recover)
    @Retryable(
            retryFor = RestClientException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public List<Post> getAll() {
        log.info("Attempting to fetch all posts from API");
        return postClient.getAll();
    }

    @Recover
    public List<Post> recover(RestClientException e) {
        log.warn("All 3 attempts exhausted — returning empty list. Last error: {}", e.getMessage());
        return Collections.emptyList();
    }
}
