package com.vehicle.recognition.model;

import com.google.gson.annotations.SerializedName;

public class Statistics {
    @SerializedName("total")
    private int total;
    @SerializedName("plate_count")
    private int plateCount;
    @SerializedName("vehicle_count")
    private int vehicleCount;
    @SerializedName("vin_count")
    private int vinCount;
    @SerializedName("license_count")
    private int licenseCount;

    public int getTotal() { return total; }
    public int getPlateCount() { return plateCount; }
    public int getVehicleCount() { return vehicleCount; }
    public int getVinCount() { return vinCount; }
    public int getLicenseCount() { return licenseCount; }
}
