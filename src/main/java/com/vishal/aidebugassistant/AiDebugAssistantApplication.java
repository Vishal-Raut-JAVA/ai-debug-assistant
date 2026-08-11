package com.vishal.aidebugassistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. Running this class starts an embedded web server (Tombat by default)
 * on port 8080 (Tomcat) and wires up all the @Component/@Service/@RestController beans below.
 */
@SpringBootApplication
public class AiDebugAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiDebugAssistantApplication.class, args);
    }

}
