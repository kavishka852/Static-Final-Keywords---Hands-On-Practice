package com.stemlink.tutor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Exercise2 {
    public static void main(String[] args) {
        // Test BookingValidator
        System.out.println("=== Testing BookingValidator ===");
        LocalDateTime futureTime = LocalDateTime.now().plusDays(2);
        System.out.println("Future time valid? " +
                BookingValidator.isValidBookingTime(futureTime));
        System.out.println("3 hours valid? " +
                BookingValidator.isValidDuration(3));
        System.out.println("5 hours valid? " +
                BookingValidator.isValidDuration(5));

        // Test slot overlap
        LocalDateTime slot1Start = LocalDateTime.now().plusDays(1).withHour(14).withMinute(0);
        LocalDateTime slot1End = slot1Start.plusHours(2);
        LocalDateTime slot2Start = slot1Start.plusHours(1);
        LocalDateTime slot2End = slot2Start.plusHours(2);
        System.out.println("Slots overlap? " +
                !BookingValidator.isSlotAvailable(slot2Start, slot2End, slot1Start, slot1End));

        // Test FeeCalculator
        System.out.println("\n=== Testing FeeCalculator ===");
        System.out.println("Standard 2h: LKR " +
                FeeCalculator.calculateTotal("STANDARD", 2));
        System.out.println("Urgent 3h: LKR " +
                FeeCalculator.calculateTotal("URGENT", 3));
        System.out.println("Group 4h: LKR " +
                FeeCalculator.calculateTotal("GROUP", 4));

        // Test DateTimeFormatter
        System.out.println("\n=== Testing DateTimeFormatter ===");
        LocalDateTime now = LocalDateTime.now();
        System.out.println("Standard: " +
                DateFormatter.formatDateTime(now));
        System.out.println("Long: " +
                DateFormatter.formatDateLong(now));
        System.out.println("Time: " +
                DateFormatter.formatTime(now));
    }
}

//Utility class for booking validation

class BookingValidator {

    private BookingValidator() {
        throw new AssertionError("Utility class - cannot instantiate");
    }
    // Validates if booking time is in the future
    public static boolean isValidBookingTime(LocalDateTime bookingTime) {
        return bookingTime.isAfter(LocalDateTime.now());
    }
    // Validates if duration is between 1 - 4 hours
    public static boolean isValidDuration(int hours) {
        return hours >= 1 && hours <= 4;
    }

    // Validates if time slot doesn't overlap with existing booking
    public static boolean isSlotAvailable(
            LocalDateTime newStart,
            LocalDateTime newEnd,
            LocalDateTime existingStart,
            LocalDateTime existingEnd
    ) {
        boolean overlaps = newStart.isBefore(existingEnd) &&
                newEnd.isAfter(existingStart);
        return !overlaps;
    }
}

// Utility class for fee calculations

class FeeCalculator {
    // Constants
    private static final double STANDARD_RATE = 1500.0;
    private static final double URGENT_RATE = 2500.0;
    private static final double GROUP_RATE = 1200.0;
    private static final double PLATFORM_FEE_PERCENTAGE = 0.15;

    private FeeCalculator() {
        throw new AssertionError("Utility class - cannot instantiate");
    }

    public static double calculateBaseFee(String bookingType, int hours) {
        double rate;
        switch (bookingType.toUpperCase()) {
            case "STANDARD":
                rate = STANDARD_RATE;
                break;
            case "URGENT":
                rate = URGENT_RATE;
                break;
            case "GROUP":
                rate = GROUP_RATE;
                break;
            default:
                rate = STANDARD_RATE;
                break;
        }
        return rate * hours;
    }

    public static double calculatePlatformFee(double baseFee) {
        return baseFee * PLATFORM_FEE_PERCENTAGE;
    }

    public static double calculateTotal(String bookingType, int hours) {
        double baseFee = calculateBaseFee(bookingType, hours);
        double platformFee = calculatePlatformFee(baseFee);
        return baseFee + platformFee;
    }
}

// Utility class for date/time formatting

class DateFormatter {

    private DateFormatter() {
        throw new AssertionError("Utility class - cannot instantiate");
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return dateTime.format(formatter);
    }

    public static String formatDateLong(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
        return dateTime.format(formatter);
    }

    public static String formatTime(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm a");
        return dateTime.format(formatter);
    }
}
