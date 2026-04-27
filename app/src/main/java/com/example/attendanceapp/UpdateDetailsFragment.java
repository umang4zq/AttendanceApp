package com.example.attendanceapp;

import android.widget.Button;
import android.widget.EditText;

import androidx.fragment.app.Fragment;

public class UpdateDetailsFragment extends Fragment {
    private EditText editName, editRollno, editStream;
    private Button updateBtn;

    // arguments we receive from HomeFragment
    private String docId, streamId;
    private String originalName, originalRollno;

//    @Nullable
//    @Override
//    public View onCreateView(@NonNull LayoutInflater inflater,
//                             @Nullable ViewGroup container,
//                             @Nullable Bundle savedInstanceState) {
//        View view = inflater.inflate(R.layout.fragment_update_details, container, false);
//
//        editName   = view.findViewById(R.id.std_name_upd);
//        editRollno = view.findViewById(R.id.std_rollno_upd);
//        editStream = view.findViewById(R.id.std_stream_upd);
//        updateBtn  = view.findViewById(R.id.update_btn);
//
//        // ✅ Get args from HomeFragment
//        if (getArguments() != null) {
//            docId        = getArguments().getString("docId");
//            streamId     = getArguments().getString("streamId");
//            originalName = getArguments().getString("studentName", "");
//            originalRollno = getArguments().getString("studentRollno", "");
//
//            Log.d("UpdateFragment", "Args → docId:" + docId +
//                    " | Stream:" + streamId +
//                    " | Name:" + originalName +
//                    " | Rollno:" + originalRollno);
//
//            editName.setText(originalName);
//            editRollno.setText(originalRollno);
//            editStream.setText(streamId);  // stream name is editable
//        }
//
//        updateBtn.setOnClickListener(v -> updateStudentDetails());
//        return view;
//    }

//    private void updateStudentDetails() {
//        String updatedName   = editName.getText().toString().trim();
//        String updatedRollno = editRollno.getText().toString().trim();
//        String updatedStream = editStream.getText().toString().trim();
//
//        if (updatedName.isEmpty() || updatedRollno.isEmpty() || updatedStream.isEmpty()) {
//            Toast.makeText(getContext(), "❌ All fields are required", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        FirebaseFirestore db = FirebaseFirestore.getInstance();
//
//        // Prepare updated data
//        Map<String, Object> updatedData = new HashMap<>();
//        updatedData.put("name", updatedName);
//        updatedData.put("rollno", updatedRollno);
//        updatedData.put("stream", updatedStream);
//        updatedData.put("addedBy", "manual");
//
//        // CASE 1: Stream changed → move document
//        if (!updatedStream.equals(streamId)) {
//            DocumentReference oldDoc = db.collection("streams")
//                    .document(streamId)
//                    .collection("students")
//                    .document(docId);
//
//            DocumentReference newDoc = db.collection("streams")
//                    .document(updatedStream)
//                    .collection("students")
//                    .document(); // ✅ generate new id
//
//            db.runTransaction(transaction -> {
//                transaction.delete(oldDoc);
//                transaction.set(newDoc, updatedData);
//                return null;
//            }).addOnSuccessListener(ignored -> {
//                if (isAdded()) {
//                    Toast.makeText(getContext(), "Student moved successfully ✅", Toast.LENGTH_SHORT).show();
//                    requireActivity().getSupportFragmentManager().popBackStack();
//                }
//            }).addOnFailureListener(e -> {
//                if (isAdded()) {
//                    Toast.makeText(getContext(), "Move failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                }
//                Log.e("UpdateFragment", "Transaction failed", e);
//            });
//
//        } else {
//            // CASE 2: Only name/rollno updated → update in place
//            db.collection("streams")
//                    .document(streamId)
//                    .collection("students")
//                    .document(docId)  // ✅ use real docId, not rollno
//                    .update(updatedData)
//                    .addOnSuccessListener(ignored -> {
//                        if (isAdded()) {
//                            Toast.makeText(getContext(), "Updated successfully ✅", Toast.LENGTH_SHORT).show();
//                            requireActivity().getSupportFragmentManager().popBackStack();
//                        }
//                    })
//                    .addOnFailureListener(e -> {
//                        if (isAdded()) {
//                            Toast.makeText(getContext(), "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                        }
//                        Log.e("UpdateFragment", "Update failed", e);
//                    });
//        }
//    }
}
