package com.example.attendanceapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddnewFragment extends Fragment {

    EditText std_Name, std_Rollnumber, std_stream_Year;
    Spinner streamSpinner;
    Button save_Btn;
    TextView addStreamBtn,deleteStreamBtn;


    FirebaseFirestore firestore;

    List<String> streamList = new ArrayList<>();
    Map<String, String> streamYearMap = new HashMap<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_addnew, container, false);

        std_Name = view.findViewById(R.id.std_name_edt);
        std_Rollnumber = view.findViewById(R.id.std_rollno_edt);
        streamSpinner = view.findViewById(R.id.stream_spinner);
        std_stream_Year = view.findViewById(R.id.std_stream_year_edt);
        save_Btn = view.findViewById(R.id.save_btn);
        addStreamBtn = view.findViewById(R.id.addclass_btn);
        deleteStreamBtn = view.findViewById(R.id.deleteStreamBtn);


        firestore = FirebaseFirestore.getInstance();

        loadStreams(); // ✅ important

        addStreamBtn.setOnClickListener(v -> showAddStreamDialog());
        save_Btn.setOnClickListener(v -> saveStudent());

        deleteStreamBtn.setOnClickListener(v -> {

            if (streamSpinner.getSelectedItem() == null) {
                Toast.makeText(requireContext(), "No stream selected", Toast.LENGTH_SHORT).show();
                return;
            }

            String selected = streamSpinner.getSelectedItem().toString(); // e.g. "BBA 2023"

            String[] parts = selected.split(" ");
            String stream = parts[0];
            String year = parts[1];

            String streamId = (stream + year).replaceAll("\\s+", "");

            new AlertDialog.Builder(requireContext())
                    .setTitle("Delete Stream")
                    .setMessage("Are you sure you want to delete this stream?\n\n" + selected + "\n\nAll students in this stream will also be deleted.")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        deleteStreamWithStudents(streamId);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });


        return view;
    }

    // 🔽 Load streams from Firestore into Spinner
    private void loadStreams() {

        streamList.clear();
        streamYearMap.clear();

        firestore.collection("streams")
                .get()
                .addOnSuccessListener(query -> {

                    for (QueryDocumentSnapshot doc : query) {
                        String name = doc.getString("name");
                        String year = doc.getString("year");

                        if (name != null && year != null) {
                            String display = name + " " + year; // safer key
                            streamList.add(display);
                            streamYearMap.put(display, year);
                        }
                    }

                    if (streamList.isEmpty()) {
                        Toast.makeText(requireContext(), "No streams found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            requireContext(),
                            R.layout.spinner_item,
                            streamList
                    );
                    adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                    streamSpinner.setAdapter(adapter);

                    streamSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            String selected = streamList.get(position);
                            String year = streamYearMap.get(selected);
                            std_stream_Year.setText(year);
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {}
                    });

                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(), "Failed to load streams: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    // 💾 Save student
    private void saveStudent() {

        String name = std_Name.getText().toString().trim();
        String roll = std_Rollnumber.getText().toString().trim();
        String selected = streamSpinner.getSelectedItem().toString();
        String year = std_stream_Year.getText().toString().trim();

        if (name.isEmpty() || roll.isEmpty() || selected.isEmpty() || year.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // split "bba 2023"
        String[] parts = selected.split(" ");
        String stream = parts[0];

        String streamId = (stream + year).replaceAll("\\s+", "");

        Map<String, Object> streamData = new HashMap<>();
        streamData.put("name", stream);
        streamData.put("year", year);
        streamData.put("updatedAt", System.currentTimeMillis());

        firestore.collection("streams")
                .document(streamId)
                .set(streamData, SetOptions.merge())
                .addOnSuccessListener(unused -> {

                    Map<String, Object> student = new HashMap<>();
                    student.put("name", name);
                    student.put("rollno", roll);
                    student.put("streamName", stream);
                    student.put("year", year);
                    student.put("streamId", streamId);
                    student.put("createdAt", System.currentTimeMillis());

                    firestore.collection("streams")
                            .document(streamId)
                            .collection("students")
                            .document(roll)
                            .set(student)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(requireContext(), "Student saved successfully", Toast.LENGTH_SHORT).show();
                                clearInputs();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(requireContext(), "Student save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                            );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(), "Failed to create stream: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void clearInputs() {
        std_Name.setText("");
        std_Rollnumber.setText("");
        std_stream_Year.setText("");
        if (!streamList.isEmpty()) {
            streamSpinner.setSelection(0);
        }
    }

    // ➕ Dialog to add new stream
    private void showAddStreamDialog() {

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_stream, null);
        EditText etName = dialogView.findViewById(R.id.et_stream_name);
        EditText etYear = dialogView.findViewById(R.id.et_stream_year);

        new AlertDialog.Builder(requireContext())
                .setTitle("Add New Stream")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {

                    String name = etName.getText().toString().trim();
                    String year = etYear.getText().toString().trim();

                    if (name.isEmpty() || year.isEmpty()) {
                        Toast.makeText(requireContext(), "Please enter both fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String streamId = (name + year).replaceAll("\\s+", "");

                    HashMap<String, Object> streamData = new HashMap<>();
                    streamData.put("name", name);
                    streamData.put("year", year);
                    streamData.put("createdAt", System.currentTimeMillis());

                    firestore.collection("streams")
                            .document(streamId)
                            .set(streamData, SetOptions.merge())
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(requireContext(), "Stream added successfully", Toast.LENGTH_SHORT).show();
                                loadStreams(); // 🔄 refresh spinner
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(requireContext(), "Failed to add stream: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                            );
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void deleteStreamWithStudents(String streamId) {

        firestore.collection("streams")
                .document(streamId)
                .collection("students")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        doc.getReference().delete(); // delete each student
                    }

                    firestore.collection("streams")
                            .document(streamId)
                            .delete()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(requireContext(), "Stream and students deleted", Toast.LENGTH_SHORT).show();
                                loadStreams(); // refresh spinner
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(requireContext(), "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                            );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(), "Failed to load students", Toast.LENGTH_SHORT).show()
                );


    }

}
