package com.vehicle.recognition.model;

import com.google.gson.annotations.SerializedName;

public class EntryRecord {
    @SerializedName("id")
    private int id;
    @SerializedName("user_id")
    private int userId;
    @SerializedName("plate_number")
    private String plateNumber;
    @SerializedName("entry_time")
    private String entryTime;
    @SerializedName("exit_time")
    private String exitTime;
    @SerializedName("image_url")
    private String imageUrl;
    @SerializedName("location")
    private String location;
    @SerializedName("status")
    private String status;
    @SerializedName("created_at")
    private String createdAt;

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getPlateNumber() { return plateNumber; }
    public String getEntryTime() { return entryTime; }
    public String getExitTime() { return exitTime; }
    public String getImageUrl() { return imageUrl; }
    public String getLocation() { return location; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }

    public boolean isIn() { return "in".equals(status); }
}
