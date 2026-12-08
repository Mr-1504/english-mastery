package com.example.practicetoeicapp.admin.dienkhuyet;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.data.QuestionRepository;
import com.example.practicetoeicapp.ui.UiFeedback;

import java.util.Arrays;

public class AddDienKhuyetActivity extends AppCompatActivity {
    View imgBack, imgAdd;
    EditText edtContent, edtHint, edtAnswer;
    QuestionRepository repository;
    int studySetId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_dienkhuyet);
        imgBack = findViewById(R.id.imgBackAddDK);
        imgAdd = findViewById(R.id.imgAddDK);
        edtContent = findViewById(R.id.edtCauHoiAddDK);
        edtHint = findViewById(R.id.edtGoiYAddDK);
        edtAnswer = findViewById(R.id.edtDapAnAddDK);
        repository = QuestionRepository.getInstance();
        studySetId = getIntent().getIntExtra("idBoDienKhuyet", -1);
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        imgAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String content = edtContent.getText().toString().trim();
                String answer = edtAnswer.getText().toString().trim();
                String hint = edtHint.getText().toString().trim();
                if (content.isEmpty() || answer.isEmpty() || hint.isEmpty()) {
                    UiFeedback.showTransient(AddDienKhuyetActivity.this,
                            getString(R.string.feedback_required_fields), false);
                    return;
                }
                if (!checkAnswerInHint(answer, hint)) {
                    UiFeedback.showTransient(AddDienKhuyetActivity.this,
                            getString(R.string.feedback_invalid_answer), false);
                    return;
                }
                final AlertDialog loading = UiFeedback.showLoading(AddDienKhuyetActivity.this,
                        R.string.feedback_saving);
                repository.createFillBlank(studySetId, content, answer, hint,
                        new QuestionRepository.DataCallback<Integer>() {
                            @Override
                            public void onSuccess(Integer data) {
                                UiFeedback.dismiss(loading);
                                UiFeedback.showTransient(AddDienKhuyetActivity.this,
                                        getString(R.string.feedback_add_success), true);
                                finish();
                            }

                            @Override
                            public void onError(Exception e) {
                                UiFeedback.dismiss(loading);
                                UiFeedback.showTransient(AddDienKhuyetActivity.this,
                                        getString(R.string.feedback_add_failed), false);
                            }
                        });
            }
        });
    }

    private boolean checkAnswerInHint(String answer, String hint) {
        hint = hint.replaceAll("\\W", " ");
        hint = hint.trim().replaceAll("\\s{2,}", " ");
        String[] hintWords = hint.split(" ");
        return Arrays.asList(hintWords).contains(answer);
    }
}
