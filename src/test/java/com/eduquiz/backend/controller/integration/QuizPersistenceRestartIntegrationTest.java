package com.eduquiz.backend.controller.integration;

import com.eduquiz.backend.entity.Group;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.entity.QuizAnswer;
import com.eduquiz.backend.entity.QuizQuestion;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.GroupRepository;
import com.eduquiz.backend.repository.QuizAnswerRepository;
import com.eduquiz.backend.repository.QuizQuestionRepository;
import com.eduquiz.backend.repository.QuizRepository;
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

import static org.assertj.core.api.Assertions.assertThat;

class QuizPersistenceRestartIntegrationTest {

    @TempDir
    Path tempDirectory;

    @Test
    void quizDataRemainsAvailableAfterApplicationRestart() {
        String databaseUrl = "jdbc:h2:file:"
                + tempDirectory.resolve("quiz-persistence").toAbsolutePath().toString().replace('\\', '/')
                + ";DB_CLOSE_ON_EXIT=FALSE";

        int teacherId;
        int groupId;
        int quizId;
        int questionId;
        int correctAnswerId;
        int wrongAnswerId;

        try (ConfigurableApplicationContext firstStart = startApplication(databaseUrl)) {
            assertTemporaryDatabaseIsUsed(firstStart, databaseUrl);

            UserRepository userRepository = firstStart.getBean(UserRepository.class);
            GroupRepository groupRepository = firstStart.getBean(GroupRepository.class);
            QuizRepository quizRepository = firstStart.getBean(QuizRepository.class);
            QuizQuestionRepository questionRepository = firstStart.getBean(QuizQuestionRepository.class);
            QuizAnswerRepository answerRepository = firstStart.getBean(QuizAnswerRepository.class);

            Group group = new Group();
            group.setGroupName("Persistente Gruppe");
            group.setGroupNumber(4711);
            group.setGroupPassword("geheim");
            group.setGroupDescription("Gruppe fuer gespeicherte Tests");
            group.setGroupStatistics(new ArrayList<>());
            group.setQuizzes(new ArrayList<>());
            group = groupRepository.saveAndFlush(group);

            User teacher = new User();
            teacher.setName("persistence-teacher");
            teacher.setPassword("password");
            teacher.setRole(User.Role.TEACHER);
            teacher = userRepository.saveAndFlush(teacher);
            teacher.getGroups().add(group);
            teacher = userRepository.saveAndFlush(teacher);

            Quiz quiz = new Quiz();
            quiz.setQuizName("Persistenter Test");
            quiz.setQuizDescription("Bleibt nach einem Neustart erhalten");
            quiz.setVisibility(Quiz.Visibility.PRIVATE);
            quiz.setGroup(group);
            quiz.setQuizQuestions(new ArrayList<>());
            quiz = quizRepository.saveAndFlush(quiz);

            QuizQuestion question = new QuizQuestion();
            question.setQuestionText("Welche Antwort bleibt gespeichert?");
            question.setQuiz(quiz);
            question.setQuizAnswers(new ArrayList<>());
            question = questionRepository.saveAndFlush(question);

            QuizAnswer correctAnswer = new QuizAnswer();
            correctAnswer.setAnswerText("Diese Antwort");
            correctAnswer.setCorrect(true);
            correctAnswer.setQuizQuestion(question);
            correctAnswer = answerRepository.saveAndFlush(correctAnswer);

            QuizAnswer wrongAnswer = new QuizAnswer();
            wrongAnswer.setAnswerText("Keine Antwort");
            wrongAnswer.setCorrect(false);
            wrongAnswer.setQuizQuestion(question);
            wrongAnswer = answerRepository.saveAndFlush(wrongAnswer);

            teacherId = teacher.getUserId();
            groupId = group.getGroupId();
            quizId = quiz.getQuizId();
            questionId = question.getQuizQuestionId();
            correctAnswerId = correctAnswer.getQuizAnswerId();
            wrongAnswerId = wrongAnswer.getQuizAnswerId();
        }

        try (ConfigurableApplicationContext secondStart = startApplication(databaseUrl)) {
            assertTemporaryDatabaseIsUsed(secondStart, databaseUrl);

            UserRepository userRepository = secondStart.getBean(UserRepository.class);
            GroupRepository groupRepository = secondStart.getBean(GroupRepository.class);
            QuizRepository quizRepository = secondStart.getBean(QuizRepository.class);
            QuizQuestionRepository questionRepository = secondStart.getBean(QuizQuestionRepository.class);
            QuizAnswerRepository answerRepository = secondStart.getBean(QuizAnswerRepository.class);

            User teacher = userRepository.findByIdWithGroups(teacherId).orElseThrow();
            Group group = groupRepository.findById(groupId).orElseThrow();
            Quiz quiz = quizRepository.findById(quizId).orElseThrow();
            QuizQuestion question = questionRepository.findById(questionId).orElseThrow();
            QuizAnswer correctAnswer = answerRepository.findById(correctAnswerId).orElseThrow();
            QuizAnswer wrongAnswer = answerRepository.findById(wrongAnswerId).orElseThrow();

            assertThat(teacher.getName()).isEqualTo("persistence-teacher");
            assertThat(teacher.getRole()).isEqualTo(User.Role.TEACHER);
            assertThat(teacher.getGroups()).extracting(Group::getGroupId).contains(groupId);

            assertThat(group.getGroupName()).isEqualTo("Persistente Gruppe");
            assertThat(quiz.getQuizName()).isEqualTo("Persistenter Test");
            assertThat(quiz.getQuizDescription()).isEqualTo("Bleibt nach einem Neustart erhalten");
            assertThat(quiz.getVisibility()).isEqualTo(Quiz.Visibility.PRIVATE);
            assertThat(quiz.getGroup().getGroupId()).isEqualTo(groupId);

            assertThat(question.getQuestionText()).isEqualTo("Welche Antwort bleibt gespeichert?");
            assertThat(question.getQuiz().getQuizId()).isEqualTo(quizId);
            assertThat(correctAnswer.getAnswerText()).isEqualTo("Diese Antwort");
            assertThat(correctAnswer.isCorrect()).isTrue();
            assertThat(wrongAnswer.getAnswerText()).isEqualTo("Keine Antwort");
            assertThat(wrongAnswer.isCorrect()).isFalse();
        }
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
