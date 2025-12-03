package lab.jason.exchange.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

  @Value("${exchange.api.url}")
  private String baseUrl;

  @Bean
  public WebClient webClient(WebClient.Builder builder) {
    // 💡 API의 기본 URL을 설정하여 사용합니다.
    return builder.baseUrl(baseUrl)
        .build();
  }
}