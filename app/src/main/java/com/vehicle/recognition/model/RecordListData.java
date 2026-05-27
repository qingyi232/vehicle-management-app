package com.vehicle.recognition.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RecordListData {
    @SerializedName("total")
    private int total;
    @SerializedName("page")
    private int page;
    @SerializedName("page_size")
    private int pageSize;
    @SerializedName("records")
    private List<RecordItem> records;

    public int getTotal() { return total; }
    public int getPage() { return page; }
    public int getPageSize() { return pageSize; }
    public List<RecordItem> getRecords() { return records; }
}
