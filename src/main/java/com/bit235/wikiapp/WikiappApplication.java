package com.bit235.wikiapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the MP Wiki application (BIT235 Assessment 2 - Part B).
 *
 * <p>The application follows a layered Spring MVC design:
 * Controller -> Service -> Repository -> H2 database, with Thymeleaf views.</p>
 */
@SpringBootApplication
public class WikiappApplication {

    public static void main(String[] args) {
        SpringApplication.run(WikiappApplication.class, args);
    }
}