package com.vehicle.recognition.api;

import com.vehicle.recognition.model.*;

import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // ========== 认证 ==========
    @POST("/api/register")
    Call<ApiResponse<User>> register(@Body Map<String, String> body);

    @POST("/api/login")
    Call<ApiResponse<User>> login(@Body Map<String, String> body);

    // ========== 用户 ==========
    @GET("/api/user/{id}")
    Call<ApiResponse<User>> getUser(@Path("id") int userId);

    @PUT("/api/user/{id}")
    Call<ApiResponse<User>> updateUser(@Path("id") int userId, @Body Map<String, String> body);

    // ========== 识别 ==========
    @Multipart
    @POST("/api/recognize/plate")
    Call<ApiResponse<RecognizeResult>> recognizePlate(
            @Part("user_id") RequestBody userId,
            @Part MultipartBody.Part image);

    @Multipart
    @POST("/api/recognize/vehicle")
    Call<ApiResponse<RecognizeResult>> recognizeVehicle(
            @Part("user_id") RequestBody userId,
            @Part MultipartBody.Part image);

    @Multipart
    @POST("/api/recognize/vin")
    Call<ApiResponse<RecognizeResult>> recognizeVin(
            @Part("user_id") RequestBody userId,
            @Part MultipartBody.Part image);

    @Multipart
    @POST("/api/recognize/license")
    Call<ApiResponse<RecognizeResult>> recognizeLicense(
            @Part("user_id") RequestBody userId,
            @Part MultipartBody.Part image);

    // ========== 记录 ==========
    @GET("/api/records")
    Call<ApiResponse<RecordListData>> getRecords(
            @Query("user_id") int userId,
            @Query("keyword") String keyword,
            @Query("type") String type,
            @Query("page") int page,
            @Query("page_size") int pageSize);

    @GET("/api/records/{id}")
    Call<ApiResponse<RecordItem>> getRecordDetail(@Path("id") int recordId);

    @DELETE("/api/records/{id}")
    Call<ApiResponse<Void>> deleteRecord(@Path("id") int recordId);

    // ========== 统计 ==========
    @GET("/api/statistics")
    Call<ApiResponse<Statistics>> getStatistics(@Query("user_id") int userId);

    // ========== 车辆出入记录 ==========
    @GET("/api/entry_records")
    Call<ApiResponse<EntryListData>> getEntryRecords(
            @Query("user_id") int userId,
            @Query("status") String status,
            @Query("page") int page,
            @Query("page_size") int pageSize);

    @POST("/api/entry_records")
    Call<ApiResponse<Map<String, Object>>> createEntryRecord(@Body Map<String, Object> body);

    @PUT("/api/entry_records/{id}/exit")
    Call<ApiResponse<EntryRecord>> exitRecord(@Path("id") int recordId);

    @DELETE("/api/entry_records/{id}")
    Call<ApiResponse<Void>> deleteEntryRecord(@Path("id") int recordId);
}
