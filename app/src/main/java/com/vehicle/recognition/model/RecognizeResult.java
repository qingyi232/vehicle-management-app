package com.vehicle.recognition.model;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class RecognizeResult {
    @SerializedName("record_id")
    private int recordId;
    @SerializedName("image_url")
    private String imageUrl;
    @SerializedName("result")
    private Map<String, Object> result;

    public int getRecordId() { return recordId; }
    public String getImageUrl() { return imageUrl; }
    public Map<String, Object> getResult() { return result; }
}
