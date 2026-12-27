package com.luisbaquiax.users;

import com.luisbaquiax.electionsgt.eventos.configuracion.EnableEventsElections;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableEventsElections
@SpringBootApplication
public class UsersApplication {

    public static void main(String[] args) {
        SpringApplication.run(UsersApplication.class, args);
    }

}
