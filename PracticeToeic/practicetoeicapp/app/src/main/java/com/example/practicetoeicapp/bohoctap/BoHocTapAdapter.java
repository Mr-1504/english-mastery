package com.example.practicetoeicapp.bohoctap;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.practicetoeicapp.R;

import java.util.List;

public class BoHocTapAdapter extends BaseAdapter {
    private Context context;
    private int layout;
    private List<BoHocTap> studySetList;

    public BoHocTapAdapter(Context context, int layout, List<BoHocTap> studySetList) {
        this.context = context;
        this.layout = layout;
        this.studySetList = studySetList;
    }

    @Override
    public int getCount() {
        return studySetList.size();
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
        TextView textName;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if(convertView == null){
            holder = new ViewHolder();
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(layout,null);
            holder.textName = (TextView) convertView.findViewById(R.id.tvTenBo);
            convertView.setTag(holder);
        }else {
            holder = (ViewHolder) convertView.getTag();
        }
        BoHocTap studySet = studySetList.get(position);
        holder.textName.setText(studySet.getName());
        return convertView;
    }
}
