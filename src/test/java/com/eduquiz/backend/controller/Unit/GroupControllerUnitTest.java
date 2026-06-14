package com.eduquiz.backend.controller.Unit;

import com.eduquiz.backend.controller.GroupController;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.filter.SessionFilter;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.GroupStatisticRepository;
import com.eduquiz.backend.repository.QuizRepository;
import com.eduquiz.backend.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.servlet.http.HttpSession;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.Optional;

@WebMvcTest(GroupController.class)
class GroupControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GroupRepository groupRepository;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private QuizRepository quizRepository;

    @MockBean
    private GroupStatisticRepository groupStatisticRepository;

    @Mock
    private HttpSession session;

    @Mock
    private SessionFilter sessionFilter;

    @BeforeEach
    void setUp() throws ServletException, IOException {
        MockitoAnnotations.openMocks(this);

        // SessionFilter mock
        doAnswer(invocation -> {
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(sessionFilter).doFilter(any(), any(), any());
    }


    @Test
    void testShowAllGroupsUnauthorized() throws Exception {
        mockMvc.perform(get("/homepage-t"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/?error=unauthorized"));
    }

    @Test
    void testShowAllGroupsAuthorized() throws Exception {
        User user = new User();
        user.setUserId(1);
        user.setRole(User.Role.TEACHER);

        when(userRepository.findByIdWithGroups(1)).thenReturn(Optional.of(user));

        mockMvc.perform(get("/homepage-t").sessionAttr("loggedInUser", user))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/homepage-t"))
                .andExpect(model().attributeExists("groups"));
    }

        @Test
    void testCreateGroupUnauthorized() throws Exception {
        mockMvc.perform(post("/createGroup")
                        .param("groupName", "Test Group")
                        .param("groupPassword", "password")
                        .param("groupDescription", "description"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/?error=unauthorized"));
    }

    @Test
    void testCreateGroupAuthorized() throws Exception {
        User user = new User();
        user.setUserId(1);
        user.setRole(User.Role.TEACHER);

        MockHttpSession mockSession = new MockHttpSession();
        mockSession.setAttribute("loggedInUser", user);

        when(userRepository.findByIdWithGroups(1)).thenReturn(Optional.of(user));

        mockMvc.perform(post("/createGroup")
                        .session(mockSession) // Simulierte Session verwenden
                        .param("groupName", "Test Group")
                        .param("groupPassword", "password")
                        .param("groupDescription", "description"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/homepage-t"));
    }

}
