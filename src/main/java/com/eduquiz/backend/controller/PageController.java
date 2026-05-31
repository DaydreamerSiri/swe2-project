package com.eduquiz.backend.controller;

import com.eduquiz.backend.entity.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PageController {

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

    @GetMapping("/quizpage-t-edit")
    public String getQuizPageEditForTeachers(HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        return "pages/quizPage-T-Edit";
    }

    @GetMapping("/quizpage-t-play")
    public String getQuizPagePlayForTeachers(HttpSession session, Model model) {
        if (!addLoggedInUserToModel(session, model)) {
            return "redirect:/?error=unauthorized";
        }
        return "pages/quizPage-T-Play";
    }

//    @GetMapping("/statisticspage-t")
//    public String getStatisticsPageForTeachers(HttpSession session, Model model) {
//        if (!addLoggedInUserToModel(session, model)) {
//            return "redirect:/?error=unauthorized";
//        }
//        return "pages/statisticsPage-T";
//    }
}
