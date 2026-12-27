package com.luisbaquiax.adminelectoralservice;

import com.luisbaquiax.electionsgt.eventos.configuracion.EnableEventsElections;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableEventsElections
@SpringBootApplication
public class AdminElectoralServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminElectoralServiceApplication.class, args);
    }

}
