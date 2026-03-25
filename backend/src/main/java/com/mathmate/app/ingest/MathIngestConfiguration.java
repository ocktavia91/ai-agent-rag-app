package com.mathmate.app.ingest;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(MathIngestProperties.class)
public class MathIngestConfiguration {
}
