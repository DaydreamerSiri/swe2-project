package com.eduquiz.backend.controller;

import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.PersonalStatistic;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.entity.QuizResult;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.PersonalStatisticRepository;
import com.eduquiz.backend.repository.QuizRepository;
import com.eduquiz.backend.repository.QuizResultRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/statisticsPage-S")
public class PersonalStatisticsController {

    private final PersonalStatisticRepository personalStatisticRepository;
    private final QuizResultRepository quizResultRepository;
    private final QuizRepository quizRepository;
    private final GroupRepository groupRepository;

    public PersonalStatisticsController(
            PersonalStatisticRepository personalStatisticRepository,
            QuizResultRepository quizResultRepository,
            QuizRepository quizRepository,
            GroupRepository groupRepository
    ) {
        this.personalStatisticRepository = personalStatisticRepository;
        this.quizResultRepository = quizResultRepository;
        this.quizRepository = quizRepository;
        this.groupRepository = groupRepository;
    }

    @GetMapping("/group/{groupId}")
    @Transactional
    public String getPersonalStatistics(@PathVariable int groupId, Model model, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/?error=unauthorized";
        }

        Optional<Group> groupOptional = groupRepository.findById(groupId);
        if (groupOptional.isEmpty()) {
            throw new RuntimeException("Gruppe mit ID " + groupId + " wurde nicht gefunden.");
        }
        Group group = groupOptional.get();

        PersonalStatistic personalStatistic =
                personalStatisticRepository.findByUser_UserId(loggedInUser.getUserId());
        if (personalStatistic == null) {
            throw new RuntimeException(
                    "Keine Statistik fuer Benutzer mit ID " + loggedInUser.getUserId() + " gefunden."
            );
        }

        List<QuizResult> personalResults = quizResultRepository.findByPersonalStatistic(personalStatistic);
        List<Quiz> quizzes = quizRepository.findByGroup_GroupId(groupId);
        List<Map<String, Object>> quizStatistics = new ArrayList<>();

        for (Quiz quiz : quizzes) {
            int totalQuestions = quiz.getQuizQuestions() != null ? quiz.getQuizQuestions().size() : 0;
            List<Map<String, Object>> resultRows = new ArrayList<>();

            for (QuizResult result : personalResults) {
                if (result.getQuiz() != null && result.getQuiz().getQuizId() == quiz.getQuizId()) {
                    Map<String, Object> resultRow = new HashMap<>();
                    resultRow.put("resultId", result.getQuizResultId());
                    String scoreText;

                    if (result.getScore() % 1 == 0) {
                        scoreText = ((int) result.getScore()) + " / " + totalQuestions;
                    } else {
                        scoreText = String.format("%.2f", result.getScore()) + " / " + totalQuestions;
                    }

                    resultRow.put("score", scoreText);
                    resultRow.put("passed", isPassed(result, quiz));
                    resultRow.put("scoreClass", getScoreClass(result, quiz));
                    resultRows.add(resultRow);
                }
            }

            Map<String, Object> quizStatistic = new HashMap<>();
            quizStatistic.put("quizName", quiz.getQuizName());
            quizStatistic.put("quizResult", resultRows);
            quizStatistics.add(quizStatistic);
        }

        model.addAttribute("quizzes", quizStatistics);
        model.addAttribute("userName", personalStatistic.getUser().getName());
        model.addAttribute("user", loggedInUser);
        model.addAttribute("group", group);
        return "pages/statisticsPage-S";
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
