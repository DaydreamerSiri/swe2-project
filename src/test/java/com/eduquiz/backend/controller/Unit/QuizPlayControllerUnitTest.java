package com.eduquiz.backend.controller.Unit;

import com.eduquiz.backend.controller.QuizPlayController;
import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.GroupStatistic;
import com.eduquiz.backend.entity.PostQuizStatistic;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.entity.QuizAnswer;
import com.eduquiz.backend.entity.QuizQuestion;
import com.eduquiz.backend.entity.QuizResult;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuizPlayController.class)
class QuizPlayControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private QuizRepository quizRepository;
    @MockBean private QuizPlayRepository quizPlayRepository;
    @MockBean private GroupRepository groupRepository;
    @MockBean private PostQuizStatisticRepository postQuizStatisticRepository;
    @MockBean private GroupStatisticRepository groupStatisticRepository;

    @Test
    void openQuizShowsQuestionProgress() throws Exception {
        User user = new User();
        user.setRole(User.Role.STUDENT);

        Group group = new Group();
        group.setGroupId(1);

        QuizQuestion question1 = new QuizQuestion();
        question1.setQuestionText("Frage eins?");
        question1.setQuizAnswers(List.of());

        QuizQuestion question2 = new QuizQuestion();
        question2.setQuestionText("Frage zwei?");
        question2.setQuizAnswers(List.of());

        Quiz quiz = new Quiz();
        quiz.setQuizId(1);
        quiz.setQuizName("Test Quiz");
        quiz.setQuizDescription("Beschreibung");
        quiz.setGroup(group);
        quiz.setQuizQuestions(List.of(question1, question2));

        when(quizRepository.findById(1)).thenReturn(Optional.of(quiz));

        mockMvc.perform(get("/quizplay/student/1")
                        .sessionAttr("loggedInUser", user))
                .andExpect(content().string(containsString("Frage 1 von 2")))
                .andExpect(content().string(containsString("Frage 2 von 2")));
    }

    @Test
    void submitQuizStoresSelectedAnswersAndRedirectsToResultView() throws Exception {
        User user = new User();
        user.setUserId(5);
        user.setRole(User.Role.STUDENT);

        Group group = new Group();
        group.setGroupId(7);

        QuizAnswer correctAnswer = new QuizAnswer();
        correctAnswer.setQuizAnswerId(11);
        correctAnswer.setAnswerText("Richtig");
        correctAnswer.setCorrect(true);

        QuizAnswer wrongAnswer = new QuizAnswer();
        wrongAnswer.setQuizAnswerId(12);
        wrongAnswer.setAnswerText("Falsch");
        wrongAnswer.setCorrect(false);

        QuizQuestion question = new QuizQuestion();
        question.setQuizQuestionId(101);
        question.setQuestionText("Testfrage?");
        question.setQuizAnswers(List.of(correctAnswer, wrongAnswer));

        Quiz quiz = new Quiz();
        quiz.setQuizId(3);
        quiz.setGroup(group);
        quiz.setQuizQuestions(List.of(question));

        when(quizRepository.findById(3)).thenReturn(Optional.of(quiz));
        when(groupStatisticRepository.findByGroup_GroupId(7)).thenReturn(null);
        when(quizPlayRepository.save(any(QuizResult.class))).thenAnswer(invocation -> {
            QuizResult result = invocation.getArgument(0);
            result.setQuizResultId(42);
            return result;
        });

        mockMvc.perform(post("/quizplay/3/submit")
                        .sessionAttr("loggedInUser", user)
                        .param("101", "12"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/quizplay/result/42"));

        ArgumentCaptor<QuizResult> resultCaptor = forClass(QuizResult.class);
        verify(quizPlayRepository).save(resultCaptor.capture());
        assertThat(resultCaptor.getValue().getSelectedAnswerIds()).containsExactly(12);
        assertThat(resultCaptor.getValue().getScore()).isZero();
        verify(groupStatisticRepository).save(any(GroupStatistic.class));
        verify(postQuizStatisticRepository).save(any(PostQuizStatistic.class));
    }

    @Test
    void submitQuizCreatesMissingGroupStatistic() throws Exception {
        User user = new User();
        user.setRole(User.Role.STUDENT);

        Group group = new Group();
        group.setGroupId(7);

        Quiz quiz = new Quiz();
        quiz.setQuizId(3);
        quiz.setGroup(group);
        quiz.setQuizQuestions(List.of());

        when(quizRepository.findById(3)).thenReturn(Optional.of(quiz));
        when(groupStatisticRepository.findByGroup_GroupId(7)).thenReturn(null);
        when(quizPlayRepository.save(any(QuizResult.class))).thenAnswer(invocation -> {
            QuizResult result = invocation.getArgument(0);
            result.setQuizResultId(42);
            return result;
        });

        mockMvc.perform(post("/quizplay/3/submit")
                        .sessionAttr("loggedInUser", user))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/quizplay/result/42"));

        verify(groupStatisticRepository).save(any(GroupStatistic.class));
        verify(postQuizStatisticRepository).save(any(PostQuizStatistic.class));
    }

    @Test
    void openResultMarksWrongSelectionRedAndMissedCorrectAnswerYellow() throws Exception {
        User user = new User();
        user.setUserId(5);
        user.setName("Schueler");
        user.setRole(User.Role.STUDENT);

        Group group = new Group();
        group.setGroupId(7);

        QuizAnswer correctAnswer = new QuizAnswer();
        correctAnswer.setQuizAnswerId(11);
        correctAnswer.setAnswerText("Richtig");
        correctAnswer.setCorrect(true);

        QuizAnswer wrongAnswer = new QuizAnswer();
        wrongAnswer.setQuizAnswerId(12);
        wrongAnswer.setAnswerText("Falsch");
        wrongAnswer.setCorrect(false);

        QuizQuestion question = new QuizQuestion();
        question.setQuestionText("Testfrage?");
        question.setQuizAnswers(List.of(correctAnswer, wrongAnswer));

        Quiz quiz = new Quiz();
        quiz.setQuizId(3);
        quiz.setQuizName("Result Quiz");
        quiz.setQuizDescription("Beschreibung");
        quiz.setGroup(group);
        quiz.setQuizQuestions(List.of(question));

        QuizResult result = new QuizResult();
        result.setQuizResultId(42);
        result.setQuiz(quiz);
        result.setUser(user);
        result.setScore(0);
        result.setSelectedAnswerIds(List.of(12));

        when(quizPlayRepository.findById(42)).thenReturn(Optional.of(result));

        mockMvc.perform(get("/quizplay/result/42")
                        .sessionAttr("loggedInUser", user))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Result Quiz")))
                .andExpect(content().string(containsString("Ergebnis: 0 / 1 Punkte")))
                .andExpect(content().string(containsString("Testfrage?")))
                .andExpect(content().string(containsString("Richtig")))
                .andExpect(content().string(containsString("Falsch")))
                .andExpect(content().string(containsString("Gew&auml;hlt")))
                .andExpect(content().string(containsString("bg-[#FF4C4C] text-white")))
                .andExpect(content().string(containsString("bg-[#FFC300] text-black")))
                .andExpect(content().string(containsString("Richtige Antwort:")));
    }

    @Test
    void openResultMarksCorrectSelectionGreen() throws Exception {
        User user = new User();
        user.setUserId(5);
        user.setName("Schueler");
        user.setRole(User.Role.STUDENT);

        Group group = new Group();
        group.setGroupId(7);

        QuizAnswer correctAnswer = new QuizAnswer();
        correctAnswer.setQuizAnswerId(11);
        correctAnswer.setAnswerText("Richtig");
        correctAnswer.setCorrect(true);

        QuizQuestion question = new QuizQuestion();
        question.setQuestionText("Testfrage?");
        question.setQuizAnswers(List.of(correctAnswer));

        Quiz quiz = new Quiz();
        quiz.setQuizId(3);
        quiz.setQuizName("Result Quiz");
        quiz.setQuizDescription("Beschreibung");
        quiz.setGroup(group);
        quiz.setQuizQuestions(List.of(question));

        QuizResult result = new QuizResult();
        result.setQuizResultId(42);
        result.setQuiz(quiz);
        result.setUser(user);
        result.setScore(1);
        result.setSelectedAnswerIds(List.of(11));

        when(quizPlayRepository.findById(42)).thenReturn(Optional.of(result));

        mockMvc.perform(get("/quizplay/result/42")
                        .sessionAttr("loggedInUser", user))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ergebnis: 1 / 1 Punkte")))
                .andExpect(content().string(containsString("bg-[#83A054] text-white")))
                .andExpect(content().string(containsString("Gew&auml;hlt")))
                .andExpect(content().string(containsString("Richtige Antwort:")))
                .andExpect(content().string(containsString("Richtig")));
    }

    @Test
    void teacherCanOpenStudentResultAndSeeAnsweredQuestionsWithSelectedAnswers() throws Exception {
        User teacher = new User();
        teacher.setUserId(1);
        teacher.setName("Lehrer");
        teacher.setRole(User.Role.TEACHER);

        User student = new User();
        student.setUserId(5);
        student.setName("Schueler");
        student.setRole(User.Role.STUDENT);

        Group group = new Group();
        group.setGroupId(7);

        QuizAnswer selectedAnswer = new QuizAnswer();
        selectedAnswer.setQuizAnswerId(12);
        selectedAnswer.setAnswerText("Vom Schueler gewaehlt");
        selectedAnswer.setCorrect(false);

        QuizAnswer correctAnswer = new QuizAnswer();
        correctAnswer.setQuizAnswerId(11);
        correctAnswer.setAnswerText("Richtige Antwort");
        correctAnswer.setCorrect(true);

        QuizQuestion question = new QuizQuestion();
        question.setQuestionText("Welche Antwort wurde gegeben?");
        question.setQuizAnswers(List.of(correctAnswer, selectedAnswer));

        Quiz quiz = new Quiz();
        quiz.setQuizId(3);
        quiz.setQuizName("Auswertungsquiz");
        quiz.setQuizDescription("Beschreibung");
        quiz.setGroup(group);
        quiz.setQuizQuestions(List.of(question));

        QuizResult result = new QuizResult();
        result.setQuizResultId(42);
        result.setQuiz(quiz);
        result.setUser(student);
        result.setScore(0);
        result.setSelectedAnswerIds(List.of(12));

        when(quizPlayRepository.findById(42)).thenReturn(Optional.of(result));

        mockMvc.perform(get("/quizplay/result/42")
                        .sessionAttr("loggedInUser", teacher))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Auswertungsquiz")))
                .andExpect(content().string(containsString("Welche Antwort wurde gegeben?")))
                .andExpect(content().string(containsString("Vom Schueler gewaehlt")))
                .andExpect(content().string(containsString("Gew&auml;hlt")))
                .andExpect(content().string(containsString("bg-[#FF4C4C] text-white")))
                .andExpect(content().string(containsString("Richtige Antwort:")))
                .andExpect(content().string(containsString("Richtige Antwort")));
    }
}
