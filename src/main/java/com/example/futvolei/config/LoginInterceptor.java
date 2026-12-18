package com.example.futvolei.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Redireciona para a tela de login quem tenta abrir uma página restrita sem estar logado.
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    public static final String USUARIO_LOGADO = "usuarioLogado";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(USUARIO_LOGADO) != null) {
            return true;
        }
        response.sendRedirect(request.getContextPath() + "/auth/login");
        return false;
    }
}
