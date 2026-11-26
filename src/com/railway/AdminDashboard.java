
package com.railway;

import java.util.Scanner;

public class AdminDashboard {

    public void showDashboard(Scanner sc) {

        TrainManager trainManager = new TrainManager();
        PassengerManager passengerManager = new PassengerManager();
        BookingManager bookingManager = new BookingManager();

        int choice;

        do {
            System.out.println("\n===== ADMIN DASHBOARD =====");

            System.out.println("1. Add Train");
            System.out.println("2. View All Trains");
            System.out.println("3. Update Train");
            System.out.println("4. Delete Train");
            System.out.println("5. View All Passengers");
            System.out.println("6. View All Bookings");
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
                	System.out.println("\n===== ADD NEW TRAIN =====");

                	int trainNumber = readInteger(sc, "Enter Train Number: ");
                	sc.nextLine();

                	System.out.print("Enter Train Name: ");
                	String trainName = sc.nextLine();

                	System.out.print("Enter Source: ");
                	String source = sc.nextLine();

                	System.out.print("Enter Destination: ");
                	String destination = sc.nextLine();

                	int totalSeats = readInteger(sc, "Enter Total Seats: ");
                	sc.nextLine();

                    if (trainNumber <= 0 || totalSeats <= 0
                            || trainName.trim().isEmpty()
                            || source.trim().isEmpty()
                            || destination.trim().isEmpty()
                            || source.equalsIgnoreCase(destination)) {

                        System.out.println("Invalid Train Details!");
                        break;
                    }

                    Train train = new Train(
                            trainNumber,
                            trainName,
                            source,
                            destination,
                            totalSeats,
                            totalSeats);

                    trainManager.addTrain(train);
                    break;

                case 2:
                    System.out.println("\n===== ALL TRAINS =====");
                    trainManager.viewTrains();
                    break;

                case 3:
                    System.out.println("\n===== UPDATE TRAIN =====");

                    System.out.print("Enter Train Number: ");
                    int updateNumber = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter New Train Name: ");
                    String newName = sc.nextLine();

                    System.out.print("Enter New Source: ");
                    String newSource = sc.nextLine();

                    System.out.print("Enter New Destination: ");
                    String newDestination = sc.nextLine();

                    trainManager.updateTrain(
                            updateNumber,
                            newName,
                            newSource,
                            newDestination);
                    break;

                case 4:
                    System.out.println("\n===== DELETE TRAIN =====");

                    System.out.print("Enter Train Number: ");
                    int deleteNumber = sc.nextInt();
                    sc.nextLine();

                    trainManager.deleteTrain(deleteNumber);
                    break;

                case 5:
                    System.out.println("\n===== ALL PASSENGERS =====");
                    passengerManager.viewPassengers();
                    break;

                case 6:
                    System.out.println("\n===== ALL BOOKINGS =====");
                    bookingManager.viewAllBookings();
                    break;

                case 7:
                    System.out.println("\n===== RAC AND WAITING LIST =====");

                    System.out.print("Enter Train Number: ");
                    int queueTrainNumber = sc.nextInt();
                    sc.nextLine();

                    bookingManager.viewQueues(queueTrainNumber);
                    break;

                case 8:
                    System.out.println("\nAdmin Logged Out Successfully!");
                    break;

                default:
                    System.out.println("Invalid Choice! Please try again.");
            }

        } while (choice != 8);
    }
    

	private int readInteger(Scanner sc, String message) {
	
	    while (true) {
	        System.out.print(message);
	
	        if (sc.hasNextInt()) {
	            return sc.nextInt();
	        } else {
	            System.out.println("Invalid input! Please enter numbers only.");
	            sc.nextLine();
	        }
	    }
	}

}
