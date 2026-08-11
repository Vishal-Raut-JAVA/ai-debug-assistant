package com.vishal.aidebugassistant.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * RestTemplate is the tool we use to make HTTP calls OUT of our app
 * (in this case, to Google's Gemini API). Declaring it as a @Bean means
 * Spring creates one instance and hands it to whichever class asks for it
 * (see GeminiService), instead of everyone doing "new RestTemplate()".
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
