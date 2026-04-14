package com.eduquiz.backend.filter;

import com.eduquiz.backend.entity.User;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SessionFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, jakarta.servlet.ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);

        String path = httpRequest.getRequestURI();

        if (path.equals("/") || path.equals("/loginProcess") || path.equals("/registrationPage") ||
                path.equals("/UserRegistrationProcess") || path.startsWith("/assets") || path.startsWith("/h2-console")) {
            chain.doFilter(request, response);
            return;
        }

        if (session == null || session.getAttribute("loggedInUser") == null) {
            System.out.println("Session missing or user not logged in. Redirecting to login.");
            httpResponse.sendRedirect("/?error=unauthorized");
            return;
        }


        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser != null) {
            User.Role userRole = loggedInUser.getRole();

            if (path.endsWith("-S") || path.endsWith("-s")) {
                if (!User.Role.STUDENT.equals(userRole)) {
                    System.out.println("Unauthorized access: User is not a Student. Redirecting to login.");
                    httpResponse.sendRedirect("/?error=unauthorizedRole");
                    return;
                }
            }

            if (path.endsWith("-T") || path.endsWith("-t")) {
                if (!User.Role.TEACHER.equals(userRole)) {
                    System.out.println("Unauthorized access: User is not a Teacher. Redirecting to login.");
                    httpResponse.sendRedirect("/?error=unauthorizedRole");
                    return;
                }
            }
        }

        chain.doFilter(request, response);
    }
}
