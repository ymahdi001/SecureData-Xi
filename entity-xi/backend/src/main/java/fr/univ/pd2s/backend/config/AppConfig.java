package fr.univ.pd2s.backend.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource("classpath:hash-index-config.properties")
@EnableConfigurationProperties(HashIndexConfig.class)
public class AppConfig {}
