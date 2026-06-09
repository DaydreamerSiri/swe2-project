package com.eduquiz.backend.controller.integration;

import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.Quiz;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
        teacher.setName("testTeacher");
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
                        .param("correctAnswer", "2"))
                .andExpect(status().is3xxRedirection());

        QuizQuestion savedQuestion = quizQuestionRepository.findAll().stream()
                .filter(q -> q.getQuestionText().equals("Was ist 2 + 2?"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Question was not saved"));

        assertThat(savedQuestion.getQuestionText()).isEqualTo("Was ist 2 + 2?");
        assertThat(savedQuestion.getQuiz().getQuizId()).isEqualTo(quiz.getQuizId());
    }
}