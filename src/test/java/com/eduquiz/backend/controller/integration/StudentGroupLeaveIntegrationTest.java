package com.eduquiz.backend.controller.integration;

import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudentGroupLeaveIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void studentLeavesGroupAndNoLongerSeesItOnHomepage() throws Exception {
        Group group = new Group();
        group.setGroupName("Old Topic");
        group.setGroupDescription("No longer relevant");
        group.setGroupNumber(321);
        group.setGroupPassword("secret");
        group = groupRepository.save(group);

        User student = new User();
        student.setName("leave-test-student");
        student.setPassword("password");
        student.setRole(User.Role.STUDENT);
        student.getGroups().add(group);
        student = userRepository.save(student);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("loggedInUser", student);

        mockMvc.perform(post("/groups/{id}/leave", group.getGroupId()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/homepage-s"));

        entityManager.flush();
        entityManager.clear();

        User reloadedStudent = userRepository.findByIdWithGroups(student.getUserId()).orElseThrow();
        assertThat(reloadedStudent.getGroups()).isEmpty();

        mockMvc.perform(get("/homepage-s").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/homepage-s"))
                .andExpect(model().attribute("groups", empty()));

        List<Group> groups = groupRepository.findAll();
        assertThat(groups).extracting(Group::getGroupId).contains(group.getGroupId());
    }
}
