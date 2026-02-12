package fr.pd2s.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Spring configuration for RestTemplate.
 *
 * <p>Provides a RestTemplate bean to communicate with Xi nodes or other microservices. Can be
 * extended later for interceptors, authentication, or custom request factories.
 */
@Configuration
public class RestTemplateConfig {

  /**
   * Creates a RestTemplate bean.
   *
   * @return RestTemplate instance
   */
  @Bean
  public RestTemplate restTemplate() {
    return new RestTemplate();
  }
}
