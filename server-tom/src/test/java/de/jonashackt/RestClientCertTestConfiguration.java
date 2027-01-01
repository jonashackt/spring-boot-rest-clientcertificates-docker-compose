package de.jonashackt;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.DefaultClientTlsStrategy;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.util.ResourceUtils;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.SSLContext;

@Configuration
public class RestClientCertTestConfiguration {

    private char[] tomPassword = "tompassword".toCharArray();

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) throws Exception {

        SSLContext sslContext = SSLContextBuilder
                .create()
                .loadKeyMaterial(ResourceUtils.getFile("classpath:tom-keystore.p12").toPath(), tomPassword, tomPassword)
                .loadTrustMaterial(ResourceUtils.getFile("classpath:tom-truststore.jks").toPath(), tomPassword)
                .build();

        CloseableHttpClient client = HttpClients
                .custom()
                .setConnectionManager(connectionManager(sslContext))
                .build();

        return builder
                .requestFactory(() -> new HttpComponentsClientHttpRequestFactory(client))
                .build();
    }

    private PoolingHttpClientConnectionManager connectionManager(SSLContext sslContext) {
        return PoolingHttpClientConnectionManagerBuilder
                .create()
                .setTlsSocketStrategy(new DefaultClientTlsStrategy(sslContext))
                .build();
    }
}