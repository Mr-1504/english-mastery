package com.example.practicetoeicapp.taikhoan;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.practicetoeicapp.MainActivity;
import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.admin.AdminActivity;
import com.example.practicetoeicapp.data.MediaTypeUtil;
import com.example.practicetoeicapp.data.SupabaseStorageRepository;
import com.example.practicetoeicapp.database.Database;
import com.example.practicetoeicapp.database.DatabaseAccess;
import com.example.practicetoeicapp.ui.UiFeedback;
import com.example.practicetoeicapp.util.AppLogger;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;


public class ThongTinTaikhoanActivity extends AppCompatActivity {

    final  String DATABASE_NAME = "HocNgonNgu.db";
    DatabaseAccess DB;
    SQLiteDatabase database;
    ImageView imghome, imageViewProfile;
    EditText tvLastName, tvFirstName, tvEmail, tvPhone;
    TextView tvAccount, textName,tvPoint;
    Button btnUpdate;
    String userId;
    User user;
    private AlertDialog loadingDialog;
    private final ActivityResultLauncher<String[]> pickAvatarLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::onAvatarPicked);
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thong_tin_taikhoan);
        DB = DatabaseAccess.getInstance(getApplicationContext());
        bindViews();
        userId = DB.userId;
        loadUser();

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateProfile();
            }
        });

        imghome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (user == null) {
                    UiFeedback.showError(ThongTinTaikhoanActivity.this,
                            getString(R.string.account_update_error));
                    finish();
                    return;
                }
                if(user.getRole() == 0) {
                    Intent intent = new Intent(ThongTinTaikhoanActivity.this, AdminActivity.class);
                    startActivity(intent);
                }
                else {
                    Intent intent
                            = new Intent(ThongTinTaikhoanActivity.this,
                            MainActivity.class);
                    intent.putExtras(getIntent());
                    startActivity(intent);
                    finish();
                }

            }
        });

    }
    private void bindViews()
    {
        tvLastName = findViewById(R.id.textIntEdtLastName);
        tvFirstName = findViewById(R.id.textIntEdtFirstName);
        tvEmail = findViewById(R.id.textIntEdtEmail);
        tvPhone = findViewById(R.id.textIntEdtSdt);
        tvAccount = findViewById(R.id.tVusername);
        textName = findViewById(R.id.textViewTen);
        tvPoint = findViewById(R.id.textviewPoint);
        btnUpdate = findViewById(R.id.buttonCapNhat);
        imghome = findViewById(R.id.imgHOME);
        imageViewProfile = findViewById(R.id.imageViewProfile);

        tvEmail.setEnabled(false);
        imageViewProfile.setOnClickListener(v -> pickAvatarLauncher.launch(new String[]{"image/*"}));

    }
    private void updateProfile()
    {
        String lastName = tvLastName.getText().toString().trim();
        String firstName = tvFirstName.getText().toString().trim();
        String phone = tvPhone.getText().toString().trim();
        if(lastName.isEmpty() || firstName.isEmpty() || phone.isEmpty())
        {
            UiFeedback.showTransient(this, getString(R.string.account_update_error), false);
        }
        else{
            Boolean checkupdate = DB.updateProfileInfo(DB.userId, lastName, firstName, phone);
            if(checkupdate == true)
            {
                UiFeedback.showTransient(this, getString(R.string.account_update_success), true);
            }
            else{
                UiFeedback.showTransient(this, getString(R.string.account_update_error), false);
            }
        }

    }
    private void bindUserInfo(){
        tvLastName.setText(user.getLastName());
        tvFirstName.setText(user.getFirstName());
        textName.setText(user.getFullName());
        tvAccount.setText(user.getEmail());
        tvPoint.setText(String.valueOf(user.getPoint()));
        tvEmail.setText(user.getEmail());
        tvPhone.setText(user.getPhone());

    }

    public void loadUser()
    {
        database = Database.initDatabase(ThongTinTaikhoanActivity.this, DATABASE_NAME);
        Cursor cursor = database.rawQuery("SELECT * FROM User WHERE ID_User = ?",new String[]{String.valueOf(DB.userId)});
        try {
            if (cursor.moveToNext()) {
                String userId = cursor.getString(cursor.getColumnIndexOrThrow("ID_User"));
                String lastName = cursor.getString(cursor.getColumnIndexOrThrow("LastName"));
                String firstName = cursor.getString(cursor.getColumnIndexOrThrow("FirstName"));
                int Point = cursor.getInt(cursor.getColumnIndexOrThrow("Point"));
                String Email = cursor.getString(cursor.getColumnIndexOrThrow("Email"));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow("SDT"));
                int Role = cursor.getInt(cursor.getColumnIndexOrThrow("Role"));
                user = new User(userId, lastName, firstName, Point, Email, phone, Role);

                bindUserInfo();
            }
        } finally {
            cursor.close();
        }
        loadAvatarFromFirebase();
    }

    private void loadAvatarFromFirebase() {
        if (userId == null) return;
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("User").child(userId).child("avatarUrl");
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                String url = snapshot.getValue(String.class);
                AppLogger.d("ThongTinTK", "loadAvatar url=" + url);
                if (user != null) {
                    user.setAvatarUrl(url);
                }
                bindAvatar(url);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                AppLogger.e("ThongTinTK", "loadAvatar cancelled: " + error.getMessage(), error.toException());
            }
        });
    }

    private void bindAvatar(String url) {
        if (imageViewProfile == null) return;
        if (url != null && !url.trim().isEmpty()) {
            imageViewProfile.setPadding(0, 0, 0, 0);
            imageViewProfile.setImageTintList(null);
            Glide.with(this).load(url).circleCrop().placeholder(R.drawable.ic_profile).into(imageViewProfile);
        } else {
            int padding = (int) (16 * getResources().getDisplayMetrics().density);
            imageViewProfile.setPadding(padding, padding, padding, padding);
            imageViewProfile.setImageTintList(android.content.res.ColorStateList.valueOf(
                    getColor(R.color.app_primary)));
            Glide.with(this).clear(imageViewProfile);
            imageViewProfile.setImageResource(R.drawable.ic_profile);
        }
    }

    private void onAvatarPicked(Uri uri) {
        if (uri == null || userId == null) {
            AppLogger.e("ThongTinTK", "onAvatarPicked skipped: uri=" + uri + ", iduser=" + userId);
            return;
        }
        AppLogger.d("ThongTinTK", "onAvatarPicked uri=" + uri);
        try {
            getContentResolver().takePersistableUriPermission(uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception e) {
            AppLogger.d("ThongTinTK", "persist uri permission not granted: " + e.getMessage());
        }
        loadingDialog = UiFeedback.showLoading(this, R.string.feedback_uploading_image);
        String prefix = MediaTypeUtil.PREFIX_AVATARS + userId + "/";
        SupabaseStorageRepository.getInstance().uploadImage(this, uri, prefix,
                new SupabaseStorageRepository.UploadCallback() {
                    @Override
                    public void onSuccess(String publicUrl) {
                        AppLogger.d("ThongTinTK", "avatar upload success: " + publicUrl);
                        UiFeedback.dismiss(loadingDialog);
                        DB.updateAvatar(userId, publicUrl);
                        if (user != null) {
                            user.setAvatarUrl(publicUrl);
                        }
                        bindAvatar(publicUrl);
                        UiFeedback.showTransient(ThongTinTaikhoanActivity.this,
                                getString(R.string.profile_avatar_updated), true);
                    }

                    @Override
                    public void onError(Exception e) {
                        AppLogger.e("ThongTinTK", "avatar upload failed", e);
                        UiFeedback.dismiss(loadingDialog);
                        String msg = getString(R.string.profile_avatar_update_failed);
                        if (e != null && e.getMessage() != null && !e.getMessage().isEmpty()) {
                            msg = msg + ": " + e.getMessage();
                        }
                        UiFeedback.showError(ThongTinTaikhoanActivity.this, msg);
                    }
                });
    }



}