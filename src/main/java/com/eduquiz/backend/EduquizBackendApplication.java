package com.eduquiz.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EduquizBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(EduquizBackendApplication.class, args);
        System.out.println("Open the Application URL manually: http://localhost:8080 ");
        System.out.println("Open the DB Console URL manually: http://localhost:8080/h2-console/");
        System.out.println("Ensure DB Console login:\n\tJDBC URL: jdbc:h2:file:./data/eduquizdb\n\tUser Name: admin\n\tPassword: admin");
    }

}
