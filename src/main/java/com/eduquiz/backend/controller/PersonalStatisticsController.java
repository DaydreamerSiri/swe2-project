package com.eduquiz.backend.controller;

import com.eduquiz.backend.entity.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import com.eduquiz.backend.entity.PersonalStatistic;
import com.eduquiz.backend.entity.QuizResult;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.repository.PersonalStatisticRepository;
import com.eduquiz.backend.repository.QuizResultRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

@Controller
@RequestMapping("/statisticsPage-S")
public class PersonalStatisticsController {

    private final PersonalStatisticRepository personalStatisticRepository;
    private final QuizResultRepository quizResultRepository;

    public PersonalStatisticsController(PersonalStatisticRepository personalStatisticRepository,
                                        QuizResultRepository quizResultRepository) {
        this.personalStatisticRepository = personalStatisticRepository;
        this.quizResultRepository = quizResultRepository;
    }

    @GetMapping("/user/{userId}")
    @Transactional
    public String getPersonalStatistics(@PathVariable int userId, Model model, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");

        // Persönliche Statistik abrufen
        PersonalStatistic personalStatistic = personalStatisticRepository.findByUser_UserId(userId);
        if (personalStatistic == null) {
            throw new RuntimeException("Keine Statistik für Benutzer mit ID " + userId + " gefunden.");
        }

        // Quiz-Ergebnisse abrufen
        List<QuizResult> quizResults = quizResultRepository.findByPersonalStatistic(personalStatistic);

        // Gesamtfragen pro Quiz berechnen
        Map<Integer, Integer> gesamtfragenMap = new HashMap<>();
        for (QuizResult result : quizResults) {
            Quiz quiz = result.getQuiz();
            if (quiz != null) {
                gesamtfragenMap.put(quiz.getQuizId(), quiz.getQuizQuestions().size());
            }
        }

        model.addAttribute("quizResults", quizResults);
        model.addAttribute("gesamtfragen", gesamtfragenMap); // Map mit Quiz-ID und Gesamtfragen
        model.addAttribute("userName", personalStatistic.getUser().getName());
        model.addAttribute("user", loggedInUser);
        return "pages/statisticsPage-S";
    }
}
