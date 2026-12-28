package com.pragma.powerup.infrastructure.configuration;

import com.pragma.powerup.infrastructure.out.gateway.client.IUserHttpClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.net.http.HttpClient;

@Configuration
@EnableConfigurationProperties(UserClientProperties.class)
public class HttpClientConfiguration {

    @Bean
    public IUserHttpClient userHttpClient(
            RestClient.Builder restClientBuilder,
            UserClientProperties userClientProperties
    ) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(userClientProperties.getConnectTimeout())
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(userClientProperties.getReadTimeout());

        RestClient restClient = restClientBuilder
                .baseUrl(userClientProperties.getUrl().toString())
                .requestFactory(requestFactory)
                .build();

        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build();

        return factory.createClient(IUserHttpClient.class);
    }

}