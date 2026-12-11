package com.tharun.parking;

import java.io.IOException;
import java.util.Arrays;
import java.util.Scanner;

import static java.lang.System.out;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        var fileManager = new FileManager();
        ParkingService service;
        try {
            service = new ParkingService(fileManager.loadEntries(), fileManager);
        } catch (IOException e) {
            out.println("Cannot start: " + e.getMessage());
            return;
        }

        while (true) {
            showMenu();
            var choice = readInt("Choose option: ");
            switch (choice) {
                case 1 -> recordEntry(service);
                case 2 -> out.println("Slots: " + Arrays.toString(service.getSlots()));
                case 3 -> recordExit(service);
                case 4 -> showHistory(service);
                case 5 -> showReports(service);
                case 0 -> {
                    out.println("Goodbye.");
                    return;
                }
                default -> out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void showMenu() {
        out.println();
        out.println("PARKING MENU");
        out.println("1. Record vehicle entry");
        out.println("2. View five slots");
        out.println("3. Record vehicle exit");
        out.println("4. View entry history");
        out.println("5. View reports");
        out.println("0. Exit");
    }

    private static void recordEntry(ParkingService service) {
        out.print("Vehicle number: ");
        var number = scanner.nextLine();
        var type = readInt("Vehicle type: 1 TwoWheeler or 2 FourWheeler: ");
        try {
            var e = service.parkVehicle(number, type);
            out.println("Entry " + e.getId() + " saved. Slot: " + e.getSlotNumber()
                    + " | Status: " + e.getStatus());
        } catch (IllegalArgumentException ex) {
            out.println(ex.getMessage());
        } catch (IOException ex) {
            out.println("Could not save: " + ex.getMessage());
        }
    }

    private static void recordExit(ParkingService service) {
        var id = readInt("Entry ID: ");
        try {
            service.recordExit(id);
            out.println("Exit saved. Status: EXITED");
            out.println("Slots: " + Arrays.toString(service.getSlots()));
        } catch (IllegalArgumentException ex) {
            out.println(ex.getMessage());
        } catch (IOException ex) {
            out.println("Could not save: " + ex.getMessage());
        }
    }

    private static void showHistory(ParkingService service) {
        var list = service.getEntries();
        if (list.isEmpty()) {
            out.println("No records found.");
            return;
        }
        for (var e : list) {
            out.println("ID " + e.getId() + " | " + e.getVehicleNumber() + " | "
                    + e.getVehicleType() + " | Slot " + e.getSlotNumber() + " | " + e.getStatus());
        }
    }

    private static void showReports(ParkingService service) {
        for (var line : service.buildReport()) {
            out.println(line);
        }
        out.print("Save report to report.txt? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            try {
                service.saveReport();
                out.println("Report saved.");
            } catch (IOException ex) {
                out.println("Could not save report: " + ex.getMessage());
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            out.print(prompt);
            var text = scanner.nextLine().trim();
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                out.println("Please enter a number.");
            }
        }
    }
}