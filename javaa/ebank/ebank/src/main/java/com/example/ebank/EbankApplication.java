package com.example.ebank;

import com.example.ebank.entities.AppUser;
import com.example.ebank.enums.UserRole;
import com.example.ebank.repositories.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class EbankApplication {

	public static void main(String[] args) {
		SpringApplication.run(EbankApplication.class, args);
	}
	@Bean
	CommandLineRunner start(AppUserRepository userRepository,
							PasswordEncoder passwordEncoder) {
		return args -> {
			if (userRepository.findByLogin("admin").isEmpty()) {
				AppUser admin = new AppUser();
				admin.setLogin("admin");
				admin.setPassword(passwordEncoder.encode("admin123"));
				admin.setRole(UserRole.ADMIN);
				admin.setEnabled(true);
				userRepository.save(admin);
			}

			if (userRepository.findByLogin("agent").isEmpty()) {
				AppUser agent = new AppUser();
				agent.setLogin("agent");
				agent.setPassword(passwordEncoder.encode("agent123"));
				agent.setRole(UserRole.AGENT_GUICHET);
				agent.setEnabled(true);
				userRepository.save(agent);
			}
		};
	}



}
