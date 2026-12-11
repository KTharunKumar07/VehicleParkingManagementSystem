package com.tharun.parking;

public abstract class ParkingEntry {
    private final int id;
    private final String vehicleNumber;
    private final int slotNumber;
    private ParkingStatus status;

    public ParkingEntry(int id, String vehicleNumber, int slotNumber, ParkingStatus status) {
        this.id = id;
        this.vehicleNumber = vehicleNumber;
        this.slotNumber = slotNumber;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public int getSlotNumber() {
        return slotNumber;
    }

    public ParkingStatus getStatus() {
        return status;
    }

    public void exit() {
        this.status = ParkingStatus.EXITED;
    }

    void undoExit() {
        this.status = ParkingStatus.PARKED;
    }

    public abstract String getVehicleType();
}