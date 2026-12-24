package com.college.events.controller;

import com.college.events.model.Category;
import com.college.events.model.Event;
import com.college.events.model.User;
import com.college.events.service.EventService;
import com.college.events.service.RegistrationService;
import com.college.events.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * Handles public pages: Home page, Event List (with search & category filter), and Event Details.
 */
@Controller
public class HomeController {

    private final EventService eventService;
    private final RegistrationService registrationService;
    private final UserService userService;

    public HomeController(EventService eventService,
                          RegistrationService registrationService,
                          UserService userService) {
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Event> upcomingEvents = eventService.getUpcomingEvents();
        // Show up to 3 featured upcoming events on the home page
        List<Event> featuredEvents = upcomingEvents.stream().limit(3).toList();
        Map<Long, Long> counts = eventService.getRegistrationCounts(featuredEvents);

        model.addAttribute("featuredEvents", featuredEvents);
        model.addAttribute("registrationCounts", counts);
        model.addAttribute("totalUpcoming", upcomingEvents.size());
        return "index";
    }

    @GetMapping("/events")
    public String listEvents(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) Category category,
                             Model model) {
        List<Event> events = eventService.searchEvents(keyword, category);
        Map<Long, Long> counts = eventService.getRegistrationCounts(events);

        model.addAttribute("events", events);
        model.addAttribute("registrationCounts", counts);
        model.addAttribute("categories", Category.values());
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("selectedCategory", category);
        return "events";
    }

    @GetMapping("/events/{id}")
    public String eventDetails(@PathVariable Long id, Authentication authentication, Model model) {
        Event event;
        try {
            event = eventService.getEventById(id);
        } catch (IllegalArgumentException ex) {
            return "redirect:/events";
        }

        long registeredCount = eventService.getRegistrationCount(event);
        long seatsLeft = Math.max(0, event.getMaxSeats() - registeredCount);
        boolean isFull = registeredCount >= event.getMaxSeats();
        boolean deadlinePassed = event.isDeadlinePassed();
        boolean alreadyRegistered = false;
        boolean isStudent = false;

        if (authentication != null && authentication.isAuthenticated()) {
            isStudent = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));
            if (isStudent) {
                User student = userService.findByEmail(authentication.getName());
                alreadyRegistered = registrationService.isStudentRegistered(student, event);
            }
        }

        model.addAttribute("event", event);
        model.addAttribute("registeredCount", registeredCount);
        model.addAttribute("seatsLeft", seatsLeft);
        model.addAttribute("isFull", isFull);
        model.addAttribute("deadlinePassed", deadlinePassed);
        model.addAttribute("alreadyRegistered", alreadyRegistered);
        model.addAttribute("isStudent", isStudent);
        return "event-detail";
    }
}
