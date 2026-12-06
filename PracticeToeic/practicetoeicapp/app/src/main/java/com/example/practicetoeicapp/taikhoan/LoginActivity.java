package com.example.practicetoeicapp.taikhoan;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;


import com.example.practicetoeicapp.MainActivity;
import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.admin.AdminActivity;
import com.example.practicetoeicapp.database.DatabaseAccess;
import com.example.practicetoeicapp.notify.MyService;
import com.example.practicetoeicapp.theme.ThemePrefs;
import com.example.practicetoeicapp.ui.UiFeedback;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicBoolean;

public class LoginActivity extends AppCompatActivity {

    private static final long LOGIN_CHECK_TIMEOUT_MS = 3_000L;

    Button btnLogin;
    TextView tvRegister, tvforgotPassword;
    EditText edtEmail, edtPassword;
    DatabaseAccess DB;
    FirebaseDatabase rootNode; //f_instanse
    DatabaseReference userref; //f_db
    private FirebaseAuth mAuth;
    private AlertDialog loadingDialog;
    private Handler authCheckHandler;
    private Runnable authCheckTimeout;

    public static LoginActivity instance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_login);

        instance = this;


        bindViews();
        DB = DatabaseAccess.getInstance(getApplicationContext());
        mAuth = FirebaseAuth.getInstance();

        findViewById(R.id.btnThemeLogin).setOnClickListener(v ->
                ThemePrefs.showThemeDialog(LoginActivity.this));

        tryAutoLogin();

        //Đăng nhập thành công chuyển sang MainActivity
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = edtEmail.getText().toString().trim();
                String password = edtPassword.getText().toString().trim();


                // validations for input email and password // check th trong
                if (TextUtils.isEmpty(email)) {
                    UiFeedback.showTransient(LoginActivity.this,
                            getString(R.string.auth_email_required), false);
                    return;
                }

                if (TextUtils.isEmpty(password)) {
                    UiFeedback.showTransient(LoginActivity.this,
                            getString(R.string.auth_password_required), false);
                    return;
                }

                loadingDialog = UiFeedback.showLoading(LoginActivity.this,
                        R.string.feedback_loading);
                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(
                                new OnCompleteListener<AuthResult>() {
                                    @Override
                                    public void onComplete(
                                            @NonNull Task<AuthResult> task)
                                    {
                                        if (task.isSuccessful()) {
                                            //notify
                                           // Intent intent;
                                            //intent = new Intent(LoginActivity.this, MyService.class);
                                            //startService(intent);

                                            DB.userId = mAuth.getCurrentUser().getUid();
                                            DB.refreshUser(DB.userId);
                                            rootNode = FirebaseDatabase.getInstance();
                                            userref = rootNode.getReference("User").child(DB.userId);
                                            userref.child("role").get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
                                                @Override
                                                public void onComplete(@NonNull @NotNull Task<DataSnapshot> task) {
                                                    if (!task.isSuccessful()
                                                            || task.getResult().getValue() == null) {
                                                        UiFeedback.dismiss(loadingDialog);
                                                        UiFeedback.showError(LoginActivity.this,
                                                                getString(R.string.auth_login_failed));
                                                        return;
                                                    }
                                                    int roleValue;
                                                    try {
                                                        roleValue = Integer.parseInt(
                                                                task.getResult().getValue().toString());
                                                    } catch (NumberFormatException e) {
                                                        UiFeedback.dismiss(loadingDialog);
                                                        UiFeedback.showError(LoginActivity.this,
                                                                getString(R.string.auth_login_failed));
                                                        return;
                                                    }
                                                    UiFeedback.dismiss(loadingDialog);
                                                    Intent intent;
                                                    if (roleValue == 0) {
                                                        intent = new Intent(LoginActivity.this, AdminActivity.class);
                                                    }
                                                    else {
                                                        intent = new Intent(LoginActivity.this, MainActivity.class);
                                                    }
                                                    startActivity(intent);
                                                    finish();
                                                }
                                            });
                                        }
                                        else {
                                            // sign-in failed
                                            UiFeedback.dismiss(loadingDialog);
                                            UiFeedback.showError(LoginActivity.this,
                                                    getString(R.string.auth_login_failed));
                                        }
                                    }
                                });


            }
        });
        tvRegister.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        });

        tvforgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this,ForgotPasswordActivity.class);
                startActivity(intent);
            }
        });
    }
    private void tryAutoLogin() {
        if (mAuth.getCurrentUser() == null) {
            return;
        }
        if (!isOnline()) {
            Toast.makeText(this, R.string.auth_offline_auto_login, Toast.LENGTH_LONG).show();
        }
        loadingDialog = UiFeedback.showLoading(this, R.string.feedback_loading);
        DB.userId = mAuth.getCurrentUser().getUid();
        DB.refreshUser(DB.userId);
        openByRole(DB.userId);
    }

    private boolean isOnline() {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) {
            return false;
        }
        Network activeNetwork = connectivityManager.getActiveNetwork();
        if (activeNetwork == null) {
            return false;
        }
        NetworkCapabilities capabilities =
                connectivityManager.getNetworkCapabilities(activeNetwork);
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    private void openByRole(String userId) {
        final AtomicBoolean resolved = new AtomicBoolean(false);
        authCheckHandler = new Handler(Looper.getMainLooper());
        authCheckTimeout = () -> {
            if (resolved.compareAndSet(false, true)) {
                routeByRole(DB.getCachedRole());
            }
        };
        authCheckHandler.postDelayed(authCheckTimeout, LOGIN_CHECK_TIMEOUT_MS);

        FirebaseDatabase.getInstance().getReference("User").child(userId).child("role")
                .get()
                .addOnCompleteListener(task -> {
                    if (!resolved.compareAndSet(false, true)) {
                        return;
                    }
                    cancelAuthCheckTimeout();
                    int role = DB.getCachedRole();
                    if (task.isSuccessful() && task.getResult().getValue() != null) {
                        try {
                            role = Integer.parseInt(task.getResult().getValue().toString());
                        } catch (NumberFormatException ignored) {
                            // Keep the cached role when the remote value is malformed.
                        }
                    }
                    routeByRole(role);
                });
    }

    private void routeByRole(int role) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        UiFeedback.dismiss(loadingDialog);
        Class<?> destination = role == 0 ? AdminActivity.class : MainActivity.class;
        startActivity(new Intent(LoginActivity.this, destination));
        finish();
    }

    private void cancelAuthCheckTimeout() {
        if (authCheckHandler != null && authCheckTimeout != null) {
            authCheckHandler.removeCallbacks(authCheckTimeout);
        }
    }

    private void bindViews()
    {
        btnLogin=(Button) findViewById(R.id.buttonDangnhap);
        tvRegister = (TextView) findViewById(R.id.textView_register);
        tvforgotPassword = (TextView) findViewById(R.id.textView_forgotPassword);
        edtEmail = (EditText) findViewById(R.id.editTextUser);
        edtPassword = (EditText) findViewById(R.id.editTextPass);

    }

    public void clickStopService() {
        Intent intent=new Intent(this, MyService.class);
        stopService(intent);
    }

    @Override
    protected void onDestroy() {
        cancelAuthCheckTimeout();
        super.onDestroy();
        UiFeedback.dismiss(loadingDialog);
    }
}