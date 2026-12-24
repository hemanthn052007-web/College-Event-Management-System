package com.college.events.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Represents a college event managed by the Admin.
 * Validation annotations ensure bad data is rejected with clear messages.
 */
@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Event name is required.")
    @Size(min = 3, max = 120, message = "Event name must be between 3 and 120 characters.")
    @Column(nullable = false, length = 120)
    private String name;

    @NotBlank(message = "Description is required.")
    @Size(min = 10, max = 1500, message = "Description must be between 10 and 1500 characters.")
    @Column(nullable = false, length = 1500)
    private String description;

    @NotNull(message = "Event date is required.")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(nullable = false)
    private LocalDate eventDate;

    @NotNull(message = "Event time is required.")
    @DateTimeFormat(pattern = "HH:mm")
    @Column(nullable = false)
    private LocalTime eventTime;

    @NotBlank(message = "Venue is required.")
    @Size(min = 2, max = 120, message = "Venue must be between 2 and 120 characters.")
    @Column(nullable = false, length = 120)
    private String venue;

    @NotNull(message = "Please select a category.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Category category;

    @NotNull(message = "Maximum seats is required.")
    @Min(value = 1, message = "Maximum seats must be at least 1.")
    @Max(value = 5000, message = "Maximum seats cannot exceed 5000.")
    @Column(nullable = false)
    private Integer maxSeats;

    @NotNull(message = "Last date to register is required.")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(nullable = false)
    private LocalDate lastDateToRegister;

    public Event() {
    }

    public Event(String name, String description, LocalDate eventDate, LocalTime eventTime,
                 String venue, Category category, Integer maxSeats, LocalDate lastDateToRegister) {
        this.name = name;
        this.description = description;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.venue = venue;
        this.category = category;
        this.maxSeats = maxSeats;
        this.lastDateToRegister = lastDateToRegister;
    }

    // Helper method: returns true if the registration deadline has already passed
    public boolean isDeadlinePassed() {
        return lastDateToRegister != null && LocalDate.now().isAfter(lastDateToRegister);
    }

    // Helper method: returns true if the event date is today or in the future
    public boolean isUpcoming() {
        return eventDate != null && !eventDate.isBefore(LocalDate.now());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public LocalTime getEventTime() {
        return eventTime;
    }

    public void setEventTime(LocalTime eventTime) {
        this.eventTime = eventTime;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Integer getMaxSeats() {
        return maxSeats;
    }

    public void setMaxSeats(Integer maxSeats) {
        this.maxSeats = maxSeats;
    }

    public LocalDate getLastDateToRegister() {
        return lastDateToRegister;
    }

    public void setLastDateToRegister(LocalDate lastDateToRegister) {
        this.lastDateToRegister = lastDateToRegister;
    }
}
