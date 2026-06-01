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

    @PostMapping("/updateUsername")
    public String updateUsername(String username, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return "redirect:/?error=unauthorized";
        }

        if (username.isBlank()) {
            return "redirect:/edit-user";
        }

        Optional<User> existingUser = userRepository.findByName(username);

        if (existingUser.isPresent() && existingUser.get().getUserId() != loggedInUser.getUserId()) {
            return "redirect:/edit-user?usernameExists=true";
        }

        Optional<User> currentUserOpt = userRepository.findById(loggedInUser.getUserId());

        if (currentUserOpt.isEmpty()) {
            return "redirect:/edit-user";
        }

        User currentUser = currentUserOpt.get();
        currentUser.setName(username);

        userRepository.save(currentUser);
        session.setAttribute("loggedInUser", currentUser);

        return "redirect:/edit-user?usernameSuccess=true";
    }

    @PostMapping("/updatePassword")
    public String updatePassword(String oldPassword, String newPassword, String repeatPassword, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return "redirect:/?error=unauthorized";
        }

        if (oldPassword.isBlank() || newPassword.isBlank() || repeatPassword.isBlank()) {
            return "redirect:/edit-user";
        }

        Optional<User> currentUserOpt = userRepository.findById(loggedInUser.getUserId());

        if (currentUserOpt.isEmpty()) {
            return "redirect:/edit-user";
        }

        User currentUser = currentUserOpt.get();

        if (!currentUser.getPassword().equals(oldPassword)) {
            return "redirect:/edit-user?oldPasswordWrong=true";
        }
        if (!newPassword.equals(repeatPassword)) {
            return "redirect:/edit-user?passwordMismatch=true";
        }

        currentUser.setPassword(newPassword);
        userRepository.save(currentUser);
        session.setAttribute("loggedInUser", currentUser);

        return "redirect:/edit-user?passwordSuccess=true";
    }

    @PostMapping("/updateNotes")
    public String updateNotes(String notes, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return "redirect:/?error=unauthorized";
        }

        Optional<User> currentUserOpt = userRepository.findById(loggedInUser.getUserId());

        if (currentUserOpt.isEmpty()) {
            return "redirect:/user-notes";
        }

        User currentUser = currentUserOpt.get();
        currentUser.setNotes(notes);

        userRepository.save(currentUser);
        session.setAttribute("loggedInUser", currentUser);

        return "redirect:/user-notes?success=true";
    }
}
