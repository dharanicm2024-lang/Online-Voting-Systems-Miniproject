package com.voting;

import com.voting.database.DatabaseManager;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class VotingWebApplication {

    public static void main(String[] args) {
        DatabaseManager.initializeDatabase();
        SpringApplication.run(VotingWebApplication.class, args);
    }
}