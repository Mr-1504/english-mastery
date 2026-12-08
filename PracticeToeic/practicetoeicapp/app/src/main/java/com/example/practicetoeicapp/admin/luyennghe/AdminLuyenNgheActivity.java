package com.example.practicetoeicapp.admin.luyennghe;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.admin.AdminListController;
import com.example.practicetoeicapp.data.QuestionRepository;
import com.example.practicetoeicapp.luyennghe.CauLuyenNghe;

import java.util.ArrayList;
import java.util.List;

public class AdminLuyenNgheActivity extends AppCompatActivity {
    ArrayList<CauLuyenNghe> listeningList;
    AdminLuyenNgheAdapter adapter;
    AdminListController listController;
    QuestionRepository repository;
    int studySetId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_luyennghe);
        studySetId = getIntent().getIntExtra("idBoLuyenNghe", 0);
        listController = new AdminListController(this,
                R.string.admin_luyennghe_content,
                R.string.admin_list_subtitle,
                true,
                R.string.admin_list_empty_add);
        repository = QuestionRepository.getInstance();
        listeningList = new ArrayList<>();
        adapter = new AdminLuyenNgheAdapter(AdminLuyenNgheActivity.this, listeningList);
        listController.listView.setAdapter(adapter);

        listController.bindBack(v -> finish());
        listController.bindAdd(v -> {
            Intent intent = new Intent(AdminLuyenNgheActivity.this, AddLuyenNgheActivity.class);
            intent.putExtra("idBoLuyenNghe", studySetId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadListening();
    }

    private void loadListening() {
        listController.showLoading();
        repository.loadListening(studySetId, new QuestionRepository.DataCallback<List<CauLuyenNghe>>() {
            @Override
            public void onSuccess(List<CauLuyenNghe> data) {
                listeningList.clear();
                listeningList.addAll(data);
                adapter.notifyDataSetChanged();
                listController.showContent(data.isEmpty());
            }

            @Override
            public void onError(Exception e) {
                listController.showError();
            }
        });
    }
}
