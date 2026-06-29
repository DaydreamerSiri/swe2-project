package com.eduquiz.backend.controller;

import java.util.List;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.repository.QuizRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.entity.QuizQuestion;
import com.eduquiz.backend.entity.QuizAnswer;
import com.eduquiz.backend.repository.QuizQuestionRepository;
import jakarta.transaction.Transactional;

@Controller
public class QuizController {

    private final QuizRepository quizRepository;
    private final GroupRepository groupRepository;
    private final QuizQuestionRepository quizQuestionRepository;

    public QuizController(QuizRepository quizRepository, GroupRepository groupRepository, QuizQuestionRepository quizQuestionRepository) {
        this.quizRepository = quizRepository;
        this.groupRepository = groupRepository;
        this.quizQuestionRepository = quizQuestionRepository;
    }

    /**
     * Handles creating a new quiz with a name, description, and visibility within a group.
     */
    @PostMapping("/quiz/create")
    public String createQuiz(
            @RequestParam("quizName") String quizName,
            @RequestParam("quizDescription") String quizDescription,
            @RequestParam("timeLimitMinutes") Integer timeLimitMinutes,
            @RequestParam("groupId") Integer groupId, // Group ID is required
            @RequestParam(value = "visibility", defaultValue = "PUBLIC") String visibility,
            @RequestParam(value = "passingThreshold", defaultValue = "0")
            Integer passingThreshold
    ) {
        // Fetch the group
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid group ID"));

        // Create the quiz
        Quiz quiz = new Quiz();
        quiz.setQuizName(quizName);
        quiz.setQuizDescription(quizDescription);
        quiz.setTimeLimitMinutes(timeLimitMinutes);
        quiz.setGroup(group); // Associate the quiz with the group
        quiz.setPassingThreshold(passingThreshold);

        try {
            quiz.setVisibility(Quiz.Visibility.valueOf(visibility.toUpperCase()));
        } catch (IllegalArgumentException e) {
            return "redirect:/grouppage-t/" + groupId + "?error=invalidVisibility";
        }

        // Save the quiz
        quizRepository.save(quiz);

        // Redirect back to the group page
        return "redirect:/quizpage-t-create-questions/" + quiz.getQuizId();
    }

    @PostMapping("/quiz/{quizId}/edit")
    public String updateQuiz(
            @PathVariable Integer quizId,
            @RequestParam String quizName,
            @RequestParam String quizDescription,
            @RequestParam Integer passingThreshold
    ) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz nicht gefunden"));

        quiz.setQuizName(quizName);
        quiz.setQuizDescription(quizDescription);
        quiz.setPassingThreshold(passingThreshold);

        quizRepository.save(quiz);

        return "redirect:/quizpage-t-edit/" + quizId;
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
    @PostMapping("/quiz/question/create")
    public String createQuizQuestion(
            @RequestParam("quizId") Integer quizId,
            @RequestParam("questionText") String questionText,
            @RequestParam("questionType") String questionType,
            @RequestParam("answer1") String answer1,
            @RequestParam("answer2") String answer2,
            @RequestParam("answer3") String answer3,
            @RequestParam("answer4") String answer4,
            @RequestParam(value = "correctAnswers") List<Integer> correctAnswers
    ) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Ungültige Quiz-ID"));

        QuizQuestion.QuestionType type = QuizQuestion.QuestionType.valueOf(questionType);

        if (type == QuizQuestion.QuestionType.SINGLE_CHOICE && correctAnswers.size() != 1) {
            throw new IllegalArgumentException("Bei Single Choice muss genau eine richtige Antwort gewählt werden.");
        }

        if (type == QuizQuestion.QuestionType.MULTIPLE_CHOICE && correctAnswers.isEmpty()) {
            throw new IllegalArgumentException("Bei Multiple Choice muss mindestens eine richtige Antwort gewählt werden.");
        }

        QuizQuestion quizQuestion = new QuizQuestion();
        quizQuestion.setQuestionText(questionText);
        quizQuestion.setQuestionType(type);
        quizQuestion.setQuiz(quiz);

        QuizAnswer quizAnswer1 = new QuizAnswer();
        quizAnswer1.setAnswerText(answer1);
        quizAnswer1.setCorrect(correctAnswers.contains(1));
        quizAnswer1.setQuizQuestion(quizQuestion);

        QuizAnswer quizAnswer2 = new QuizAnswer();
        quizAnswer2.setAnswerText(answer2);
        quizAnswer2.setCorrect(correctAnswers.contains(2));
        quizAnswer2.setQuizQuestion(quizQuestion);

        QuizAnswer quizAnswer3 = new QuizAnswer();
        quizAnswer3.setAnswerText(answer3);
        quizAnswer3.setCorrect(correctAnswers.contains(3));
        quizAnswer3.setQuizQuestion(quizQuestion);

        QuizAnswer quizAnswer4 = new QuizAnswer();
        quizAnswer4.setAnswerText(answer4);
        quizAnswer4.setCorrect(correctAnswers.contains(4));
        quizAnswer4.setQuizQuestion(quizQuestion);

        quizQuestion.setQuizAnswers(new java.util.ArrayList<>(
                java.util.List.of(quizAnswer1, quizAnswer2, quizAnswer3, quizAnswer4)
        ));

        quizQuestionRepository.save(quizQuestion);

        return "redirect:/quizpage-t-create-questions/" + quizId;
    }

    @Transactional
    @PostMapping("/quiz/question/{questionId}/edit")
    public String updateQuizQuestion(
            @PathVariable("questionId") Integer questionId,
            @RequestParam("questionText") String questionText,
            @RequestParam("questionType") String questionType,
            @RequestParam("answerTexts") List<String> answerTexts,
            @RequestParam("correctAnswers") List<Integer> correctAnswers
    ) {
        QuizQuestion question = quizQuestionRepository
                .findByQuizQuestionId(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Frage nicht gefunden"));

        QuizQuestion.QuestionType type = QuizQuestion.QuestionType.valueOf(questionType);
        List<QuizAnswer> answers = question.getQuizAnswers();
        if (answers.isEmpty() || answerTexts.size() != answers.size()) {
            throw new IllegalArgumentException("Die Anzahl der Antworten ist ungültig");
        }
        validateCorrectAnswers(type, correctAnswers, answers.size());

        question.setQuestionText(questionText);
        question.setQuestionType(type);

        for (int index = 0; index < answers.size(); index++) {
            QuizAnswer answer = answers.get(index);
            answer.setAnswerText(answerTexts.get(index));
            answer.setCorrect(correctAnswers.contains(index + 1));
        }

        quizQuestionRepository.save(question);
        return "redirect:/quizpage-t-edit/" + question.getQuiz().getQuizId();
    }

    private void validateCorrectAnswers(
            QuizQuestion.QuestionType type,
            List<Integer> correctAnswers,
            int answerCount
    ) {
        if (correctAnswers.stream().anyMatch(answer -> answer < 1 || answer > answerCount)) {
            throw new IllegalArgumentException("Ungültige Antwortauswahl");
        }
        if (type == QuizQuestion.QuestionType.SINGLE_CHOICE && correctAnswers.size() != 1) {
            throw new IllegalArgumentException("Bei Single Choice muss genau eine richtige Antwort gewählt werden.");
        }
        if (type == QuizQuestion.QuestionType.MULTIPLE_CHOICE && correctAnswers.isEmpty()) {
            throw new IllegalArgumentException("Bei Multiple Choice muss mindestens eine richtige Antwort gewählt werden.");
        }
    }
}
