package com.luisbaquiax.padronservice;

import com.luisbaquiax.electionsgt.eventos.configuracion.EnableEventsElections;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableEventsElections
@SpringBootApplication
public class PadronServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PadronServiceApplication.class, args);
    }

}
