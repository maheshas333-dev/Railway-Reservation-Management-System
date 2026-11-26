package com.railway;

import java.sql.*;

public class TrainManager {

    public void addTrain(Train train) {

        String sql = "INSERT INTO trains VALUES(?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, train.getTrainNumber());
            ps.setString(2, train.getTrainName());
            ps.setString(3, train.getSource());
            ps.setString(4, train.getDestination());
            ps.setInt(5, train.getTotalSeats());
            ps.setInt(6, train.getAvailableSeats());

            ps.executeUpdate();
            System.out.println("Train Added Successfully!");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void viewTrains() {

        String sql = "SELECT * FROM trains";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Train t = new Train(
                    rs.getInt("train_number"),
                    rs.getString("train_name"),
                    rs.getString("source"),
                    rs.getString("destination"),
                    rs.getInt("total_seats"),
                    rs.getInt("available_seats")
                );

                t.displayTrain();
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public Train getTrainByNumber(int trainNumber) {

        String sql = "SELECT * FROM trains WHERE train_number=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, trainNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Train(
                    rs.getInt("train_number"),
                    rs.getString("train_name"),
                    rs.getString("source"),
                    rs.getString("destination"),
                    rs.getInt("total_seats"),
                    rs.getInt("available_seats")
                );
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    public void searchTrain(int trainNumber) {

        Train train = getTrainByNumber(trainNumber);

        if (train != null) {
            train.displayTrain();
        } else {
            System.out.println("Train Not Found!");
        }
    }


	public void searchAvailableTrains(String source, String destination) {
	
	    String sql = "SELECT * FROM trains "
	               + "WHERE LOWER(source)=LOWER(?) "
	               + "AND LOWER(destination)=LOWER(?) "
	               + "AND available_seats > 0";
	
	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql)) {
	
	        ps.setString(1, source.trim());
	        ps.setString(2, destination.trim());
	
	        ResultSet rs = ps.executeQuery();
	
	        boolean found = false;
	
	        System.out.println("\n===== AVAILABLE TRAINS =====");
	
	        while (rs.next()) {
	
	            found = true;
	
	            Train train = new Train(
	                    rs.getInt("train_number"),
	                    rs.getString("train_name"),
	                    rs.getString("source"),
	                    rs.getString("destination"),
	                    rs.getInt("total_seats"),
	                    rs.getInt("available_seats")
	            );
	
	            train.displayTrain();
	        }
	
	        if (!found) {
	            System.out.println("\nSorry! No available trains found from "
	                    + source + " to " + destination + ".");
	            System.out.println("Please try another route.");
	        }
	
	    } catch (SQLException e) {
	        System.out.println("Error searching available trains: "
	                + e.getMessage());
	    }
	}

    public void updateTrain(int trainNumber, String name,
                            String source, String destination) {

        String sql = "UPDATE trains SET train_name=?, source=?, "
                   + "destination=? WHERE train_number=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, source);
            ps.setString(3, destination);
            ps.setInt(4, trainNumber);

            int rows = ps.executeUpdate();

            System.out.println(rows > 0 ? "Train Updated!" : "Train Not Found!");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void deleteTrain(int trainNumber) {

        String sql = "DELETE FROM trains WHERE train_number=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, trainNumber);

            int rows = ps.executeUpdate();

            System.out.println(rows > 0 ? "Train Deleted!" : "Train Not Found!");

        } catch (SQLException e) {
            System.out.println("Cannot delete train: " + e.getMessage());
        }
    }
}
