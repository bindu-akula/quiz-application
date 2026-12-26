
package com.example.quiz.config;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class BrowserLauncher {

    @EventListener(ApplicationReadyEvent.class)
    public void openBrowser() {

        try {
            new ProcessBuilder(
                "cmd", "/c", "start", "",
                "http://localhost:8080/"
            ).start();

            System.out.println("Browser opening request sent!");

        } catch (Exception e) {
            System.out.println("Unable to open browser.");
            e.printStackTrace();
        }
    }
}
