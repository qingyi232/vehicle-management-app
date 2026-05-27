package com.vehicle.recognition.model;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class RecordItem {
    @SerializedName("id")
    private int id;
    @SerializedName("user_id")
    private int userId;
    @SerializedName("type")
    private String type;
    @SerializedName("image_url")
    private String imageUrl;
    @SerializedName("result_json")
    private Map<String, Object> resultJson;
    @SerializedName("plate_number")
    private String plateNumber;
    @SerializedName("brand")
    private String brand;
    @SerializedName("vehicle_type")
    private String vehicleType;
    @SerializedName("vin_code")
    private String vinCode;
    @SerializedName("owner_name")
    private String ownerName;
    @SerializedName("register_date")
    private String registerDate;
    @SerializedName("created_at")
    private String createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Map<String, Object> getResultJson() { return resultJson; }
    public void setResultJson(Map<String, Object> resultJson) { this.resultJson = resultJson; }
    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public String getVinCode() { return vinCode; }
    public void setVinCode(String vinCode) { this.vinCode = vinCode; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getRegisterDate() { return registerDate; }
    public void setRegisterDate(String registerDate) { this.registerDate = registerDate; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    /** 获取类型的中文名 */
    public String getTypeName() {
        switch (type) {
            case "plate": return "车牌识别";
            case "vehicle": return "品牌识别";
            case "vin": return "VIN码识别";
            case "license": return "行驶证识别";
            default: return type;
        }
    }

    /** 获取摘要信息 */
    public String getSummary() {
        switch (type) {
            case "plate": return plateNumber != null && !plateNumber.isEmpty() ? plateNumber : "未识别";
            case "vehicle": return (brand != null && !brand.isEmpty() ? brand : "") + " " + (vehicleType != null ? vehicleType : "");
            case "vin": return vinCode != null && !vinCode.isEmpty() ? vinCode : "未识别";
            case "license": return (ownerName != null && !ownerName.isEmpty() ? ownerName : "") + " " + (plateNumber != null ? plateNumber : "");
            default: return "";
        }
    }
}
