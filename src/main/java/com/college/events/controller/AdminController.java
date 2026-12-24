package com.college.events.controller;

import com.college.events.model.Category;
import com.college.events.model.Event;
import com.college.events.model.Registration;
import com.college.events.service.EventService;
import com.college.events.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

/**
 * Handles all Admin pages:
 * Dashboard, Add Event, Edit Event, Delete Event, and View Registrations.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final EventService eventService;
    private final RegistrationService registrationService;

    public AdminController(EventService eventService, RegistrationService registrationService) {
        this.eventService = eventService;
        this.registrationService = registrationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Event> events = eventService.getAllEvents();
        Map<Long, Long> counts = eventService.getRegistrationCounts(events);
        long upcomingCount = events.stream().filter(Event::isUpcoming).count();

        model.addAttribute("events", events);
        model.addAttribute("registrationCounts", counts);
        model.addAttribute("totalEvents", events.size());
        model.addAttribute("upcomingCount", upcomingCount);
        model.addAttribute("totalRegistrations", eventService.getTotalRegistrations());
        return "admin/dashboard";
    }

    @GetMapping("/events/new")
    public String showAddEventForm(Model model) {
        model.addAttribute("event", new Event());
        model.addAttribute("categories", Category.values());
        model.addAttribute("isEdit", false);
        return "admin/event-form";
    }

    @PostMapping("/events/new")
    public String createEvent(@Valid @ModelAttribute("event") Event event,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        validateEventDates(event, result);

        if (result.hasErrors()) {
            model.addAttribute("categories", Category.values());
            model.addAttribute("isEdit", false);
            return "admin/event-form";
        }

        eventService.saveEvent(event);
        redirectAttributes.addFlashAttribute("successMessage",
                "Event \"" + event.getName() + "\" added successfully.");
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/events/{id}/edit")
    public String showEditEventForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Event event = eventService.getEventById(id);
            model.addAttribute("event", event);
            model.addAttribute("categories", Category.values());
            model.addAttribute("isEdit", true);
            return "admin/event-form";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/dashboard";
        }
    }

    @PostMapping("/events/{id}/edit")
    public String updateEvent(@PathVariable Long id,
                              @Valid @ModelAttribute("event") Event event,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        validateEventDates(event, result);

        if (result.hasErrors()) {
            event.setId(id);
            model.addAttribute("categories", Category.values());
            model.addAttribute("isEdit", true);
            return "admin/event-form";
        }

        try {
            eventService.updateEvent(id, event);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Event \"" + event.getName() + "\" updated successfully.");
            return "redirect:/admin/dashboard";
        } catch (IllegalArgumentException ex) {
            event.setId(id);
            result.rejectValue("maxSeats", "error.maxSeats", ex.getMessage());
            model.addAttribute("categories", Category.values());
            model.addAttribute("isEdit", true);
            return "admin/event-form";
        }
    }

    @PostMapping("/events/{id}/delete")
    public String deleteEvent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Event event = eventService.getEventById(id);
            String name = event.getName();
            eventService.deleteEvent(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Event \"" + name + "\" deleted successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/events/{id}/registrations")
    public String viewRegistrations(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Event event = eventService.getEventById(id);
            List<Registration> registrations = registrationService.getRegistrationsForEvent(event);

            model.addAttribute("event", event);
            model.addAttribute("registrations", registrations);
            return "admin/registrations";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/dashboard";
        }
    }

    // Custom validation rule: last date to register cannot be after the event date
    private void validateEventDates(Event event, BindingResult result) {
        if (event.getEventDate() != null && event.getLastDateToRegister() != null
                && event.getLastDateToRegister().isAfter(event.getEventDate())) {
            result.rejectValue("lastDateToRegister", "error.lastDateToRegister",
                    "Last date to register cannot be after the event date.");
        }
    }
}
