package com.eduquiz.backend.controller.Unit;

import com.eduquiz.backend.controller.QuizPlayController;
import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.GroupStatistic;
import com.eduquiz.backend.entity.PostQuizStatistic;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.entity.QuizQuestion;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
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

        mockMvc.perform(post("/quizplay/3/submit")
                        .sessionAttr("loggedInUser", user))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/grouppage-s/7"));

        verify(groupStatisticRepository).save(any(GroupStatistic.class));
        verify(postQuizStatisticRepository).save(any(PostQuizStatistic.class));
    }
}
