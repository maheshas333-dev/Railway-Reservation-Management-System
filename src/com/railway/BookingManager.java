package com.railway;

import java.sql.*;

import java.util.UUID;

public class BookingManager {

    private QueueManager queueManager = new QueueManager();


	public void bookTicket(Passenger passenger, Train train, int seats) {
	
		if (passenger == null || train == null || seats <= 0
		        || seats > 6 || seats > train.getTotalSeats()) {
		    System.out.println(
		        "Invalid booking details. You can book a minimum of 1 and maximum of 6 seats.");
		    return;
		}
	
	    StringBuilder result = new StringBuilder();
	
	    try (Connection con = DBConnection.getConnection()) {
	
	        con.setAutoCommit(false);
	
	        try {
	
	            // Lock the train row while allocating seats
	            String sql = "SELECT available_seats FROM trains "
	                    + "WHERE train_number=? FOR UPDATE";
	
	            int available;
	
	            try (PreparedStatement ps = con.prepareStatement(sql)) {
	
	                ps.setInt(1, train.getTrainNumber());
	
	                ResultSet rs = ps.executeQuery();
	
	                if (!rs.next()) {
	                    throw new SQLException("Train not found!");
	                }
	
	                available = rs.getInt("available_seats");
	            }
	
	            int remaining = seats;
	
	            // 1. Allocate confirmed seats first
	            int confirmedSeats = Math.min(available, remaining);
	
	            if (confirmedSeats > 0) {
	
	                try (PreparedStatement ps = con.prepareStatement(
	                        "UPDATE trains SET available_seats = "
	                        + "available_seats - ? WHERE train_number=?")) {
	
	                    ps.setInt(1, confirmedSeats);
	                    ps.setInt(2, train.getTrainNumber());
	
	                    ps.executeUpdate();
	                }
	
	                String pnr = insertBooking(
	                        con, passenger, train, confirmedSeats, "CONFIRMED");
	
	                result.append("\nConfirmed: ")
	                      .append(confirmedSeats)
	                      .append(" seat(s), PNR: ")
	                      .append(pnr);
	
	                remaining -= confirmedSeats;
	            }
	
	            // 2. Count existing RAC and Waiting List seats
	            int racCount = countSeatsByStatus(
	                    con, train.getTrainNumber(), "RAC");
	
	            int waitingCount = countSeatsByStatus(
	                    con, train.getTrainNumber(), "WAITING");
	
	            // 3. Allocate RAC seats (maximum 2)
	            int racAvailable = Math.max(0, 2 - racCount);
	            int racSeats = Math.min(racAvailable, remaining);
	
	            if (racSeats > 0) {
	
	                String pnr = insertBooking(
	                        con, passenger, train, racSeats, "RAC");
	
	                result.append("\nRAC: ")
	                      .append(racSeats)
	                      .append(" seat(s), PNR: ")
	                      .append(pnr);
	
	                remaining -= racSeats;
	            }
	
	            // 4. Allocate Waiting List seats (maximum 5)
	            int waitingAvailable = Math.max(0, 5 - waitingCount);
	            int waitingSeats = Math.min(waitingAvailable, remaining);
	
	            if (waitingSeats > 0) {
	
	                String pnr = insertBooking(
	                        con, passenger, train, waitingSeats, "WAITING");
	
	                result.append("\nWaiting List: ")
	                      .append(waitingSeats)
	                      .append(" seat(s), PNR: ")
	                      .append(pnr);
	
	                remaining -= waitingSeats;
	            }
	
	            // 5. Commit accepted bookings
	            int acceptedSeats = seats - remaining;
	
	            if (acceptedSeats == 0) {
	                con.rollback();
	                System.out.println(
	                        "No seats available. RAC and Waiting List are full!");
	                return;
	            }
	
	            con.commit();
	
	            System.out.println("\n===== BOOKING RESULT =====");
	            System.out.println(result);
	
	            if (remaining > 0) {
	                System.out.println("\nRejected: " + remaining
	                        + " seat(s) because RAC and Waiting List are full.");
	            }
	
	            System.out.println("\nTotal accepted seats: " + acceptedSeats);
	
	        } catch (SQLException e) {
	            con.rollback();
	            throw e;
	
	        } finally {
	            con.setAutoCommit(true);
	        }
	
	    } catch (SQLException e) {
	        System.out.println("Booking Failed: " + e.getMessage());
	    }
	}
	
	private String insertBooking(Connection con, Passenger passenger,
	        Train train, int seats, String status) throws SQLException {
	
		String pnr = "PNR" + UUID.randomUUID()
        .toString().substring(0, 8).toUpperCase();
	
	    String sql = "INSERT INTO bookings "
	            + "(pnr_number, passenger_id, train_number, seats_booked, "
	            + "booking_status) VALUES(?,?,?,?,?)";
	
	    try (PreparedStatement ps = con.prepareStatement(sql)) {
	
	        ps.setString(1, pnr);
	        ps.setInt(2, passenger.getPassengerId());
	        ps.setInt(3, train.getTrainNumber());
	        ps.setInt(4, seats);
	        ps.setString(5, status);
	
	        ps.executeUpdate();
	    }
	
	    return pnr;
	}
	
	private int countSeatsByStatus(Connection con, int trainNumber,
	        String status) throws SQLException {
	
	    String sql = "SELECT COALESCE(SUM(seats_booked), 0) "
	            + "FROM bookings "
	            + "WHERE train_number=? AND booking_status=?";
	
	    try (PreparedStatement ps = con.prepareStatement(sql)) {
	
	        ps.setInt(1, trainNumber);
	        ps.setString(2, status);
	
	        ResultSet rs = ps.executeQuery();
	
	        if (rs.next()) {
	            return rs.getInt(1);
	        }
	    }
	
	    return 0;
	}
    
    public void viewPassengerBookings(int passengerId) {

        String sql = "SELECT b.*, t.train_name FROM bookings b "
                   + "JOIN trains t ON b.train_number=t.train_number "
                   + "WHERE b.passenger_id=? ORDER BY b.booking_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, passengerId);
            ResultSet rs = ps.executeQuery();

            boolean found = false;

            while (rs.next()) {
                found = true;
                displayBookingRow(rs);
            }

            if (!found) {
                System.out.println("No bookings found!");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void searchBooking(String pnr, int passengerId) {

        String sql = "SELECT b.*, t.train_name FROM bookings b "
                   + "JOIN trains t ON b.train_number=t.train_number "
                   + "WHERE b.pnr_number=? AND b.passenger_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, pnr);
            ps.setInt(2, passengerId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                displayBookingRow(rs);
            } else {
                System.out.println("Ticket Not Found!");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    private void displayBookingRow(ResultSet rs) throws SQLException {

        System.out.println("\n===== BOOKING DETAILS =====");
        System.out.println("PNR: " + rs.getString("pnr_number"));
        System.out.println("Train: " + rs.getString("train_name"));
        System.out.println("Train Number: " + rs.getInt("train_number"));
        System.out.println("Seats: " + rs.getInt("seats_booked"));
        System.out.println("Status: " + rs.getString("booking_status"));
    }

    public void cancelTicket(String pnr, int passengerId, int seatsToCancel) {

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                String sql = "SELECT booking_status, train_number, seats_booked "
                        + "FROM bookings "
                        + "WHERE pnr_number=? AND passenger_id=? FOR UPDATE";

                String status;
                int trainNumber;
                int bookedSeats;

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, pnr);
                    ps.setInt(2, passengerId);

                    ResultSet rs = ps.executeQuery();

                    if (!rs.next()) {
                        System.out.println("Booking not found!");
                        con.rollback();
                        return;
                    }

                    status = rs.getString("booking_status");
                    trainNumber = rs.getInt("train_number");
                    bookedSeats = rs.getInt("seats_booked");
                }

                if (status.equals("CANCELLED")) {
                    System.out.println("This ticket is already cancelled.");
                    con.rollback();
                    return;
                }

                if (seatsToCancel <= 0 || seatsToCancel > bookedSeats) {
                    System.out.println("Invalid number of seats to cancel.");
                    con.rollback();
                    return;
                }

                int remainingSeats = bookedSeats - seatsToCancel;

                if (remainingSeats == 0) {
                    String updateSql = "UPDATE bookings SET booking_status='CANCELLED' "
                            + "WHERE pnr_number=?";

                    try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                        ps.setString(1, pnr);
                        ps.executeUpdate();
                    }

                } else {
                    String updateSql = "UPDATE bookings SET seats_booked=? "
                            + "WHERE pnr_number=?";

                    try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                        ps.setInt(1, remainingSeats);
                        ps.setString(2, pnr);
                        ps.executeUpdate();
                    }
                }

                if (status.equals("CONFIRMED")) {

                    String trainSql = "UPDATE trains "
                            + "SET available_seats = LEAST(total_seats, available_seats + ?) "
                            + "WHERE train_number=?";

                    try (PreparedStatement ps = con.prepareStatement(trainSql)) {
                        ps.setInt(1, seatsToCancel);
                        ps.setInt(2, trainNumber);
                        ps.executeUpdate();
                    }

                    // First promote RAC passengers to Confirmed
                    promoteRAC(con, trainNumber);

                    // Then fill available RAC positions from Waiting List
                    promoteWaitingToRAC(con, trainNumber);

                } else if (status.equals("RAC")) {

                    // When RAC is cancelled, promote Waiting List passengers
                    promoteWaitingToRAC(con, trainNumber);
                }

                con.commit();

                System.out.println("\nCancellation Successful!");
                System.out.println("Cancelled Seats: " + seatsToCancel);
                System.out.println("Remaining Seats: " + remainingSeats);

                if (remainingSeats == 0) {
                    System.out.println("Your entire booking has been cancelled.");
                } else {
                    System.out.println("Your PNR remains active: " + pnr);
                }

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Cancellation Failed: " + e.getMessage());
        }
    }


	private void promoteRAC(Connection con, int trainNumber)
	        throws SQLException {
	
	    while (true) {
	
	        // Step 1: Check available confirmed seats
	        int availableSeats = 0;
	
	        String seatSql = "SELECT available_seats FROM trains "
	                + "WHERE train_number=?";
	
	        try (PreparedStatement ps = con.prepareStatement(seatSql)) {
	
	            ps.setInt(1, trainNumber);
	
	            try (ResultSet rs = ps.executeQuery()) {
	                if (rs.next()) {
	                    availableSeats = rs.getInt("available_seats");
	                }
	            }
	        }
	
	        // Stop if no confirmed seats are available
	        if (availableSeats <= 0) {
	            return;
	        }
	
	        // Step 2: Get the oldest RAC booking
	        String pnr = null;
	        int passengerId = 0;
	        int racSeats = 0;
	
	        String sql = "SELECT pnr_number, passenger_id, seats_booked "
	                + "FROM bookings WHERE train_number=? "
	                + "AND booking_status='RAC' "
	                + "ORDER BY booking_date LIMIT 1 FOR UPDATE";
	
	        try (PreparedStatement ps = con.prepareStatement(sql)) {
	
	            ps.setInt(1, trainNumber);
	
	            try (ResultSet rs = ps.executeQuery()) {
	
	                if (rs.next()) {
	                    pnr = rs.getString("pnr_number");
	                    passengerId = rs.getInt("passenger_id");
	                    racSeats = rs.getInt("seats_booked");
	                }
	            }
	        }
	
	        // Stop if no RAC booking exists
	        if (pnr == null) {
	            return;
	        }
	
	        // Step 3: Calculate how many seats can be confirmed
	        int moveSeats = Math.min(racSeats, availableSeats);
	
	        int remainingSeats = racSeats - moveSeats;
	
	        // Step 4: If all RAC seats can be confirmed
	        if (remainingSeats == 0) {
	
	            updateStatus(con, pnr, "CONFIRMED");
	
	        } else {
	
	            // Keep remaining seats in the original RAC PNR
	            String updateSql = "UPDATE bookings SET seats_booked=? "
	                    + "WHERE pnr_number=?";
	
	            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
	
	                ps.setInt(1, remainingSeats);
	                ps.setString(2, pnr);
	                ps.executeUpdate();
	            }
	
	            // Create a new PNR for the confirmed seats
	            String newPnr = insertSplitBooking(
	                    con, passengerId, trainNumber,
	                    moveSeats, "CONFIRMED");
	
	            System.out.println("New Confirmed PNR: " + newPnr);
	        }
	
	        // Step 5: Reduce available confirmed seats
	        String updateTrainSql = "UPDATE trains "
	                + "SET available_seats = available_seats - ? "
	                + "WHERE train_number=?";
	
	        try (PreparedStatement ps =
	                con.prepareStatement(updateTrainSql)) {
	
	            ps.setInt(1, moveSeats);
	            ps.setInt(2, trainNumber);
	            ps.executeUpdate();
	        }
	
	        System.out.println(
	                moveSeats + " RAC seat(s) promoted to Confirmed.");
	    }
	}


	private void promoteWaitingToRAC(Connection con, int trainNumber)
	        throws SQLException {
	
	    while (true) {
	
	        // Step 1: Count seats already occupied in RAC
	        int racSeats = countSeatsByStatus(con, trainNumber, "RAC");
	
	        // RAC limit is 2 seats
	        int racAvailable = 2 - racSeats;
	
	        // Stop if RAC is full
	        if (racAvailable <= 0) {
	            return;
	        }
	
	        // Step 2: Find the oldest Waiting List booking
	        String pnr = null;
	        int passengerId = 0;
	        int waitingSeats = 0;
	
	        String sql = "SELECT pnr_number, passenger_id, seats_booked "
	                + "FROM bookings WHERE train_number=? "
	                + "AND booking_status='WAITING' "
	                + "ORDER BY booking_date LIMIT 1 FOR UPDATE";
	
	        try (PreparedStatement ps = con.prepareStatement(sql)) {
	
	            ps.setInt(1, trainNumber);
	
	            try (ResultSet rs = ps.executeQuery()) {
	
	                if (rs.next()) {
	                    pnr = rs.getString("pnr_number");
	                    passengerId = rs.getInt("passenger_id");
	                    waitingSeats = rs.getInt("seats_booked");
	                }
	            }
	        }
	
	        // Stop if no Waiting List booking exists
	        if (pnr == null) {
	            return;
	        }
	
	        // Step 3: Calculate how many seats can move to RAC
	        int moveSeats = Math.min(waitingSeats, racAvailable);
	
	        int remainingSeats = waitingSeats - moveSeats;
	
	        // Step 4: If all Waiting List seats can move to RAC
	        if (remainingSeats == 0) {
	
	            updateStatus(con, pnr, "RAC");
	
	        } else {
	
	            // Keep remaining seats in the original Waiting List PNR
	            String updateSql = "UPDATE bookings SET seats_booked=? "
	                    + "WHERE pnr_number=?";
	
	            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
	
	                ps.setInt(1, remainingSeats);
	                ps.setString(2, pnr);
	                ps.executeUpdate();
	            }
	
	            // Create a new PNR for the seats moved to RAC
	            String newPnr = insertSplitBooking(
	                    con, passengerId, trainNumber,
	                    moveSeats, "RAC");
	
	            System.out.println("New RAC PNR: " + newPnr);
	        }
	
	        System.out.println(
	                moveSeats + " Waiting List seat(s) promoted to RAC.");
	    }
	}


    private void updateStatus(Connection con, String pnr, String status)
            throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE bookings SET booking_status=? WHERE pnr_number=?")) {

            ps.setString(1, status);
            ps.setString(2, pnr);
            ps.executeUpdate();
        }
    }
    

	private String insertSplitBooking(Connection con, int passengerId,
	        int trainNumber, int seats, String status) throws SQLException {
	
	    // Generate a new PNR number
	    String pnr = "PNR" + UUID.randomUUID()
	            .toString().substring(0, 8).toUpperCase();
	
	    // Insert the new booking into the database
	    String sql = "INSERT INTO bookings "
	            + "(pnr_number, passenger_id, train_number, seats_booked, "
	            + "booking_status) VALUES(?,?,?,?,?)";
	
	    try (PreparedStatement ps = con.prepareStatement(sql)) {
	
	        ps.setString(1, pnr);
	        ps.setInt(2, passengerId);
	        ps.setInt(3, trainNumber);
	        ps.setInt(4, seats);
	        ps.setString(5, status);
	
	        ps.executeUpdate();
	    }
	
	    return pnr;
	}


    public void viewQueues(int trainNumber) {
        queueManager.viewQueues(trainNumber);
    }
    
    public void viewAllBookings() {

        String sql = "SELECT b.*, t.train_name, p.name "
                   + "FROM bookings b "
                   + "JOIN trains t ON b.train_number = t.train_number "
                   + "JOIN passengers p ON b.passenger_id = p.passenger_id "
                   + "ORDER BY b.booking_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            System.out.println("\n========== ALL BOOKINGS ==========");

            while (rs.next()) {

                found = true;

                System.out.println("\n--------------------------------");
                System.out.println("PNR: " + rs.getString("pnr_number"));
                System.out.println("Passenger: " + rs.getString("name"));
                System.out.println("Passenger ID: " + rs.getInt("passenger_id"));
                System.out.println("Train Name: " + rs.getString("train_name"));
                System.out.println("Train Number: " + rs.getInt("train_number"));
                System.out.println("Seats Booked: " + rs.getInt("seats_booked"));
                System.out.println("Booking Status: " + rs.getString("booking_status"));
                System.out.println("Booking Date: " + rs.getTimestamp("booking_date"));
            }

            if (!found) {
                System.out.println("No bookings found!");
            }

            System.out.println("--------------------------------");

        } catch (SQLException e) {
            System.out.println("Unable to View Bookings: " + e.getMessage());
        }
    }
}
