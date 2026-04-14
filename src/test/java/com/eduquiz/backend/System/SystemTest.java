package com.eduquiz.backend.System;

import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.QuizRepository;
import com.eduquiz.backend.repository.QuizResultRepository;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class SystemTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuizResultRepository quizResultRepository;

    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setName("systemUser");
        user.setRole(User.Role.TEACHER);
        userRepository.save(user);

        session = new MockHttpSession();
        session.setAttribute("loggedInUser", user);
    }

    @Test
    void fullUserWorkflowThroughSystem() throws Exception {
        mockMvc.perform(post("/createGroup")
                        .session(session)
                        .param("groupName", "System Test Group")
                        .param("groupPassword", "password123")
                        .param("groupDescription", "A group for system testing"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/homepage-t"));

        Group createdGroup = groupRepository.findAll().stream()
                .filter(g -> g.getGroupName().equals("System Test Group"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Group was not created"));

        assertThat(createdGroup.getGroupName()).isEqualTo("System Test Group");

        mockMvc.perform(post("/quiz/create")
                        .session(session)
                        .param("quizName", "System Test Quiz")
                        .param("quizDescription", "A quiz for testing")
                        .param("groupId", String.valueOf(createdGroup.getGroupId()))
                        .param("visibility", "PRIVATE")) // Sichtbarkeit als Beispiel
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/grouppage-t/" + createdGroup.getGroupId()));

        Quiz createdQuiz = quizRepository.findAll().stream()
                .filter(q -> q.getQuizName().equals("System Test Quiz"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Quiz was not created"));

        assertThat(createdQuiz.getQuizName()).isEqualTo("System Test Quiz");
        assertThat(createdQuiz.getGroup().getGroupId()).isEqualTo(createdGroup.getGroupId());
    }
}
