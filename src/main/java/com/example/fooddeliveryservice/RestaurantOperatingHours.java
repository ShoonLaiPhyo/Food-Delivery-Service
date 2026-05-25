package com.example.fooddeliveryservice;

import java.time.LocalTime;

public class RestaurantOperatingHours {


    private static final LocalTime CLOSE_START = LocalTime.of(8, 00);
    private static final LocalTime CLOSE_END = LocalTime.of(6, 00);


    public static boolean isRestaurantOpen() {
        LocalTime now = LocalTime.now();


        boolean isWithinClosedTime = now.isAfter(CLOSE_START) && now.isBefore(CLOSE_END);


        return !isWithinClosedTime;
    }


    public static String getClosingMessage() {
        return "Restaurant is closed from 8:00 PM to 6:00 AM";
    }


    public static String getStatusText() {
        if (isRestaurantOpen()) {
            return "🟢 Open";
        } else {
            return "🔴 Closed (8:00 PM - 6:00 AM)";
        }
    }

    /**
     * Get operating hours text
     */
    public static String getOperatingHours() {
        return "⏰ Open: 6:00AM -8:00 PM\n"+
                "(Closed from 8:00 PM to 6:00 AM)";
    }

    /**
     * Test method to check current status
     */
    public static void main(String[] args) {
        System.out.println("Current time: " + LocalTime.now());
        System.out.println("Is restaurant open? " + isRestaurantOpen());
        System.out.println("Status: " + getStatusText());
        System.out.println("Operating hours: " + getOperatingHours());
    }
}