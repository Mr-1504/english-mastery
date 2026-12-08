package com.example.practicetoeicapp.ui.profile;

import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.data.FeedbackRepository;
import com.example.practicetoeicapp.data.MediaTypeUtil;
import com.example.practicetoeicapp.data.SupabaseStorageRepository;
import com.example.practicetoeicapp.ui.UiFeedback;
import com.example.practicetoeicapp.util.AppLogger;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FeedbackActivity extends AppCompatActivity {

    public static final String EXTRA_USER_NAME = "extra_user_name";

    private static final String TAG = "Feedback";
    private static final int MIN_LENGTH = 10;
    private static final int MAX_LENGTH = 500;
    private static final int MAX_IMAGES = 3;
    private static final long MAX_IMAGE_BYTES = 5L * 1024L * 1024L;

    private TextInputLayout inputLayoutFeedback;
    private TextInputEditText inputFeedback;
    private TextView tvFeedbackImageCount;
    private LinearLayout feedbackImagePreview;
    private MaterialButton btnAddFeedbackImage;
    private MaterialButton btnSendFeedback;
    private AlertDialog loadingDialog;
    private final List<Uri> imageUris = new ArrayList<>();
    private boolean sending = false;
    private boolean contentTouched = false;
    private String userName;

    private final ActivityResultLauncher<String[]> pickImagesLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenMultipleDocuments(),
                    this::onImagesPicked);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        userName = getIntent().getStringExtra(EXTRA_USER_NAME);
        bindViews();
        bindListeners();
        updateImageSection();
        updateSendState();
    }

    private void bindViews() {
        inputLayoutFeedback = findViewById(R.id.inputLayoutFeedback);
        inputFeedback = findViewById(R.id.inputFeedback);
        tvFeedbackImageCount = findViewById(R.id.tvFeedbackImageCount);
        feedbackImagePreview = findViewById(R.id.feedbackImagePreview);
        btnAddFeedbackImage = findViewById(R.id.btnAddFeedbackImage);
        btnSendFeedback = findViewById(R.id.btnSendFeedback);
    }

    private void bindListeners() {
        findViewById(R.id.btnBackFeedback).setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed());
        btnAddFeedbackImage.setOnClickListener(v ->
                pickImagesLauncher.launch(new String[]{"image/*"}));
        btnSendFeedback.setOnClickListener(v -> submitFeedback());
        inputFeedback.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus && getContent().length() < MIN_LENGTH) {
                contentTouched = true;
                updateSendState();
            }
        });
        inputFeedback.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                contentTouched = true;
                updateSendState();
            }
        });
    }

    private void updateSendState() {
        int length = getContent().length();
        if (contentTouched && length < MIN_LENGTH) {
            inputLayoutFeedback.setError(getString(R.string.feedback_content_too_short));
        } else {
            inputLayoutFeedback.setError(null);
        }
        boolean enabled = !sending && length >= MIN_LENGTH && length <= MAX_LENGTH;
        btnSendFeedback.setEnabled(enabled);
    }

    private String getContent() {
        Editable text = inputFeedback.getText();
        return text == null ? "" : text.toString().trim();
    }

    private void setSending(boolean value) {
        sending = value;
        inputFeedback.setEnabled(!value);
        updateImageSection();
        updateSendState();
    }

    private void onImagesPicked(List<Uri> uris) {
        if (uris == null || uris.isEmpty() || sending) {
            return;
        }
        boolean limitReached = false;
        boolean invalidType = false;
        boolean tooLarge = false;

        for (Uri uri : uris) {
            if (uri == null || imageUris.contains(uri)) {
                continue;
            }
            if (!isSupportedImage(uri)) {
                invalidType = true;
                continue;
            }
            long size = getImageSize(uri);
            if (size > MAX_IMAGE_BYTES) {
                tooLarge = true;
                continue;
            }
            if (imageUris.size() >= MAX_IMAGES) {
                limitReached = true;
                break;
            }
            try {
                getContentResolver().takePersistableUriPermission(uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception e) {
                AppLogger.d(TAG, "persist uri permission not granted: " + e.getMessage());
            }
            imageUris.add(uri);
        }

        updateImageSection();

        if (limitReached) {
            UiFeedback.showTransient(this, getString(R.string.feedback_image_limit), false);
        } else if (tooLarge) {
            UiFeedback.showTransient(this, getString(R.string.feedback_image_too_large), false);
        } else if (invalidType) {
            UiFeedback.showTransient(this, getString(R.string.feedback_image_invalid), false);
        }
    }

    private boolean isSupportedImage(Uri uri) {
        String mimeType = MediaTypeUtil.getMimeType(this, uri).toLowerCase(Locale.US);
        return mimeType.equals("image/jpeg")
                || mimeType.equals("image/png")
                || mimeType.equals("image/webp");
    }

    private long getImageSize(Uri uri) {
        try (AssetFileDescriptor descriptor =
                     getContentResolver().openAssetFileDescriptor(uri, "r")) {
            return descriptor == null ? -1L : descriptor.getLength();
        } catch (Exception e) {
            return -1L;
        }
    }

    private void updateImageSection() {
        feedbackImagePreview.removeAllViews();
        feedbackImagePreview.setVisibility(imageUris.isEmpty() ? View.GONE : View.VISIBLE);
        tvFeedbackImageCount.setText(getString(R.string.feedback_images_count,
                imageUris.size(), MAX_IMAGES));

        boolean canAdd = !sending && imageUris.size() < MAX_IMAGES;
        btnAddFeedbackImage.setVisibility(canAdd ? View.VISIBLE : View.GONE);

        for (Uri uri : imageUris) {
            addImagePreview(uri);
        }
    }

    private void addImagePreview(Uri uri) {
        View item = LayoutInflater.from(this)
                .inflate(R.layout.item_feedback_image, feedbackImagePreview, false);
        ImageView preview = item.findViewById(R.id.imgFeedbackPreview);
        ImageButton remove = item.findViewById(R.id.btnRemoveFeedbackImage);

        Glide.with(this).load(uri).centerCrop().into(preview);
        remove.setEnabled(!sending);
        remove.setOnClickListener(v -> {
            if (sending) {
                return;
            }
            imageUris.remove(uri);
            updateImageSection();
        });
        feedbackImagePreview.addView(item);
    }

    private void submitFeedback() {
        if (sending) {
            return;
        }
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            UiFeedback.showError(this, getString(R.string.feedback_user_missing));
            return;
        }

        String content = getContent();
        if (content.length() < MIN_LENGTH) {
            inputLayoutFeedback.setError(getString(R.string.feedback_content_too_short));
            return;
        }
        if (content.length() > MAX_LENGTH) {
            inputLayoutFeedback.setError(getString(R.string.feedback_content_too_long));
            return;
        }
        inputLayoutFeedback.setError(null);
        hideKeyboard();

        setSending(true);
        loadingDialog = UiFeedback.showLoading(this, R.string.feedback_sending);
        uploadImages(new ArrayList<>(imageUris), 0, new ArrayList<>(), content);
    }

    private void uploadImages(List<Uri> uris, int index, List<String> uploadedUrls,
                              String content) {
        if (index >= uris.size()) {
            saveFeedback(content, uploadedUrls);
            return;
        }
        SupabaseStorageRepository.getInstance().uploadImage(this, uris.get(index),
                MediaTypeUtil.PREFIX_FEEDBACK_IMAGES,
                new SupabaseStorageRepository.UploadCallback() {
                    @Override
                    public void onSuccess(String publicUrl) {
                        uploadedUrls.add(publicUrl);
                        uploadImages(uris, index + 1, uploadedUrls, content);
                    }

                    @Override
                    public void onError(Exception e) {
                        AppLogger.e(TAG, "feedback image upload failed", e);
                        finishSendingWithError(R.string.feedback_image_upload_failed);
                    }
                });
    }

    private void saveFeedback(String content, List<String> imageUrls) {
        UiFeedback.setLoadingMessage(loadingDialog, R.string.feedback_saving);
        FeedbackRepository.getInstance().submit(content, imageUrls, userName,
                new FeedbackRepository.SubmitCallback() {
                    @Override
                    public void onSuccess() {
                        setSending(false);
                        UiFeedback.dismiss(loadingDialog);
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        showSuccessDialog();
                    }

                    @Override
                    public void onError(Exception e) {
                        AppLogger.e(TAG, "feedback submit failed", e);
                        finishSendingWithError(R.string.feedback_send_failed);
                    }
                });
    }

    private void finishSendingWithError(int messageRes) {
        UiFeedback.dismiss(loadingDialog);
        setSending(false);
        if (!isFinishing() && !isDestroyed()) {
            UiFeedback.showError(this, getString(messageRes));
        }
    }

    private void showSuccessDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.feedback_send_success_title)
                .setMessage(R.string.feedback_send_success)
                .setCancelable(false)
                .setPositiveButton(R.string.feedback_done, (dialog, which) -> finish())
                .show();
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(inputFeedback.getWindowToken(), 0);
        }
        inputFeedback.clearFocus();
    }

    @Override
    protected void onDestroy() {
        UiFeedback.dismiss(loadingDialog);
        super.onDestroy();
    }
}
