package com.eduquiz.backend.controller;

import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.repository.QuizRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.repository.GroupRepository;

@Controller
public class QuizController {

    private final QuizRepository quizRepository;
    private final GroupRepository groupRepository;

    public QuizController(QuizRepository quizRepository, GroupRepository groupRepository) {
        this.quizRepository = quizRepository;
        this.groupRepository = groupRepository;
    }

    /**
     * Handles creating a new quiz with a name, description, and visibility within a group.
     */
    @PostMapping("/quiz/create")
    public String createQuiz(
            @RequestParam("quizName") String quizName,
            @RequestParam("quizDescription") String quizDescription,
            @RequestParam("groupId") Integer groupId, // Group ID is required
            @RequestParam(value = "visibility", defaultValue = "PUBLIC") String visibility
    ) {
        // Fetch the group
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid group ID"));

        // Create the quiz
        Quiz quiz = new Quiz();
        quiz.setQuizName(quizName);
        quiz.setQuizDescription(quizDescription);
        quiz.setGroup(group); // Associate the quiz with the group

        try {
            quiz.setVisibility(Quiz.Visibility.valueOf(visibility.toUpperCase()));
        } catch (IllegalArgumentException e) {
            return "redirect:/grouppage-t/" + groupId + "?error=invalidVisibility";
        }

        // Save the quiz
        quizRepository.save(quiz);

        // Redirect back to the group page
        return "redirect:/grouppage-t/" + groupId;
    }

    /**
     * Displays all quizzes available in the system.
     */
    @GetMapping("/quiz/all")
    public String getAllQuizzes(Model model) {
        model.addAttribute("quizzes", quizRepository.findAll());
        return "pages/grouppage-t";
    }

    /**
     * Displays the form for creating a new quiz.
     */
    @GetMapping("/createQuizPopup")
    public String showCreateQuizPage(@RequestParam("groupId") Integer groupId, Model model) {
        model.addAttribute("groupId", groupId); // Pass groupId to the form
        return "pages/createQuizPopup";
    }
}