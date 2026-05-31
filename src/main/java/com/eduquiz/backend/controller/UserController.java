package com.eduquiz.backend.controller;


import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Optional;

@Controller
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/UserRegistrationProcess")

    public String registrationProcess(String username, String password, String role, String teacherCode, HttpSession session) {
        if (username.isBlank() || password.isBlank()) {
            return "redirect:/registrationPage?error=true";
        }

        Optional<User> existingUser = userRepository.findByName(username);

        if (existingUser.isPresent()) {
            return "redirect:/registrationPage?usernameExists=true";
        }

        User newUser = new User();
        newUser.setName(username);
        newUser.setPassword(password);

        if ("TEACHER".equals(role)) {
            if (!"TEACHER2026".equals(teacherCode)) {
                return "redirect:/registrationPage?error=true";
            }
            newUser.setRole(User.Role.TEACHER);
        } else {
            newUser.setRole(User.Role.STUDENT);
        }
        userRepository.save(newUser);
        return "redirect:/?success=true";
    }

}
