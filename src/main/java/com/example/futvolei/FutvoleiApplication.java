package com.example.futvolei;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// O login é próprio (UsuarioController), então o usuário em memória padrão do Spring Security não é usado
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class FutvoleiApplication {

	public static void main(String[] args) {
		SpringApplication.run(FutvoleiApplication.class, args);
	}

}
