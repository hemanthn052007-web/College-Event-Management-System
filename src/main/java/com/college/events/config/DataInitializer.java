package com.college.events.config;

import com.college.events.model.Category;
import com.college.events.model.Event;
import com.college.events.model.Registration;
import com.college.events.model.Role;
import com.college.events.model.User;
import com.college.events.repository.EventRepository;
import com.college.events.repository.RegistrationRepository;
import com.college.events.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Inserts sample users, events, and registrations ONLY when the database is empty.
 * Dates are calculated relative to today so sample events always look fresh.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           EventRepository eventRepository,
                           RegistrationRepository registrationRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Skip seeding if data already exists
        if (userRepository.count() > 0 || eventRepository.count() > 0) {
            return;
        }

        // 1. Sample Users (1 Admin, 2 Students)
        userRepository.save(new User(
                "Campus Admin",
                "admin@college.edu",
                passwordEncoder.encode("admin123"),
                "EMP-001",
                "Administration",
                Role.ADMIN
        ));

        User student1 = userRepository.save(new User(
                "Aarav Sharma",
                "aarav@college.edu",
                passwordEncoder.encode("student123"),
                "23CS041",
                "Computer Science",
                Role.STUDENT
        ));

        User student2 = userRepository.save(new User(
                "Priya Nair",
                "priya@college.edu",
                passwordEncoder.encode("student123"),
                "23EC019",
                "Electronics",
                Role.STUDENT
        ));

        LocalDate today = LocalDate.now();

        // 2. Sample Events (2 Technical, 2 Cultural, 2 Sports)
        Event hackathon = eventRepository.save(new Event(
                "CodeSprint 24-Hour Hackathon",
                "Team up in groups of 2 to 4 to build innovative software solutions for campus and community challenges. Mentors from industry will guide participants throughout the night, with prizes for the top three teams.",
                today.plusDays(14),
                LocalTime.of(9, 0),
                "Innovation Lab, Block B",
                Category.TECHNICAL,
                60,
                today.plusDays(10)
        ));

        Event webWorkshop = eventRepository.save(new Event(
                "Spring Boot & Cloud Bootcamp",
                "A hands-on beginner workshop covering REST APIs, database connections, and deploying Java applications. Bring your laptop with JDK 17 and VS Code installed.",
                today.plusDays(7),
                LocalTime.of(14, 0),
                "Seminar Hall 2",
                Category.TECHNICAL,
                2, // Small seat limit so you can quickly test the "Seats Full" rule
                today.plusDays(5)
        ));

        Event culturalNight = eventRepository.save(new Event(
                "Aarohan Annual Cultural Night",
                "An evening celebrating music, classical and western dance, stand-up comedy, and theatre performances by college clubs. Open to all undergraduate and postgraduate students.",
                today.plusDays(21),
                LocalTime.of(17, 30),
                "Main Open-Air Auditorium",
                Category.CULTURAL,
                200,
                today.plusDays(18)
        ));

        eventRepository.save(new Event(
                "ShutterBug Photography Contest",
                "Capture the spirit of campus life around the theme 'Light and Motion'. Participants submit up to three unedited photographs on the day of the exhibition.",
                today.plusDays(12),
                LocalTime.of(10, 30),
                "Fine Arts Gallery",
                Category.CULTURAL,
                40,
                today.plusDays(9)
        ));

        Event badmintonCup = eventRepository.save(new Event(
                "Inter-Department Badminton Cup",
                "Knockout singles and doubles tournament open to all departments. Rackets can be borrowed at the sports desk; please bring non-marking court shoes.",
                today.plusDays(16),
                LocalTime.of(8, 30),
                "Indoor Sports Complex",
                Category.SPORTS,
                32,
                today.plusDays(12)
        ));

        // One event with a past registration deadline to demonstrate the "Closed" rule
        eventRepository.save(new Event(
                "Campus Chess Qualifier",
                "Five-round Swiss format chess qualifier used to select the college team for the inter-university championship. Registration has now closed.",
                today.plusDays(3),
                LocalTime.of(11, 0),
                "Student Activity Center",
                Category.SPORTS,
                24,
                today.minusDays(1)
        ));

        // 3. Sample Registrations
        registrationRepository.save(new Registration(student1, hackathon, LocalDateTime.now().minusDays(2)));
        registrationRepository.save(new Registration(student1, webWorkshop, LocalDateTime.now().minusDays(1)));
        registrationRepository.save(new Registration(student2, webWorkshop, LocalDateTime.now().minusHours(5)));
        registrationRepository.save(new Registration(student2, culturalNight, LocalDateTime.now().minusHours(3)));
        registrationRepository.save(new Registration(student1, badmintonCup, LocalDateTime.now().minusHours(1)));
    }
}
