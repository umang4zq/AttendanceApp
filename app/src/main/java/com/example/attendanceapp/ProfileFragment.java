package com.example.attendanceapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private Button logoutBtn, exportPdfBtn;
    private Spinner streamSpinner, fromMonthSpinner, toMonthSpinner;
    private FirebaseFirestore db;

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        logoutBtn = view.findViewById(R.id.logoutBtn);
        exportPdfBtn = view.findViewById(R.id.exportPdfBtn);

        streamSpinner = view.findViewById(R.id.streamSpinner);
        fromMonthSpinner = view.findViewById(R.id.fromMonthSpinner);
        toMonthSpinner = view.findViewById(R.id.toMonthSpinner);

        db = FirebaseFirestore.getInstance();

        loadStreams();

        logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        exportPdfBtn.setOnClickListener(v -> exportAttendancePdf());

        streamSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String selectedStream = streamSpinner.getSelectedItem().toString();
                loadMonthsFromFirebase(selectedStream);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        return view;
    }

    // ================= LOAD STREAMS =================
    private void loadStreams() {

        ArrayList<String> streams = new ArrayList<>();

        db.collection("streams")
                .get()
                .addOnSuccessListener(snapshot -> {

                    streams.clear();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        streams.add(doc.getId());
                    }

                    if (!isAdded()) return;

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            requireContext(),
                            R.layout.spinner_item,
                            streams
                    );
                    adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                    streamSpinner.setAdapter(adapter);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed to load streams", Toast.LENGTH_SHORT).show()
                );
    }

    // ================= LOAD MONTHS =================
    private void loadMonthsFromFirebase(String stream) {

        ArrayList<String> months = new ArrayList<>();

        db.collection("streams")
                .document(stream)
                .collection("students")
                .get()
                .addOnSuccessListener(studentSnapshot -> {

                    if (studentSnapshot.isEmpty()) {
                        Toast.makeText(getContext(), "No students found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (QueryDocumentSnapshot studentDoc : studentSnapshot) {

                        String studentId = studentDoc.getId();

                        db.collection("streams")
                                .document(stream)
                                .collection("students")
                                .document(studentId)
                                .collection("summary")
                                .get()
                                .addOnSuccessListener(summarySnapshot -> {

                                    if (summarySnapshot.isEmpty()) return;

                                    months.clear();
                                    for (QueryDocumentSnapshot doc : summarySnapshot) {
                                        months.add(doc.getId()); // yyyy-MM
                                    }

                                    months.sort(String::compareTo);

                                    if (!isAdded()) return;

                                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                            requireContext(),
                                            R.layout.spinner_item,
                                            months
                                    );
                                    adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);

                                    fromMonthSpinner.setAdapter(adapter);
                                    toMonthSpinner.setAdapter(adapter);

                                    fromMonthSpinner.setSelection(0);
                                    toMonthSpinner.setSelection(months.size() - 1);
                                });

                        break;
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed to load months: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    // ================= EXPORT BUTTON =================
    private void exportAttendancePdf() {

        if (streamSpinner.getSelectedItem() == null ||
                fromMonthSpinner.getSelectedItem() == null ||
                toMonthSpinner.getSelectedItem() == null) {

            Toast.makeText(getContext(), "Select Stream & Month range", Toast.LENGTH_SHORT).show();
            return;
        }

        String stream = streamSpinner.getSelectedItem().toString();
        String fromMonth = fromMonthSpinner.getSelectedItem().toString();
        String toMonth = toMonthSpinner.getSelectedItem().toString();

        fetchAttendanceForPdfMultiMonth(stream, fromMonth, toMonth);
    }

    // ================= MONTH RANGE =================
    private ArrayList<String> getMonthsBetween(String start, String end) {

        ArrayList<String> months = new ArrayList<>();

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
            Calendar startCal = Calendar.getInstance();
            Calendar endCal = Calendar.getInstance();

            startCal.setTime(sdf.parse(start));
            endCal.setTime(sdf.parse(end));

            while (!startCal.after(endCal)) {
                months.add(sdf.format(startCal.getTime()));
                startCal.add(Calendar.MONTH, 1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return months;
    }

    // ================= FETCH ATTENDANCE =================
    private void fetchAttendanceForPdfMultiMonth(String stream, String fromMonth, String toMonth) {

        ArrayList<String> monthList = getMonthsBetween(fromMonth, toMonth);
        ArrayList<PdfStudentRow> pdfList = new ArrayList<>();

        db.collection("streams")
                .document(stream)
                .collection("students")
                .get()
                .addOnSuccessListener(studentSnapshots -> {

                    int totalStudents = studentSnapshots.size();
                    int[] completedStudents = {0};

                    for (QueryDocumentSnapshot studentDoc : studentSnapshots) {

                        String rollNo = studentDoc.getId();
                        String name = studentDoc.getString("name");
                        if (name == null) name = "N/A";

                        long[] totalPresent = {0};
                        long[] totalAbsent = {0};

                        int totalMonths = monthList.size();
                        int[] completedMonths = {0};

                        for (String month : monthList) {

                            String finalName = name;

                            db.collection("streams")
                                    .document(stream)
                                    .collection("students")
                                    .document(rollNo)
                                    .collection("summary")
                                    .document(month)
                                    .get()
                                    .addOnSuccessListener(summaryDoc -> {

                                        if (summaryDoc.exists()) {
                                            Long p = summaryDoc.getLong("present");
                                            Long a = summaryDoc.getLong("absent");

                                            if (p != null) totalPresent[0] += p;
                                            if (a != null) totalAbsent[0] += a;
                                        }

                                        completedMonths[0]++;

                                        if (completedMonths[0] == totalMonths) {

                                            long total = totalPresent[0] + totalAbsent[0];
                                            long percentage = total > 0 ? (totalPresent[0] * 100) / total : 0;

                                            pdfList.add(new PdfStudentRow(
                                                    rollNo,
                                                    finalName,
                                                    totalPresent[0],
                                                    totalAbsent[0],
                                                    percentage
                                            ));

                                            completedStudents[0]++;

                                            if (completedStudents[0] == totalStudents) {
                                                generatePdf(stream, fromMonth + "_to_" + toMonth, pdfList);
                                            }
                                        }
                                    });
                        }
                    }
                });
    }

    // ================= PDF =================
    private void generatePdf(String stream, String range, ArrayList<PdfStudentRow> list) {

        if (list == null || list.isEmpty()) {
            Toast.makeText(getContext(), "No attendance data found", Toast.LENGTH_LONG).show();
            return;
        }

        PdfDocument pdfDocument = new PdfDocument();
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint linePaint = new Paint();
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(1);

        int pageWidth = 595;
        int pageHeight = 842;
        int marginTop = 120;
        int rowHeight = 30;

        int[] colX = {40, 100, 280, 370, 460, 540};

        int pageNumber = 1;
        int y = marginTop;

        PdfDocument.Page page = pdfDocument.startPage(
                new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create());
        Canvas canvas = page.getCanvas();

        textPaint.setTextSize(22);
        textPaint.setFakeBoldText(true);
        canvas.drawText("Attendance Report", 180, 50, textPaint);

        textPaint.setTextSize(14);
        textPaint.setFakeBoldText(false);
        canvas.drawText("Stream: " + stream, 180, 75, textPaint);
        canvas.drawText("Months: " + range, 310, 75, textPaint);

        drawTableHeader(canvas, textPaint, linePaint, colX, y);
        y += rowHeight;

        textPaint.setTextSize(12);

        for (PdfStudentRow s : list) {

            if (y > pageHeight - 60) {
                pdfDocument.finishPage(page);
                pageNumber++;

                page = pdfDocument.startPage(
                        new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create());
                canvas = page.getCanvas();

                y = marginTop;
                drawTableHeader(canvas, textPaint, linePaint, colX, y);
                y += rowHeight;
            }

            canvas.drawText(s.rollNo, colX[0] + 5, y - 8, textPaint);
            canvas.drawText(s.name, colX[1] + 5, y - 8, textPaint);
            canvas.drawText(String.valueOf(s.present), colX[2] + 5, y - 8, textPaint);
            canvas.drawText(String.valueOf(s.absent), colX[3] + 5, y - 8, textPaint);
            canvas.drawText(s.percentage + "%", colX[4] + 5, y - 8, textPaint);

            canvas.drawLine(colX[0], y, colX[5], y, linePaint);
            for (int x : colX) canvas.drawLine(x, y - rowHeight, x, y, linePaint);

            y += rowHeight;
        }

        canvas.drawLine(colX[0], y, colX[5], y, linePaint);
        pdfDocument.finishPage(page);

        try {
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new java.util.Date());

            File file = new File(downloadsDir,
                    "Attendance_" + stream + "_" + range + "_" + timeStamp + ".pdf");

            FileOutputStream fos = new FileOutputStream(file);
            pdfDocument.writeTo(fos);
            fos.close();
            pdfDocument.close();

            Toast.makeText(getContext(), "PDF saved in Downloads", Toast.LENGTH_LONG).show();
            openPdf(file);

        } catch (Exception e) {
            Toast.makeText(getContext(), "PDF error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void drawTableHeader(Canvas canvas, Paint textPaint, Paint linePaint, int[] colX, int y) {

        textPaint.setTextSize(12);
        textPaint.setFakeBoldText(true);

        String[] headers = {"Roll No", "Name", "Present", "Absent", "Percentage"};

        for (int i = 0; i < headers.length; i++) {
            canvas.drawText(headers[i], colX[i] + 5, y - 8, textPaint);
        }

        canvas.drawLine(colX[0], y - 30, colX[5], y - 30, linePaint);
        canvas.drawLine(colX[0], y, colX[5], y, linePaint);

        for (int x : colX) {
            canvas.drawLine(x, y - 30, x, y, linePaint);
        }

        textPaint.setFakeBoldText(false);
    }

    private void openPdf(File file) {
        Uri uri = androidx.core.content.FileProvider.getUriForFile(
                requireContext(),
                requireContext().getPackageName() + ".provider",
                file
        );

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(intent);
    }
}
