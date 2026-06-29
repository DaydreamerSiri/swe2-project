package com.eduquiz.backend.controller.Unit;

import com.eduquiz.backend.controller.GroupStatisticsController;
import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.entity.QuizQuestion;
import com.eduquiz.backend.entity.QuizResult;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.QuizRepository;
import com.eduquiz.backend.repository.QuizResultRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GroupStatisticsController.class)
class GroupStatisticsControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private QuizRepository quizRepository;
    @MockBean private QuizResultRepository quizResultRepository;
    @MockBean private GroupRepository groupRepository;

    @Test
    void teacherGroupStatisticsLinksResultScoreToResultReview() throws Exception {
        User teacher = new User();
        teacher.setName("Lehrer");
        teacher.setRole(User.Role.TEACHER);

        User student = new User();
        student.setName("Schueler");
        student.setRole(User.Role.STUDENT);

        Group group = new Group();
        group.setGroupId(7);
        group.setGroupName("Testgruppe");

        QuizQuestion firstQuestion = new QuizQuestion();
        firstQuestion.setQuestionText("Frage eins?");

        QuizQuestion secondQuestion = new QuizQuestion();
        secondQuestion.setQuestionText("Frage zwei?");

        Quiz quiz = new Quiz();
        quiz.setQuizId(3);
        quiz.setQuizName("Statistik Quiz");
        quiz.setGroup(group);
        quiz.setQuizQuestions(List.of(firstQuestion, secondQuestion));

        QuizResult result = new QuizResult();
        result.setQuizResultId(42);
        result.setQuiz(quiz);
        result.setUser(student);
        result.setScore(2);

        when(groupRepository.findById(7)).thenReturn(Optional.of(group));
        when(quizRepository.findByGroup_GroupId(7)).thenReturn(List.of(quiz));
        when(quizResultRepository.findByQuiz(quiz)).thenReturn(List.of(result));

        mockMvc.perform(get("/statisticsPage-T/group/7")
                        .sessionAttr("loggedInUser", teacher))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Statistik Quiz")))
                .andExpect(content().string(containsString("Schueler")))
                .andExpect(content().string(containsString("href=\"/quizplay/result/42\"")))
                .andExpect(content().string(containsString("2 / 2 Punkte")))
                .andExpect(content().string(containsString("bg-[#83A054]")));
    }

    @Test
    void teacherGroupStatisticsShowsAllStudentsWhoCompletedQuiz() throws Exception {
        User teacher = new User();
        teacher.setName("Lehrer");
        teacher.setRole(User.Role.TEACHER);

        User firstStudent = new User();
        firstStudent.setName("Anna");
        firstStudent.setRole(User.Role.STUDENT);

        User secondStudent = new User();
        secondStudent.setName("Ben");
        secondStudent.setRole(User.Role.STUDENT);

        Group group = new Group();
        group.setGroupId(7);
        group.setGroupName("Testgruppe");

        QuizQuestion firstQuestion = new QuizQuestion();
        firstQuestion.setQuestionText("Frage eins?");

        QuizQuestion secondQuestion = new QuizQuestion();
        secondQuestion.setQuestionText("Frage zwei?");

        Quiz quiz = new Quiz();
        quiz.setQuizId(3);
        quiz.setQuizName("Statistik Quiz");
        quiz.setGroup(group);
        quiz.setQuizQuestions(List.of(firstQuestion, secondQuestion));

        QuizResult firstResult = new QuizResult();
        firstResult.setQuizResultId(42);
        firstResult.setQuiz(quiz);
        firstResult.setUser(firstStudent);
        firstResult.setScore(2);

        QuizResult secondResult = new QuizResult();
        secondResult.setQuizResultId(43);
        secondResult.setQuiz(quiz);
        secondResult.setUser(secondStudent);
        secondResult.setScore(1);

        when(groupRepository.findById(7)).thenReturn(Optional.of(group));
        when(quizRepository.findByGroup_GroupId(7)).thenReturn(List.of(quiz));
        when(quizResultRepository.findByQuiz(quiz)).thenReturn(List.of(firstResult, secondResult));

        mockMvc.perform(get("/statisticsPage-T/group/7")
                        .sessionAttr("loggedInUser", teacher))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Anna")))
                .andExpect(content().string(containsString("Ben")))
                .andExpect(content().string(containsString("href=\"/quizplay/result/42\"")))
                .andExpect(content().string(containsString("href=\"/quizplay/result/43\"")))
                .andExpect(content().string(containsString("2 / 2 Punkte")))
                .andExpect(content().string(containsString("1 / 2 Punkte")));
    }
}
