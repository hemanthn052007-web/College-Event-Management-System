package com.college.events.service;

import com.college.events.model.Event;
import com.college.events.model.Registration;
import com.college.events.model.User;
import com.college.events.repository.RegistrationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic for student event registrations and cancellations.
 * Enforces all registration rules:
 * 1. Cannot register twice for the same event.
 * 2. Cannot register if the last date has passed.
 * 3. Cannot register if seats are full.
 */
@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventService eventService;

    public RegistrationService(RegistrationRepository registrationRepository, EventService eventService) {
        this.registrationRepository = registrationRepository;
        this.eventService = eventService;
    }

    public boolean isStudentRegistered(User student, Event event) {
        return registrationRepository.existsByStudentAndEvent(student, event);
    }

    @Transactional
    public void registerForEvent(User student, Long eventId) {
        Event event = eventService.getEventById(eventId);

        // Rule 1: Prevent duplicate registration
        if (registrationRepository.existsByStudentAndEvent(student, event)) {
            throw new IllegalStateException("You are already registered for this event.");
        }

        // Rule 2: Check registration deadline
        if (event.isDeadlinePassed()) {
            throw new IllegalStateException("Registration is closed because the last date has passed.");
        }

        // Rule 3: Check seat availability
        long registeredCount = registrationRepository.countByEvent(event);
        if (registeredCount >= event.getMaxSeats()) {
            throw new IllegalStateException("Registration is closed because all seats are full.");
        }

        Registration registration = new Registration(student, event, LocalDateTime.now());
        registrationRepository.save(registration);
    }

    @Transactional
    public void cancelRegistration(User student, Long eventId) {
        Event event = eventService.getEventById(eventId);
        Registration registration = registrationRepository.findByStudentAndEvent(student, event)
                .orElseThrow(() -> new IllegalStateException("You are not registered for this event."));

        registrationRepository.delete(registration);
    }

    public List<Registration> getRegistrationsForStudent(User student) {
        return registrationRepository.findByStudentOrderByEventEventDateAscEventEventTimeAsc(student);
    }

    public List<Registration> getRegistrationsForEvent(Event event) {
        return registrationRepository.findByEventOrderByRegisteredAtAsc(event);
    }
}
