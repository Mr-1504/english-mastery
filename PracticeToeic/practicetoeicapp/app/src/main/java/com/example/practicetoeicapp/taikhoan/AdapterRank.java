package com.example.practicetoeicapp.taikhoan;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.practicetoeicapp.R;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;


public class AdapterRank extends RecyclerView.Adapter<AdapterRank.MyViewHolder> {
    Context context;
    ArrayList<UserRanking> list;
    String currentUid;

    public AdapterRank(Context context, ArrayList<UserRanking> list) {
        this(context, list, null);
    }

    public AdapterRank(Context context, ArrayList<UserRanking> list, String currentUid) {
        this.context = context;
        this.list = list;
        this.currentUid = currentUid;
    }

    @NonNull
    @NotNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull @NotNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.row_xephang,parent,false);
        return  new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull @NotNull MyViewHolder holder, int position) {
        UserRanking userRanking = list.get(position);
        String fullName = userRanking.getFullName();
        holder.fullName.setText(fullName.isEmpty() ? context.getString(R.string.ranking_student) : fullName);
        holder.email.setText(displayEmail(userRanking));
        holder.point.setText(userRanking.getPoint()+"");
        bindAvatar(holder.avatar, userRanking.getAvatarUrl());
    }

    private void bindAvatar(ImageView avatar, String url) {
        if (url != null && !url.trim().isEmpty()) {
            avatar.setPadding(0, 0, 0, 0);
            avatar.setImageTintList(null);
            Glide.with(context)
                    .load(url)
                    .circleCrop()
                    .placeholder(R.drawable.ic_profile)
                    .into(avatar);
        } else {
            int padding = (int) (10 * context.getResources().getDisplayMetrics().density);
            avatar.setPadding(padding, padding, padding, padding);
            avatar.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.app_primary)));
            Glide.with(context).clear(avatar);
            avatar.setImageResource(R.drawable.ic_profile);
        }
    }

    private String displayEmail(UserRanking userRanking) {
        String email = userRanking.getEmail();
        if (email == null || email.trim().isEmpty()) {
            return "";
        }
        String trimmed = email.trim();
        if (currentUid != null && currentUid.equals(userRanking.getUid())) {
            return trimmed;
        }
        return maskEmail(trimmed);
    }

    private static String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 0) {
            return email.substring(0, 1) + "***";
        }
        return email.substring(0, 1) + "***" + email.substring(at);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public  static class MyViewHolder extends RecyclerView.ViewHolder{
        ImageView avatar;
        TextView email,fullName,point;

        public MyViewHolder(@NonNull @NotNull View itemView) {
            super(itemView);

            avatar = itemView.findViewById(R.id.imgRankAvatar);
            email = itemView.findViewById(R.id.tvemailrank);
            fullName = itemView.findViewById(R.id.tvRankFullName);
            point = itemView.findViewById(R.id.tvpointrank);


        }
    }
}
