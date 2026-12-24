package com.college.events.controller;

import com.college.events.model.Registration;
import com.college.events.model.User;
import com.college.events.service.RegistrationService;
import com.college.events.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Handles student actions: Register for event, Cancel registration, and "My Events" page.
 */
@Controller
public class StudentController {

    private final RegistrationService registrationService;
    private final UserService userService;

    public StudentController(RegistrationService registrationService, UserService userService) {
        this.registrationService = registrationService;
        this.userService = userService;
    }

    @GetMapping("/my-events")
    public String myEvents(Authentication authentication, Model model) {
        User student = userService.findByEmail(authentication.getName());
        List<Registration> registrations = registrationService.getRegistrationsForStudent(student);

        model.addAttribute("student", student);
        model.addAttribute("registrations", registrations);
        return "my-events";
    }

    @PostMapping("/events/{id}/register")
    public String registerForEvent(@PathVariable Long id,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(authentication.getName());
        try {
            registrationService.registerForEvent(student, id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "You have successfully registered for this event!");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/events/" + id;
    }

    @PostMapping("/events/{id}/cancel")
    public String cancelRegistration(@PathVariable Long id,
                                     @RequestParam(defaultValue = "detail") String from,
                                     Authentication authentication,
                                     RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(authentication.getName());
        try {
            registrationService.cancelRegistration(student, id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Your registration has been cancelled.");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        if ("my-events".equals(from)) {
            return "redirect:/my-events";
        }
        return "redirect:/events/" + id;
    }
}
