package com.luisbaquiax.notificationservice;

import com.luisbaquiax.electionsgt.eventos.configuracion.EnableEventsElections;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableEventsElections
@SpringBootApplication
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }

}
