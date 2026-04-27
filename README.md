# AttendanceApp - Web Application

A fully responsive web-based attendance management system converted from Android app to Flask web application.

## Features

- ✅ **User Authentication**: Secure login and registration with Firebase
- ✅ **Stream Management**: Add, view, and delete streams/classes
- ✅ **Student Management**: Add students with roll numbers and streams
- ✅ **Attendance Marking**: Mark students as Present, Absent, or Holiday
- ✅ **Calendar View**: Visual calendar with color-coded attendance
- ✅ **Statistics**: Monthly attendance statistics and pie chart visualization
- ✅ **PDF Export**: Generate attendance reports for custom date ranges
- ✅ **Search & Filter**: Real-time search and stream-based filtering
- ✅ **Responsive Design**: Works on desktop, tablet, and mobile devices

## Tech Stack

### Backend
- **Python Flask** - Web framework
- **Firebase Firestore** - NoSQL database
- **Firebase Auth** - User authentication
- **ReportLab** - PDF generation

### Frontend
- **HTML5** - Structure
- **CSS3** - Styling with custom design
- **Bootstrap 5** - Responsive UI components
- **JavaScript** - Client-side logic
- **Chart.js** - Data visualization

## Color Scheme

| Element | Color | Hex Code |
|---------|-------|----------|
| Primary (Lapis Blue) | 🔵 | #226EAC |
| Present (Green) | 🟢 | #259538 |
| Absent (Red) | 🔴 | #DC2C2C |
| Holiday (Orange) | 🟠 | #FFA500 |
| Background | ⚪ | #FBFBFB |

## Installation

### Prerequisites

- Python 3.8 or higher
- Firebase account with Firestore enabled
- pip (Python package manager)

### Step 1: Clone or Download

Navigate to the project directory:
```bash
cd AttendanceApp
```

### Step 2: Create Virtual Environment

```bash
python -m venv venv
```

### Step 3: Activate Virtual Environment

**Windows:**
```bash
venv\Scripts\activate
```

**macOS/Linux:**
```bash
source venv/bin/activate
```

### Step 4: Install Dependencies

```bash
pip install -r requirements.txt
```

### Step 5: Firebase Setup

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project or use existing one
3. Enable **Firestore Database**
4. Enable **Authentication** with Email/Password
5. Go to Project Settings → Service Accounts
6. Click "Generate new private key"
7. Save the JSON file as `serviceAccountKey.json` in the project root

### Step 6: Environment Configuration

1. Copy `.env.example` to `.env`:
   ```bash
   copy .env.example .env
   ```

2. Edit `.env` and set your secret key:
   ```
   SECRET_KEY=your-random-secret-key-here
   FIREBASE_CREDENTIALS_PATH=serviceAccountKey.json
   ```

### Step 7: Run the Application

```bash
python app.py
```

The application will start on `http://localhost:5000`

## Usage Guide

### 1. Register & Login

1. Open `http://localhost:5000` in your browser
2. Click "Register" to create a new account
3. Enter username, email, and password (min 6 characters)
4. Login with your credentials

### 2. Add Stream/Class

1. Go to "Add Student" page
2. Click "Add New Stream" button
3. Enter stream name (e.g., BCA) and year (e.g., 2023)
4. Click "Save Stream"

### 3. Add Students

1. On "Add Student" page, fill in:
   - Student Name
   - Roll Number
   - Select Stream
   - Year (auto-filled)
2. Click "Save Student"

### 4. Mark Attendance

1. Go to "Home" (Dashboard)
2. Select a date using the date picker
3. Filter by stream (optional)
4. Click on student cards to mark:
   - **1st click**: Present (Green)
   - **2nd click**: Absent (Red)
   - **3rd click**: Clear
5. Use "Mark Holiday" button to mark all as holiday
6. Click "Save Attendance"

### 5. View Attendance

1. Click "View" button on any student card
2. Navigate through months using Previous/Next buttons
3. View calendar with color-coded dates
4. Check statistics and pie chart

### 6. Export PDF Report

1. Go to "Profile" page
2. Select stream
3. Choose from month and to month
4. Click "Download PDF Report"

## Database Structure

```
Firestore Collections:
├── users/
│   └── {uid}/
│       ├── username
│       ├── email
│       └── uid
├── usernames/
│   └── {username}/ (for uniqueness check)
├── streams/
│   └── {streamId}/ (e.g., "bca2023")
│       ├── name
│       ├── year
│       └── students/
│           └── {rollNo}/
│               ├── name
│               ├── rollno
│               ├── streamName
│               ├── year
│               ├── attendance/
│               │   └── {YYYY-MM}/
│               │       └── days/
│               │           └── {DD}/
│               │               ├── status
│               │               ├── name
│               │               ├── rollno
│               │               └── date
│               └── summary/
│                   └── {YYYY-MM}/
│                       ├── present
│                       ├── absent
│                       └── percentage
```

## API Endpoints

### Authentication
- `GET /` - Redirect to dashboard or login
- `GET /login` - Login page
- `POST /login` - Login authentication
- `GET /register` - Register page
- `POST /register` - User registration
- `GET /logout` - Logout user

### Dashboard
- `GET /dashboard` - Main dashboard

### Students
- `GET /add-student-page` - Add student page
- `POST /add-student` - Add new student
- `GET /get-students` - Get all students with optional stream filter
- `DELETE /delete-student/<stream>/<rollno>` - Delete student

### Streams
- `GET /get-streams` - Get all streams
- `POST /add-stream` - Add new stream
- `DELETE /delete-stream/<stream_id>` - Delete stream

### Attendance
- `POST /mark-attendance` - Save attendance
- `GET /attendance/<stream>/<student_id>` - View attendance page
- `GET /get-attendance/<stream>/<student_id>/<month>` - Get attendance data

### Profile
- `GET /profile` - Profile page
- `POST /export-pdf` - Export PDF report

## Troubleshooting

### Firebase Connection Error
- Ensure `serviceAccountKey.json` is in the project root
- Check Firebase project has Firestore enabled
- Verify service account has proper permissions

### Port Already in Use
Change the port in `app.py`:
```python
app.run(debug=True, host='0.0.0.0', port=5001)
```

### Module Not Found Error
Ensure virtual environment is activated and dependencies are installed:
```bash
pip install -r requirements.txt
```

## Screenshots

(Add screenshots of your application here)

## License

This project is open-source and available for educational purposes.

## Credits

Converted from Android AttendanceApp to Web Application using Flask, Firebase, and modern web technologies.

## Support

For issues and questions, please create an issue in the repository.

---

**Made with ❤️ using Flask and Firebase**
