package com.railway;

import java.util.Scanner;

public class PassengerDashboard {

    public void showDashboard(Scanner sc, Passenger loggedInPassenger) {

        TrainManager trainManager = new TrainManager();
        BookingManager bookingManager = new BookingManager();

        int choice;

        do {
            System.out.println("\n===== PASSENGER DASHBOARD =====");

            System.out.println("Welcome, " + loggedInPassenger.getName());

            System.out.println("\n1. Search Train");
            System.out.println("2. Search Available Trains");
            System.out.println("3. Book Train Ticket");
            System.out.println("4. View My Bookings");
            System.out.println("5. Search My Ticket");
            System.out.println("6. Cancel My Ticket");
            System.out.println("7. View RAC and Waiting List");
            System.out.println("8. Logout");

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
                    System.out.print("Enter Train Number: ");
                    int searchNumber = sc.nextInt();
                    sc.nextLine();

                    trainManager.searchTrain(searchNumber);
                    break;

                case 2:
                    System.out.print("Enter Source: ");
                    String from = sc.nextLine();

                    System.out.print("Enter Destination: ");
                    String to = sc.nextLine();

                    trainManager.searchAvailableTrains(from, to);
                    break;

                case 3:
                    System.out.print("Enter Train Number: ");
                    int trainNumber = sc.nextInt();

                    Train selectedTrain =
                            trainManager.getTrainByNumber(trainNumber);

                    if (selectedTrain == null) {
                        System.out.println("Train Not Found!");
                        break;
                    }

                    System.out.print("Enter Number of Seats: ");
                    int seats = sc.nextInt();
                    sc.nextLine();

                    bookingManager.bookTicket(
                            loggedInPassenger, selectedTrain, seats);
                    break;

                case 4:
                    bookingManager.viewPassengerBookings(
                            loggedInPassenger.getPassengerId());
                    break;

                case 5:
                    System.out.print("Enter PNR Number: ");
                    String pnr = sc.nextLine();

                    bookingManager.searchBooking(
                            pnr, loggedInPassenger.getPassengerId());
                    break;

                case 6:
                    System.out.print("Enter PNR Number: ");
                    String cancelPnr = sc.nextLine();

                    System.out.print("Enter Number of Seats to Cancel: ");
                    int cancelSeats = sc.nextInt();
                    sc.nextLine();

                    bookingManager.cancelTicket(
                            cancelPnr,
                            loggedInPassenger.getPassengerId(),
                            cancelSeats);
                    break;

                case 7:
                    System.out.print("Enter Train Number: ");
                    int queueTrainNumber = sc.nextInt();
                    sc.nextLine();

                    bookingManager.viewQueues(queueTrainNumber);
                    break;

                case 8:
                    System.out.println(
                            "\nPassenger Logged Out Successfully!");
                    break;

                default:
                    System.out.println("Invalid Choice! Please try again.");
            }

        } while (choice != 8);
    }
}
