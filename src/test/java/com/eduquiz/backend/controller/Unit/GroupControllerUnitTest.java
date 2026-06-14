package com.eduquiz.backend.controller.Unit;

import com.eduquiz.backend.controller.GroupController;
import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.GroupStatistic;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.GroupStatisticRepository;
import com.eduquiz.backend.repository.QuizRepository;
import com.eduquiz.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.*;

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

        verify(groupRepository).save(any(Group.class));
        verify(groupStatisticRepository).save(any(GroupStatistic.class));
    }

    @Test
    void testShowGroupDetails() throws Exception {
        User user = new User();
        user.setRole(User.Role.TEACHER);

        Group group = new Group();
        group.setGroupId(2);

        when(groupRepository.findById(2)).thenReturn(Optional.of(group));

        mockMvc.perform(get("/grouppage-t/2").sessionAttr("loggedInUser", user))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/grouppage-t"));

        verify(quizRepository).findByGroup_GroupId(2);
    }

}
