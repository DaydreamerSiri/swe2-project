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
    public String registrationProcess(String username, String password, HttpSession session) {

        if (username.isBlank() || password.isBlank())  {
            System.out.println("incorrect data");
            return "redirect:/?error=true";
        }

        Optional<User> optionalUser = userRepository.findByNameAndPassword(username, password);
        if (optionalUser.isPresent()) {return "redirect:/?error=true";} //error spezifizieren => User exisitert bereits

        //User Anlegen => Erstmal nur Schüler?
        User newUser = new User();
        newUser.setName(username); newUser.setPassword(password);
        newUser.setRole(User.Role.STUDENT);

        userRepository.save(newUser);

        return "redirect:/?success=true";
    }

}
