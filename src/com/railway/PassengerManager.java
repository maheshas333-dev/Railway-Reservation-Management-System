package com.railway;

import java.sql.*;

public class PassengerManager {

    public void registerPassenger(String name, String email,
                                  String phone, String password) {

        String sql = "INSERT INTO passengers(name,email,phone,password) "
                   + "VALUES(?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, password);

            ps.executeUpdate();
            System.out.println("Registration Successful!");

        } catch (SQLException e) {
            System.out.println("Registration Failed: " + e.getMessage());
        }
    }

    public Passenger loginPassenger(String email, String password) {

        String sql = "SELECT * FROM passengers WHERE email=? AND password=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                return new Passenger(
                    rs.getInt("passenger_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("password")
                );
            }

        } catch (SQLException e) {
            System.out.println("Login Error: " + e.getMessage());
        }

        System.out.println("Invalid Email or Password!");
        return null;
    }

    public void viewPassengers() {

        String sql = "SELECT * FROM passengers";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println("\nPassenger ID: "
                        + rs.getInt("passenger_id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Phone: " + rs.getString("phone"));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
