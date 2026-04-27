package com.example.attendanceapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class CalendarAdapter extends BaseAdapter {
    private Context context;
    private ArrayList<DateModel> datesList;

    public CalendarAdapter(Context context, ArrayList<DateModel> datesList) {
        this.context = context;
        this.datesList = datesList;
    }

    @Override
    public int getCount() {
        return datesList.size();
    }

    @Override
    public Object getItem(int position) {
        return datesList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    static class ViewHolder {
        TextView dateText;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_calendar_day, parent, false);
            viewHolder = new ViewHolder();
            viewHolder.dateText = convertView.findViewById(R.id.dayText);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }

        DateModel date = datesList.get(position);

        if (date.isHeader()) {
            viewHolder.dateText.setText(date.getHeaderName());
            viewHolder.dateText.setBackgroundResource(android.R.color.transparent);
            convertView.setClickable(false);
        } else if (date.getDay() == 0) {
            viewHolder.dateText.setText("");
            viewHolder.dateText.setBackgroundResource(android.R.color.transparent);
            convertView.setClickable(false);
        } else {
            viewHolder.dateText.setText(String.valueOf(date.getDay()));
            convertView.setClickable(true);

            switch (date.getAttendanceStatus()) {
                case "Present":
                    viewHolder.dateText.setBackgroundResource(R.drawable.present_bg);
                    break;
                case "Absent":
                    viewHolder.dateText.setBackgroundResource(R.drawable.absent_bg);
                    break;
                case "Holiday":
                    viewHolder.dateText.setBackgroundResource(R.drawable.holiday_bg);
                    break;
                default:
                    viewHolder.dateText.setBackgroundResource(R.drawable.squre_shape);
            }
        }

        return convertView;
    }
}
