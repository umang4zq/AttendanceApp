package com.example.attendanceapp;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class HomeFragment extends Fragment {

    private RecyclerView rec_List;
    private Button saveBtn ;
    private FloatingActionButton mainFab,addnewBtn,holidayBtn;
//    FloatingActionButton pdfBtn;
    LinearLayout  addLayout,holidayLayout;
//    LinearLayout pdfLayout;
    boolean isMenuOpen = false;
    private TextView selectedDate;
    private Calendar calendar;
    private Adapter adapter;
    private EditText searchEditText;
//    private TextView pdfTextView;
    private Spinner spinnerStream;
    SwipeRefreshLayout swipeRefreshLayout;

    private static final int PICK_PDF_REQUEST = 1;
    private FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    private static final long MENU_CLOSE_DELAY_MS = 220;

    private ArrayList<StudentModel> std_List = new ArrayList<>();
    private ArrayList<StudentModel> filteredList = new ArrayList<>();

    public HomeFragment() {
        // Required empty public constructor
    }

    @SuppressLint("MissingInflatedId")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        calendar = Calendar.getInstance();

        rec_List = view.findViewById(R.id.rec_list);
        saveBtn = view.findViewById(R.id.btn_save);
        addnewBtn = view.findViewById(R.id.add_btn);
//        pdfBtn = view.findViewById(R.id.btn_pdf);
        selectedDate = view.findViewById(R.id.selectedDate);
        searchEditText = view.findViewById(R.id.searchEditText);
//        pdfTextView = view.findViewById(R.id.pdf_text_view);
        spinnerStream = view.findViewById(R.id.spinner_stream_main);
        LinearLayout datePickerLayout = view.findViewById(R.id.datePickerLayout);
        mainFab =view.findViewById(R.id.main_fab);
//        pdfLayout = view.findViewById(R.id.pdf_layout);
        addLayout = view.findViewById(R.id.add_layout);
        holidayLayout=view.findViewById(R.id.holiday_layout);
        holidayBtn=view.findViewById(R.id.btn_holiday);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefresh);

        swipeRefreshLayout.setOnRefreshListener(() -> {
            loadStreamSpinner();
        });


        swipeRefreshLayout.setOnRefreshListener(() -> {
            loadStreamSpinner();
            new Handler().postDelayed(
                    () -> swipeRefreshLayout.setRefreshing(false),
                    500
            );
        });
        swipeRefreshLayout.setColorSchemeResources(R.color.lapis, R.color.lapis);
        loadStreamSpinner();
        updateDateDisplay();
        rec_List.setLayoutManager(new LinearLayoutManager(requireContext()));

        addnewBtn.setOnClickListener(v -> navigateTo(new AddnewFragment()));
        saveBtn.setOnClickListener(v -> saveAttendance());
        datePickerLayout.setOnClickListener(v -> openDatePicker());
//        pdfBtn.setOnClickListener(v -> openFilePicker());

        searchEditText.addTextChangedListener(new TextWatcher() {
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterStudents(s.toString());
            }

            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void afterTextChanged(Editable s) {}
        });

        mainFab.setOnClickListener(v -> toggleMenu());

//        pdfBtn.setOnClickListener(v -> {
//            closeMenu();
//            pdfBtn.postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    openFilePicker();
//                }
//            }, MENU_CLOSE_DELAY_MS);
//        });

        addnewBtn.setOnClickListener(v -> {
            closeMenu();
            addnewBtn.postDelayed(new Runnable() {
                @Override
                public void run() {
                    navigateTo(new AddnewFragment());
                }
            }, MENU_CLOSE_DELAY_MS);
        });

        holidayBtn.setOnClickListener(v -> {
            closeMenu();

            // Delay for menu close animation
            holidayBtn.postDelayed(() -> {
                // Mark all students as holiday locally
                for (StudentModel student : std_List) {
                    student.setSelected(true);  // only local change
                }

                // Refresh the RecyclerView so the cards turn yellow
                adapter.notifyDataSetChanged();

                // Do NOT call markHolidayForAllStudents() here
                // Firestore will be updated only when saveAttendance() is clicked
                markHolidayForAllStudents();

            }, MENU_CLOSE_DELAY_MS);
        });


        fetchAllStudents();
        return view;
    }
    private void toggleMenu() {
        if (isMenuOpen) {
            closeMenu();
        } else {
            openMenu();
        }
    }

    private void openMenu() {

        addLayout.setVisibility(View.VISIBLE);
        holidayLayout.setVisibility(View.VISIBLE);

        float startOffset = getResources().getDimension(com.intuit.sdp.R.dimen._56sdp);

        addLayout.setAlpha(0f);
        holidayLayout.setAlpha(0f);

        addLayout.setTranslationY(startOffset);
        holidayLayout.setTranslationY(startOffset);

        addLayout.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180)
                .setStartDelay(120)
                .start();

        holidayLayout.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(190)
                .setStartDelay(10)
                .start();

        mainFab.animate().rotation(45f).setDuration(200).start();
        isMenuOpen = true;
    }

    private void closeMenu() {

        float endOffset = getResources().getDimension(com.intuit.sdp.R.dimen._56sdp);

        holidayLayout.animate()
                .alpha(0f)
                .translationY(endOffset)
                .setDuration(160)
                .withEndAction(() -> holidayLayout.setVisibility(View.GONE))
                .start();

        addLayout.animate()
                .alpha(0f)
                .translationY(endOffset)
                .setDuration(160)
                .setStartDelay(120)
                .withEndAction(() -> addLayout.setVisibility(View.GONE))
                .start();

        mainFab.animate().rotation(0f).setDuration(200).start();
        isMenuOpen = false;
    }




    private void navigateTo(Fragment fragment) {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fream_full, fragment)
                .addToBackStack(null)
                .commit();
    }


    private void openDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(requireContext(),
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateDisplay();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void updateDateDisplay() {
        selectedDate.setText(new SimpleDateFormat("dd-MMM-yy", Locale.ENGLISH).format(calendar.getTime()));
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/pdf");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, PICK_PDF_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_PDF_REQUEST && resultCode == requireActivity().RESULT_OK && data != null) {
            extractTextFromPdf(data.getData());
        }
    }

    private void extractTextFromPdf(Uri uri) {
        PDDocument document = null;
        try {
            com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(requireContext());
            InputStream inputStream = requireActivity().getContentResolver().openInputStream(uri);
            if (inputStream == null) throw new Exception("Unable to open PDF");

            document = PDDocument.load(inputStream);
            String text = new PDFTextStripper().getText(document);
//            pdfTextView.setText(text);

            String[] lines = text.split("\\r?\\n");
            for (String line : lines) {
                if (!line.matches(".*\\d+.*")) continue;
                String[] parts = line.split("\\s+");
                if (parts.length < 3) continue;

                String rollNo = parts[parts.length - 1];
                String stream = parts[parts.length - 2];
                StringBuilder nameBuilder = new StringBuilder();
                for (int i = 0; i < parts.length - 2; i++) {
                    nameBuilder.append(parts[i]).append(i < parts.length - 3 ? " " : "");
                }
                String name = nameBuilder.toString().trim();

                // store directly into Firestore instead of local DB
                addStudentToFirestore(stream, name, rollNo);
            }
            // refresh view after import
            fetchAllStudents();
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            try {
                if (document != null) document.close();
            } catch (Exception ignored) {}
        }
    }

    private void addStudentToFirestore(String stream, String name, String rollNo) {
        Map<String, Object> studentMap = new HashMap<>();
        studentMap.put("name", name);
        studentMap.put("rollno", rollNo);
        studentMap.put("stream", stream);

        String docId = (rollNo != null && !rollNo.trim().isEmpty()) ? rollNo.trim() : name.trim();

        firestore.collection("streams")
                .document(stream)
                .collection("students")
                .document(docId) // use rollNo as doc id
                .set(studentMap)
                .addOnSuccessListener(unused -> Toast.makeText(requireContext(), "Student added: " + name, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(requireContext(), "Add failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    // fetch all students across streams and set adapter
    private void fetchAllStudents() {
        std_List = new ArrayList<>();

        firestore.collection("streams")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<DocumentSnapshot> streamDocs = querySnapshot.getDocuments();
                    if (streamDocs.isEmpty()) {
                        filteredList = new ArrayList<>();
                        adapter = new Adapter(filteredList);
                        rec_List.setAdapter(adapter);
                        return;
                    }

                    // ✅ Use docId as dedupe key
                    Map<String, StudentModel> studentMap = new HashMap<>();
                    AtomicInteger completed = new AtomicInteger(0);

                    for (DocumentSnapshot streamDoc : streamDocs) {
                        String streamId = streamDoc.getId();

                        firestore.collection("streams")
                                .document(streamId)
                                .collection("students")
                                .get()
                                .addOnSuccessListener(studentSnapshots -> {
                                    for (DocumentSnapshot sdoc : studentSnapshots) {
                                        StudentModel s = sdoc.toObject(StudentModel.class);
                                        if (s != null) {
                                            s.setStreamId(streamId);          // 🔑 FIXED
                                            s.setStream(streamId);            // keep UI display
                                            s.setDocId(sdoc.getId());         // Firestore doc id
                                            studentMap.put(s.getDocId(), s);  // ✅ dedupe by docId
                                        }
                                    }

                                    if (completed.incrementAndGet() == streamDocs.size()) {
                                        // ✅ all streams processed
                                        std_List = new ArrayList<>(studentMap.values());
                                        filteredList = new ArrayList<>(std_List);
                                        adapter = new Adapter(filteredList);
                                        rec_List.setAdapter(adapter);
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    if (completed.incrementAndGet() == streamDocs.size()) {
                                        std_List = new ArrayList<>(studentMap.values());
                                        filteredList = new ArrayList<>(std_List);
                                        adapter = new Adapter(filteredList);
                                        rec_List.setAdapter(adapter);
                                    }
                                });
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(),
                                "Failed to load students: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }

    private void filterStudents(String query) {
        if (std_List == null) return;
        filteredList = (ArrayList<StudentModel>) std_List.stream()
                .filter(s -> s.getName().toLowerCase().contains(query.toLowerCase())
                        || s.getRollno().toLowerCase().contains(query.toLowerCase())
                        || s.getStream().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
        adapter = new Adapter(filteredList);
        rec_List.setAdapter(adapter);
    }

    private void markHolidayForAllStudents() {
        String monthKey = new SimpleDateFormat("yyyy-MM", Locale.getDefault())
                .format(calendar.getTime());
        String dayKey   = new SimpleDateFormat("dd", Locale.getDefault())
                .format(calendar.getTime());

        // If a specific stream is selected, operate on filteredList
        List<StudentModel> targetList;
        String sel = (spinnerStream != null && spinnerStream.getSelectedItem() != null)
                ? spinnerStream.getSelectedItem().toString()
                : "All";
        if (!"All".equalsIgnoreCase(sel)) {
            if (filteredList == null || filteredList.isEmpty()) {
                Toast.makeText(requireContext(), "No students visible to mark as Holiday.", Toast.LENGTH_SHORT).show();
                return;
            }
            targetList = new ArrayList<>(filteredList);
        } else {
            if (std_List == null || std_List.isEmpty()) {
                Toast.makeText(requireContext(), "No students to mark as Holiday.", Toast.LENGTH_SHORT).show();
                return;
            }
            targetList = new ArrayList<>(std_List);
        }

        for (StudentModel student : targetList) {
            // Set locally to update UI (if this is the visible list, adapter update will reflect)
            student.setSelected(true);
            // build data and write
            Map<String, Object> m = new HashMap<>();
            m.put("status",  "Holiday");
            m.put("name",    student.getName() == null ? "" : student.getName());
            m.put("rollno",  student.getRollno() == null ? "" : student.getRollno());
            m.put("date",    new SimpleDateFormat("dd-yyyy-MM", Locale.getDefault())
                    .format(calendar.getTime()));

            String streamToWrite = student.getStream();
            if (streamToWrite == null || streamToWrite.trim().isEmpty()) streamToWrite = student.getStreamId();
            if (streamToWrite == null || streamToWrite.trim().isEmpty()) continue;

            writeDay(streamToWrite.trim(), monthKey, dayKey, m, student.getRollno());
        }

        // Refresh visible adapter to show yellow cards
        if (adapter != null) adapter.notifyDataSetChanged();

        Toast.makeText(requireContext(),
                "Marked as Holiday for selected students!",
                Toast.LENGTH_SHORT).show();
    }


    class Adapter extends RecyclerView.Adapter<Adapter.Holder> {
        private final ArrayList<StudentModel> studentList;

        public Adapter(ArrayList<StudentModel> studentList) {
            this.studentList = studentList;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.raw_std_card, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            StudentModel model = studentList.get(position);

            holder.studentName.setText(model.getName());
            holder.studentRollnumber.setText(model.getRollno());
            holder.studentStream.setText(model.getStream());

            // ✅ Initial background based on state
            if (model.isSelected()) {
                // Holiday → Yellow
                holder.cardBtn.setBackgroundColor(
                        ContextCompat.getColor(holder.itemView.getContext(), R.color.yellow));
            } else {
                Boolean present = model.isPresent(); // may be null
                if (present == null) {
                    holder.cardBtn.setBackgroundColor(
                            ContextCompat.getColor(holder.itemView.getContext(), R.color.white)); // neutral
                } else if (present) {
                    holder.cardBtn.setBackgroundColor(
                            ContextCompat.getColor(holder.itemView.getContext(), R.color.green)); // present
                } else {
                    holder.cardBtn.setBackgroundColor(
                            ContextCompat.getColor(holder.itemView.getContext(), R.color.red)); // absent
                }
            }

            // ✅ Toggle present/absent if not holiday
            holder.cardBtn.setOnClickListener(v -> {
                if (!model.isSelected()) {
                    Boolean present = model.isPresent();
                    if (present == null) present = false; // default first click = absent → toggle
                    model.setPresent(!present);

                    int color = model.isPresent() ? R.color.green : R.color.red;
                    holder.cardBtn.setBackgroundColor(
                            ContextCompat.getColor(holder.itemView.getContext(), color));
                }
            });

            // ✅ Attendance button
            holder.attendanceBtn.setOnClickListener(v -> {
                String stream = model.getStream();
                if (stream == null) stream = "";

                String studentId = (model.getRollno() != null && !model.getRollno().trim().isEmpty())
                        ? model.getRollno().trim()
                        : (model.getName() != null ? model.getName().trim() : "");

                if (stream.trim().isEmpty() && spinnerStream != null && spinnerStream.getSelectedItem() != null) {
                    stream = spinnerStream.getSelectedItem().toString();
                }

                if (stream.trim().isEmpty() || studentId.trim().isEmpty()) {
                    Toast.makeText(holder.itemView.getContext(),
                            "Missing stream or student id — cannot open attendance.", Toast.LENGTH_SHORT).show();
                    Log.e("HomeFragment", "Missing stream/student for attendance. stream='" + stream + "' student='" + studentId + "'");
                    return;
                }

                navigateTo(AttendanceFragment.newInstance(stream.trim(), studentId.trim()));
            });

            // ✅ Edit button
//            holder.editBtn.setOnClickListener(v -> {
//                Bundle b = new Bundle();
//                b.putString("docId", model.getDocId());
//                b.putString("streamId", model.getStream());
//                b.putString("studentName", model.getName());
//                b.putString("studentRollno", model.getRollno());
//                UpdateDetailsFragment frag = new UpdateDetailsFragment();
//                frag.setArguments(b);
//                navigateTo(frag);
//            });

            // ✅ Delete button
            holder.deleteBtn.setOnClickListener(v -> {

                int pos = holder.getAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;

                StudentModel m = studentList.get(pos);

                String streamId = m.getStreamId();      // e.g. "bca2023"
                String rollNo   = m.getRollno();        // e.g. "16"

                if (streamId.isEmpty() || rollNo.isEmpty()) {
                    Toast.makeText(v.getContext(), "Missing streamId or roll number", Toast.LENGTH_SHORT).show();
                    return;
                }

                FirebaseFirestore.getInstance()
                        .collection("streams")
                        .document(streamId)
                        .collection("students")
                        .document(rollNo)   // 🔑 roll number as doc id
                        .delete()
                        .addOnSuccessListener(unused -> {

                            int currentPos = holder.getAdapterPosition();
                            if (currentPos != RecyclerView.NO_POSITION) {
                                studentList.remove(currentPos);
                                notifyItemRemoved(currentPos);
                            }

                            Toast.makeText(v.getContext(), "Student deleted", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(v.getContext(), "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
            });
        }

        @Override
        public int getItemCount() {
            return studentList.size();
        }

        class Holder extends RecyclerView.ViewHolder {
            TextView studentName, studentRollnumber, studentStream, deleteBtn;
//            TextView editBtn;
            Button attendanceBtn;
            RelativeLayout cardBtn;

            public Holder(@NonNull View itemView) {
                super(itemView);
                studentName = itemView.findViewById(R.id.std_name);
                studentRollnumber = itemView.findViewById(R.id.std_rollnumber);
                studentStream = itemView.findViewById(R.id.std_stream);
                attendanceBtn = itemView.findViewById(R.id.attendance_btn);
//                editBtn = itemView.findViewById(R.id.edit_btn);
                deleteBtn = itemView.findViewById(R.id.delete_btn);
                cardBtn = itemView.findViewById(R.id.card);
            }
        }

    }

    // 1) Load spinner from Firestore “streams” collection (not your local DB)
    private void loadStreamSpinner() {
        final List<String> streams = new ArrayList<>();
        streams.add("All");

        FirebaseFirestore.getInstance()
                .collection("streams")
                .get() // ✅ correct method to retrieve documents
                .addOnSuccessListener(querySnapshot -> {
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        String streamId = doc.getId();
                        if (streamId != null && !streamId.trim().isEmpty()) {
                            streams.add(streamId.trim());
                        }
                    }

                    if (!isAdded() || getContext() == null) return;

                    ArrayAdapter<String> spinAdapter = new ArrayAdapter<>(
                            requireContext(),
                            R.layout.spinner_item,streams
                    );

                    spinAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                    spinnerStream.setAdapter(spinAdapter);

                    spinnerStream.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                            String sel = streams.get(pos);
                            if ("All".equalsIgnoreCase(sel)) {
                                fetchAllStudents(); // Load from Firestore now
                            } else {
                                fetchStudentsByStream(sel); // Load from Firestore
                            }
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {
                            fetchAllStudents();
                        }
                    });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(),
                                "Failed to load streams: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }

    // 2) In‑place filter on your existing list (no new adapter each time)
    private void filterByStream(String stream) {
        if (std_List == null) return;

        filteredList.clear();
        if ("All".equalsIgnoreCase(stream)) {
            filteredList.addAll(std_List);
        } else {
            for (StudentModel s : std_List) {
                if (stream.equalsIgnoreCase(s.getStream())) {
                    filteredList.add(s);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }


    private void saveAttendance() {
        String monthKey = new SimpleDateFormat("yyyy-MM", Locale.getDefault())
                .format(calendar.getTime());
        String dayKey   = new SimpleDateFormat("dd",      Locale.getDefault())
                .format(calendar.getTime());

        // choose which list to save: if spinner selected specific stream -> use filteredList
        List<StudentModel> toSave;
        try {
            String sel = (spinnerStream != null && spinnerStream.getSelectedItem() != null)
                    ? spinnerStream.getSelectedItem().toString()
                    : "All";
            if (!"All".equalsIgnoreCase(sel)) {
                // when a specific stream is selected, save only visible students
                if (filteredList == null || filteredList.isEmpty()) {
                    Toast.makeText(requireContext(), "No students visible to save for this stream.", Toast.LENGTH_SHORT).show();
                    return;
                }
                toSave = new ArrayList<>(filteredList);
            } else {
                if (std_List == null || std_List.isEmpty()) {
                    Toast.makeText(requireContext(), "No students to save.", Toast.LENGTH_SHORT).show();
                    return;
                }
                toSave = new ArrayList<>(std_List);
            }
        } catch (Exception e) {
            // fallback: save from std_List
            toSave = (std_List == null) ? new ArrayList<>() : new ArrayList<>(std_List);
        }

        if (toSave.isEmpty()) {
            Toast.makeText(requireContext(), "No students to save.", Toast.LENGTH_SHORT).show();
            return;
        }

        for (StudentModel student : toSave) {
            boolean isSelected = student.isSelected();

            Boolean presentObj = student.isPresent();   // this returns Boolean
            boolean isPresent = (presentObj != null && presentObj);


            String status;
            if (isSelected) {
                status = "Holiday";
            } else if (isPresent) {
                status = "Present";
            } else {
                status = "Absent";
            }

            Map<String, Object> m = new HashMap<>();
            m.put("status", status);
            m.put("name", student.getName() == null ? "" : student.getName());
            m.put("rollno", student.getRollno() == null ? "" : student.getRollno());
            m.put("date", new SimpleDateFormat("dd-yyyy-MM", Locale.getDefault()).format(calendar.getTime()));

            // Defensive: ensure stream is present; otherwise try student.getStreamId()
            String streamToWrite = student.getStream();
            if (streamToWrite == null || streamToWrite.trim().isEmpty()) {
                streamToWrite = student.getStreamId(); // fallback
            }

            if (streamToWrite == null || streamToWrite.trim().isEmpty()) {
                Log.e("HomeFragment", "Skipping save: missing stream for student " + student.getDocId());
                continue;
            }

            writeDay(streamToWrite.trim(), monthKey, dayKey, m, student.getRollno());
        }

        Toast.makeText(requireContext(),
                "Attendance saved & synced!",
                Toast.LENGTH_SHORT).show();
        boolean anyMarked = false;
        for (StudentModel s : toSave) {
            if (s.isSelected() || (s.isPresent() != null)) {
                anyMarked = true;
                break;
            }
        }

        if (!anyMarked) {
            Toast.makeText(requireContext(), "No attendance selected", Toast.LENGTH_SHORT).show();
            return;
        }

    }

    private void writeDay(String streamId, String month, String day, Map<String,Object> data, String rollNo) {
        String studentDocId = (rollNo != null) ? rollNo.trim() : data.get("name").toString().trim();
        firestore.collection("streams")
                .document(streamId)
                .collection("students")
                .document(studentDocId) // now using rollno as doc id
                .collection("attendance")
                .document(month)
                .collection("days")
                .document(day)
                .set(data)
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(),
                                "Sync failed for " + data.get("rollno") + ": " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }
    // Fetch students only from one stream in Firestore and update your RecyclerView
    private void fetchStudentsByStream(String streamId) {
        FirebaseFirestore.getInstance()
                .collection("streams")
                .document(streamId)
                .collection("students")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!isAdded() || getContext() == null) return;

                    filteredList.clear();
                    List<DocumentSnapshot> docs = queryDocumentSnapshots.getDocuments();

                    if (docs.isEmpty()) {
                        Toast.makeText(requireContext(), "No students found in this stream.", Toast.LENGTH_SHORT).show();
                        adapter.notifyDataSetChanged();
                        return;
                    }

                    java.util.concurrent.atomic.AtomicInteger completed = new java.util.concurrent.atomic.AtomicInteger(0);

                    for (DocumentSnapshot doc : docs) {
                        StudentModel student = doc.toObject(StudentModel.class);
                        if (student == null) {
                            if (completed.incrementAndGet() == docs.size()) {
                                if (filteredList.isEmpty()) {
                                    Toast.makeText(requireContext(), "No students found in this stream.", Toast.LENGTH_SHORT).show();
                                }
                            }
                            continue;
                        }

                        // ✅ set Firestore document id + streamId
                        student.setDocId(doc.getId());
                        student.setStreamId(streamId);
                        student.setStream(streamId);


                        FirebaseFirestore.getInstance()
                                .collection("streams")
                                .document(streamId)
                                .collection("students")
                                .document(doc.getId())
                                .collection("attendance")
                                .get()
                                .addOnSuccessListener(attendanceSnapshots -> {
                                    int total = attendanceSnapshots.size();
                                    int present = 0;

                                    for (DocumentSnapshot att : attendanceSnapshots) {
                                        String status = att.getString("status");
                                        if ("present".equalsIgnoreCase(status)) {
                                            present++;
                                        }
                                    }

                                    double percent = total == 0 ? 0 : (present * 100.0 / total);
                                    student.setAttendancePercentage(percent);

                                    filteredList.add(student);
                                    adapter.notifyDataSetChanged();
                                })
                                .addOnCompleteListener(task -> {
                                    if (completed.incrementAndGet() == docs.size()) {
                                        if (filteredList.isEmpty()) {
                                            Toast.makeText(requireContext(), "No students found in this stream.", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                });
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(), "Error loading students: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }


}
