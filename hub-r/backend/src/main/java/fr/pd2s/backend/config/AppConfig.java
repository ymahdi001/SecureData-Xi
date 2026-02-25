package fr.pd2s.backend.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * Loads {@code hash-index-config.properties} from the classpath and registers {@link
 * HashIndexConfig} as a Spring-managed configuration-properties bean.
 */
@Configuration
@PropertySource("classpath:hash-index-config.properties")
@EnableConfigurationProperties(HashIndexConfig.class)
public class AppConfig {}
