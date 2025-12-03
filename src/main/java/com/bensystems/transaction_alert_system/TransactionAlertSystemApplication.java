package com.bensystems.transaction_alert_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = { "com.bensystems.transaction_alert_system", "com.bensystems.security",
		"com.bensystems" })
@EntityScan(basePackages = { "com.bensystems.transaction_alert_system.model" })
@EnableJpaRepositories(basePackages = { "com.bensystems.transaction_alert_system.repository" })
public class TransactionAlertSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(TransactionAlertSystemApplication.class, args);
	}

}
