package com.progfilthi.audioprocessing;

import com.progfilthi.audioprocessing.config.RabbitProps;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(RabbitProps.class)
public class AudioProcessingApplication {

    public static void main(String[] args) {
        SpringApplication.run(AudioProcessingApplication.class, args);
    }

}
