package com.example.practicetoeicapp.admin.tracnghiem;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.data.QuestionRepository;
import com.example.practicetoeicapp.tracnghiem.CauTracNghiem;
import com.example.practicetoeicapp.ui.UiFeedback;

import java.util.ArrayList;

public class EditTracNghiemActivity extends AppCompatActivity {
    View imgBack, imgEdit;
    EditText edtContent, edtAnswerA, edtAnswerB, edtAnswerC, edtAnswerD;
    Spinner spinnerCorrectAnswer;
    QuestionRepository repository;
    int idTN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_tracnghiem);
        imgBack = findViewById(R.id.imgBackEditTN);
        imgEdit = findViewById(R.id.imgEditTN);
        edtContent = findViewById(R.id.edtCauHoiEditTN);
        edtAnswerA = findViewById(R.id.edtDapAnAEditTN);
        edtAnswerB = findViewById(R.id.edtDapAnBEditTN);
        edtAnswerC = findViewById(R.id.edtDapAnCEditTN);
        edtAnswerD = findViewById(R.id.edtDapAnDEditTN);
        spinnerCorrectAnswer = findViewById(R.id.spnDapAnTrueEditTN);
        repository = QuestionRepository.getInstance();
        ArrayList<String> answerList = new ArrayList<>();
        answerList.add("A");
        answerList.add("B");
        answerList.add("C");
        answerList.add("D");
        ArrayAdapter<String> answerAdapter = new ArrayAdapter<>(EditTracNghiemActivity.this,
                R.layout.support_simple_spinner_dropdown_item, answerList);
        spinnerCorrectAnswer.setAdapter(answerAdapter);
        idTN = getIntent().getIntExtra("ID_TN", -1);
        loadMultipleChoice();
    }

    private void loadMultipleChoice() {
        repository.loadMultipleChoiceById(idTN, new QuestionRepository.DataCallback<CauTracNghiem>() {
            @Override
            public void onSuccess(CauTracNghiem multipleChoice) {
                edtContent.setText(multipleChoice.getContent());
                edtAnswerA.setText(multipleChoice.getAnswerA());
                edtAnswerB.setText(multipleChoice.getAnswerB());
                edtAnswerC.setText(multipleChoice.getAnswerC());
                edtAnswerD.setText(multipleChoice.getAnswerD());
                int position = 0;
                try {
                    position = Integer.parseInt(multipleChoice.getCorrectAnswer()) - 1;
                } catch (NumberFormatException ignored) {
                }
                spinnerCorrectAnswer.setSelection(Math.max(0, Math.min(3, position)));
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
                        String answerA = edtAnswerA.getText().toString().trim();
                        String answerB = edtAnswerB.getText().toString().trim();
                        String answerC = edtAnswerC.getText().toString().trim();
                        String answerD = edtAnswerD.getText().toString().trim();
                        if (content.isEmpty() || answerA.isEmpty() || answerB.isEmpty()
                                || answerC.isEmpty() || answerD.isEmpty()) {
                            UiFeedback.showTransient(EditTracNghiemActivity.this,
                                    getString(R.string.feedback_required_fields), false);
                            return;
                        }
                        String correctAnswer = String.valueOf(spinnerCorrectAnswer.getSelectedItemPosition() + 1);
                        final AlertDialog loading = UiFeedback.showLoading(EditTracNghiemActivity.this,
                                R.string.feedback_saving);
                        repository.updateMultipleChoice(multipleChoice.getQuestionId(), multipleChoice.getStudySetId(),
                                content, answerA, answerB, answerC, answerD, correctAnswer,
                                new QuestionRepository.DataCallback<Void>() {
                                    @Override
                                    public void onSuccess(Void data) {
                                        UiFeedback.dismiss(loading);
                                        UiFeedback.showTransient(EditTracNghiemActivity.this,
                                                getString(R.string.feedback_update_success), true);
                                        finish();
                                    }

                                    @Override
                                    public void onError(Exception e) {
                                        UiFeedback.dismiss(loading);
                                        UiFeedback.showTransient(EditTracNghiemActivity.this,
                                                getString(R.string.feedback_update_failed), false);
                                    }
                                });
                    }
                });
            }

            @Override
            public void onError(Exception e) {
                UiFeedback.showInfo(EditTracNghiemActivity.this,
                        getString(R.string.feedback_load_failed),
                        EditTracNghiemActivity.this::finish);
            }
        });
    }
}
