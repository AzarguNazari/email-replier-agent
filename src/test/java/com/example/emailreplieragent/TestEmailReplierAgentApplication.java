package com.example.emailreplieragent;

import org.springframework.boot.SpringApplication;

public class TestEmailReplierAgentApplication {

	public static void main(String[] args) {
		SpringApplication.from(EmailReplierAgentApplication::main)
				.with(TestcontainersConfiguration.class)
				.run(args);
	}

}
