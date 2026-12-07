package com.banking.banking_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

import javax.sql.DataSource;
import java.sql.Connection;

@SpringBootApplication
public class BankingAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(BankingAppApplication.class, args);
	}

	@Bean
	CommandLineRunner checkDatabase(DataSource dataSource) {
		return args -> {
			try (Connection connection = dataSource.getConnection()) {
				System.out.println("=================================");
				System.out.println("BANKING DATABASE CONNECTED!");
				System.out.println("Database: "
						+ connection.getCatalog());
				System.out.println("JDBC URL: "
						+ connection.getMetaData().getURL());
				System.out.println("=================================");
			}
		};
	}
}
