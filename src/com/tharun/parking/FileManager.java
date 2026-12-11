package com.tharun.parking;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

public class FileManager {
    private static final Path DATA_DIR = Path.of("data");
    private static final Path ENTRIES_FILE = DATA_DIR.resolve("entries.txt");
    private static final Path REPORT_FILE = DATA_DIR.resolve("report.txt");

    public List<ParkingEntry> loadEntries() throws IOException {
        Files.createDirectories(DATA_DIR);
        var temp = new ArrayList<ParkingEntry>();
        if (!Files.exists(ENTRIES_FILE)) {
            return temp; // first run: empty list
        }

        var ids = new HashSet<Integer>();
        var parkedSlots = new HashSet<Integer>();
        var parkedNumbers = new HashSet<String>();

        try (var reader = Files.newBufferedReader(ENTRIES_FILE, UTF_8)) {
            String line;
            var lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;

                var f = line.split("\\|", -1);
                if (f.length != 5) {
                    throw error(lineNo, "expected 5 fields but found " + f.length);
                }

                int id, slot;
                try {
                    id = Integer.parseInt(f[0].trim());
                    slot = Integer.parseInt(f[3].trim());
                } catch (NumberFormatException e) {
                    throw error(lineNo, "id or slot is not a number");
                }
                if (id <= 0) throw error(lineNo, "id must be positive");
                if (!ids.add(id)) throw error(lineNo, "duplicate id " + id);

                var number = f[1].trim().toUpperCase(Locale.ROOT);
                if (number.isEmpty()) throw error(lineNo, "vehicle number is blank");

                var type = f[2].trim();
                if (!type.equals("TwoWheeler") && !type.equals("FourWheeler")) {
                    throw error(lineNo, "invalid vehicle type '" + type + "'");
                }
                if (slot < 1 || slot > 5) throw error(lineNo, "slot must be 1 to 5");

                ParkingStatus status;
                try {
                    status = ParkingStatus.valueOf(f[4].trim());
                } catch (IllegalArgumentException e) {
                    throw error(lineNo, "invalid status '" + f[4].trim() + "'");
                }

                if (status == ParkingStatus.PARKED) {
                    if (!parkedSlots.add(slot)) throw error(lineNo, "slot " + slot + " used by two PARKED entries");
                    if (!parkedNumbers.add(number)) throw error(lineNo, number + " is PARKED twice");
                }

                temp.add(type.equals("TwoWheeler")
                        ? new TwoWheelerEntry(id, number, slot, status)
                        : new FourWheelerEntry(id, number, slot, status));
            }
        }
        return temp;
    }

    private IOException error(int lineNo, String message) {
        return new IOException(ENTRIES_FILE + " line " + lineNo + ": " + message);
    }

    public void saveEntries(List<ParkingEntry> entries) throws IOException {
        Files.createDirectories(DATA_DIR);
        var temp = DATA_DIR.resolve("entries.tmp");
        try (var writer = Files.newBufferedWriter(temp, UTF_8)) {
            for (var e : entries) {
                writer.write(e.getId() + "|" + e.getVehicleNumber() + "|" + e.getVehicleType()
                        + "|" + e.getSlotNumber() + "|" + e.getStatus());
                writer.newLine();
            }
        }
        Files.move(temp, ENTRIES_FILE, REPLACE_EXISTING);
    }

    public void saveReport(List<String> lines) throws IOException {
        Files.createDirectories(DATA_DIR);
        try (var writer = Files.newBufferedWriter(REPORT_FILE, UTF_8)) {
            for (var line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }
}