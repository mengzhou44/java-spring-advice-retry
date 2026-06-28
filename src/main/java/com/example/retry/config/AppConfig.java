package com.example.retry.config;

import com.example.retry.client.PostClient;
import com.example.retry.simulator.FailureSimulator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class AppConfig {

    @Bean
    public PostClient postClient(RestClient.Builder builder, FailureSimulator failureSimulator) {
        RestClient restClient = builder
                .requestInterceptor((request, body, execution) -> {
                    failureSimulator.simulateIfNeeded();
                    return execution.execute(request, body);
                })
                .build();
        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(PostClient.class);
    }
}
