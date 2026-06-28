package com.eduquiz.backend.controller;

import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
public class StudentController {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    public StudentController(GroupRepository groupRepository, UserRepository userRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    private boolean addLoggedInUserToModel(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return false;
        }
        model.addAttribute("user", loggedInUser);
        return true;
    }

    @PostMapping("/joinGroup")
    @Transactional
    public String joinGroup(
            @RequestParam("groupNumber") String groupNumber,
            @RequestParam("groupPassword") String groupPassword,
            HttpSession session,
            Model model
    ) {
        int groupNumberInt;

        try {
            groupNumberInt = Integer.parseInt(groupNumber);
        } catch (NumberFormatException e) {
            model.addAttribute("error", "Falsche Gruppennummer oder Passwort.");
            return "pages/popUpJoinGroup";
}
        Group group = groupRepository.findByGroupNumberAndGroupPassword(groupNumberInt, groupPassword);

        if (group == null) {
            model.addAttribute("error", "Falsche Gruppennummer oder Passwort.");
            return "pages/popUpJoinGroup";
        }

        User loggedInUser = (User) session.getAttribute("loggedInUser");
        Optional<User> currentUserOpt = userRepository.findByName(loggedInUser.getName());

        if (currentUserOpt.isPresent()) {
            User currentUser = currentUserOpt.get();

            boolean alreadyInGroup = currentUser.getGroups().stream().anyMatch(g -> g.getGroupId() == group.getGroupId());
            if (alreadyInGroup) {
                model.addAttribute("error", "Du bist bereits in dieser Gruppe.");
                return "pages/popUpJoinGroup";
            }

            // Gruppe zur Liste des Benutzers hinzufügen
            currentUser.getGroups().add(group);
            group.getParticipants().add(currentUser);

            // Änderungen speichern
            userRepository.save(currentUser);
            groupRepository.save(group);
        } else {
            model.addAttribute("error", "Benutzer nicht gefunden.");
            return "pages/popUpJoinGroup";
        }

        return "redirect:/homepage-s";
    }


    @PostMapping("/groups/{id}/leave")
    @Transactional
    public String leaveGroup(@PathVariable("id") Integer groupId, HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }

        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser.getRole() != User.Role.STUDENT) {
            return "redirect:/?error=unauthorized";
        }

        Optional<User> currentUserOpt = userRepository.findByIdWithGroups(loggedInUser.getUserId());
        if (currentUserOpt.isEmpty()) {
            return "redirect:/?error=unauthorized";
        }

        User currentUser = currentUserOpt.get();
        currentUser.getGroups().removeIf(group -> group.getGroupId() == groupId);
        userRepository.save(currentUser);
        session.setAttribute("loggedInUser", currentUser);

        return "redirect:/homepage-s";
    }


    @GetMapping("/homepage-s")
    public String showStudentGroups(HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }

        User loggedInUser = (User) session.getAttribute("loggedInUser");
        Optional<User> currentUser = userRepository.findByIdWithGroups(loggedInUser.getUserId());

        if (currentUser.isPresent()) {
            model.addAttribute("groups", currentUser.get().getGroups());
        } else {
            model.addAttribute("groups", List.of());
        }

        return "pages/homepage-s";
    }



}
