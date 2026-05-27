package com.vehicle.recognition.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class EntryListData {
    @SerializedName("total")
    private int total;
    @SerializedName("records")
    private List<EntryRecord> records;

    public int getTotal() { return total; }
    public List<EntryRecord> getRecords() { return records; }
}
