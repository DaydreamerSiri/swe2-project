package com.eduquiz.backend.controller;

import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.entity.QuizQuestion;
import com.eduquiz.backend.entity.User;
import com.eduquiz.backend.repository.QuizQuestionRepository;
import com.eduquiz.backend.repository.QuizRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PageController {

    private final QuizRepository quizRepository;
    private final QuizQuestionRepository quizQuestionRepository;

    public PageController(QuizRepository quizRepository, QuizQuestionRepository quizQuestionRepository) {
        this.quizRepository = quizRepository;
        this.quizQuestionRepository = quizQuestionRepository;
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) String success,
                        @RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        Model model) {
        if (error != null) {
            model.addAttribute("error", error);
        }
        if (success != null) {
            model.addAttribute("success", success);
        }
        if (logout != null) {
            model.addAttribute("logout", logout);
        }
        return "index";
    }

    private boolean addLoggedInUserToModel(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return false;
        }
        model.addAttribute("user", loggedInUser);
        return true;
    }

    @GetMapping("/registrationPage")
    public String registrationPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "usernameExists", required = false) String usernameExists,
            Model model) {
        if (error != null) {
            model.addAttribute("error", error);
        }
        if (usernameExists != null) {
            model.addAttribute("usernameExists", usernameExists);
        }
        return "pages/registrationPage";
    }

    /*
    ~  ~  ~  ~  ~  ~  ~  ~  ~  ~  ~  ~
            Mapping for STUDENTS
    ~  ~  ~  ~  ~  ~  ~  ~  ~  ~  ~  ~
     */

//    @GetMapping("/homepage-s")
//    public String getHomepageForStudents(HttpSession session, Model model) {
//        if (!addLoggedInUserToModel(session, model)) {
//            return "redirect:/?error=unauthorized";
//        }
//        return "pages/homepage-s";
//    }

    @GetMapping("/popupjoingroup")
    public String getPopUpJoinGroup(HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        return "pages/popUpJoinGroup";
    }

    @GetMapping("/grouppage-s")
    public String getGroupPageForStudents(HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        return "pages/grouppage-s";
    }

    @GetMapping("/quizpage-s")
    public String getQuizPageForStudents(HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        return "pages/quizPage-S";
    }

    @GetMapping("/statisticspage-s")
    public String getStatisticsPageForStudents(HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        return "pages/statisticsPage-S";
    }

    /*
    ~  ~  ~  ~  ~  ~  ~  ~  ~  ~  ~  ~
            Mapping for TEACHERS
    ~  ~  ~  ~  ~  ~  ~  ~  ~  ~  ~  ~
    */

//    @GetMapping("/homepage-t")
//    public String getHomepageForTeachers(HttpSession session, Model model) {
//        if (!addLoggedInUserToModel(session, model)) {
//            return "redirect:/?error=unauthorized";
//        }
//        return "pages/homepage-t";
//    }

    @GetMapping("/popupcreategroup")
    public String getPopUpCreateGroup(HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        return "pages/popUpCreateGroup";
    }

    @GetMapping("/popupcreatequiz")
    public String getPopUpCreateQuiz(HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        return "pages/createQuizPopup";
    }

    @GetMapping("/grouppage-t")
    public String getGroupPageForTeachers(HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        return "pages/grouppage-t";
    }

    @GetMapping("/quizpage-t-edit/{quizId}")
    public String getQuizPageEditForTeachers(
            @PathVariable("quizId") Integer quizId,
            HttpSession session,
            Model model
    ) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Test nicht gefunden"));
        model.addAttribute("questions",
                quizQuestionRepository.findByQuiz_QuizIdOrderByQuizQuestionIdAsc(quizId));
        model.addAttribute("quiz", quiz);
        return "pages/quizPage-T-Edit";
    }

    @GetMapping("/quiz/question/{questionId}/edit")
    public String getQuizQuestionEditForTeachers(
            @PathVariable("questionId") Integer questionId,
            HttpSession session,
            Model model
    ) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }

        QuizQuestion question = quizQuestionRepository
                .findByQuizQuestionId(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Frage nicht gefunden"));

        QuizQuestion.QuestionType questionType = determineQuestionType(question);

        model.addAttribute("quiz", question.getQuiz());
        model.addAttribute("question", question);
        model.addAttribute("questionType", questionType);
        return "pages/quizPage-T-EditQuestion";
    }

    private QuizQuestion.QuestionType determineQuestionType(QuizQuestion question) {
        if (question.getQuestionType() != null) {
            return question.getQuestionType();
        }

        long correctAnswerCount = question.getQuizAnswers().stream()
                .filter(answer -> answer.isCorrect())
                .count();
        return correctAnswerCount > 1
                ? QuizQuestion.QuestionType.MULTIPLE_CHOICE
                : QuizQuestion.QuestionType.SINGLE_CHOICE;
    }

    @GetMapping("/quizpage-t-play")
    public String getQuizPagePlayForTeachers(HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        return "pages/quizPage-T-Play";
    }

    @GetMapping("/edit-user")
    public String getEditUserPage(
            @RequestParam(value = "usernameExists", required = false) String usernameExists,
            @RequestParam(value = "usernameSuccess", required = false) String usernameSuccess,
            @RequestParam(value = "oldPasswordWrong", required = false) String oldPasswordWrong,
            @RequestParam(value = "passwordMismatch", required = false) String passwordMismatch,
            @RequestParam(value = "passwordSuccess", required = false) String passwordSuccess,
            HttpSession session,
            Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        if (usernameExists != null) {
            model.addAttribute("usernameExists", usernameExists);
        }
        if (usernameSuccess != null) {
            model.addAttribute("usernameSuccess", usernameSuccess);
        }
        if (oldPasswordWrong != null) {
            model.addAttribute("oldPasswordWrong", oldPasswordWrong);
        }
        if (passwordMismatch != null) {
            model.addAttribute("passwordMismatch", passwordMismatch);
        }
        if (passwordSuccess != null) {
            model.addAttribute("passwordSuccess", passwordSuccess);
        }

        return "pages/editUser";
    }

    @GetMapping("/user-notes")
    public String getNotesPage(HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        return "pages/notesUser";
    }
    @GetMapping("/quizpage-t-create-questions/{quizId}")
    public String getQuizPageCreateQuestionsForTeachers(
            @PathVariable("quizId") Integer quizId,
            HttpSession session,
            Model model
    ) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Test nicht gefunden"));

        model.addAttribute("quiz", quiz);
        return "pages/quizPage-T-CreateQuestions";
    }

//    @GetMapping("/statisticspage-t")
//    public String getStatisticsPageForTeachers(HttpSession session, Model model) {
//        if (!addLoggedInUserToModel(session, model)) {
//            return "redirect:/?error=unauthorized";
//        }
//        return "pages/statisticsPage-T";
//    }
}
