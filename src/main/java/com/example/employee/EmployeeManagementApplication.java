
package com.example.employee;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class EmployeeManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeManagementApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void openBrowser() {
        try {
            String url = "http://localhost:8080/";

            new ProcessBuilder(
                "cmd", "/c", "start", "", "chrome", url
            ).start();

            System.out.println("Opening Employee Management System in Chrome...");

        } catch (Exception e) {
            System.out.println("Unable to open Chrome: " + e.getMessage());
        }
    }
}
