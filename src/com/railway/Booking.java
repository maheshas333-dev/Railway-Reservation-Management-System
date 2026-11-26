package com.railway;

public class Booking {

    private String pnrNumber;
    private Passenger passenger;
    private Train train;
    private int seatsBooked;
    private String bookingStatus;

    public Booking(String pnrNumber, Passenger passenger,
                   Train train, int seatsBooked) {

        this.pnrNumber = pnrNumber;
        this.passenger = passenger;
        this.train = train;
        this.seatsBooked = seatsBooked;
        this.bookingStatus = "CONFIRMED";
    }

    public String getPnrNumber() {
        return pnrNumber;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public Train getTrain() {
        return train;
    }

    public int getSeatsBooked() {
        return seatsBooked;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(String status) {
        bookingStatus = status;
    }

    public void displayTicket() {

        System.out.println("\n===== TICKET DETAILS =====");
        System.out.println("PNR: " + pnrNumber);
        System.out.println("Passenger: " + passenger.getName());
        System.out.println("Train: " + train.getTrainName());
        System.out.println("Train Number: " + train.getTrainNumber());
        System.out.println("Seats: " + seatsBooked);
        System.out.println("Status: " + bookingStatus);
    }
}
