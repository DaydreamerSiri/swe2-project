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

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class QuestionTypeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuizQuestionRepository quizQuestionRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserRepository userRepository;

    private Quiz quiz;

    @BeforeEach
    void setUp() {
        User teacher = new User();
        teacher.setName("teacher");
        teacher.setPassword("1234");
        teacher.setRole(User.Role.TEACHER);
        userRepository.save(teacher);

        Group group = new Group();
        group.setGroupName("Test Group");
        group.setGroupDescription("Desc");
        group.setGroupNumber(1234);
        group.setGroupPassword("pw");
        groupRepository.save(group);

        quiz = new Quiz();
        quiz.setQuizName("Test Quiz");
        quiz.setQuizDescription("Desc");
        quiz.setVisibility(Quiz.Visibility.PUBLIC);
        quiz.setGroup(group);
        quizRepository.save(quiz);
    }

    @Test
    void shouldSaveMultipleChoiceQuestionType() throws Exception {

        User teacher = userRepository.findByName("teacher")
                .orElseThrow();

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("loggedInUser", teacher);

        mockMvc.perform(post("/quiz/question/create")
                        .session(session)
                        .param("quizId", String.valueOf(quiz.getQuizId()))
                        .param("questionText", "Test question")
                        .param("questionType", "MULTIPLE_CHOICE")
                        .param("answer1", "A")
                        .param("answer2", "B")
                        .param("answer3", "C")
                        .param("answer4", "D")
                        .param("correctAnswers", "1", "2"))
                .andReturn();

        QuizQuestion savedQuestion = quizQuestionRepository.findAll()
                .stream()
                .filter(q -> q.getQuestionText().equals("Test question"))
                .findFirst()
                .orElseThrow();

        assertThat(savedQuestion.getQuestionText())
                .isEqualTo("Test question");

        assertThat(savedQuestion.getQuestionType())
                .isEqualTo(QuizQuestion.QuestionType.MULTIPLE_CHOICE);

        assertThat(savedQuestion.getQuiz().getQuizId())
                .isEqualTo(quiz.getQuizId());

        assertThat(savedQuestion.getQuizAnswers())
                .hasSize(4);
    }
}