package com.eduquiz.backend.controller;

import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Optional;

@Controller
public class LoginController {

    private final UserRepository userRepository;

    public LoginController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/loginProcess")
    public String loginProcess(String username, String password, HttpSession session) {
        Optional<User> optionalUser = userRepository.findByNameAndPassword(username, password);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            session.setAttribute("loggedInUser", user); // Benutzer in der Session speichern
            System.out.println("User logged in: " + user.getName()); // Debug
            if (user.getRole() == User.Role.TEACHER) {
                return "redirect:/homepage-t"; // Weiterleitung für Lehrer
            } else {
                return "redirect:/homepage-s"; // Weiterleitung für Studenten
            }
        }
        return "redirect:/?error=true"; // Zurück zur Login-Seite mit Fehler
    }


    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // Session ungültig machen
        System.out.println("succesfully logged out");
        return "redirect:/logout"; // Zurück zur Login-Seite
    }
}
