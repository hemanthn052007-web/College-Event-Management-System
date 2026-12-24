package com.college.events.repository;

import com.college.events.model.Event;
import com.college.events.model.Registration;
import com.college.events.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Handles database queries for the registrations table.
 */
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    // Check if a student is already registered for an event
    boolean existsByStudentAndEvent(User student, Event event);

    // Find a specific registration (used when cancelling)
    Optional<Registration> findByStudentAndEvent(User student, Event event);

    // Count how many students have registered for a specific event
    long countByEvent(Event event);

    // Count by event ID (handy for list pages)
    long countByEventId(Long eventId);

    // All registrations for a student ("My Events" page)
    List<Registration> findByStudentOrderByEventEventDateAscEventEventTimeAsc(User student);

    // All registrations for an event (Admin "View Registrations" page)
    List<Registration> findByEventOrderByRegisteredAtAsc(Event event);

    // Delete all registrations of an event before deleting the event itself
    void deleteByEvent(Event event);
}
