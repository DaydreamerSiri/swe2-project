package com.eduquiz.backend.controller.integration;

import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.GroupStatistic;
import com.eduquiz.backend.entity.PostQuizStatistic;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.entity.QuizResult;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.GroupStatisticRepository;
import com.eduquiz.backend.repository.PostQuizStatisticRepository;
import com.eduquiz.backend.repository.QuizRepository;
import com.eduquiz.backend.repository.QuizResultRepository;
import com.eduquiz.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import javax.sql.DataSource;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class QuizResultPersistenceRestartIntegrationTest {

    @TempDir
    Path tempDirectory;

    @Test
    void studentAndTeacherResultsRemainAvailableAfterApplicationRestart() {
        String databaseUrl = "jdbc:h2:file:"
                + tempDirectory.resolve("result-persistence").toAbsolutePath().toString().replace('\\', '/')
                + ";DB_CLOSE_ON_EXIT=FALSE";

        int quizId;
        int studentId;
        int teacherId;

        try (ConfigurableApplicationContext firstStart = startApplication(databaseUrl)) {
            assertTemporaryDatabaseIsUsed(firstStart, databaseUrl);

            GroupRepository groupRepository = firstStart.getBean(GroupRepository.class);
            UserRepository userRepository = firstStart.getBean(UserRepository.class);
            QuizRepository quizRepository = firstStart.getBean(QuizRepository.class);
            GroupStatisticRepository groupStatisticRepository =
                    firstStart.getBean(GroupStatisticRepository.class);
            PostQuizStatisticRepository postQuizStatisticRepository =
                    firstStart.getBean(PostQuizStatisticRepository.class);
            QuizResultRepository quizResultRepository =
                    firstStart.getBean(QuizResultRepository.class);

            Group group = new Group();
            group.setGroupName("Ergebnisgruppe");
            group.setGroupNumber(815);
            group.setGroupPassword("passwort");
            group.setGroupDescription("Gruppe fuer persistente Ergebnisse");
            group.setGroupStatistics(new ArrayList<>());
            group.setQuizzes(new ArrayList<>());
            group = groupRepository.saveAndFlush(group);

            User student = createUser("result-student", User.Role.STUDENT);
            student = userRepository.saveAndFlush(student);

            User teacher = createUser("result-teacher", User.Role.TEACHER);
            teacher = userRepository.saveAndFlush(teacher);

            Quiz quiz = new Quiz();
            quiz.setQuizName("Ergebnistest");
            quiz.setQuizDescription("Test fuer gespeicherte Ergebnisse");
            quiz.setVisibility(Quiz.Visibility.PUBLIC);
            quiz.setGroup(group);
            quiz.setQuizQuestions(new ArrayList<>());
            quiz = quizRepository.saveAndFlush(quiz);

            GroupStatistic groupStatistic = new GroupStatistic();
            groupStatistic.setGroup(group);
            groupStatistic.setPostQuizStatistics(new ArrayList<>());
            groupStatistic = groupStatisticRepository.saveAndFlush(groupStatistic);

            PostQuizStatistic postQuizStatistic = new PostQuizStatistic();
            postQuizStatistic.setGroupStatistic(groupStatistic);
            postQuizStatistic.setQuizResults(new ArrayList<>());
            postQuizStatistic = postQuizStatisticRepository.saveAndFlush(postQuizStatistic);

            QuizResult studentResult = createResult(student, quiz, postQuizStatistic, 8, List.of(11, 12));
            QuizResult teacherResult = createResult(teacher, quiz, postQuizStatistic, 10, List.of(21));
            quizResultRepository.saveAndFlush(studentResult);
            quizResultRepository.saveAndFlush(teacherResult);

            quizId = quiz.getQuizId();
            studentId = student.getUserId();
            teacherId = teacher.getUserId();
        }

        try (ConfigurableApplicationContext secondStart = startApplication(databaseUrl)) {
            assertTemporaryDatabaseIsUsed(secondStart, databaseUrl);

            QuizResultRepository quizResultRepository =
                    secondStart.getBean(QuizResultRepository.class);

            QuizResult studentResult = quizResultRepository
                    .findByQuizIdAndUserId(quizId, studentId)
                    .orElseThrow();
            QuizResult teacherResult = quizResultRepository
                    .findByQuizIdAndUserId(quizId, teacherId)
                    .orElseThrow();

            assertResult(studentResult, "result-student", User.Role.STUDENT, 8, quizId, List.of(11, 12));
            assertResult(teacherResult, "result-teacher", User.Role.TEACHER, 10, quizId, List.of(21));
            assertThat(quizResultRepository.findAll()).hasSize(2);
        }
    }

    private User createUser(String name, User.Role role) {
        User user = new User();
        user.setName(name);
        user.setPassword("password");
        user.setRole(role);
        user.getPersonalStatistic().setQuizResults(new ArrayList<>());
        return user;
    }

    private QuizResult createResult(
            User user,
            Quiz quiz,
            PostQuizStatistic postQuizStatistic,
            int score,
            List<Integer> selectedAnswerIds
    ) {
        QuizResult result = new QuizResult();
        result.setUser(user);
        result.setQuiz(quiz);
        result.setPersonalStatistic(user.getPersonalStatistic());
        result.setPostQuizStatistic(postQuizStatistic);
        result.setScore(score);
        result.setSelectedAnswerIds(selectedAnswerIds);
        return result;
    }

    private void assertResult(
            QuizResult result,
            String expectedUserName,
            User.Role expectedRole,
            int expectedScore,
            int expectedQuizId,
            List<Integer> expectedSelectedAnswerIds
    ) {
        assertThat(result.getScore()).isEqualTo(expectedScore);
        assertThat(result.getSelectedAnswerIds()).containsExactlyElementsOf(expectedSelectedAnswerIds);
        assertThat(result.getUser().getName()).isEqualTo(expectedUserName);
        assertThat(result.getUser().getRole()).isEqualTo(expectedRole);
        assertThat(result.getQuiz().getQuizId()).isEqualTo(expectedQuizId);
        assertThat(result.getQuiz().getQuizName()).isEqualTo("Ergebnistest");
        assertThat(result.getPersonalStatistic().getPersonalStatisticId()).isPositive();
        assertThat(result.getPostQuizStatistic().getPostQuizStatisticId()).isPositive();
    }

    private ConfigurableApplicationContext startApplication(String databaseUrl) {
        return new SpringApplicationBuilder(PersistenceTestApplication.class)
                .web(WebApplicationType.NONE)
                .run(
                        "--spring.datasource.url=" + databaseUrl,
                        "--spring.datasource.driver-class-name=org.h2.Driver",
                        "--spring.datasource.username=sa",
                        "--spring.datasource.password=",
                        "--spring.jpa.hibernate.ddl-auto=update",
                        "--spring.jpa.open-in-view=false",
                        "--spring.h2.console.enabled=false"
                );
    }

    private void assertTemporaryDatabaseIsUsed(
            ConfigurableApplicationContext applicationContext,
            String expectedDatabaseUrl
    ) {
        DataSource dataSource = applicationContext.getBean(DataSource.class);
        String expectedDatabasePath = expectedDatabaseUrl.substring(0, expectedDatabaseUrl.indexOf(';'));

        assertThat(dataSource).extracting(source -> {
            try (var connection = source.getConnection()) {
                return connection.getMetaData().getURL();
            } catch (Exception exception) {
                throw new AssertionError("Datenbank-URL konnte nicht geprueft werden", exception);
            }
        }).isEqualTo(expectedDatabasePath);
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @EntityScan("com.eduquiz.backend.entity")
    @EnableJpaRepositories("com.eduquiz.backend.repository")
    static class PersistenceTestApplication {
    }
}
