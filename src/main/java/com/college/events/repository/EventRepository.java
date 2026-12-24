package com.college.events.repository;

import com.college.events.model.Category;
import com.college.events.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Handles database queries for the events table.
 */
public interface EventRepository extends JpaRepository<Event, Long> {

    // All events sorted by upcoming date and time
    List<Event> findAllByOrderByEventDateAscEventTimeAsc();

    // Upcoming events (today or later)
    List<Event> findByEventDateGreaterThanEqualOrderByEventDateAscEventTimeAsc(LocalDate date);

    // Search by keyword (name, description, or venue) and optional category
    @Query("""
           SELECT e FROM Event e
           WHERE (:category IS NULL OR e.category = :category)
             AND (:keyword IS NULL OR :keyword = ''
                  OR LOWER(e.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :keyword, '%')))
           ORDER BY e.eventDate ASC, e.eventTime ASC
           """)
    List<Event> searchEvents(@Param("keyword") String keyword, @Param("category") Category category);
}
