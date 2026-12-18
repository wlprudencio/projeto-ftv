package com.example.futvolei.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;

    public WebConfig(LoginInterceptor loginInterceptor) {
        this.loginInterceptor = loginInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Páginas que exigem login
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/home", "/alunos/**", "/turmas/**", "/professores/**", "/agendamentos/**", "/auth/perfil",
                        "/api/**");
    }
}
