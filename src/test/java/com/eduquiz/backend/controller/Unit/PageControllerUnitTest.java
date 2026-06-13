package com.eduquiz.backend.controller.Unit;

import com.eduquiz.backend.controller.PageController;
import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.QuizQuestionRepository;
import com.eduquiz.backend.repository.QuizRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(PageController.class)
class PageControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private QuizRepository quizRepository;

    @MockBean
    private QuizQuestionRepository quizQuestionRepository;

    @Test
    void clickingEditButtonOpensSelectedQuizInsteadOfWhitelabelError() throws Exception {
        User teacher = new User();
        teacher.setRole(User.Role.TEACHER);

        Group group = new Group();
        group.setGroupId(3);

        Quiz quiz = new Quiz();
        quiz.setQuizId(7);
        quiz.setQuizName("Regressionstest");
        quiz.setQuizDescription("Beschreibung");
        quiz.setGroup(group);

        when(quizRepository.findById(7)).thenReturn(Optional.of(quiz));

        mockMvc.perform(get("/quizpage-t-edit/7")
                        .sessionAttr("loggedInUser", teacher))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/quizPage-T-Edit"))
                .andExpect(model().attribute("quiz", quiz));
    }

    @Test
    void backButtonLinksToGroupPageWithGroupIdInsteadOfWhitelabelError() throws Exception {
        User teacher = new User();
        teacher.setRole(User.Role.TEACHER);

        Group group = new Group();
        group.setGroupId(3);

        Quiz quiz = new Quiz();
        quiz.setQuizId(7);
        quiz.setGroup(group);

        when(quizRepository.findById(7)).thenReturn(Optional.of(quiz));

        mockMvc.perform(get("/quizpage-t-edit/7")
                        .sessionAttr("loggedInUser", teacher))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/grouppage-t/3\"")));
    }

    @Test
    void editPageShowsActualQuizDescriptionInsteadOfFallbackText() throws Exception {
        User teacher = new User();
        teacher.setRole(User.Role.TEACHER);

        Group group = new Group();
        group.setGroupId(3);

        Quiz quiz = new Quiz();
        quiz.setQuizId(7);
        quiz.setQuizDescription("Das ist die echte Beschreibung");
        quiz.setGroup(group);

        when(quizRepository.findById(7)).thenReturn(Optional.of(quiz));

        mockMvc.perform(get("/quizpage-t-edit/7")
                        .sessionAttr("loggedInUser", teacher))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Das ist die echte Beschreibung")))
                .andExpect(content().string(not(containsString("Testbeschreibung"))))
                .andExpect(content().string(not(containsString("Lorem ipsum"))));
    }
}
