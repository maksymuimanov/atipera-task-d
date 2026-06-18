package io.atipera.task;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;
import org.springframework.web.service.registry.ImportHttpServices;

import java.util.concurrent.ThreadFactory;

import static org.springframework.http.HttpHeaders.ACCEPT;

@Configuration
@ImportHttpServices(group = ApplicationConfig.GITHUB_GROUP, types = GitHubHttpService.class)
public class ApplicationConfig {
    static final String GITHUB_GROUP = "github";
    static final String GITHUB_APPLICATION_JSON = "application/vnd.github.v3+json";

    @Bean
    public RestClientHttpServiceGroupConfigurer groupConfigurer(@Value("${github.base-url}") final String baseUrl) {
        return groups ->
                groups.filterByName(GITHUB_GROUP)
                        .forEachClient((_, builder) ->
                                builder.baseUrl(baseUrl)
                                        .defaultHeader(ACCEPT, GITHUB_APPLICATION_JSON));
    }

    @Bean
    public ThreadFactory virtualThreadFactory() {
        return Thread.ofVirtual().factory();
    }
}
