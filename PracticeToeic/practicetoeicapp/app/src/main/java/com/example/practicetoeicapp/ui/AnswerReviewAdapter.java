package com.example.practicetoeicapp.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.practicetoeicapp.R;

import java.util.ArrayList;
import java.util.List;

public class AnswerReviewAdapter extends RecyclerView.Adapter<AnswerReviewAdapter.ViewHolder> {

    private final List<AnswerReviewItem> allItems;
    private final List<AnswerReviewItem> visibleItems = new ArrayList<>();
    private boolean onlyWrong;

    public AnswerReviewAdapter(List<AnswerReviewItem> items) {
        this.allItems = items == null ? new ArrayList<>() : items;
        this.visibleItems.addAll(this.allItems);
    }

    public void setOnlyWrong(boolean onlyWrong) {
        this.onlyWrong = onlyWrong;
        visibleItems.clear();
        for (AnswerReviewItem item : allItems) {
            if (!onlyWrong || !item.isCorrect()) {
                visibleItems.add(item);
            }
        }
        notifyDataSetChanged();
    }

    public boolean isOnlyWrong() {
        return onlyWrong;
    }

    public int getWrongCount() {
        int count = 0;
        for (AnswerReviewItem item : allItems) {
            if (!item.isCorrect()) count++;
        }
        return count;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_answer_review, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AnswerReviewItem item = visibleItems.get(position);
        int displayIndex = allItems.indexOf(item) + 1;
        holder.tvIndex.setText(holder.itemView.getContext().getString(R.string.review_question_index, displayIndex));
        holder.tvQuestion.setText(item.getQuestion());

        String userAnswer = item.getUserAnswer() == null || item.getUserAnswer().trim().isEmpty()
                ? holder.itemView.getContext().getString(R.string.review_no_answer)
                : item.getUserAnswer();
        int userColor = ContextCompat.getColor(holder.itemView.getContext(),
                item.isCorrect() ? R.color.app_success : R.color.app_error);
        holder.tvUserAnswer.setTextColor(userColor);
        holder.tvUserAnswer.setText(holder.itemView.getContext().getString(R.string.review_your_answer, userAnswer));

        if (item.isCorrect()) {
            holder.tvCorrectAnswer.setVisibility(View.GONE);
        } else {
            holder.tvCorrectAnswer.setVisibility(View.VISIBLE);
            holder.tvCorrectAnswer.setText(holder.itemView.getContext().getString(
                    R.string.review_correct_answer, item.getCorrectAnswer()));
        }
    }

    @Override
    public int getItemCount() {
        return visibleItems.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvIndex;
        final TextView tvQuestion;
        final TextView tvUserAnswer;
        final TextView tvCorrectAnswer;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIndex = itemView.findViewById(R.id.tvReviewIndex);
            tvQuestion = itemView.findViewById(R.id.tvReviewQuestion);
            tvUserAnswer = itemView.findViewById(R.id.tvReviewUserAnswer);
            tvCorrectAnswer = itemView.findViewById(R.id.tvReviewCorrectAnswer);
        }
    }
}
