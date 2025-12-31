package com.example.restbenchmark;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.example.restbenchmark",
    "config",
    "controller",
    "jersey",
    "model",
    "repository"
})
@EnableJpaRepositories(basePackages = "repository")
@EntityScan(basePackages = "model")
public class RestbenchmarkApplication {

	public static void main(String[] args) {
		SpringApplication.run(RestbenchmarkApplication.class, args);
	}

}
