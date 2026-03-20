/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.airlinemangementsystem;

/**
 *
 * @author Admin
 */


import java.io.*;
import java.time.LocalDate;
import java.util.Scanner;


abstract class FileHandler {
    private String fileName;

    public FileHandler(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }

    public abstract void save();
    public abstract void showDetails();

    protected void writeToFile(String data) {
        try (FileWriter writer = new FileWriter(fileName, true)) {
            writer.write(data + "\n");
        } catch (IOException e) {
            System.out.println("Error writing to file: " + fileName);
        }
    }
}


class Flight extends FileHandler {
    private String flightID;
    private String destination;
    private String date;

    public Flight(String ID, String dest, String dat) {
        super("flights.txt");
        this.flightID = ID;
        this.destination = dest;
        this.date = dat;
    }


    public String getFlightID() {
        return flightID;
    }

    public String getDestination() {
        return destination;
    }

    public String getDate() {
        return date;
    }

 
    public void save() {
        writeToFile(flightID + "," + destination + "," + date);
        System.out.println("Flight saved!");
    }

    public void showDetails() {
        System.out.printf("%-10s %-15s %-12s\n", flightID, destination, date);
    }
}

class Passenger extends FileHandler {
    private String passengerName;
    private String flightID;
    private String seatNumber;

    public Passenger(String name, String ID, String seatNum) {
        super("passengers.txt");
        this.passengerName = name;
        this.flightID = ID;
        this.seatNumber = seatNum;
    }

   
    public String getPassengerName() {
        return passengerName;
    }

    public String getFlightID() {
        return flightID;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void save() {
        writeToFile(passengerName + "," + flightID + "," + seatNumber);
        System.out.println("Passenger added!");
    }
    public void showDetails() {
        System.out.printf("%-12s %-10s %-8s\n", passengerName, flightID, seatNumber);
    }
}
public class AirlineManagementSystem {
    static Scanner scan = new Scanner(System.in);

    public static void main(String[] args) {
        int option = 0;
        System.out.println("=== Welcome to Airline Management System ===");

        while (option != 7) {
            showMainMenu();
            System.out.print("Select option: ");
            option = scan.nextInt();
            scan.nextLine();

            switch (option) {
                case 1:
                    addFlight();
                    break;
                case 2:
                    removeFlight();
                    break;
                case 3:
                    viewFlight();
                    break;
                case 4:
                    addPassenger();
                    break;
                case 5:
                    removePassenger();
                    break;
                case 6:
                    viewPassenger();
                    break;
                case 7:
                    System.out.println("Thanks for using, Good bye");
                    break;
                default:
                    System.out.println("Invalid choice, try again");
                       
            }
        }
    }

    static void showMainMenu() {
        System.out.println("==========================");
        System.out.println("1. Add new flight");
        System.out.println("2. Remove flight");
        System.out.println("3. View all flights");
        System.out.println("4. Add passenger");
        System.out.println("5. Remove passenger");
        System.out.println("6. View all passengers");
        System.out.println("7. Exit Program");
        System.out.println("==========================");
    }

    static void addFlight() {
        System.out.println("\n=== Adding New Flight ===");
        System.out.print("Enter flightID: ");
        String flightID = scan.nextLine();

        if (checkFlightExists(flightID)) {
            System.out.println("This flight already exists.");
            return;
        }

        System.out.print("Enter destination: ");
        String destination = scan.nextLine();
        String today = LocalDate.now().toString();

        Flight newFlight = new Flight(flightID, destination, today);
        newFlight.save();
    }

    static boolean checkFlightExists(String flightID) {
        try {
            File file = new File("flights.txt");
            if (!file.exists())
                
            return false;

            Scanner readFile = new Scanner(file);
            while (readFile.hasNextLine()) {
                String[] parts = readFile.nextLine().split(",");
                if (parts[0].equals(flightID)) {
                    readFile.close();
                    return true;
                }
            }
            readFile.close();
        } catch (Exception e) {
            System.out.println("Error checking flights file");
        }
        return false;
    }

    static void removeFlight() {
        System.out.println("\n=== Removing Flight ===");
        System.out.print("Enter FlightID to remove: ");
        String flightToRemove = scan.nextLine();

        File originalFile = new File("flights.txt");
        File tempFile = new File("temp_flights.txt");

        boolean foundFlight = false;

        try {
            if (!originalFile.exists()) {
                System.out.println("No flight file found!");
                return;
            }
            Scanner reader = new Scanner(originalFile);
            FileWriter writer = new FileWriter(tempFile);

            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                String[] parts = line.split(",");

                if (parts[0].equals(flightToRemove)) {
                    foundFlight = true;
                    System.out.println("Removing flight: " + flightToRemove);
                } else {
                    writer.write(line + "\n");
                }
            }
            reader.close();
            writer.close();

            if (foundFlight) {
                originalFile.delete();
                tempFile.renameTo(originalFile);
                System.out.println("Flight removed successfully!");
            } else {
                tempFile.delete();
                System.out.println("Flight not found.");
            }
        } catch (Exception e) {
            System.out.println("Error removing flight!");
        }
    }

    static void viewFlight() {
        System.out.println("\n=== All Flights ===");

        try {
            File file = new File("flights.txt");
            if (!file.exists()) {
                System.out.println("No flights found");
                return;
            }

            Scanner reader = new Scanner(file);
            System.out.printf("%-10s %-15s %-12s\n", "FlightID", "Destination", "Date");
            System.out.println("-------------------------------------------------");

            int count = 0;
            while (reader.hasNextLine()) {
                String[] data = reader.nextLine().split(",");
                if (data.length >= 3) {
                    Flight f = new Flight(data[0], data[1], data[2]);
                    f.showDetails();
                    count++;
                }
            }

            if (count == 0) {
                System.out.println("No flights in the system.");
            } else {
                System.out.println("-------------------------------------------------");
                System.out.println("Total flights: " + count + "\n");
            }
            reader.close();
        } catch (Exception e) {
            System.out.println("Error reading flight file.");
        }
    }

    static void addPassenger() {
        System.out.println("\n=== Adding Passenger ===");

        System.out.print("Enter name: ");
        String name = scan.nextLine();

        System.out.print("Enter flight ID: ");
        String flightNum = scan.nextLine();

        if (!checkFlightExists(flightNum)) {
            System.out.println("FlightID doesn't exist.");
            return;
        }

        System.out.print("Enter seat number: ");
        String seatNum = scan.nextLine();

        if (checkSeatTaken(flightNum, seatNum)) {
            System.out.println("Seat already taken.");
            return;
        }

        Passenger p = new Passenger(name, flightNum, seatNum);
        p.save();
    }

    static boolean checkSeatTaken(String flightNum, String seatNum) {
        try {
            File file = new File("passengers.txt");
            if (!file.exists()) return false;

            Scanner reader = new Scanner(file);
            while (reader.hasNextLine()) {
                String[] parts = reader.nextLine().split(",");
                if (parts[1].equals(flightNum) && parts[2].equals(seatNum)) {
                    reader.close();
                    return true;
                }
            }
            reader.close();
        } catch (Exception e) {
            System.out.println("Error checking seat availability.");
        }
        return false;
    }

    static void removePassenger() {
        System.out.println("\n=== Removing Passenger ===");

        System.out.print("Enter name: ");
        String name = scan.nextLine();

        System.out.print("Enter flight ID: ");
        String flightNum = scan.nextLine();

        File originalFile = new File("passengers.txt");
        File tempFile = new File("temp_passengers.txt");

        boolean foundPassenger = false;

        try {
            if (!originalFile.exists()) {
                System.out.println("No passengers found.");
                return;
            }

            Scanner reader = new Scanner(originalFile);
            FileWriter writer = new FileWriter(tempFile);

            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                String[] parts = line.split(",");

                if (parts[0].equals(name) && parts[1].equals(flightNum)) {
                    foundPassenger = true;
                    System.out.println("Removing: " + name);
                } else {
                    writer.write(line + "\n");
                }
            }

            reader.close();
            writer.close();

            if (foundPassenger) {
                originalFile.delete();
                tempFile.renameTo(originalFile);
                System.out.println("Passenger removed.");
            } else {
                tempFile.delete();
                System.out.println("Passenger not found.");
            }
        } catch (Exception e) {
            System.out.println("Error removing passenger.");
        }
    }

    static void viewPassenger() {
        System.out.println("\n=== All Passengers ===");

        try {
            File file = new File("passengers.txt");
            if (!file.exists()) {
                System.out.println("No passengers found.");
                return;
            }

            Scanner reader = new Scanner(file);
            System.out.printf("%-12s %-10s %-8s\n", "Name", "FlightID", "Seat");
            System.out.println("--------------------------------------------");

            int count = 0;
            while (reader.hasNextLine()) {
                String[] data = reader.nextLine().split(",");
                if (data.length >= 3) {
                    Passenger p = new Passenger(data[0], data[1], data[2]);
                    p.showDetails();
                    count++;
                }
            }

            if (count == 0) {
                System.out.println("No passengers found.");
            } else {
                System.out.println("--------------------------------------------");
                System.out.println("Total Passengers: " + count + "\n");
            }
            reader.close();
        } catch (Exception e) {
            System.out.println("Error reading passenger file.");
        }
    }
}
