package com.eduquiz.backend.controller.Unit;

import com.eduquiz.backend.controller.StudentController;
import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentController.class)
class StudentControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GroupRepository groupRepository;

    @MockBean
    private UserRepository userRepository;

    @Test
    void studentCanLeaveGroupAndIsNoLongerMember() throws Exception {
        Group group = new Group();
        group.setGroupId(5);

        User student = new User();
        student.setUserId(1);
        student.setRole(User.Role.STUDENT);
        student.getGroups().add(group);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("loggedInUser", student);

        when(userRepository.findByIdWithGroups(1)).thenReturn(Optional.of(student));

        mockMvc.perform(post("/groups/5/leave").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/homepage-s"));

        assertTrue(student.getGroups().isEmpty());
        verify(userRepository).save(student);
    }

    @Test
    void teacherCannotUseStudentLeaveGroupEndpoint() throws Exception {
        User teacher = new User();
        teacher.setUserId(1);
        teacher.setRole(User.Role.TEACHER);

        mockMvc.perform(post("/groups/5/leave").sessionAttr("loggedInUser", teacher))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/?error=unauthorized"));

        verify(userRepository, never()).save(any(User.class));
    }
}
