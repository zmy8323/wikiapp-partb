package com.bit235.wikiapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the wiki application. Spring Boot creates the web server, the
 * repositories and the beans that the controllers ask for.
 */
@SpringBootApplication
public class WikiappApplication {

    public static void main(String[] args) {
        SpringApplication.run(WikiappApplication.class, args);
    }
}
