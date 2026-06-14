package com.eduquiz.backend.controller.integration;

import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.entity.QuizAnswer;
import com.eduquiz.backend.entity.QuizQuestion;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.QuizQuestionRepository;
import com.eduquiz.backend.repository.QuizRepository;
import com.eduquiz.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class QuizQuestionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuizQuestionRepository quizQuestionRepository;

    private MockHttpSession session;
    private Quiz quiz;

    @BeforeEach
    void setUp() {
        User teacher = new User();
        teacher.setName("testTeacher-" + UUID.randomUUID());
        teacher.setPassword("1234");
        teacher.setRole(User.Role.TEACHER);
        userRepository.save(teacher);

        session = new MockHttpSession();
        session.setAttribute("loggedInUser", teacher);

        Group group = new Group();
        group.setGroupName("Test Group");
        group.setGroupDescription("Test Beschreibung");
        group.setGroupNumber(1234);
        group.setGroupPassword("pw");
        groupRepository.save(group);

        quiz = new Quiz();
        quiz.setQuizName("Test Quiz");
        quiz.setQuizDescription("Quiz Beschreibung");
        quiz.setVisibility(Quiz.Visibility.PUBLIC);
        quiz.setGroup(group);
        quizRepository.save(quiz);
    }

    @Test
    void saveQuestion() throws Exception {
        mockMvc.perform(post("/quiz/question/create")
                        .session(session)
                        .param("quizId", String.valueOf(quiz.getQuizId()))
                        .param("questionText", "Was ist 2 + 2?")
                        .param("answer1", "3")
                        .param("answer2", "4")
                        .param("answer3", "5")
                        .param("answer4", "6")
                        .param("questionType", "SINGLE_CHOICE")
                        .param("correctAnswers", "2"))
                .andExpect(status().is3xxRedirection());

        QuizQuestion savedQuestion = quizQuestionRepository.findAll().stream()
                .filter(q -> q.getQuestionText().equals("Was ist 2 + 2?"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Question was not saved"));

        assertThat(savedQuestion.getQuestionText()).isEqualTo("Was ist 2 + 2?");
        assertThat(savedQuestion.getQuiz().getQuizId()).isEqualTo(quiz.getQuizId());
    }

    @Test
    void editPageShowsQuestionsAndAnswersOfSelectedQuiz() throws Exception {
        QuizQuestion question = createQuestion();

        mockMvc.perform(get("/quizpage-t-edit/{quizId}", quiz.getQuizId())
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Frage 1: Alte Frage")))
                .andExpect(content().string(containsString("Alte Antwort 1")))
                .andExpect(content().string(containsString(
                        "/quiz/question/" + question.getQuizQuestionId() + "/edit")));
    }

    @Test
    void questionCanBeOpenedInPrefilledEditForm() throws Exception {
        QuizQuestion question = createQuestion();

        mockMvc.perform(get("/quiz/question/{questionId}/edit", question.getQuizQuestionId())
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"Alte Frage\"")))
                .andExpect(content().string(containsString("value=\"Alte Antwort 1\"")))
                .andExpect(content().string(containsString("Fertig")));
    }

    @Test
    void updateQuestionChangesTextAnswersAndCorrectSelections() throws Exception {
        QuizQuestion question = createQuestion();

        mockMvc.perform(post("/quiz/question/{questionId}/edit", question.getQuizQuestionId())
                        .session(session)
                        .param("questionText", "Aktualisierte Frage")
                        .param("questionType", "MULTIPLE_CHOICE")
                        .param("answerTexts",
                                "Neue Antwort 1",
                                "Neue Antwort 2",
                                "Neue Antwort 3",
                                "Neue Antwort 4")
                        .param("correctAnswers", "2", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/quizpage-t-edit/" + quiz.getQuizId()));

        QuizQuestion updatedQuestion = quizQuestionRepository
                .findByQuizQuestionId(question.getQuizQuestionId())
                .orElseThrow();

        assertThat(updatedQuestion.getQuestionText()).isEqualTo("Aktualisierte Frage");
        assertThat(updatedQuestion.getQuestionType())
                .isEqualTo(QuizQuestion.QuestionType.MULTIPLE_CHOICE);
        assertThat(updatedQuestion.getQuizAnswers())
                .extracting(QuizAnswer::getAnswerText)
                .containsExactly(
                        "Neue Antwort 1",
                        "Neue Antwort 2",
                        "Neue Antwort 3",
                        "Neue Antwort 4");
        assertThat(updatedQuestion.getQuizAnswers())
                .extracting(QuizAnswer::isCorrect)
                .containsExactly(false, true, false, true);

        mockMvc.perform(get("/quizpage-t-edit/{quizId}", quiz.getQuizId())
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Frage 1: Aktualisierte Frage")))
                .andExpect(content().string(containsString("Neue Antwort 1")))
                .andExpect(content().string(containsString("Neue Antwort 4")));
    }

    @Test
    void legacyQuestionWithTwoAnswersAndNoTypeCanBeEdited() throws Exception {
        QuizQuestion question = createQuestion(2, null);

        mockMvc.perform(get("/quiz/question/{questionId}/edit", question.getQuizQuestionId())
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"Alte Antwort 1\"")))
                .andExpect(content().string(containsString("value=\"Alte Antwort 2\"")));

        mockMvc.perform(post("/quiz/question/{questionId}/edit", question.getQuizQuestionId())
                        .session(session)
                        .param("questionText", "Bearbeitete Bestandsfrage")
                        .param("questionType", "SINGLE_CHOICE")
                        .param("answerTexts", "Neue erste Antwort", "Neue zweite Antwort")
                        .param("correctAnswers", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/quizpage-t-edit/" + quiz.getQuizId()));

        QuizQuestion updatedQuestion = quizQuestionRepository
                .findByQuizQuestionId(question.getQuizQuestionId())
                .orElseThrow();
        assertThat(updatedQuestion.getQuizAnswers())
                .extracting(QuizAnswer::getAnswerText)
                .containsExactly("Neue erste Antwort", "Neue zweite Antwort");
        assertThat(updatedQuestion.getQuizAnswers())
                .extracting(QuizAnswer::isCorrect)
                .containsExactly(false, true);
    }

    private QuizQuestion createQuestion() {
        return createQuestion(4, QuizQuestion.QuestionType.SINGLE_CHOICE);
    }

    private QuizQuestion createQuestion(
            int answerCount,
            QuizQuestion.QuestionType questionType
    ) {
        QuizQuestion question = new QuizQuestion();
        question.setQuestionText("Alte Frage");
        question.setQuestionType(questionType);
        question.setQuiz(quiz);

        List<QuizAnswer> answers = new ArrayList<>();
        for (int number = 1; number <= answerCount; number++) {
            QuizAnswer answer = new QuizAnswer();
            answer.setAnswerText("Alte Antwort " + number);
            answer.setCorrect(number == 1);
            answer.setQuizQuestion(question);
            answers.add(answer);
        }

        question.setQuizAnswers(answers);
        return quizQuestionRepository.save(question);
    }
}
