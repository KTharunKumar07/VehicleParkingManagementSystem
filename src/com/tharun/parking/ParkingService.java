package com.tharun.parking;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class ParkingService {
    private static final int TOTAL_SLOTS = 5;

    private final List<ParkingEntry> entries;
    private final HashSet<String> activeVehicles = new HashSet<>();
    private int[] slots = new int[TOTAL_SLOTS];
    private int nextId = 1;
    private final FileManager fileManager;

    public ParkingService(List<ParkingEntry> loaded, FileManager fileManager) {
        this.entries = new ArrayList<>(loaded);
        this.fileManager = fileManager;
        for (var e : entries) {
            if (e.getId() >= nextId) nextId = e.getId() + 1;
        }
        rebuild();
    }

    private void rebuild() {
        slots = new int[TOTAL_SLOTS];
        activeVehicles.clear();
        for (var e : entries) {
            if (e.getStatus() == ParkingStatus.PARKED) {
                slots[e.getSlotNumber() - 1] = e.getId();
                activeVehicles.add(e.getVehicleNumber());
            }
        }
    }

    public ParkingEntry parkVehicle(String rawNumber, int typeChoice) throws IOException {
        var number = rawNumber == null ? "" : rawNumber.trim().toUpperCase(Locale.ROOT);
        if (number.isEmpty()) throw new IllegalArgumentException("Vehicle number is required.");
        if (number.contains("|") || number.contains("\n") || number.contains("\r")) {
            throw new IllegalArgumentException("Vehicle number cannot contain | or line breaks.");
        }
        if (typeChoice != 1 && typeChoice != 2) {
            throw new IllegalArgumentException("Vehicle type must be 1 or 2.");
        }
        if (activeVehicles.contains(number)) {
            throw new IllegalArgumentException("Vehicle is already parked.");
        }

        var freeIndex = -1;
        for (var i = 0; i < slots.length; i++) {
            if (slots[i] == 0) {
                freeIndex = i;
                break;
            }
        }
        if (freeIndex == -1) throw new IllegalArgumentException("Parking full.");

        var slotNumber = freeIndex + 1;
        ParkingEntry entry = (typeChoice == 1)
                ? new TwoWheelerEntry(nextId, number, slotNumber, ParkingStatus.PARKED)
                : new FourWheelerEntry(nextId, number, slotNumber, ParkingStatus.PARKED);

        entries.add(entry);
        try {
            fileManager.saveEntries(entries);
        } catch (IOException ex) {
            entries.remove(entry);
            throw ex;
        }
        nextId++;
        rebuild();
        return entry;
    }

    public void recordExit(int id) throws IOException {
        ParkingEntry found = null;
        for (var e : entries) {
            if (e.getId() == id) {
                found = e;
                break;
            }
        }
        if (found == null) throw new IllegalArgumentException("Entry ID not found.");
        if (found.getStatus() != ParkingStatus.PARKED) {
            throw new IllegalArgumentException("This vehicle has already exited.");
        }

        found.exit();
        try {
            fileManager.saveEntries(entries);
        } catch (IOException ex) {
            found.undoExit();
            throw ex;
        }
        rebuild();
    }

    public int[] getSlots() {
        return slots.clone();
    }

    public List<ParkingEntry> getEntries() {
        return entries;
    }

    private int countOccupied() {
        var count = 0;
        for (var s : slots) if (s != 0) count++;
        return count;
    }

    public List<String> buildReport() {
        var occupied = countOccupied();
        var exited = 0;
        for (var e : entries) {
            if (e.getStatus() == ParkingStatus.EXITED) exited++;
        }
        var lines = new ArrayList<String>();
        lines.add("Total slots: " + TOTAL_SLOTS);
        lines.add("Occupied slots: " + occupied);
        lines.add("Free slots: " + (TOTAL_SLOTS - occupied));
        lines.add("Total recorded entries: " + entries.size());
        lines.add("Exited entries: " + exited);
        lines.add("Active vehicles: " + activeVehicles.size());
        return lines;
    }

    public void saveReport() throws IOException {
        fileManager.saveReport(buildReport());
    }
}