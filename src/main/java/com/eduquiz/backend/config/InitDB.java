package com.eduquiz.backend.config;

import com.eduquiz.backend.entity.*;
import com.eduquiz.backend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.eduquiz.backend.entity.Quiz.Visibility.PUBLIC;
import static com.eduquiz.backend.entity.User.Role.STUDENT;
import static com.eduquiz.backend.entity.User.Role.TEACHER;

@Component
@Transactional
public class InitDB implements CommandLineRunner {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final QuizRepository quizRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizAnswerRepository quizAnswerRepository;
    private final GroupStatisticRepository groupStatisticRepository;
    private final PostQuizStatisticRepository postQuizStatisticRepository;
    private final QuizResultRepository quizResultRepository;

    public InitDB(GroupRepository groupRepository, UserRepository userRepository, QuizRepository quizRepository,
                  QuizQuestionRepository quizQuestionRepository, QuizAnswerRepository quizAnswerRepository,
                  GroupStatisticRepository groupStatisticRepository, PostQuizStatisticRepository postQuizStatisticRepository,
                  QuizResultRepository quizResultRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.quizRepository = quizRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.quizAnswerRepository = quizAnswerRepository;
        this.groupStatisticRepository = groupStatisticRepository;
        this.postQuizStatisticRepository = postQuizStatisticRepository;
        this.quizResultRepository = quizResultRepository;
    }

    @Override
    public void run(String... args) {
        // Avoid re-seeding on every restart.
        if (userRepository.count() > 0 || groupRepository.count() > 0) {
            return;
        }

        // Groups erstellen
        Group mathGroup = new Group();
        mathGroup.setGroupName("Mathematik-Gruppe");
        mathGroup.setGroupNumber(101);
        mathGroup.setGroupPassword("math123");
        mathGroup.setGroupDescription("Gruppe für Mathematik-Liebhaber");

        Group physicsGroup = new Group();
        physicsGroup.setGroupName("Physik-Gruppe");
        physicsGroup.setGroupNumber(102);
        physicsGroup.setGroupPassword("phys123");
        physicsGroup.setGroupDescription("Gruppe für Physik-Enthusiasten");

        Group csGroup = new Group();
        csGroup.setGroupName("Informatik-Gruppe");
        csGroup.setGroupNumber(103);
        csGroup.setGroupPassword("info123");
        csGroup.setGroupDescription("Gruppe für Informatik-Interessierte");

        groupRepository.saveAll(List.of(mathGroup, physicsGroup, csGroup));

        // Users mit PersonalStatistic erstellen
        User user1 = new User();
        user1.setName("Max Mustermann");
        user1.setPassword("pass123");
        user1.setRole(STUDENT);
        user1.setGroups(List.of(mathGroup));

        User user2 = new User();
        user2.setName("Anna Müller");
        user2.setPassword("pass456");
        user2.setRole(TEACHER);
        user2.setGroups(List.of(physicsGroup));

        User user3 = new User();
        user3.setName("Lisa Schmidt");
        user3.setPassword("pass789");
        user3.setRole(STUDENT);
        user3.setGroups(List.of(physicsGroup));

        User user4 = new User();
        user4.setName("Tom Becker");
        user4.setPassword("pass111");
        user4.setRole(TEACHER);
        user4.setGroups(List.of(csGroup));

        User user5 = new User();
        user5.setName("Sophie Krause");
        user5.setPassword("pass222");
        user5.setRole(STUDENT);
        user5.setGroups(List.of(csGroup));

        User admin = new User();
        admin.setName("ad");
        admin.setPassword("ad");
        admin.setRole(TEACHER);
        admin.setGroups(groupRepository.findAll());

        User adminStud = new User();
        adminStud.setName("ads");
        adminStud.setPassword("ads");
        adminStud.setRole(STUDENT);
        adminStud.setGroups(groupRepository.findAll());

        userRepository.saveAll(List.of(user1, user2, user3, user4, user5, admin, adminStud));

        // GroupStatistic erstellen
        GroupStatistic stat1 = new GroupStatistic();
        stat1.setGroup(mathGroup);

        GroupStatistic stat2 = new GroupStatistic();
        stat2.setGroup(physicsGroup);

        GroupStatistic stat3 = new GroupStatistic();
        stat3.setGroup(csGroup);

        groupStatisticRepository.saveAll(List.of(stat1, stat2, stat3));

        // Quiz erstellen
        Quiz quiz1 = new Quiz();
        quiz1.setQuizName("Mathematik Grundlagen");
        quiz1.setQuizDescription("Ein einfaches Mathe-Quiz");
        quiz1.setVisibility(PUBLIC);
        quiz1.setGroup(mathGroup);

        Quiz quiz2 = new Quiz();
        quiz2.setQuizName("Physik Basics");
        quiz2.setQuizDescription("Ein grundlegendes Physik-Quiz");
        quiz2.setVisibility(PUBLIC);
        quiz2.setGroup(physicsGroup);

        Quiz quiz3 = new Quiz();
        quiz3.setQuizName("Informatik Basics");
        quiz3.setQuizDescription("Ein grundlegendes Informatik-Quiz");
        quiz3.setVisibility(PUBLIC);
        quiz3.setGroup(csGroup);

        quizRepository.saveAll(List.of(quiz1, quiz2, quiz3));

        QuizQuestion mathQuestion1 = new QuizQuestion();
        mathQuestion1.setQuestionText("Was ist 5 * 5?");
        mathQuestion1.setQuiz(quiz1);

        QuizQuestion mathQuestion2 = new QuizQuestion();
        mathQuestion2.setQuestionText("Wie lautet der Satz des Pythagoras?");
        mathQuestion2.setQuiz(quiz1);

        quizQuestionRepository.saveAll(List.of(mathQuestion1, mathQuestion2));

        QuizAnswer mathAnswer1a = new QuizAnswer();
        mathAnswer1a.setAnswerText("25");
        mathAnswer1a.setCorrect(true);
        mathAnswer1a.setQuizQuestion(mathQuestion1);

        QuizAnswer mathAnswer1b = new QuizAnswer();
        mathAnswer1b.setAnswerText("20");
        mathAnswer1b.setCorrect(false);
        mathAnswer1b.setQuizQuestion(mathQuestion1);

        QuizAnswer mathAnswer2a = new QuizAnswer();
        mathAnswer2a.setAnswerText("a² + b² = c²");
        mathAnswer2a.setCorrect(true);
        mathAnswer2a.setQuizQuestion(mathQuestion2);

        QuizAnswer mathAnswer2b = new QuizAnswer();
        mathAnswer2b.setAnswerText("a² + c² = b²");
        mathAnswer2b.setCorrect(false);
        mathAnswer2b.setQuizQuestion(mathQuestion2);

        quizAnswerRepository.saveAll(List.of(mathAnswer1a, mathAnswer1b, mathAnswer2a, mathAnswer2b));

        QuizQuestion physicsQuestion1 = new QuizQuestion();
        physicsQuestion1.setQuestionText("Was ist die Einheit der Kraft?");
        physicsQuestion1.setQuiz(quiz2);

        QuizQuestion physicsQuestion2 = new QuizQuestion();
        physicsQuestion2.setQuestionText("Wie lautet die Formel für die kinetische Energie?");
        physicsQuestion2.setQuiz(quiz2);

        quizQuestionRepository.saveAll(List.of(physicsQuestion1, physicsQuestion2));

        QuizAnswer physicsAnswer1a = new QuizAnswer();
        physicsAnswer1a.setAnswerText("Newton");
        physicsAnswer1a.setCorrect(true);
        physicsAnswer1a.setQuizQuestion(physicsQuestion1);

        QuizAnswer physicsAnswer1b = new QuizAnswer();
        physicsAnswer1b.setAnswerText("Joule");
        physicsAnswer1b.setCorrect(false);
        physicsAnswer1b.setQuizQuestion(physicsQuestion1);

        QuizAnswer physicsAnswer2a = new QuizAnswer();
        physicsAnswer2a.setAnswerText("1/2 * m * v²");
        physicsAnswer2a.setCorrect(true);
        physicsAnswer2a.setQuizQuestion(physicsQuestion2);

        QuizAnswer physicsAnswer2b = new QuizAnswer();
        physicsAnswer2b.setAnswerText("m * g * h");
        physicsAnswer2b.setCorrect(false);
        physicsAnswer2b.setQuizQuestion(physicsQuestion2);

        quizAnswerRepository.saveAll(List.of(physicsAnswer1a, physicsAnswer1b, physicsAnswer2a, physicsAnswer2b));

        QuizQuestion csQuestion1 = new QuizQuestion();
        csQuestion1.setQuestionText("Was ist der Hauptzweck einer Schleife in der Programmierung?");
        csQuestion1.setQuiz(quiz3);

        QuizQuestion csQuestion2 = new QuizQuestion();
        csQuestion2.setQuestionText("Was bedeutet 'OOP'?");
        csQuestion2.setQuiz(quiz3);

        quizQuestionRepository.saveAll(List.of(csQuestion1, csQuestion2));

        QuizAnswer csAnswer1a = new QuizAnswer();
        csAnswer1a.setAnswerText("Um wiederkehrende Aufgaben zu automatisieren.");
        csAnswer1a.setCorrect(true);
        csAnswer1a.setQuizQuestion(csQuestion1);

        QuizAnswer csAnswer1b = new QuizAnswer();
        csAnswer1b.setAnswerText("Um Speicher zu reservieren.");
        csAnswer1b.setCorrect(false);
        csAnswer1b.setQuizQuestion(csQuestion1);

        QuizAnswer csAnswer2a = new QuizAnswer();
        csAnswer2a.setAnswerText("Object-Oriented Programming");
        csAnswer2a.setCorrect(true);
        csAnswer2a.setQuizQuestion(csQuestion2);

        QuizAnswer csAnswer2b = new QuizAnswer();
        csAnswer2b.setAnswerText("Operational Output Processing");
        csAnswer2b.setCorrect(false);
        csAnswer2b.setQuizQuestion(csQuestion2);

        quizAnswerRepository.saveAll(List.of(csAnswer1a, csAnswer1b, csAnswer2a, csAnswer2b));

        QuizQuestion mathQuestion3 = new QuizQuestion();
        mathQuestion3.setQuestionText("Was ist die Ableitung von x²?");
        mathQuestion3.setQuiz(quiz1);

        QuizQuestion mathQuestion4 = new QuizQuestion();
        mathQuestion4.setQuestionText("Was ist die Fläche eines Kreises mit Radius r?");
        mathQuestion4.setQuiz(quiz1);

        quizQuestionRepository.saveAll(List.of(mathQuestion3, mathQuestion4));

        QuizAnswer mathAnswer3a = new QuizAnswer();
        mathAnswer3a.setAnswerText("2x");
        mathAnswer3a.setCorrect(true);
        mathAnswer3a.setQuizQuestion(mathQuestion3);

        QuizAnswer mathAnswer3b = new QuizAnswer();
        mathAnswer3b.setAnswerText("x");
        mathAnswer3b.setCorrect(false);
        mathAnswer3b.setQuizQuestion(mathQuestion3);

        QuizAnswer mathAnswer4a = new QuizAnswer();
        mathAnswer4a.setAnswerText("πr²");
        mathAnswer4a.setCorrect(true);
        mathAnswer4a.setQuizQuestion(mathQuestion4);

        QuizAnswer mathAnswer4b = new QuizAnswer();
        mathAnswer4b.setAnswerText("2πr");
        mathAnswer4b.setCorrect(false);
        mathAnswer4b.setQuizQuestion(mathQuestion4);

        quizAnswerRepository.saveAll(List.of(mathAnswer3a, mathAnswer3b, mathAnswer4a, mathAnswer4b));

        QuizQuestion physicsQuestion3 = new QuizQuestion();
        physicsQuestion3.setQuestionText("Was ist die Lichtgeschwindigkeit im Vakuum?");
        physicsQuestion3.setQuiz(quiz2);

        QuizQuestion physicsQuestion4 = new QuizQuestion();
        physicsQuestion4.setQuestionText("Was beschreibt die Formel F = m * a?");
        physicsQuestion4.setQuiz(quiz2);

        quizQuestionRepository.saveAll(List.of(physicsQuestion3, physicsQuestion4));

        QuizAnswer physicsAnswer3a = new QuizAnswer();
        physicsAnswer3a.setAnswerText("299.792.458 m/s");
        physicsAnswer3a.setCorrect(true);
        physicsAnswer3a.setQuizQuestion(physicsQuestion3);

        QuizAnswer physicsAnswer3b = new QuizAnswer();
        physicsAnswer3b.setAnswerText("300.000.000 m/s");
        physicsAnswer3b.setCorrect(false);
        physicsAnswer3b.setQuizQuestion(physicsQuestion3);

        QuizAnswer physicsAnswer4a = new QuizAnswer();
        physicsAnswer4a.setAnswerText("Das zweite Newtonsche Gesetz");
        physicsAnswer4a.setCorrect(true);
        physicsAnswer4a.setQuizQuestion(physicsQuestion4);

        QuizAnswer physicsAnswer4b = new QuizAnswer();
        physicsAnswer4b.setAnswerText("Die Formel der Energie");
        physicsAnswer4b.setCorrect(false);
        physicsAnswer4b.setQuizQuestion(physicsQuestion4);

        quizAnswerRepository.saveAll(List.of(physicsAnswer3a, physicsAnswer3b, physicsAnswer4a, physicsAnswer4b));

        QuizQuestion csQuestion3 = new QuizQuestion();
        csQuestion3.setQuestionText("Was bedeutet 'HTML'?");
        csQuestion3.setQuiz(quiz3);

        QuizQuestion csQuestion4 = new QuizQuestion();
        csQuestion4.setQuestionText("Was ist ein Array?");
        csQuestion4.setQuiz(quiz3);

        quizQuestionRepository.saveAll(List.of(csQuestion3, csQuestion4));

        QuizAnswer csAnswer3a = new QuizAnswer();
        csAnswer3a.setAnswerText("HyperText Markup Language");
        csAnswer3a.setCorrect(true);
        csAnswer3a.setQuizQuestion(csQuestion3);

        QuizAnswer csAnswer3b = new QuizAnswer();
        csAnswer3b.setAnswerText("HyperTransfer Markup Language");
        csAnswer3b.setCorrect(false);
        csAnswer3b.setQuizQuestion(csQuestion3);

        QuizAnswer csAnswer4a = new QuizAnswer();
        csAnswer4a.setAnswerText("Eine Sammlung von Daten gleicher Art");
        csAnswer4a.setCorrect(true);
        csAnswer4a.setQuizQuestion(csQuestion4);

        QuizAnswer csAnswer4b = new QuizAnswer();
        csAnswer4b.setAnswerText("Ein Algorithmus zur Sortierung");
        csAnswer4b.setCorrect(false);
        csAnswer4b.setQuizQuestion(csQuestion4);

        quizAnswerRepository.saveAll(List.of(csAnswer3a, csAnswer3b, csAnswer4a, csAnswer4b));



        // Weitere Initialisierungen
        PostQuizStatistic postStat1 = new PostQuizStatistic();
        postStat1.setGroupStatistic(stat1);

        postQuizStatisticRepository.save(postStat1);

        QuizResult result1 = new QuizResult();
        result1.setUser(user1);
        result1.setQuiz(quiz1);
        result1.setPersonalStatistic(user1.getPersonalStatistic());
        result1.setPostQuizStatistic(postStat1);
        result1.setScore(10);

        QuizResult result2 = new QuizResult();
        result2.setUser(admin);
        result2.setQuiz(quiz1);
        result2.setPersonalStatistic(adminStud.getPersonalStatistic());
        result2.setPostQuizStatistic(postStat1);
        result2.setScore(10);
        quizResultRepository.save(result2);

        quizResultRepository.save(result1);

        System.out.println("Datenbank initialisiert.");
    }
}
