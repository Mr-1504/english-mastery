package com.example.practicetoeicapp.ui;

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.practicetoeicapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;

public final class AnswerReviewUi {
    public static final String EXTRA_REVIEW_ITEMS = "review_items";

    private AnswerReviewUi() {
    }

    public static void bind(Activity activity) {
        ArrayList<AnswerReviewItem> items = null;
        try {
            //noinspection unchecked
            items = (ArrayList<AnswerReviewItem>) activity.getIntent().getSerializableExtra(EXTRA_REVIEW_ITEMS);
        } catch (Exception ignored) {
        }
        MaterialButton btnReview = activity.findViewById(R.id.btnReviewAnswers);
        LinearLayout section = activity.findViewById(R.id.reviewSection);
        RecyclerView rv = activity.findViewById(R.id.rvReview);
        Chip chipFilter = activity.findViewById(R.id.chipReviewFilter);
        if (btnReview == null || section == null || rv == null || chipFilter == null) {
            return;
        }
        if (items == null || items.isEmpty()) {
            btnReview.setVisibility(View.GONE);
            return;
        }
        ArrayList<AnswerReviewItem> finalItems = items;
        AnswerReviewAdapter adapter = new AnswerReviewAdapter(finalItems);
        rv.setLayoutManager(new LinearLayoutManager(activity));
        rv.setAdapter(adapter);
        chipFilter.setOnCheckedChangeListener((buttonView, isChecked) -> adapter.setOnlyWrong(isChecked));
        if (adapter.getWrongCount() == 0) {
            chipFilter.setVisibility(View.GONE);
        }
        btnReview.setOnClickListener(v -> {
            boolean showing = section.getVisibility() == View.VISIBLE;
            section.setVisibility(showing ? View.GONE : View.VISIBLE);
            btnReview.setText(showing ? R.string.review_show : R.string.review_hide);
            if (!showing) {
                section.requestFocus();
            }
        });
    }
}
