package com.vehicle.recognition.model;

import com.google.gson.annotations.SerializedName;

/**
 * 通用API响应包装
 */
public class ApiResponse<T> {
    @SerializedName("code")
    private int code;
    @SerializedName("msg")
    private String msg;
    @SerializedName("data")
    private T data;

    public int getCode() { return code; }
    public String getMsg() { return msg; }
    public T getData() { return data; }
    public boolean isSuccess() { return code == 200; }
}
