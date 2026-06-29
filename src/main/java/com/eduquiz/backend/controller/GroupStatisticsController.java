package com.eduquiz.backend.controller;

import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.entity.QuizResult;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.QuizRepository;
import com.eduquiz.backend.repository.QuizResultRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.*;

@Controller
@RequestMapping("/statisticsPage-T")
public class GroupStatisticsController {

    private final QuizRepository quizRepository;
    private final QuizResultRepository quizResultRepository;
    private final GroupRepository groupRepository;

    public GroupStatisticsController(QuizRepository quizRepository, QuizResultRepository quizResultRepository, GroupRepository groupRepository) {
        this.quizRepository = quizRepository;
        this.quizResultRepository = quizResultRepository;
        this.groupRepository = groupRepository;
    }

    @GetMapping("/group/{groupId}")
    @Transactional
    public String getGroupStatistics(@PathVariable int groupId, Model model, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");

        // Sicherstellen, dass die Gruppe existiert
        Optional<Group> groupOptional = groupRepository.findById(groupId);
        if (groupOptional.isEmpty()) {
            throw new RuntimeException("Gruppe mit ID " + groupId + " wurde nicht gefunden.");
        }
        Group group = groupOptional.get();

        // Quizzes der Gruppe abrufen
        List<Quiz> quizzes = quizRepository.findByGroup_GroupId(groupId);
        List<Map<String, Object>> quizStatistics = new ArrayList<>();

        for (Quiz quiz : quizzes) {
            // Gesamtfragen berechnen
            int totalQuestions = quiz.getQuizQuestions() != null ? quiz.getQuizQuestions().size() : 0;

            // Ergebnisse für jedes Quiz abrufen
            List<QuizResult> results = quizResultRepository.findByQuiz(quiz);
            List<Map<String, Object>> userResults = new ArrayList<>();

            for (QuizResult result : results) {
                // der Benutzer für jedes QuizResult existiert
                if (result.getUser() != null) {
                    Map<String, Object> userResult = new HashMap<>();
                    userResult.put("resultId", result.getQuizResultId());
                    userResult.put("user", result.getUser().getName());
                    String scoreText;

                    if (result.getScore() % 1 == 0) {
                        scoreText = ((int) result.getScore()) + " / " + totalQuestions;
                    } else {
                        scoreText = String.format("%.2f", result.getScore()) + " / " + totalQuestions;
                    }

                    userResult.put("score", scoreText); // Ergebnis mit Gesamtfragen
                    userResult.put("passed", isPassed(result, quiz));
                    userResult.put("scoreClass", getScoreClass(result, quiz));
                    userResults.add(userResult);
                } else {
                    System.err.println("Warnung: QuizResult ohne Benutzer gefunden. ID: " + result.getQuizResultId());
                }
            }

            // QuizStatistik hinzufügen
            Map<String, Object> quizStat = new HashMap<>();
            quizStat.put("quizName", quiz.getQuizName());
            quizStat.put("quizResult", userResults);
            quizStat.put("totalQuestions", totalQuestions); // Gesamtfragen hinzufügen
            quizStatistics.add(quizStat);
        }

        // Daten ins Model hinzufügen
        model.addAttribute("quizzes", quizStatistics);
        model.addAttribute("user", loggedInUser);
        model.addAttribute("group", group);

        return "pages/statisticsPage-T";
    }

    private boolean isPassed(QuizResult result, Quiz quiz) {
        if (result.getPassed() != null) {
            return result.getPassed();
        }
        int passingThreshold = quiz.getPassingThreshold() != null ? quiz.getPassingThreshold() : 0;
        return result.getScore() >= passingThreshold;
    }

    private String getScoreClass(QuizResult result, Quiz quiz) {
        if (isPassed(result, quiz)) {
            return "bg-[#83A054]";
        }
        return "bg-[#FF4C4C]";
    }
}
