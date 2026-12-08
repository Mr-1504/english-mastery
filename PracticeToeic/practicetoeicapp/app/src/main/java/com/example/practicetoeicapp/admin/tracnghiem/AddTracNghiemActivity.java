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
import com.example.practicetoeicapp.ui.UiFeedback;

import java.util.ArrayList;

public class AddTracNghiemActivity extends AppCompatActivity {
    View imgBack, imgAdd;
    EditText edtContent, edtAnswerA, edtAnswerB, edtAnswerC, edtAnswerD;
    Spinner spinnerCorrectAnswer;
    QuestionRepository repository;
    int studySetId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_tracnghiem);
        imgBack = findViewById(R.id.imgBackAddTN);
        imgAdd = findViewById(R.id.imgAddTN);
        edtContent = findViewById(R.id.edtCauHoiAddTN);
        edtAnswerA = findViewById(R.id.edtDapAnAAddTN);
        edtAnswerB = findViewById(R.id.edtDapAnBAddTN);
        edtAnswerC = findViewById(R.id.edtDapAnCAddTN);
        edtAnswerD = findViewById(R.id.edtDapAnDAddTN);
        spinnerCorrectAnswer = findViewById(R.id.spnDapAnTrueAddTN);
        repository = QuestionRepository.getInstance();
        ArrayList<String> answerList = new ArrayList<>();
        answerList.add("A");
        answerList.add("B");
        answerList.add("C");
        answerList.add("D");
        ArrayAdapter<String> answerAdapter = new ArrayAdapter<>(AddTracNghiemActivity.this,
                R.layout.support_simple_spinner_dropdown_item, answerList);
        spinnerCorrectAnswer.setAdapter(answerAdapter);
        studySetId = getIntent().getIntExtra("idBoTracNghiem", -1);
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
                String answerA = edtAnswerA.getText().toString().trim();
                String answerB = edtAnswerB.getText().toString().trim();
                String answerC = edtAnswerC.getText().toString().trim();
                String answerD = edtAnswerD.getText().toString().trim();
                if (content.isEmpty() || answerA.isEmpty() || answerB.isEmpty()
                        || answerC.isEmpty() || answerD.isEmpty()) {
                    UiFeedback.showTransient(AddTracNghiemActivity.this,
                            getString(R.string.feedback_required_fields), false);
                    return;
                }
                String correctAnswer = String.valueOf(spinnerCorrectAnswer.getSelectedItemPosition() + 1);
                final AlertDialog loading = UiFeedback.showLoading(AddTracNghiemActivity.this,
                        R.string.feedback_saving);
                repository.createMultipleChoice(studySetId, content, answerA, answerB, answerC, answerD,
                        correctAnswer, new QuestionRepository.DataCallback<Integer>() {
                            @Override
                            public void onSuccess(Integer data) {
                                UiFeedback.dismiss(loading);
                                UiFeedback.showTransient(AddTracNghiemActivity.this,
                                        getString(R.string.feedback_add_success), true);
                                finish();
                            }

                            @Override
                            public void onError(Exception e) {
                                UiFeedback.dismiss(loading);
                                UiFeedback.showTransient(AddTracNghiemActivity.this,
                                        getString(R.string.feedback_add_failed), false);
                            }
                        });
            }
        });
    }
}
