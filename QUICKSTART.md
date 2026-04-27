# AttendanceApp - Quick Start Guide

## 🚀 Get Started in 5 Minutes

### Step 1: Install Dependencies
```bash
cd c:/androidstudioprojects/AttendanceApp
python -m venv venv
venv\Scripts\activate
pip install -r requirements.txt
```

### Step 2: Setup Firebase

**Important:** This app uses **Firebase Web SDK** for client-side authentication and **Firebase Admin SDK** for server-side database operations.

1. Go to https://console.firebase.google.com/
2. Your project is already configured: **attendanceapp-13c18**
3. Enable **Firestore Database** (if not already):
   - Go to Firestore Database → Create Database
   - Start in test mode for development
4. Enable **Authentication** → Email/Password (if not already):
   - Go to Authentication → Sign-in method
   - Enable Email/Password provider
5. Download Service Account Key:
   - Go to **Project Settings** → **Service Accounts**
   - Click **"Generate new private key"**
   - Save as `serviceAccountKey.json` in project root

**Note:** The Firebase Web SDK configuration is already embedded in the code with your credentials:
- API Key: AIzaSyCsOe6Txt64ZolZmhCHyX-YgKfZDIsKdDk
- Project ID: attendanceapp-13c18

### Step 3: Configure Environment

```bash
copy .env.example .env
```

Edit `.env` file:
```
SECRET_KEY=change-this-to-random-secret-key
FIREBASE_CREDENTIALS_PATH=serviceAccountKey.json
```

### Step 4: Run the Application

```bash
python app.py
```

### Step 5: Open in Browser

Navigate to: **http://localhost:5000**

---

## 📁 Project Structure

```
AttendanceApp/
├── app.py                       # Main Flask application
├── firebase_config.py           # Firebase Admin SDK config
├── requirements.txt             # Python dependencies
├── .env                         # Environment variables
├── serviceAccountKey.json       # Firebase Admin credentials
│
├── templates/                   # HTML templates
│   ├── base.html               # Base template
│   ├── login.html              # Login (uses Web SDK)
│   ├── register.html           # Register (uses Web SDK)
│   ├── dashboard.html          # Main dashboard
│   ├── add_student.html        # Add student page
│   ├── attendance.html         # Attendance view
│   └── profile.html            # Profile & export
│
└── static/                      # Static files
    ├── css/
    │   └── style.css           # Custom styles
    └── js/
        ├── script.js           # JavaScript utilities
        └── firebase-config.js  # Firebase Web SDK config
```

---

## 🔐 Authentication Flow

**Client-Side (Firebase Web SDK):**
1. User enters credentials on login/register page
2. Firebase Web SDK authenticates user
3. Gets Firebase ID token
4. Sends token to Flask backend

**Server-Side (Firebase Admin SDK):**
1. Flask receives ID token
2. Verifies token using Firebase Admin SDK
3. Creates session for user
4. Grants access to protected routes

This is a **secure, production-ready** authentication pattern!

---

## 🎯 Quick Feature Guide

### Register & Login
1. Open http://localhost:5000
2. Click "Register"
3. Enter username, email, password (min 6 chars)
4. Firebase Web SDK creates account automatically
5. Redirected to login
6. Login with credentials

### Add Stream (Class)
1. Go to "Add Student" page
2. Click "Add New Stream"
3. Enter name (e.g., BCA) and year (e.g., 2023)
4. Save

### Add Students
1. Fill student name and roll number
2. Select stream
3. Click "Save Student"

### Mark Attendance
1. Select date
2. Click cards: Green (Present) → Red (Absent) → Neutral
3. Or click "Mark Holiday" for all students
4. Click "Save Attendance"

### View Attendance
1. Click "View" on any student card
2. Navigate months with Previous/Next
3. See colored calendar and statistics

### Export PDF
1. Go to Profile
2. Select stream and date range
3. Click "Download PDF Report"

---

## 🎨 Color Scheme

- **Primary (Blue)**: #226EAC
- **Present (Green)**: #259538
- **Absent (Red)**: #DC2C2C
- **Holiday (Orange)**: #FFA500

---

## ⚠️ Troubleshooting

### "Firebase credentials not found"
→ Download serviceAccountKey.json from Firebase Console
→ Place in project root directory

### "Port 5000 already in use"
→ Change port in app.py: `app.run(debug=True, port=5001)`

### "Module not found"
→ Activate venv: `venv\Scripts\activate`
→ Install: `pip install -r requirements.txt`

### "Invalid API key" or "Unauthorized domain"
→ Check Firebase Console → Project Settings
→ Add localhost to authorized domains

---

## 🔥 Firebase Configuration

**Your Firebase Project Details:**
- Project ID: `attendanceapp-13c18`
- Auth Domain: `attendanceapp-13c18.firebaseapp.com`
- Storage Bucket: `attendanceapp-13c18.firebasestorage.app`

**Web SDK:** Configured in `static/js/firebase-config.js`  
**Admin SDK:** Configured in `firebase_config.py` (needs serviceAccountKey.json)

---

## 📚 Full Documentation

See [README.md](file:///c:/androidstudioprojects/AttendanceApp/README.md) for complete documentation.

---

**Happy Attendance Tracking! 📊✅**
