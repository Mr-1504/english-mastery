package com.example.practicetoeicapp.ui.profile;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.practicetoeicapp.BuildConfig;
import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.admin.AdminActivity;
import com.example.practicetoeicapp.database.Database;
import com.example.practicetoeicapp.database.DatabaseAccess;
import com.example.practicetoeicapp.taikhoan.LoginActivity;
import com.example.practicetoeicapp.taikhoan.RankingActivity;
import com.example.practicetoeicapp.taikhoan.ThongTinTaikhoanActivity;
import com.example.practicetoeicapp.theme.ThemePrefs;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private static final String DATABASE_NAME = "HocNgonNgu.db";
    private DatabaseAccess DB;
    private SQLiteDatabase database;
    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView tvProfilePoint;
    private TextView tvProfileRank;
    private TextView tvRole;
    private TextView tvThemeValue;
    private TextView profileAvatar;
    private ImageView imgProfileAvatar;
    private TextView tvAppVersion;
    private TextView tvBuildTime;
    private View rowAdmin;
    private View dividerAdmin;
    private int role;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_profile, container, false);
        DB = DatabaseAccess.getInstance(requireContext().getApplicationContext());

        tvProfileName = root.findViewById(R.id.tvProfileName);
        tvProfileEmail = root.findViewById(R.id.tvProfileEmail);
        tvProfilePoint = root.findViewById(R.id.tvProfilePoint);
        tvProfileRank = root.findViewById(R.id.tvProfileRank);
        tvRole = root.findViewById(R.id.tvRole);
        tvThemeValue = root.findViewById(R.id.tvThemeValue);
        profileAvatar = root.findViewById(R.id.profileAvatar);
        imgProfileAvatar = root.findViewById(R.id.imgProfileAvatar);
        tvAppVersion = root.findViewById(R.id.tvAppVersion);
        tvBuildTime = root.findViewById(R.id.tvBuildTime);
        rowAdmin = root.findViewById(R.id.rowAdmin);
        dividerAdmin = root.findViewById(R.id.dividerAdmin);

        root.findViewById(R.id.rowAccount).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ThongTinTaikhoanActivity.class)));
        root.findViewById(R.id.rowRanking).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), RankingActivity.class)));
        root.findViewById(R.id.rowTheme).setOnClickListener(v ->
                ThemePrefs.showThemeDialog(requireContext()));
        root.findViewById(R.id.rowFeedback).setOnClickListener(v -> sendFeedback());
        rowAdmin.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AdminActivity.class)));
        root.findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());

        bindBuildInfo();
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateThemeSummary();
        loadUser();
    }

    private void updateThemeSummary() {
        if (tvThemeValue == null) {
            return;
        }
        String label = ThemePrefs.getModeLabel(requireContext(), ThemePrefs.getMode(requireContext()));
        tvThemeValue.setText(getString(R.string.theme_current, label));
    }

    private void bindBuildInfo() {
        if (tvAppVersion != null) {
            tvAppVersion.setText(getString(R.string.profile_version,
                    BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE));
        }
        if (tvBuildTime != null) {
            tvBuildTime.setText(getString(R.string.profile_build_time, BuildConfig.BUILD_TIME));
        }
    }

    private void loadUser() {
        if (DB == null || DB.userId == null || DB.userId.isEmpty()) {
            return;
        }
        database = Database.initDatabase(requireActivity(), DATABASE_NAME);
        Cursor cursor = database.rawQuery(
                "SELECT LastName, FirstName, Point, Email, Role FROM User WHERE ID_User = ?",
                new String[]{DB.userId});
        String lastName = "";
        String firstName = "";
        int point = 0;
        String email = "";
        role = 1;
        if (cursor.moveToFirst()) {
            lastName = cursor.getString(0);
            firstName = cursor.getString(1);
            point = cursor.getInt(2);
            email = cursor.getString(3);
            role = cursor.getInt(4);
        }
        cursor.close();

        String displayName = ((lastName == null ? "" : lastName.trim()) + " " + (firstName == null ? "" : firstName.trim())).trim();
        if (displayName.isEmpty()) {
            displayName = "Bạn";
        }
        String displayEmail = email == null || email.trim().isEmpty() ? "Chưa cập nhật email" : email.trim();
        tvProfileName.setText(displayName);
        tvProfileEmail.setText(displayEmail);
        tvProfilePoint.setText(String.valueOf(point));
        String initialSource = (firstName != null && !firstName.trim().isEmpty()) ? firstName.trim() : displayName;
        String initial = initialSource.substring(0, 1).toUpperCase(Locale.getDefault());
        profileAvatar.setText(initial);
        loadAvatar(initial);

        String roleLabel = role == 0
                ? getString(R.string.profile_admin)
                : getString(R.string.profile_member);
        tvRole.setText(roleLabel);

        boolean isAdmin = role == 0;
        rowAdmin.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        dividerAdmin.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        loadRank();
    }

    private void loadAvatar(String initial) {
        if (DB == null || DB.userId == null) return;
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("User")
                .child(DB.userId).child("avatarUrl");
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!isAdded() || profileAvatar == null || imgProfileAvatar == null) return;
                String url = snapshot.getValue(String.class);
                if (url != null && !url.trim().isEmpty()) {
                    profileAvatar.setVisibility(View.GONE);
                    imgProfileAvatar.setVisibility(View.VISIBLE);
                    Glide.with(ProfileFragment.this).load(url).circleCrop().into(imgProfileAvatar);
                } else {
                    imgProfileAvatar.setVisibility(View.GONE);
                    profileAvatar.setVisibility(View.VISIBLE);
                    profileAvatar.setText(initial);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
            }
        });
    }

    private void loadRank() {
        if (DB == null || DB.userId == null || DB.userId.isEmpty() || tvProfileRank == null) {
            return;
        }
        tvProfileRank.setText("--");
        FirebaseDatabase.getInstance().getReference("User").orderByChild("point")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!isAdded() || tvProfileRank == null) {
                            return;
                        }
                        ArrayList<String> rankedUserIds = new ArrayList<>();
                        for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                            Long roleValue = dataSnapshot.child("role").getValue(Long.class);
                            if (roleValue != null && roleValue == 0) {
                                continue;
                            }
                            String uid = dataSnapshot.getKey();
                            if (uid != null) {
                                rankedUserIds.add(uid);
                            }
                        }
                        Collections.reverse(rankedUserIds);
                        int index = rankedUserIds.indexOf(DB.userId);
                        tvProfileRank.setText(index >= 0 ? "#" + (index + 1) : "--");
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        if (!isAdded() || tvProfileRank == null) {
                            return;
                        }
                        tvProfileRank.setText("--");
                    }
                });
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout_dialog_title)
                .setMessage(R.string.logout_dialog_message)
                .setNegativeButton(R.string.logout_cancel, null)
                .setPositiveButton(R.string.profile_logout, (dialog, which) -> logout())
                .show();
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    private void sendFeedback() {
        Intent intent = new Intent(requireContext(), FeedbackActivity.class);
        CharSequence name = tvProfileName.getText();
        intent.putExtra(FeedbackActivity.EXTRA_USER_NAME,
                name == null ? "" : name.toString());
        startActivity(intent);
    }
}
