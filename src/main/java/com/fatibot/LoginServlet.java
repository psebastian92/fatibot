package com.fatibot;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    // Credenciales hardcodeadas — Etapa 1
    // En Etapa 3 esto se reemplaza por Google OAuth
    private static final String USUARIO_VALIDO  = "admin";
    private static final String PASSWORD_VALIDA = "e4e4pepe";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String usuario  = request.getParameter("usuario");
        String password = request.getParameter("password");

        if (USUARIO_VALIDO.equals(usuario) && PASSWORD_VALIDA.equals(password)) {
            // Credenciales correctas — crear sesión y mostrar chat
            HttpSession session = request.getSession(true);
            session.setAttribute("usuario", usuario);
            session.setMaxInactiveInterval(60 * 60); // 1 hora

            request.getRequestDispatcher("/WEB-INF/vistas/chat.jsp")
                   .forward(request, response);

        } else {
            // Credenciales incorrectas — volver al login con error
            request.setAttribute("error", "Usuario o contraseña incorrectos.");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Si alguien entra a /login por GET, lo mandamos al index
        response.sendRedirect(request.getContextPath() + "/index.jsp");
    }
}