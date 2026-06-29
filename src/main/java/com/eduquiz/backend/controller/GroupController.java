package com.eduquiz.backend.controller;

import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.GroupStatistic;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.GroupStatisticRepository;
import com.eduquiz.backend.repository.QuizRepository;
import com.eduquiz.backend.repository.QuizResultRepository;
import com.eduquiz.backend.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
public class GroupController {

    private final GroupRepository groupRepository;

    private final UserRepository userRepository;

    private final QuizRepository quizRepository;

    private final GroupStatisticRepository groupStatisticRepository;

    private final QuizResultRepository quizResultRepository;

    public GroupController(GroupRepository groupRepository, UserRepository userRepository,
                           QuizRepository quizRepository, GroupStatisticRepository groupStatisticRepository,
                           QuizResultRepository quizResultRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.quizRepository = quizRepository;
        this.groupStatisticRepository = groupStatisticRepository;
        this.quizResultRepository = quizResultRepository;
    }


        private boolean addLoggedInUserToModel(HttpSession session, Model model) {
            User loggedInUser = (User) session.getAttribute("loggedInUser");
            if (loggedInUser == null) {
                return false;
            }
            model.addAttribute("user", loggedInUser);
            return true;
        }

        private boolean isTeacher(Model model) {
            User loggedUser = (User) model.getAttribute("user");
            return loggedUser != null && loggedUser.getRole() == User.Role.TEACHER;
        }

        private boolean isBlank(String value) {
            return value == null || value.trim().isEmpty();
        }

        private int generateUniqueGroupNumber() {
            int groupNumber;
            do {
                groupNumber = (int) (Math.random() * 1000);
            } while (!groupRepository.findAllByGroupNumber(groupNumber).isEmpty());
            return groupNumber;
        }

    @GetMapping("/homepage-t")
    public String showAllGroups(HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        User loggedUser = (User) model.getAttribute("user");
        Optional<User> userWithGroupsOptional = userRepository.findByIdWithGroups(loggedUser.getUserId());

        if (userWithGroupsOptional.isPresent()) {
            User userWithGroups = userWithGroupsOptional.get();
            model.addAttribute("groups", userWithGroups.getGroups());
        } else {
            model.addAttribute("groups", List.of());
        }

        return "pages/homepage-t";
    }


    @Transactional
    @PostMapping("/createGroup")
    public String createGroup(
            @RequestParam("groupName") String groupName,
            @RequestParam("groupPassword") String groupPassword,
            @RequestParam("groupDescription") String groupDescription,
            HttpSession session,
            Model model
    ) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }

        User loggedUser = (User) model.getAttribute("user");
        User userEnsured = userRepository.findByIdWithGroups(loggedUser.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Group group = new Group();
        group.setGroupName(groupName);
        group.setGroupPassword(groupPassword);
        group.setGroupDescription(groupDescription);
        group.setGroupNumber(generateUniqueGroupNumber());

        group.getParticipants().add(userEnsured);
        userEnsured.getGroups().add(group);

        groupRepository.save(group);

        GroupStatistic groupStatistic = new GroupStatistic();
        groupStatistic.setGroup(group);
        groupStatisticRepository.save(groupStatistic);

        userRepository.save(userEnsured);

        return "redirect:/homepage-t";
    }

    @Transactional
    @PostMapping("/groups/{groupId}/delete")
    public String deleteGroup(@PathVariable("groupId") Integer groupId, HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }

        User loggedUser = (User) model.getAttribute("user");
        if (loggedUser == null || loggedUser.getRole() != User.Role.TEACHER) {
            return "redirect:/?error=unauthorizedRole";
        }

        if (!groupRepository.existsById(groupId)) {
            throw new IllegalArgumentException("Gruppe nicht gefunden");
        }

        if (!userRepository.existsByUserIdAndGroups_GroupId(loggedUser.getUserId(), groupId)) {
            return "redirect:/?error=unauthorizedRole";
        }

        quizResultRepository.deleteSelectedAnswersByQuizGroupId(groupId);
        quizResultRepository.deleteByQuizGroupId(groupId);
        groupRepository.deleteQuizAnswersByGroupId(groupId);
        groupRepository.deleteQuizQuestionsByGroupId(groupId);
        groupRepository.deleteQuizzesByGroupId(groupId);
        groupRepository.deletePostQuizStatisticsByGroupId(groupId);
        groupRepository.deleteGroupStatisticsByGroupId(groupId);
        groupRepository.deleteGroupAssignments(groupId);
        groupRepository.deleteGroupById(groupId);

        return "redirect:/homepage-t";
    }

    @GetMapping({"/grouppage-t/{groupId}", "/grouppage-s/{groupId}"})
    public String showGroupDetails(@PathVariable("groupId") Integer groupId, Model model, HttpSession session) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        User loggedUser = (User) model.getAttribute("user");
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Gruppe nicht gefunden"));
        List<Quiz> quizzes = quizRepository.findByGroup_GroupId(groupId);

        model.addAttribute("group", group);
        model.addAttribute("quizzes", quizzes);

        assert loggedUser != null;
        return loggedUser.getRole() == User.Role.TEACHER ? "pages/grouppage-t" : "pages/grouppage-s";
    }

    @GetMapping("/grouppage-t/{groupId}/edit-name")
    public String showEditGroupName(@PathVariable("groupId") Integer groupId, Model model, HttpSession session) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        if (!isTeacher(model)) {
            return "redirect:/?error=unauthorized";
        }

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Gruppe nicht gefunden"));
        model.addAttribute("group", group);
        return "pages/editGroupName";
    }

    @Transactional
    @PostMapping("/grouppage-t/{groupId}/edit-name")
    public String updateGroupName(
            @PathVariable("groupId") Integer groupId,
            @RequestParam("groupName") String groupName,
            Model model,
            HttpSession session
    ) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        if (!isTeacher(model)) {
            return "redirect:/?error=unauthorized";
        }

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Gruppe nicht gefunden"));

        if (isBlank(groupName)) {
            model.addAttribute("group", group);
            model.addAttribute("error", "Der Gruppenname darf nicht leer sein.");
            return "pages/editGroupName";
        }

        group.setGroupName(groupName.trim());
        groupRepository.save(group);
        return "redirect:/grouppage-t/" + groupId;
    }

    @GetMapping("/grouppage-t/{groupId}/edit-info")
    public String showEditGroupInfo(@PathVariable("groupId") Integer groupId, Model model, HttpSession session) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        if (!isTeacher(model)) {
            return "redirect:/?error=unauthorized";
        }

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Gruppe nicht gefunden"));
        model.addAttribute("group", group);
        return "pages/editGroupInfo";
    }

    @Transactional
    @PostMapping("/grouppage-t/{groupId}/edit-info")
    public String updateGroupInfo(
            @PathVariable("groupId") Integer groupId,
            @RequestParam("groupDescription") String groupDescription,
            @RequestParam("groupNumber") String groupNumber,
            @RequestParam("groupPassword") String groupPassword,
            Model model,
            HttpSession session
    ) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        if (!isTeacher(model)) {
            return "redirect:/?error=unauthorized";
        }

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Gruppe nicht gefunden"));

        if (isBlank(groupDescription) || isBlank(groupNumber) || isBlank(groupPassword)) {
            model.addAttribute("group", group);
            model.addAttribute("error", "Alle Felder muessen ausgefuellt sein.");
            return "pages/editGroupInfo";
        }

        int parsedGroupNumber;
        try {
            parsedGroupNumber = Integer.parseInt(groupNumber.trim());
        } catch (NumberFormatException e) {
            model.addAttribute("group", group);
            model.addAttribute("error", "Die Gruppennummer ist ungueltig.");
            return "pages/editGroupInfo";
        }

        boolean groupNumberAlreadyUsed = groupRepository.findAllByGroupNumber(parsedGroupNumber).stream()
                .anyMatch(existingGroup -> existingGroup.getGroupId() != groupId);
        if (groupNumberAlreadyUsed) {
            model.addAttribute("group", group);
            model.addAttribute("error", "Die Gruppennummer ist bereits vergeben.");
            return "pages/editGroupInfo";
        }

        group.setGroupDescription(groupDescription.trim());
        group.setGroupNumber(parsedGroupNumber);
        group.setGroupPassword(groupPassword.trim());
        groupRepository.save(group);
        return "redirect:/grouppage-t/" + groupId;
    }

    /**
     * Displays the form for creating a new quiz within a group.
     */
    @GetMapping("/grouppage-t/{groupId}/createQuiz")
    public String showCreateQuizForm(@PathVariable("groupId") Integer groupId, Model model) {
        // Add the group ID to the model for the form
        model.addAttribute("groupId", groupId);
        return "pages/createQuizPopup";
    }
}

