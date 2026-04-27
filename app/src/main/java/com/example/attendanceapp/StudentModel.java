    package com.example.attendanceapp;

    import com.google.firebase.firestore.Exclude;

    public class StudentModel {
        private String name;
        private String rollno;
        private String stream;

        private Boolean isPresent;
        private boolean selected;
        private double attendancePercentage;

        // 🔑 Firestore document IDs
        private String docId;
        private String streamId;

        // No-arg constructor required for Firestore
        public StudentModel() { }

        public StudentModel(String name, String rollno, String stream) {
            setName(name);
            setRollno(rollno);
            setStream(stream);
            this.isPresent = false;
            this.selected = false;
        }

        // --- Getters & setters (null-safe, trimmed) ---
        public String getName() { return name == null ? "" : name; }
        public void setName(String name) { this.name = (name == null) ? "" : name.trim(); }

        public String getRollno() { return rollno == null ? "" : rollno; }
        public void setRollno(String rollno) { this.rollno = (rollno == null) ? "" : rollno.trim(); }

        public String getStream() { return stream == null ? "" : stream; }
        public void setStream(String stream) { this.stream = (stream == null) ? "" : stream.trim(); }

        public Boolean isPresent() { return isPresent; }
        public void setPresent(boolean present) { isPresent = present; }

        public boolean isSelected() { return selected; }
        public void setSelected(boolean selected) { this.selected = selected; }

        public double getAttendancePercentage() { return attendancePercentage; }
        public void setAttendancePercentage(double attendancePercentage) { this.attendancePercentage = attendancePercentage; }

        public String getDocId() { return docId == null ? "" : docId; }
        public void setDocId(String docId) { this.docId = (docId == null) ? "" : docId.trim(); }

        public String getStreamId() { return streamId == null ? "" : streamId; }
        public void setStreamId(String streamId) { this.streamId = (streamId == null) ? "" : streamId.trim(); }

        // --- Helper: unique key (used only in app logic) ---
        @Exclude
        public String getCanonicalId() {
            if (getDocId().length() > 0) return getDocId();
            if (getRollno().length() > 0) return getRollno();
            return getName();
        }

        @Override
        public String toString() {
            return "StudentModel{" +
                    "docId='" + getDocId() + '\'' +
                    ", name='" + getName() + '\'' +
                    ", rollno='" + getRollno() + '\'' +
                    ", stream='" + getStream() + '\'' +
                    ", present=" + isPresent +
                    '}';
        }
    }
