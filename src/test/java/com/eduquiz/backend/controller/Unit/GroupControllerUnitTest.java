package com.eduquiz.backend.controller.Unit;

import com.eduquiz.backend.controller.GroupController;
import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.GroupStatistic;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.GroupStatisticRepository;
import com.eduquiz.backend.repository.QuizRepository;
import com.eduquiz.backend.repository.QuizResultRepository;
import com.eduquiz.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    @MockBean
    private QuizResultRepository quizResultRepository;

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

    @Test
    void testTeacherCanOpenEditGroupName() throws Exception {
        User user = new User();
        user.setRole(User.Role.TEACHER);

        Group group = new Group();
        group.setGroupId(2);
        group.setGroupName("Old Name");

        when(groupRepository.findById(2)).thenReturn(Optional.of(group));

        mockMvc.perform(get("/grouppage-t/2/edit-name").sessionAttr("loggedInUser", user))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/editGroupName"))
                .andExpect(model().attribute("group", group));
    }

    @Test
    void testTeacherCanSaveGroupName() throws Exception {
        User user = new User();
        user.setRole(User.Role.TEACHER);

        Group group = new Group();
        group.setGroupId(2);
        group.setGroupName("Old Name");

        when(groupRepository.findById(2)).thenReturn(Optional.of(group));

        mockMvc.perform(post("/grouppage-t/2/edit-name")
                        .sessionAttr("loggedInUser", user)
                        .param("groupName", "New Name"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/grouppage-t/2"));

        verify(groupRepository).save(group);
        assertEquals("New Name", group.getGroupName());
    }

    @Test
    void testEmptyGroupNameIsRejectedAndNotSaved() throws Exception {
        User user = new User();
        user.setRole(User.Role.TEACHER);

        Group group = new Group();
        group.setGroupId(2);
        group.setGroupName("Old Name");

        when(groupRepository.findById(2)).thenReturn(Optional.of(group));

        mockMvc.perform(post("/grouppage-t/2/edit-name")
                        .sessionAttr("loggedInUser", user)
                        .param("groupName", "   "))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/editGroupName"))
                .andExpect(model().attributeExists("error"));

        verify(groupRepository, never()).save(any(Group.class));
    }

    @Test
    void testTeacherCanOpenEditGroupInfo() throws Exception {
        User user = new User();
        user.setRole(User.Role.TEACHER);

        Group group = new Group();
        group.setGroupId(2);
        group.setGroupDescription("Description");
        group.setGroupPassword("password");
        group.setGroupNumber(123);

        when(groupRepository.findById(2)).thenReturn(Optional.of(group));

        mockMvc.perform(get("/grouppage-t/2/edit-info").sessionAttr("loggedInUser", user))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/editGroupInfo"))
                .andExpect(model().attribute("group", group));
    }

    @Test
    void testTeacherCanSaveGroupInfo() throws Exception {
        User user = new User();
        user.setRole(User.Role.TEACHER);

        Group group = new Group();
        group.setGroupId(2);
        group.setGroupDescription("Old Description");
        group.setGroupPassword("old");
        group.setGroupNumber(123);

        when(groupRepository.findById(2)).thenReturn(Optional.of(group));

        mockMvc.perform(post("/grouppage-t/2/edit-info")
                        .sessionAttr("loggedInUser", user)
                        .param("groupDescription", "New Description")
                        .param("groupNumber", "456")
                        .param("groupPassword", "newPassword"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/grouppage-t/2"));

        verify(groupRepository).save(group);
        assertEquals("New Description", group.getGroupDescription());
        assertEquals(456, group.getGroupNumber());
        assertEquals("newPassword", group.getGroupPassword());
    }

    @Test
    void testEmptyGroupInfoFieldsAreRejectedAndNotSaved() throws Exception {
        User user = new User();
        user.setRole(User.Role.TEACHER);

        Group group = new Group();
        group.setGroupId(2);
        group.setGroupDescription("Old Description");
        group.setGroupPassword("old");
        group.setGroupNumber(123);

        when(groupRepository.findById(2)).thenReturn(Optional.of(group));

        mockMvc.perform(post("/grouppage-t/2/edit-info")
                        .sessionAttr("loggedInUser", user)
                        .param("groupDescription", "")
                        .param("groupNumber", "456")
                        .param("groupPassword", "newPassword"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/editGroupInfo"))
                .andExpect(model().attributeExists("error"));

        verify(groupRepository, never()).save(any(Group.class));
    }

    @Test
    void testInvalidGroupNumberIsRejectedAndNotSaved() throws Exception {
        User user = new User();
        user.setRole(User.Role.TEACHER);

        Group group = new Group();
        group.setGroupId(2);
        group.setGroupDescription("Old Description");
        group.setGroupPassword("old");
        group.setGroupNumber(123);

        when(groupRepository.findById(2)).thenReturn(Optional.of(group));

        mockMvc.perform(post("/grouppage-t/2/edit-info")
                        .sessionAttr("loggedInUser", user)
                        .param("groupDescription", "New Description")
                        .param("groupNumber", "abc")
                        .param("groupPassword", "newPassword"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/editGroupInfo"))
                .andExpect(model().attributeExists("error"));

        verify(groupRepository, never()).save(any(Group.class));
    }


    @Test
    void testDeleteGroupAsTeacher() throws Exception {
        User teacher = new User();
        teacher.setUserId(1);
        teacher.setRole(User.Role.TEACHER);

        Group group = new Group();
        group.setGroupId(2);
        group.getParticipants().add(teacher);
        teacher.getGroups().add(group);

        when(groupRepository.existsById(2)).thenReturn(true);
        when(userRepository.existsByUserIdAndGroups_GroupId(1, 2)).thenReturn(true);

        mockMvc.perform(post("/groups/2/delete").sessionAttr("loggedInUser", teacher))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/homepage-t"));

        verify(quizResultRepository).deleteSelectedAnswersByQuizGroupId(2);
        verify(quizResultRepository).deleteByQuizGroupId(2);
        verify(groupRepository).deleteQuizAnswersByGroupId(2);
        verify(groupRepository).deleteQuizQuestionsByGroupId(2);
        verify(groupRepository).deleteQuizzesByGroupId(2);
        verify(groupRepository).deletePostQuizStatisticsByGroupId(2);
        verify(groupRepository).deleteGroupStatisticsByGroupId(2);
        verify(groupRepository).deleteGroupAssignments(2);
        verify(groupRepository).deleteGroupById(2);
    }

    @Test
    void testDeleteGroupAsStudentIsRejected() throws Exception {
        User student = new User();
        student.setUserId(1);
        student.setRole(User.Role.STUDENT);

        mockMvc.perform(post("/groups/2/delete").sessionAttr("loggedInUser", student))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/?error=unauthorizedRole"));

        verify(groupRepository, never()).deleteGroupById(anyInt());
    }

}
