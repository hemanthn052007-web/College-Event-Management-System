package com.college.events.service;

import com.college.events.model.Category;
import com.college.events.model.Event;
import com.college.events.repository.EventRepository;
import com.college.events.repository.RegistrationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Business logic for creating, updating, deleting, and searching events.
 */
@Service
public class EventService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;

    public EventService(EventRepository eventRepository, RegistrationRepository registrationRepository) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAllByOrderByEventDateAscEventTimeAsc();
    }

    public List<Event> getUpcomingEvents() {
        return eventRepository.findByEventDateGreaterThanEqualOrderByEventDateAscEventTimeAsc(LocalDate.now());
    }

    public List<Event> searchEvents(String keyword, Category category) {
        String trimmedKeyword = (keyword == null) ? "" : keyword.trim();
        return eventRepository.searchEvents(trimmedKeyword, category);
    }

    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found with ID: " + id));
    }

    @Transactional
    public Event saveEvent(Event event) {
        return eventRepository.save(event);
    }

    @Transactional
    public Event updateEvent(Long id, Event updatedData) {
        Event existing = getEventById(id);
        long currentRegistrations = registrationRepository.countByEvent(existing);

        // Prevent admin from lowering seats below the number of already registered students
        if (updatedData.getMaxSeats() < currentRegistrations) {
            throw new IllegalArgumentException(
                    "Maximum seats cannot be less than current registrations (" + currentRegistrations + ").");
        }

        existing.setName(updatedData.getName().trim());
        existing.setDescription(updatedData.getDescription().trim());
        existing.setEventDate(updatedData.getEventDate());
        existing.setEventTime(updatedData.getEventTime());
        existing.setVenue(updatedData.getVenue().trim());
        existing.setCategory(updatedData.getCategory());
        existing.setMaxSeats(updatedData.getMaxSeats());
        existing.setLastDateToRegister(updatedData.getLastDateToRegister());

        return eventRepository.save(existing);
    }

    @Transactional
    public void deleteEvent(Long id) {
        Event event = getEventById(id);
        // Remove registrations first to avoid foreign key errors
        registrationRepository.deleteByEvent(event);
        eventRepository.delete(event);
    }

    // Returns a map of eventId -> number of registered students
    public Map<Long, Long> getRegistrationCounts(List<Event> events) {
        Map<Long, Long> counts = new HashMap<>();
        for (Event event : events) {
            counts.put(event.getId(), registrationRepository.countByEventId(event.getId()));
        }
        return counts;
    }

    public long getRegistrationCount(Event event) {
        return registrationRepository.countByEvent(event);
    }

    public long getTotalRegistrations() {
        return registrationRepository.count();
    }
}
