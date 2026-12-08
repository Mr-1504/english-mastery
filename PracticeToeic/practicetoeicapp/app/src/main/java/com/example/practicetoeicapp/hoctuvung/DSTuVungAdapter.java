package com.example.practicetoeicapp.hoctuvung;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.practicetoeicapp.R;

import java.util.List;

public class DSTuVungAdapter  extends BaseAdapter {

    public interface OnVocabularyClickListener {
        void onVocabularyClick(TuVung vocabulary);
    }

    private Context context;
    private int layout;
    private List<TuVung> vocabularyItems;
    private OnVocabularyClickListener listener;

    public DSTuVungAdapter(Context context, int layout, List<TuVung> vocabularyItems) {
        this.context = context;
        this.layout = layout;
        this.vocabularyItems = vocabularyItems;
    }

    public void setOnVocabularyClickListener(OnVocabularyClickListener listener) {
        this.listener = listener;
    }


    @Override
    public int getCount() {
        return vocabularyItems.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    private class ViewHolder{
        ImageView imgHinh;
        TextView textMeaning;
        TextView textVocabulary;


    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        ViewHolder holder;
        if(convertView == null){
            holder = new ViewHolder();
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(layout,null);
            holder.imgHinh = (ImageView) convertView.findViewById(R.id.imgHinh);
            holder.textMeaning = (TextView) convertView.findViewById(R.id.twDichNghia);
            holder.textVocabulary = (TextView) convertView.findViewById(R.id.twTuVung);



            convertView.setTag(holder);
        }else {
            holder = (ViewHolder) convertView.getTag();
        }
        TuVung vocabulary = vocabularyItems.get(position);
        holder.textMeaning.setText(vocabulary.getMeaning());
        holder.textVocabulary.setText(vocabulary.getAnswer() +"("+vocabulary.getWordType()+"):");
        Glide.with(context)
                .load(vocabulary.getImageUrl())
                .into(holder.imgHinh);
        convertView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onVocabularyClick(vocabulary);
            }
        });
        return convertView;


    }
}

