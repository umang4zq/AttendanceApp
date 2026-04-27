package com.example.attendanceapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import lecho.lib.hellocharts.model.PieChartData;
import lecho.lib.hellocharts.model.SliceValue;
import lecho.lib.hellocharts.view.PieChartView;

public class AttendanceFragment extends Fragment {

    private static final String ARG_STREAM = "arg_stream";
    private static final String ARG_STUDENT_ID = "arg_student_id";

    private ExpandableHeightGridView calendarGridView;
    private TextView monthYearText, tvPresentCount, tvAbsentCount, tvHolidayCount;
    private ImageButton btnPrev, btnNext;
    private ArrayList<DateModel> datesList;
    private CalendarAdapter adapter;
    private Calendar currentCalendar;
    private PieChartView pieChart;

    private String streamName;
    private String studentId;

    private ListenerRegistration daysListener;

    private int blanks = 0;

    public static AttendanceFragment newInstance(String streamName, String studentId) {
        AttendanceFragment f = new AttendanceFragment();
        Bundle b = new Bundle();
        b.putString(ARG_STREAM, streamName);
        b.putString(ARG_STUDENT_ID, studentId);
        f.setArguments(b);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            streamName = getArguments().getString(ARG_STREAM);
            studentId = getArguments().getString(ARG_STUDENT_ID);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_attendance, container, false);

        monthYearText = view.findViewById(R.id.monthYearText);
        btnPrev = view.findViewById(R.id.btnPrev);
        btnNext = view.findViewById(R.id.btnNext);
        calendarGridView = view.findViewById(R.id.calendarGridView);
        tvPresentCount = view.findViewById(R.id.tvPresentCount);
        tvAbsentCount = view.findViewById(R.id.tvabsentCount);
        tvHolidayCount = view.findViewById(R.id.tvholidayCount);
        pieChart = view.findViewById(R.id.pieChart);

        calendarGridView.setExpanded(true);

        if (streamName == null || studentId == null) {
            Toast.makeText(requireContext(), "Invalid student or stream", Toast.LENGTH_SHORT).show();
            return view;
        }

        currentCalendar = Calendar.getInstance();
        datesList = new ArrayList<>();
        adapter = new CalendarAdapter(requireContext(), datesList);
        calendarGridView.setAdapter(adapter);

        updateCalendar();

        btnPrev.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, -1);
            updateCalendar();
        });

        btnNext.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, 1);
            updateCalendar();
        });

        return view;
    }

    private void updateCalendar() {

        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        monthYearText.setText(sdf.format(currentCalendar.getTime()));

        int daysInMonth = currentCalendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        datesList.clear();

        String[] weekdays = {"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};
        for (String d : weekdays) datesList.add(new DateModel(d));

        Calendar firstOfMonth = (Calendar) currentCalendar.clone();
        firstOfMonth.set(Calendar.DAY_OF_MONTH, 1);
        blanks = firstOfMonth.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY;

        for (int i = 0; i < blanks; i++) datesList.add(new DateModel(0));

        for (int day = 1; day <= daysInMonth; day++) {
            datesList.add(new DateModel(day));
        }

        tvPresentCount.setText("0");
        tvAbsentCount.setText("0");
        tvHolidayCount.setText("0");
        pieChart.setPieChartData(new PieChartData());

        String monthId = String.format(Locale.getDefault(), "%04d-%02d",
                currentCalendar.get(Calendar.YEAR),
                currentCalendar.get(Calendar.MONTH) + 1);

        if (daysListener != null) daysListener.remove();

        daysListener = FirebaseFirestore.getInstance()
                .collection("streams").document(streamName)
                .collection("students").document(studentId)
                .collection("attendance").document(monthId)
                .collection("days")
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null) {
                        Toast.makeText(getContext(),"Load error",Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int present = 0, absent = 0, holiday = 0;

                    if (snapshot != null) {
                        for (DocumentSnapshot doc : snapshot) {
                            String status = doc.getString("status");
                            int day = Integer.parseInt(doc.getId());

                            DateModel dm = datesList.get(7 + blanks + day - 1);
                            dm.setAttendanceStatus(status);

                            if ("Present".equalsIgnoreCase(status)) present++;
                            else if ("Absent".equalsIgnoreCase(status)) absent++;
                            else if ("Holiday".equalsIgnoreCase(status)) holiday++;
                        }
                    }

                    adapter.notifyDataSetChanged();
                    updateSummaryAndChart(present, absent, holiday);
                });
    }

    private void updateSummaryAndChart(int present, int absent, int holiday) {

        int total = present + absent + holiday;
        int percentage = total == 0 ? 0 : (present * 100) / total;

        tvPresentCount.setText(String.valueOf(present));
        tvAbsentCount.setText(String.valueOf(absent));
        tvHolidayCount.setText(String.valueOf(holiday));

        List<SliceValue> slices = new ArrayList<>();
        if (present > 0)
            slices.add(new SliceValue(present, ContextCompat.getColor(getContext(), R.color.green))
                    .setLabel("Present"));

        if (absent > 0)
            slices.add(new SliceValue(absent, ContextCompat.getColor(getContext(), R.color.red))
                    .setLabel("Absent"));


        PieChartData data = new PieChartData(slices)
                .setHasCenterCircle(true)
                .setCenterText1(percentage + "%")
                .setHasLabels(true);

        pieChart.setPieChartData(data);

        String monthKey = String.format(Locale.getDefault(), "%04d-%02d",
                currentCalendar.get(Calendar.YEAR),
                currentCalendar.get(Calendar.MONTH) + 1);

        Map<String,Object> map = new HashMap<>();
        map.put("present", present);
        map.put("absent", absent);
        map.put("percentage", percentage);

        FirebaseFirestore.getInstance()
                .collection("streams").document(streamName)
                .collection("students").document(studentId)
                .collection("summary").document(monthKey)
                .set(map);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (daysListener != null) daysListener.remove();
    }
}
