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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
            double score = calculateScoreAndSetAnswers(quiz, answers);

            // Save the result
            QuizResult result = new QuizResult();
            result.setQuiz(quiz);
            result.setUser(loggedInUser);
            result.setPersonalStatistic(loggedInUser.getPersonalStatistic());
            result.setPostQuizStatistic(poststat);
            result.setScore(score);
            result.setSelectedAnswerIds(extractSelectedAnswerIds(quiz, answers));
            int passingThreshold = quiz.getPassingThreshold() != null ? quiz.getPassingThreshold() : 0;
            result.setPassed(score >= passingThreshold);

            QuizResult savedResult = quizPlayRepository.save(result);

            return "redirect:/quizplay/result/" + savedResult.getQuizResultId();
        } else {
            model.addAttribute("error", "Quiz not found");
            return "error"; // Show an error page
        }
    }

    @GetMapping("/result/{resultId}")
    @Transactional
    public String openResult(@PathVariable("resultId") int resultId, Model model, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/?error=unauthorized";
        }

        Optional<QuizResult> resultOptional = quizPlayRepository.findById(resultId);
        if (resultOptional.isEmpty()) {
            model.addAttribute("error", "Ergebnis nicht gefunden");
            return "error";
        }

        QuizResult result = resultOptional.get();
        Quiz quiz = result.getQuiz();
        Group group = quiz.getGroup();

        if (loggedInUser.getRole() == User.Role.STUDENT
                && result.getUser().getUserId() != loggedInUser.getUserId()) {
            return "redirect:/?error=unauthorizedRole";
        }
        String formattedScore;

        if (result.getScore() % 1 == 0) {
            formattedScore = String.valueOf((int) result.getScore());
        } else {
            formattedScore = String.format("%.2f", result.getScore());
        }
        int passingThreshold = quiz.getPassingThreshold() != null ? quiz.getPassingThreshold() : 0;
        boolean passed = result.getPassed() != null ? result.getPassed() : result.getScore() >= passingThreshold;

        model.addAttribute("formattedScore", formattedScore);
        model.addAttribute("passed", passed);
        model.addAttribute("result", result);
        model.addAttribute("user", loggedInUser);
        model.addAttribute("group", group);
        model.addAttribute("quiz", quiz);
        model.addAttribute("totalQuestions", quiz.getQuizQuestions().size());
        model.addAttribute("questionResults", buildQuestionResults(quiz, result.getSelectedAnswerIds()));

        return "pages/quizResult";
    }

    /**
     * Helper method to calculate the score for a submitted quiz.
     * @param quiz The quiz being played.
     * @param answers The user's answers.
     * @return The score achieved by the user.
     */
    private double calculateScoreAndSetAnswers(Quiz quiz, MultiValueMap<String, String> answers) {
        double score = 0.0;

        for (QuizQuestion question : quiz.getQuizQuestions()) {
            List<String> selectedAnswerIds = answers.get(String.valueOf(question.getQuizQuestionId()));

            if (selectedAnswerIds == null) {
                selectedAnswerIds = List.of();
            }

            Set<String> selectedSet = selectedAnswerIds.stream().collect(Collectors.toSet());

            Set<String> correctSet = question.getQuizAnswers().stream()
                    .filter(QuizAnswer::isCorrect)
                    .map(answer -> String.valueOf(answer.getQuizAnswerId()))
                    .collect(Collectors.toSet());

            if (question.getQuestionType() == QuizQuestion.QuestionType.MULTIPLE_CHOICE) {
                score += calculateMultipleChoiceScore(question, selectedSet);
            } else if (selectedSet.equals(correctSet)) {
                score += 1.0;
            }
        }

        return score;
    }
    private double calculateMultipleChoiceScore(QuizQuestion question, Set<String> selectedSet) {
        long correctAnswerCount = question.getQuizAnswers().stream()
                .filter(QuizAnswer::isCorrect)
                .count();

        if (correctAnswerCount == 0) {
            return 0.0;
        }

        double partialPoint = 1.0 / correctAnswerCount;
        double questionScore = 0.0;

        for (QuizAnswer answer : question.getQuizAnswers()) {
            String answerId = String.valueOf(answer.getQuizAnswerId());

            if (selectedSet.contains(answerId) && answer.isCorrect()) {
                questionScore += partialPoint;
            }

            if (selectedSet.contains(answerId) && !answer.isCorrect()) {
                questionScore -= partialPoint;
            }
        }

        return Math.max(0.0, questionScore);
    }

    private List<Integer> extractSelectedAnswerIds(Quiz quiz, MultiValueMap<String, String> answers) {
        List<Integer> selectedAnswerIds = new ArrayList<>();

        for (QuizQuestion question : quiz.getQuizQuestions()) {
            List<String> selectedQuestionAnswers = answers.get(String.valueOf(question.getQuizQuestionId()));
            if (selectedQuestionAnswers != null) {
                for (String answerId : selectedQuestionAnswers) {
                    selectedAnswerIds.add(Integer.parseInt(answerId));
                }
            }
        }

        return selectedAnswerIds;
    }

    private List<Map<String, Object>> buildQuestionResults(Quiz quiz, List<Integer> selectedAnswerIds) {
        if (selectedAnswerIds == null) {
            selectedAnswerIds = new ArrayList<>();
        }
        Set<Integer> selectedAnswerIdSet = selectedAnswerIds.stream().collect(Collectors.toSet());
        List<Map<String, Object>> questionResults = new ArrayList<>();

        for (QuizQuestion question : quiz.getQuizQuestions()) {
            List<Map<String, Object>> answerResults = new ArrayList<>();
            List<String> correctAnswers = new ArrayList<>();

            for (QuizAnswer answer : question.getQuizAnswers()) {
                boolean selected = selectedAnswerIdSet.contains(answer.getQuizAnswerId());
                boolean correct = answer.isCorrect();

                Map<String, Object> answerResult = new HashMap<>();
                answerResult.put("text", answer.getAnswerText());
                answerResult.put("selected", selected);
                answerResult.put("correct", correct);
                answerResult.put("cssClass", getAnswerCssClass(selected, correct));
                answerResults.add(answerResult);

                if (correct) {
                    correctAnswers.add(answer.getAnswerText());
                }
            }

            Map<String, Object> questionResult = new HashMap<>();
            questionResult.put("text", question.getQuestionText());
            questionResult.put("answers", answerResults);
            questionResult.put("correctAnswers", correctAnswers);
            questionResults.add(questionResult);
        }

        return questionResults;
    }

    private String getAnswerCssClass(boolean selected, boolean correct) {
        if (selected && correct) {
            return "bg-[#83A054] text-white";
        }
        if (selected) {
            return "bg-[#FF4C4C] text-white";
        }
        if (correct) {
            return "bg-[#FFC300] text-black";
        }
        return "bg-[#A9A9A9] text-black";
    }
}
