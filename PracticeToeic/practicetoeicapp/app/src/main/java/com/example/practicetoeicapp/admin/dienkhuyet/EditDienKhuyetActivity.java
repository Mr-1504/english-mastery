package com.example.practicetoeicapp.admin.dienkhuyet;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.data.QuestionRepository;
import com.example.practicetoeicapp.dienkhuyet.CauDienKhuyet;
import com.example.practicetoeicapp.ui.UiFeedback;

import java.util.Arrays;

public class EditDienKhuyetActivity extends AppCompatActivity {
    View imgBack, imgEdit;
    EditText edtContent, edtHint, edtAnswer;
    QuestionRepository repository;
    int idDK;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_dienkhuyet);
        imgBack = findViewById(R.id.imgBackEditDK);
        imgEdit = findViewById(R.id.imgEditDK);
        edtContent = findViewById(R.id.edtCauHoiEditDK);
        edtHint = findViewById(R.id.edtGoiYEditDK);
        edtAnswer = findViewById(R.id.edtDapAnEditDK);
        repository = QuestionRepository.getInstance();
        idDK = getIntent().getIntExtra("ID_DK", -1);
        loadFillBlanks();
    }

    private void loadFillBlanks() {
        repository.loadFillBlankById(idDK, new QuestionRepository.DataCallback<CauDienKhuyet>() {
            @Override
            public void onSuccess(CauDienKhuyet fillBlank) {
                edtContent.setText(fillBlank.getContent());
                edtHint.setText(fillBlank.getHint());
                edtAnswer.setText(fillBlank.getAnswer());
                imgBack.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        finish();
                    }
                });
                imgEdit.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String content = edtContent.getText().toString().trim();
                        String answer = edtAnswer.getText().toString().trim();
                        String hint = edtHint.getText().toString().trim();
                        if (content.isEmpty() || answer.isEmpty() || hint.isEmpty()) {
                            UiFeedback.showTransient(EditDienKhuyetActivity.this,
                                    getString(R.string.feedback_required_fields), false);
                            return;
                        }
                        if (!checkAnswerInHint(answer, hint)) {
                            UiFeedback.showTransient(EditDienKhuyetActivity.this,
                                    getString(R.string.feedback_invalid_answer), false);
                            return;
                        }
                        final AlertDialog loading = UiFeedback.showLoading(EditDienKhuyetActivity.this,
                                R.string.feedback_saving);
                        repository.updateFillBlank(fillBlank.getQuestionId(), fillBlank.getStudySetId(),
                                content, answer, hint,
                                new QuestionRepository.DataCallback<Void>() {
                                    @Override
                                    public void onSuccess(Void data) {
                                        UiFeedback.dismiss(loading);
                                        UiFeedback.showTransient(EditDienKhuyetActivity.this,
                                                getString(R.string.feedback_update_success), true);
                                        finish();
                                    }

                                    @Override
                                    public void onError(Exception e) {
                                        UiFeedback.dismiss(loading);
                                        UiFeedback.showTransient(EditDienKhuyetActivity.this,
                                                getString(R.string.feedback_update_failed), false);
                                    }
                                });
                    }
                });
            }

            @Override
            public void onError(Exception e) {
                UiFeedback.showInfo(EditDienKhuyetActivity.this,
                        getString(R.string.feedback_load_failed),
                        EditDienKhuyetActivity.this::finish);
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
