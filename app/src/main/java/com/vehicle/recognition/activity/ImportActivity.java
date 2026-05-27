package com.vehicle.recognition.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.vehicle.recognition.R;
import com.vehicle.recognition.api.RetrofitClient;
import com.vehicle.recognition.model.ApiResponse;
import com.vehicle.recognition.model.RecognizeResult;
import com.vehicle.recognition.utils.SpUtils;
import com.vehicle.recognition.utils.ToastUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ImportActivity extends AppCompatActivity {

    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_ALBUM = 1002;
    private static final int REQUEST_PERMISSION = 2001;

    private String recognizeType = "plate";
    private Uri imageUri;
    private File photoFile;

    private ImageView ivPreview;
    private View layoutPlaceholder;
    private Button btnRecognize;
    private FrameLayout loadingOverlay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_import);

        recognizeType = getIntent().getStringExtra("type");
        if (recognizeType == null) recognizeType = "plate";

        TextView tvTitle = findViewById(R.id.tv_title);
        switch (recognizeType) {
            case "plate": tvTitle.setText("车牌识别"); break;
            case "vehicle": tvTitle.setText("品牌识别"); break;
            case "vin": tvTitle.setText("VIN码识别"); break;
            case "license": tvTitle.setText("行驶证识别"); break;
        }

        ivPreview = findViewById(R.id.iv_preview);
        layoutPlaceholder = findViewById(R.id.layout_placeholder);
        btnRecognize = findViewById(R.id.btn_recognize);
        loadingOverlay = findViewById(R.id.loading_overlay);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_camera).setOnClickListener(v -> openCamera());
        findViewById(R.id.btn_album).setOnClickListener(v -> openAlbum());
        btnRecognize.setOnClickListener(v -> doRecognize());
    }

    private void openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_PERMISSION);
            return;
        }
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        photoFile = new File(getExternalCacheDir(), "photo_" + System.currentTimeMillis() + ".jpg");
        imageUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
        startActivityForResult(intent, REQUEST_CAMERA);
    }

    private void openAlbum() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_ALBUM);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK) return;

        if (requestCode == REQUEST_CAMERA) {
            showPreview(imageUri);
        } else if (requestCode == REQUEST_ALBUM && data != null) {
            imageUri = data.getData();
            showPreview(imageUri);
        }
    }

    private void showPreview(Uri uri) {
        layoutPlaceholder.setVisibility(View.GONE);
        Glide.with(this).load(uri).into(ivPreview);
        btnRecognize.setEnabled(true);
        btnRecognize.setAlpha(1f);
    }

    private void doRecognize() {
        if (imageUri == null) {
            ToastUtils.show(this, "请先选择图片");
            return;
        }

        loadingOverlay.setVisibility(View.VISIBLE);
        btnRecognize.setEnabled(false);

        try {
            InputStream is = getContentResolver().openInputStream(imageUri);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int len;
            while ((len = is.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            is.close();
            byte[] imageBytes = baos.toByteArray();

            RequestBody reqFile = RequestBody.create(MediaType.parse("image/jpeg"), imageBytes);
            MultipartBody.Part imagePart = MultipartBody.Part.createFormData("image", "photo.jpg", reqFile);
            RequestBody userIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(SpUtils.getUserId(this)));

            Call<ApiResponse<RecognizeResult>> call;
            switch (recognizeType) {
                case "vehicle":
                    call = RetrofitClient.getApiService().recognizeVehicle(userIdBody, imagePart);
                    break;
                case "vin":
                    call = RetrofitClient.getApiService().recognizeVin(userIdBody, imagePart);
                    break;
                case "license":
                    call = RetrofitClient.getApiService().recognizeLicense(userIdBody, imagePart);
                    break;
                default:
                    call = RetrofitClient.getApiService().recognizePlate(userIdBody, imagePart);
                    break;
            }

            call.enqueue(new Callback<ApiResponse<RecognizeResult>>() {
                @Override
                public void onResponse(Call<ApiResponse<RecognizeResult>> call, Response<ApiResponse<RecognizeResult>> response) {
                    loadingOverlay.setVisibility(View.GONE);
                    btnRecognize.setEnabled(true);

                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        RecognizeResult result = response.body().getData();
                        navigateToResult(result);
                    } else {
                        String msg = "识别失败";
                        if (response.body() != null) msg = response.body().getMsg();
                        ToastUtils.show(ImportActivity.this, msg);
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<RecognizeResult>> call, Throwable t) {
                    loadingOverlay.setVisibility(View.GONE);
                    btnRecognize.setEnabled(true);
                    ToastUtils.show(ImportActivity.this, "网络请求失败: " + t.getMessage());
                }
            });

        } catch (IOException e) {
            loadingOverlay.setVisibility(View.GONE);
            btnRecognize.setEnabled(true);
            ToastUtils.show(this, "读取图片失败");
        }
    }

    private void navigateToResult(RecognizeResult result) {
        Intent intent;
        switch (recognizeType) {
            case "vehicle":
                intent = new Intent(this, BrandResultActivity.class);
                break;
            case "vin":
                intent = new Intent(this, VinActivity.class);
                break;
            case "license":
                intent = new Intent(this, LicenseActivity.class);
                break;
            default:
                intent = new Intent(this, PlateResultActivity.class);
                break;
        }
        intent.putExtra("record_id", result.getRecordId());
        startActivity(intent);
        finish();
    }
}
