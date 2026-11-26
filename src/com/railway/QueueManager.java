package com.railway;

import java.sql.*;

public class QueueManager {

    public void viewQueues(int trainNumber) {

        String sql = "SELECT pnr_number, passenger_id, seats_booked, "
                   + "booking_status FROM bookings "
                   + "WHERE train_number=? "
                   + "AND booking_status IN ('RAC','WAITING') "
                   + "ORDER BY CASE booking_status "
                   + "WHEN 'RAC' THEN 1 ELSE 2 END, booking_date";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, trainNumber);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== RAC AND WAITING LIST =====");

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println("PNR: " + rs.getString("pnr_number"));
                System.out.println("Passenger ID: "
                        + rs.getInt("passenger_id"));
                System.out.println("Seats: " + rs.getInt("seats_booked"));
                System.out.println("Status: "
                        + rs.getString("booking_status"));
                System.out.println("--------------------------");
            }

            if (!found) {
                System.out.println("No RAC or Waiting passengers.");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
