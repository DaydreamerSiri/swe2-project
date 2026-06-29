package com.eduquiz.backend.controller.integration;

import com.eduquiz.backend.entity.*;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.QuizRepository;
import com.eduquiz.backend.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class GroupControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void testShowAllGroups() throws Exception {
        User user = new User();
        user.setUserId(1);
        user.setRole(User.Role.TEACHER);
        userRepository.save(user);

        Group group = new Group();
        group.setGroupName("Test Group");
        group.setGroupDescription("Description");
        group.getParticipants().add(user);
        groupRepository.save(group);

        // MockHttpSession
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("loggedInUser", user);

        mockMvc.perform(get("/homepage-t").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/homepage-t"))
                .andExpect(model().attributeExists("groups"));
    }

    @Test
    void testCreateGroup() throws Exception {
        Group group = new Group();
        group.setGroupName("Test Group");
        group.setGroupDescription("Description");
        group = groupRepository.save(group); // Gruppe speichern

        User user = new User();
        user.setRole(User.Role.TEACHER);
        user.getGroups().add(group); // Benutzer der Gruppe hinzufügen

        Quiz quiz = new Quiz();
        quiz.setQuizName("Dummy Quiz");
        quiz.setQuizDescription("This is a dummy quiz");
        quiz.setGroup(group); // Gruppe zuweisen
        quiz = quizRepository.save(quiz); // Quiz speichern

        QuizResult quizResult = new QuizResult();
        quizResult.setScore(33);
        quizResult.setUser(user); // Beziehung setzen
        quizResult.setQuiz(quiz); // Gespeichertes Quiz zuweisen
        user.getQuizResults().add(quizResult);

        user = userRepository.save(user);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("loggedInUser", user);

        mockMvc.perform(post("/createGroup")
                        .session(session)
                        .param("groupName", "Integration Group")
                        .param("groupPassword", "password")
                        .param("groupDescription", "description"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/homepage-t"));

        Group createdGroup = groupRepository.findAll().stream()
                .filter(g -> g.getGroupName().equals("Integration Group"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Group was not created"));

        assertThat(createdGroup.getGroupName()).isEqualTo("Integration Group");
        assertThat(createdGroup.getParticipants()).contains(user);
    }

    @Test
    void testDeleteGroupRemovesGroupAndUserAssignments() throws Exception {
        Group group = new Group();
        group.setGroupName("Delete Group");
        group.setGroupDescription("Description");
        group.setGroupPassword("password");
        group.setGroupNumber(123);
        group = groupRepository.save(group);

        User teacher = new User();
        teacher.setRole(User.Role.TEACHER);
        teacher.getGroups().add(group);

        User student = new User();
        student.setRole(User.Role.STUDENT);
        student.getGroups().add(group);

        teacher = userRepository.save(teacher);
        student = userRepository.save(student);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("loggedInUser", teacher);

        mockMvc.perform(post("/groups/" + group.getGroupId() + "/delete").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/homepage-t"));

        entityManager.flush();
        entityManager.clear();

        assertThat(groupRepository.findById(group.getGroupId())).isEmpty();
        assertThat(userRepository.findByIdWithGroups(teacher.getUserId()).orElseThrow().getGroups()).isEmpty();
        assertThat(userRepository.findByIdWithGroups(student.getUserId()).orElseThrow().getGroups()).isEmpty();
    }

    @Test
    void testStudentCannotDeleteGroup() throws Exception {
        Group group = new Group();
        group.setGroupName("Protected Group");
        group.setGroupDescription("Description");
        group = groupRepository.save(group);

        User student = new User();
        student.setRole(User.Role.STUDENT);
        student.getGroups().add(group);
        student = userRepository.save(student);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("loggedInUser", student);

        mockMvc.perform(post("/groups/" + group.getGroupId() + "/delete").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/?error=unauthorizedRole"));

        assertThat(groupRepository.findById(group.getGroupId())).isPresent();
    }


}
