package com.luisbaquiax.votingservice;

import com.luisbaquiax.electionsgt.eventos.configuracion.EnableEventsElections;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableEventsElections
@SpringBootApplication
public class VotingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(VotingServiceApplication.class, args);
    }

}
