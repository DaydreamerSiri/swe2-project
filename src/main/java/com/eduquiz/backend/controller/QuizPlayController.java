package com.eduquiz.backend.controller;

import com.eduquiz.backend.entity.*;
import com.eduquiz.backend.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import org.springframework.util.MultiValueMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
@Controller
@RequestMapping("/quizplay")
public class QuizPlayController {

    private final QuizRepository quizRepository;
    private final QuizPlayRepository quizPlayRepository;
    private final GroupRepository groupRepository;
    private final PostQuizStatisticRepository postQuizStatisticRepository;
    private final GroupStatisticRepository groupStatisticRepository;

    public QuizPlayController(QuizRepository quizRepository, QuizPlayRepository quizPlayRepository, GroupRepository groupRepository, PostQuizStatisticRepository postQuizStatisticRepository, GroupStatisticRepository groupStatisticRepository) {
        this.quizRepository = quizRepository;
        this.quizPlayRepository = quizPlayRepository;
        this.groupRepository = groupRepository;
        this.postQuizStatisticRepository = postQuizStatisticRepository;
        this.groupStatisticRepository = groupStatisticRepository;
    }

    /**
     * Open the quiz play page for a teacher.
     * @param quizId The ID of the quiz to play.
     * @param model The model to pass data to the Thymeleaf template.
     * @return The HTML page for teachers playing the quiz.
     */
    @GetMapping({"/teacher/{quizId}", "/student/{quizId}"})
    @Transactional
    public String openQuiz(@PathVariable("quizId") int quizId, Model model, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/?error=unauthorized";
        }
        Optional<Quiz> quizOptional = quizRepository.findById(quizId);

        if (quizOptional.isPresent()) {
            Quiz quiz = quizOptional.get();

            Group group = quiz.getGroup();
            if (group == null) {
                model.addAttribute("error", "Gruppe nicht gefunden");
                return "error";
            }
            // Debugging to verify data
            System.out.println("Quiz: " + quiz.getQuizName());
            quiz.getQuizQuestions().forEach(question -> {
                System.out.println("Question: " + question.getQuestionText());
                question.getQuizAnswers().forEach(answer -> {
                    System.out.println("Answer: " + answer.getAnswerText());
                });
            });


            model.addAttribute("group", group);
            model.addAttribute("user", loggedInUser);
            model.addAttribute("quiz", quiz);
            return "pages/quizPage-T-Play";
        } else {
            model.addAttribute("error", "Quiz not found");
            return "error";
        }
    }

    /**
     * Submit quiz answers and calculate the result.
     * @param quizId The ID of the quiz being submitted.
     * @param answers The user's answers submitted via a form.
     * @param model The model to pass data to the Thymeleaf template.
     * @return The HTML page showing the quiz results.
     */
    @PostMapping("/{quizId}/submit")
    @Transactional
    public String submitQuiz(
            @PathVariable("quizId") int quizId,
            @RequestParam MultiValueMap<String, String> answers, // Adjust this based on how answers are submitted
            HttpSession session,
            Model model
    ) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            model.addAttribute("error", "Benutzer nicht angemeldet.");
            return "redirect:/?error=unauthorized";
        }

        Optional<Quiz> quizOptional = quizRepository.findById(quizId);
        if (quizOptional.isPresent()) {
            Quiz quiz = quizOptional.get();
            Group group = quiz.getGroup();
            if (group == null) {
                model.addAttribute("error", "Gruppe nicht gefunden");
                return "error";
            }

            GroupStatistic groupStatistic = groupStatisticRepository.findByGroup_GroupId(group.getGroupId());
            if (groupStatistic == null) {
                groupStatistic = new GroupStatistic();
                groupStatistic.setGroup(group);
                groupStatisticRepository.save(groupStatistic);
            }

            PostQuizStatistic poststat = new PostQuizStatistic();
            poststat.setGroupStatistic(groupStatistic);
            postQuizStatisticRepository.save(poststat);

            // Calculate score
            int score = calculateScoreAndSetAnswers(quiz, answers);

            // Save the result
            QuizResult result = new QuizResult();
            result.setQuiz(quiz);
            result.setUser(loggedInUser);
            result.setPersonalStatistic(loggedInUser.getPersonalStatistic());
            result.setPostQuizStatistic(poststat);
            result.setScore(score);

            quizPlayRepository.save(result);

            model.addAttribute("result", result);
            model.addAttribute("user", loggedInUser);
            model.addAttribute("group", group);
            if (loggedInUser.getRole() == User.Role.TEACHER) {
                return "redirect:/grouppage-t/" + group.getGroupId(); // Weiterleitung für Lehrer
            } else {
                return "redirect:/grouppage-s/" + group.getGroupId(); // Weiterleitung für Studenten
            } // Page showing the quiz results (update as necessary)
        } else {
            model.addAttribute("error", "Quiz not found");
            return "error"; // Show an error page
        }
    }

    /**
     * Helper method to calculate the score for a submitted quiz.
     * @param quiz The quiz being played.
     * @param answers The user's answers.
     * @return The score achieved by the user.
     */
    private int calculateScoreAndSetAnswers(Quiz quiz, MultiValueMap<String, String> answers) {
        int score = 0;

        for (QuizQuestion question : quiz.getQuizQuestions()) {
            List<String> selectedAnswerIds = answers.get(String.valueOf(question.getQuizQuestionId()));
            if (selectedAnswerIds != null && !selectedAnswerIds.isEmpty()) {
                Set<String> selectedSet = selectedAnswerIds.stream().collect(Collectors.toSet());
                Set<String> correctSet = question.getQuizAnswers().stream()
                        .filter(QuizAnswer::isCorrect)
                        .map(answer -> String.valueOf(answer.getQuizAnswerId()))
                        .collect(Collectors.toSet());
                for (QuizAnswer answer : question.getQuizAnswers()) {
                    answer.setUserAnswer(selectedSet.contains(String.valueOf(answer.getQuizAnswerId())));
                }
                if (selectedSet.equals(correctSet)) {
                    score++;
                }
            }
        }

        return score;
    }
}
