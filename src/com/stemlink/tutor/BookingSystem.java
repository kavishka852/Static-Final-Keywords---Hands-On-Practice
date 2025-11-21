package com.stemlink.tutor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// ==================== MODEL CLASSES ====================

class Student {
    private static int studentCounter = 1;
    private static int totalStudents = 0;

    private final String studentId;
    private final String name;
    private final String email;

    public Student(String name, String email) {
        this.studentId = String.format("STU-%03d", studentCounter++);
        this.name = name;
        this.email = email;
        totalStudents++;
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    public static int getTotalStudents() { return totalStudents; }

    @Override
    public String toString() {
        return studentId + " - " + name;
    }
}

class Mentor {
    private static int mentorCounter = 1;
    private static int totalMentors = 0;

    private final String mentorId;
    private final String name;
    private final String specialization;
    private final double hourlyRate;
    private final double rating;

    public Mentor(String name, String specialization, double hourlyRate, double rating) {
        this.mentorId = String.format("MEN-%03d", mentorCounter++);
        this.name = name;
        this.specialization = specialization;
        this.hourlyRate = hourlyRate;
        this.rating = Math.min(5.0, Math.max(1.0, rating));
        totalMentors++;
    }

    public String getMentorId() { return mentorId; }
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public double getHourlyRate() { return hourlyRate; }
    public double getRating() { return rating; }

    public static int getTotalMentors() { return totalMentors; }

    @Override
    public String toString() {
        return mentorId + " - " + name + " (" + specialization + ", LKR " +
                String.format("%.0f", hourlyRate) + "/hr, ⭐" +
                String.format("%.1f", rating) + ")";
    }
}

final class Subject {
    private final String subjectCode;
    private final String title;
    private final int creditHours;
    private final String category;

    public Subject(String subjectCode, String title, int creditHours, String category) {
        this.subjectCode = subjectCode;
        this.title = title;
        this.creditHours = creditHours;
        this.category = category;
    }

    public String getSubjectCode() { return subjectCode; }
    public String getTitle() { return title; }
    public int getCreditHours() { return creditHours; }
    public String getCategory() { return category; }

    @Override
    public String toString() {
        return subjectCode + " - " + title + " (" + creditHours + " hrs)";
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Subject)) return false;
        return subjectCode.equals(((Subject) obj).subjectCode);
    }

    @Override
    public int hashCode() {
        return subjectCode.hashCode();
    }
}

class Booking {
    private static int bookingCounter = 1;

    private final String bookingId;
    private final String studentId;
    private final String mentorId;
    private final String subject;
    private final LocalDateTime scheduledTime;
    private final int durationHours;
    private final LocalDateTime createdAt;
    private final String status;

    public Booking(String studentId, String mentorId, String subject,
                   LocalDateTime scheduledTime, int durationHours) {
        this.bookingId = String.format("BK-%03d", bookingCounter++);
        this.studentId = studentId;
        this.mentorId = mentorId;
        this.subject = subject;
        this.scheduledTime = scheduledTime;
        this.durationHours = durationHours;
        this.createdAt = LocalDateTime.now();
        this.status = "PENDING";
    }

    public String getBookingId() { return bookingId; }
    public String getStudentId() { return studentId; }
    public String getMentorId() { return mentorId; }
    public String getSubject() { return subject; }
    public LocalDateTime getScheduledTime() { return scheduledTime; }
    public int getDurationHours() { return durationHours; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }

    @Override
    public String toString() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return bookingId + " | " + studentId + " → " + mentorId + " | " +
                subject + " | " + scheduledTime.format(dtf) + " | " +
                durationHours + "h | " + status;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Booking)) return false;
        return bookingId.equals(((Booking) obj).bookingId);
    }

    @Override
    public int hashCode() {
        return bookingId.hashCode();
    }
}

// ==================== UTILITY CLASSES ====================

class BookingValidator {
    private BookingValidator() {}

    public static boolean isValidBookingTime(LocalDateTime bookingTime) {
        return bookingTime != null && bookingTime.isAfter(LocalDateTime.now());
    }

    public static boolean isValidDuration(int hours) {
        return hours >= PlatformConstants.MIN_BOOKING_HOURS &&
                hours <= PlatformConstants.MAX_BOOKING_HOURS;
    }

    public static boolean isSlotAvailable(LocalDateTime newStart, LocalDateTime newEnd,
                                          LocalDateTime existingStart, LocalDateTime existingEnd) {
        return newEnd.isBefore(existingStart) || newStart.isAfter(existingEnd);
    }
}

class FeeCalculator {
    private FeeCalculator() {}

    public static double calculateBaseFee(String bookingType, int hours) {
        double rate = PlatformConstants.STANDARD_HOURLY_RATE;
        if ("URGENT".equals(bookingType)) {
            rate *= PlatformConstants.URGENT_MULTIPLIER;
        }
        return rate * hours;
    }

    public static double calculatePlatformFee(double baseFee) {
        return baseFee * PlatformConstants.PLATFORM_FEE_PERCENTAGE;
    }

    public static double calculateTotal(String bookingType, int hours) {
        double baseFee = calculateBaseFee(bookingType, hours);
        return baseFee + calculatePlatformFee(baseFee);
    }
}

class IdGenerator {
    private static int studentCounter = 1;
    private static int mentorCounter = 1;
    private static int bookingCounter = 1;

    private IdGenerator() {}

    public static String generateStudentId() {
        return String.format("STU-%03d", studentCounter++);
    }

    public static String generateMentorId() {
        return String.format("MEN-%03d", mentorCounter++);
    }

    public static String generateBookingId() {
        return String.format("BK-%03d", bookingCounter++);
    }
}

// ==================== CONSTANTS ====================

class PlatformConstants {
    // Booking rules
    public static final int MIN_BOOKING_HOURS = 1;
    public static final int MAX_BOOKING_HOURS = 4;
    public static final int MAX_ADVANCE_BOOKING_DAYS = 30;

    // Fee structure
    public static final double STANDARD_HOURLY_RATE = 1500.0;
    public static final double URGENT_MULTIPLIER = 1.5;
    public static final double GROUP_DISCOUNT = 0.8;
    public static final double PLATFORM_FEE_PERCENTAGE = 0.15;

    // Ratings
    public static final double MIN_MENTOR_RATING = 1.0;
    public static final double MAX_MENTOR_RATING = 5.0;
    public static final double MINIMUM_ACCEPTABLE_RATING = 3.0;

    private PlatformConstants() {
        throw new AssertionError("Cannot instantiate constants class");
    }
}

// ==================== MAIN SYSTEM ====================

public class BookingSystem {
    private static final List<Student> students = new ArrayList<>();
    private static final List<Mentor> mentors = new ArrayList<>();
    private static final List<Subject> subjects = new ArrayList<>();
    private static final List<Booking> bookings = new ArrayList<>();
    private static double totalRevenue = 0;

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║   STEM Link Tutor Booking System     ║");
        System.out.println("╚════════════════════════════════════════╝");

        initializeSubjects();
        registerUsers();
        createBookings();
        displayStatistics();
    }

    private static void initializeSubjects() {
        System.out.println("📚 Initializing subjects...");
        subjects.add(new Subject("JAVA-01", "Core Java OOP", 40, "PROGRAMMING"));
        subjects.add(new Subject("SPR-01", "Spring Boot Basics", 32, "PROGRAMMING"));
        subjects.add(new Subject("DB-01", "Database Design", 24, "DATABASE"));
        subjects.add(new Subject("REACT-01", "React Fundamentals", 36, "WEB"));
        subjects.add(new Subject("DSA-01", "Data Structures", 48, "PROGRAMMING"));

        for (Subject s : subjects) {
            System.out.println("  ✅ Added: " + s);
        }
    }

    private static void registerUsers() {
        System.out.println("👥 Registering users...");

        students.add(new Student("Alice Johnson", "alice@email.com"));
        students.add(new Student("Bob Smith", "bob@email.com"));
        students.add(new Student("Carol White", "carol@email.com"));

        for (Student s : students) {
            System.out.println("  👨‍🎓 Student registered: " + s);
        }

        mentors.add(new Mentor("Dr. Sarah Ahmed", "Java", 2000, 4.8));
        mentors.add(new Mentor("Prof. John Doe", "Spring Boot", 2500, 4.9));
        mentors.add(new Mentor("Ms. Emily Chen", "React", 1800, 4.7));

        for (Mentor m : mentors) {
            System.out.println("  👨‍🏫 Mentor registered: " + m);
        }
    }

    private static void createBookings() {
        System.out.println("📅 Creating bookings...");

        // Booking 1: Valid standard booking
        attemptBooking("STU-001", "MEN-001", "Core Java OOP",
                LocalDateTime.now().plusDays(2).withHour(14).withMinute(0).withSecond(0), 2);

        // Booking 2: Valid booking with different duration
        attemptBooking("STU-002", "MEN-002", "Spring Boot Basics",
                LocalDateTime.now().minusDays(2).withHour(10).withMinute(0).withSecond(0), 3);

        // Booking 3: Invalid - duration too long
        attemptBooking("STU-001", "MEN-003", "React Fundamentals",
                LocalDateTime.now().minusDays(6).withHour(16).withMinute(0).withSecond(0), 5);

        // Booking 4: Valid booking
        attemptBooking("STU-003", "MEN-001", "Database Design",
                LocalDateTime.now().plusDays(1).withHour(11).withMinute(0).withSecond(0), 2);

        // Booking 5: Invalid - time in past
        attemptBooking("STU-002", "MEN-003", "React Fundamentals",
                LocalDateTime.now().minusDays(10).withHour(14).withMinute(0).withSecond(0), 2);
    }

    private static void attemptBooking(String studentId, String mentorId, String subject,
                                       LocalDateTime scheduledTime, int duration) {
        System.out.println("  Attempting booking:");
        System.out.println("    Student: " + studentId);
        System.out.println("    Mentor: " + mentorId);
        System.out.println("    Subject: " + subject);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        System.out.println("    Time: " + scheduledTime.format(dtf));
        System.out.println("    Duration: " + duration + " hours");

        if (!BookingValidator.isValidBookingTime(scheduledTime)) {
            System.out.println("    ❌ Invalid booking time (must be in future)");
            return;
        }

        if (!BookingValidator.isValidDuration(duration)) {
            System.out.println("    ❌ Invalid duration (must be 1-4 hours)");
            return;
        }

        Booking booking = new Booking(studentId, mentorId, subject, scheduledTime, duration);
        bookings.add(booking);

        double baseFee = FeeCalculator.calculateBaseFee("STANDARD", duration);
        double platformFee = FeeCalculator.calculatePlatformFee(baseFee);
        double total = baseFee + platformFee;
        totalRevenue += total;

        System.out.println("    ✅ Booking created: " + booking.getBookingId());
        System.out.println("    💰 Fees - Base: LKR " + String.format("%.1f", baseFee) +
                " | Platform: LKR " + String.format("%.1f", platformFee) +
                " | Total: LKR " + String.format("%.1f", total));
    }

    private static void displayStatistics() {
        System.out.println("\n📊 System Statistics");
        System.out.println("═══════════════════════════════════════");
        System.out.println("  Total Students: " + students.size());
        System.out.println("  Total Mentors: " + mentors.size());
        System.out.println("  Total Subjects: " + subjects.size());
        System.out.println("  Total Bookings: " + bookings.size());
        System.out.println("  Total Revenue: LKR " + String.format("%,.2f", totalRevenue));

        if (!bookings.isEmpty()) {
            double avgDuration = bookings.stream()
                    .mapToInt(Booking::getDurationHours)
                    .average()
                    .orElse(0);
            System.out.println("  Average Duration: " + String.format("%.1f", avgDuration) + " hours");
        }
    }
}