
package com.railway;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        PassengerManager passengerManager = new PassengerManager();
        AdminManager adminManager = new AdminManager();

        int choice;

        do {
            System.out.println("\n===== RAILWAY RESERVATION SYSTEM =====");
            System.out.println("1. Passenger Registration");
            System.out.println("2. Passenger Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");

            System.out.print("\nEnter your choice: ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid input! Please enter a number.");
                sc.nextLine();
                choice = 0;
            } else {
                choice = sc.nextInt();
                sc.nextLine();
            }

            switch (choice) {

                case 1:
                    System.out.println("\n===== PASSENGER REGISTRATION =====");

                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter Email: ");
                    String email = sc.nextLine();

                    System.out.print("Enter Phone: ");
                    String phone = sc.nextLine();

                    System.out.print("Enter Password: ");
                    String password = sc.nextLine();

                    passengerManager.registerPassenger(
                            name, email, phone, password);

                    break;

                case 2:
                    System.out.println("\n===== PASSENGER LOGIN =====");

                    System.out.print("Enter Email: ");
                    String loginEmail = sc.nextLine();

                    System.out.print("Enter Password: ");
                    String loginPassword = sc.nextLine();

                    Passenger loggedInPassenger =
                            passengerManager.loginPassenger(
                                    loginEmail, loginPassword);

                    if (loggedInPassenger != null) {

                        System.out.println("\nLogin Successful!");

                        PassengerDashboard passengerDashboard =
                                new PassengerDashboard();

                        passengerDashboard.showDashboard(
                                sc, loggedInPassenger);
                    }

                    break;

                case 3:
                    System.out.println("\n===== ADMIN LOGIN =====");

                    System.out.print("Enter Admin Username: ");
                    String adminUsername = sc.nextLine();

                    System.out.print("Enter Admin Password: ");
                    String adminPassword = sc.nextLine();

                    Admin admin = adminManager.login(
                            adminUsername, adminPassword);

                    if (admin != null) {

                        System.out.println("\nAdmin Login Successful!");

                        AdminDashboard adminDashboard =
                                new AdminDashboard();

                        adminDashboard.showDashboard(sc);
                    }

                    break;

                case 4:
                    System.out.println(
                            "\nThank you for using Railway Reservation System!");
                    break;

                default:
                    System.out.println("Invalid Choice! Please try again.");
            }

        } while (choice != 4);

        sc.close();
    }
}
