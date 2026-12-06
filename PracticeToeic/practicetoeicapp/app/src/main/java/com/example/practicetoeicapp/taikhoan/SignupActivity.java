
package com.example.practicetoeicapp.taikhoan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.practicetoeicapp.MainActivity;
import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.database.DatabaseAccess;
import com.example.practicetoeicapp.ui.UiFeedback;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;


public class SignupActivity extends AppCompatActivity {

    TextView tvLogin;
    EditText edtLastName, edtFirstName, edtEmail, edtPhone, edtPassword, edtConfirm;
    Button btnSignUp;
    FirebaseAuth mAuth;

    FirebaseDatabase rootNode;
    DatabaseReference reference;
    DatabaseAccess DB;
    private AlertDialog loadingDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        bindViews();
        mAuth = FirebaseAuth.getInstance();

        DB =  DatabaseAccess.getInstance(getApplicationContext());
        tvLogin = (TextView) findViewById(R.id.textView_login);
        tvLogin.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignupActivity.this,LoginActivity.class);
                startActivity(intent);
            }
        });
        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String lastName = edtLastName.getText().toString().trim();
                String firstName = edtFirstName.getText().toString().trim();
                String email = edtEmail.getText().toString().trim();
                String phone = edtPhone.getText().toString().trim();
                String password = edtPassword.getText().toString().trim();
                String confirmPassword = edtConfirm.getText().toString().trim();

                if(lastName.equals("") || firstName.equals("") || email.equals("") || phone.equals("") || password.equals(""))
                {
                    UiFeedback.showTransient(SignupActivity.this,
                            getString(R.string.auth_signup_required), false);
                }
                else{
                    if(password.equals(confirmPassword)){

                        Boolean accountExists = DB.accountExists(email);
                        if(accountExists == false)
                        {
                            loadingDialog = UiFeedback.showLoading(SignupActivity.this,
                                    R.string.feedback_loading);
                            mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {

                                        @Override
                                        public void onComplete(@NonNull Task<AuthResult> task)
                                        {
                                            if (task.isSuccessful()) {
                                                DB.open();
                                                Boolean insert = DB.insertData(mAuth.getCurrentUser().getUid(), lastName, firstName, email, phone, 0, 1);
                                                DB.close();

                                                rootNode= FirebaseDatabase.getInstance();
                                                reference= rootNode.getReference("User");
                                                User newuser = new User(mAuth.getCurrentUser().getUid(), lastName, firstName, 0, email, phone, 1);
                                                reference.child(FirebaseAuth.getInstance().getCurrentUser().getUid()).setValue(newuser);

                                                UiFeedback.dismiss(loadingDialog);
                                                UiFeedback.showTransient(SignupActivity.this,
                                                        getString(R.string.auth_signup_success), true);
                                                DB.userId = mAuth.getCurrentUser().getUid();
                                                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                                startActivity(intent);
                                                finish();
                                            }
                                            else {
                                                UiFeedback.dismiss(loadingDialog);
                                                UiFeedback.showError(SignupActivity.this,
                                                        getString(R.string.auth_signup_failed));
                                            }
                                        }
                                    });
                        }
                        else{
                            UiFeedback.showTransient(SignupActivity.this,
                                    getString(R.string.auth_email_exists), false);
                        }


                    }
                    else{
                        UiFeedback.showTransient(SignupActivity.this,
                                getString(R.string.auth_password_mismatch), false);
                        edtPassword.setText("");
                        edtConfirm.setText("");
                    }
                }
            }
        });

    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        UiFeedback.dismiss(loadingDialog);
    }

    private void bindViews()
    {
        tvLogin = (TextView) findViewById(R.id.textView_login);
        edtLastName = (EditText) findViewById(R.id.editTextLastName);
        edtFirstName = (EditText) findViewById(R.id.editTextFirstName);
        edtEmail = (EditText) findViewById(R.id.editTextEmail);
        edtPhone = (EditText) findViewById(R.id.editTextSdt);
        edtPassword= (EditText) findViewById(R.id.editTextMatKhau);
        edtConfirm = (EditText) findViewById(R.id.editTextXacNhan);
        btnSignUp = (Button) findViewById(R.id.buttonSignUp);
    }
}