from flask import Flask, render_template, request, redirect, url_for, session, jsonify, send_file
from firebase_config import initialize_firebase, get_db, create_user, get_user_by_email
from firebase_admin import auth
from datetime import datetime
from reportlab.lib.pagesizes import letter, A4
from reportlab.lib import colors
from reportlab.lib.units import inch
from reportlab.platypus import SimpleDocTemplate, Table, TableStyle, Paragraph, Spacer
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.enums import TA_CENTER
import io
import os
from dotenv import load_dotenv

# Load environment variables
load_dotenv()

app = Flask(__name__)
app.secret_key = os.getenv('SECRET_KEY', 'your-secret-key-change-this-in-production')

# Initialize Firebase
try:
    db = initialize_firebase()
except Exception as e:
    print(f"Error initializing Firebase: {e}")
    db = None

# ==================== AUTHENTICATION ROUTES ====================

@app.route('/')
def index():
    """Redirect to dashboard if logged in, otherwise to login"""
    if 'user_id' in session:
        return redirect(url_for('dashboard'))
    return redirect(url_for('login'))

@app.route('/login', methods=['GET', 'POST'])
def login():
    """Login page - handles Firebase ID token verification"""
    if request.method == 'POST':
        try:
            data = request.json
            id_token = data.get('idToken')
            username = data.get('username')
            email = data.get('email')
            
            if not id_token:
                return jsonify({'success': False, 'error': 'No token provided'})
            
            # Verify Firebase ID token
            decoded_token = auth.verify_id_token(id_token)
            uid = decoded_token['uid']
            
            # Store session data
            session['user_id'] = uid
            session['username'] = username
            session['email'] = email
            
            return jsonify({'success': True})
            
        except Exception as e:
            return jsonify({'success': False, 'error': str(e)})
    
    return render_template('login.html')

@app.route('/register', methods=['GET'])
def register():
    """Register page - registration handled by Firebase Web SDK"""
    return render_template('register.html')

@app.route('/logout')
def logout():
    """Logout user"""
    session.clear()
    return redirect(url_for('login'))

# ==================== DASHBOARD ROUTE ====================

@app.route('/dashboard')
def dashboard():
    """Main dashboard page"""
    if 'user_id' not in session:
        return redirect(url_for('login'))
    
    return render_template('dashboard.html', username=session.get('username'))

# ==================== STUDENT ROUTES ====================

@app.route('/add-student-page')
def add_student_page():
    """Add student page"""
    if 'user_id' not in session:
        return redirect(url_for('login'))
    
    return render_template('add_student.html')

@app.route('/add-student', methods=['POST'])
def add_student():
    """Add a new student"""
    if 'user_id' not in session:
        return jsonify({'success': False, 'error': 'Not authenticated'}), 401
    
    try:
        data = request.json
        name = data.get('name', '').strip()
        rollno = data.get('rollno', '').strip()
        stream = data.get('stream', '').strip()
        year = data.get('year', '').strip()
        
        if not all([name, rollno, stream, year]):
            return jsonify({'success': False, 'error': 'All fields required'})
        
        stream_id = (stream + year).replace(' ', '').lower()
        
        # Create/update stream document
        stream_data = {
            'name': stream,
            'year': year,
            'updatedAt': datetime.now()
        }
        db.collection('streams').document(stream_id).set(stream_data, merge=True)
        
        # Add student
        student_data = {
            'name': name,
            'rollno': rollno,
            'streamName': stream,
            'year': year,
            'streamId': stream_id,
            'createdAt': datetime.now()
        }
        db.collection('streams').document(stream_id).collection('students').document(rollno).set(student_data)
        
        return jsonify({'success': True, 'message': 'Student added successfully'})
        
    except Exception as e:
        return jsonify({'success': False, 'error': str(e)})

@app.route('/delete-student/<stream>/<rollno>', methods=['DELETE'])
def delete_student(stream, rollno):
    """Delete a student"""
    if 'user_id' not in session:
        return jsonify({'success': False, 'error': 'Not authenticated'}), 401
    
    try:
        db.collection('streams').document(stream).collection('students').document(rollno).delete()
        return jsonify({'success': True, 'message': 'Student deleted'})
    except Exception as e:
        return jsonify({'success': False, 'error': str(e)})

# ==================== STREAM ROUTES ====================

@app.route('/get-streams', methods=['GET'])
def get_streams():
    """Get all streams"""
    try:
        streams = []
        docs = db.collection('streams').get()
        for doc in docs:
            data = doc.to_dict()
            streams.append({
                'id': doc.id,
                'name': data.get('name', ''),
                'year': data.get('year', '')
            })
        return jsonify({'success': True, 'streams': streams})
    except Exception as e:
        return jsonify({'success': False, 'error': str(e)})

@app.route('/add-stream', methods=['POST'])
def add_stream():
    """Add a new stream"""
    if 'user_id' not in session:
        return jsonify({'success': False, 'error': 'Not authenticated'}), 401
    
    try:
        data = request.json
        name = data.get('name', '').strip()
        year = data.get('year', '').strip()
        
        if not name or not year:
            return jsonify({'success': False, 'error': 'Name and year required'})
        
        stream_id = (name + year).replace(' ', '').lower()
        stream_data = {
            'name': name,
            'year': year,
            'createdAt': datetime.now()
        }
        db.collection('streams').document(stream_id).set(stream_data, merge=True)
        
        return jsonify({'success': True, 'message': 'Stream added successfully'})
        
    except Exception as e:
        return jsonify({'success': False, 'error': str(e)})

@app.route('/delete-stream/<stream_id>', methods=['DELETE'])
def delete_stream(stream_id):
    """Delete a stream and all its students"""
    if 'user_id' not in session:
        return jsonify({'success': False, 'error': 'Not authenticated'}), 401
    
    try:
        # Delete all students in the stream
        students = db.collection('streams').document(stream_id).collection('students').get()
        for student in students:
            student.reference.delete()
        
        # Delete the stream
        db.collection('streams').document(stream_id).delete()
        
        return jsonify({'success': True, 'message': 'Stream deleted'})
    except Exception as e:
        return jsonify({'success': False, 'error': str(e)})

# ==================== STUDENT DATA ROUTES ====================

@app.route('/get-students', methods=['GET'])
def get_students():
    """Get all students or filter by stream"""
    try:
        stream_filter = request.args.get('stream', 'All')
        students = []
        
        if stream_filter == 'All':
            # Get all streams
            stream_docs = db.collection('streams').get()
            for stream_doc in stream_docs:
                stream_id = stream_doc.id
                # Get students in this stream
                student_docs = db.collection('streams').document(stream_id).collection('students').get()
                for student_doc in student_docs:
                    data = student_doc.to_dict()
                    data['docId'] = student_doc.id
                    data['streamId'] = stream_id
                    data['stream'] = stream_id
                    students.append(data)
        else:
            # Get students from specific stream
            student_docs = db.collection('streams').document(stream_filter).collection('students').get()
            for student_doc in student_docs:
                data = student_doc.to_dict()
                data['docId'] = student_doc.id
                data['streamId'] = stream_filter
                data['stream'] = stream_filter
                students.append(data)
        
        return jsonify({'success': True, 'students': students})
        
    except Exception as e:
        return jsonify({'success': False, 'error': str(e)})

# ==================== ATTENDANCE ROUTES ====================

@app.route('/mark-attendance', methods=['POST'])
def mark_attendance():
    """Mark attendance for students"""
    if 'user_id' not in session:
        return jsonify({'success': False, 'error': 'Not authenticated'}), 401
    
    try:
        data = request.json
        attendance_list = data.get('attendance', [])
        selected_date = data.get('date', datetime.now().strftime('%d-%Y-%m'))
        
        # Parse date
        date_obj = datetime.strptime(selected_date, '%d-%b-%y')
        month_key = date_obj.strftime('%Y-%m')
        day_key = date_obj.strftime('%d')
        
        for item in attendance_list:
            stream_id = item.get('streamId')
            rollno = item.get('rollno')
            status = item.get('status')  # Present, Absent, Holiday
            name = item.get('name', '')
            
            if not all([stream_id, rollno, status]):
                continue
            
            attendance_data = {
                'status': status,
                'name': name,
                'rollno': rollno,
                'date': selected_date
            }
            
            # Save to Firestore
            db.collection('streams').document(stream_id) \
                .collection('students').document(rollno) \
                .collection('attendance').document(month_key) \
                .collection('days').document(day_key) \
                .set(attendance_data)
        
        return jsonify({'success': True, 'message': 'Attendance saved successfully'})
        
    except Exception as e:
        return jsonify({'success': False, 'error': str(e)})

@app.route('/attendance/<stream>/<student_id>')
def attendance_view(stream, student_id):
    """View attendance for a specific student"""
    if 'user_id' not in session:
        return redirect(url_for('login'))
    
    return render_template('attendance.html', stream=stream, student_id=student_id)

@app.route('/get-attendance/<stream>/<student_id>/<month>')
def get_attendance(stream, student_id, month):
    """Get attendance data for a student in a specific month"""
    try:
        attendance_data = []
        
        # Get all days in the month
        days_ref = db.collection('streams').document(stream) \
            .collection('students').document(student_id) \
            .collection('attendance').document(month) \
            .collection('days')
        
        days = days_ref.get()
        
        for day in days:
            data = day.to_dict()
            data['day'] = day.id
            attendance_data.append(data)
        
        return jsonify({'success': True, 'attendance': attendance_data})
        
    except Exception as e:
        return jsonify({'success': False, 'error': str(e)})

# ==================== PROFILE ROUTES ====================

@app.route('/profile')
def profile():
    """Profile page"""
    if 'user_id' not in session:
        return redirect(url_for('login'))
    
    return render_template('profile.html', username=session.get('username'))

@app.route('/export-pdf', methods=['POST'])
def export_pdf():
    """Export attendance report as PDF"""
    if 'user_id' not in session:
        return jsonify({'success': False, 'error': 'Not authenticated'}), 401
    
    try:
        data = request.json
        stream = data.get('stream')
        from_month = data.get('fromMonth')
        to_month = data.get('toMonth')
        
        if not all([stream, from_month, to_month]):
            return jsonify({'success': False, 'error': 'All fields required'})
        
        # Get all students in the stream
        students_ref = db.collection('streams').document(stream).collection('students')
        students = students_ref.get()
        
        # Collect attendance data
        pdf_data = []
        
        for student in students:
            student_data = student.to_dict()
            rollno = student.id
            name = student_data.get('name', 'N/A')
            
            total_present = 0
            total_absent = 0
            
            # Get months between from_month and to_month
            months = get_months_between(from_month, to_month)
            
            for month in months:
                summary_ref = db.collection('streams').document(stream) \
                    .collection('students').document(rollno) \
                    .collection('summary').document(month)
                
                summary = summary_ref.get()
                if summary.exists:
                    summary_data = summary.to_dict()
                    total_present += summary_data.get('present', 0)
                    total_absent += summary_data.get('absent', 0)
            
            total = total_present + total_absent
            percentage = (total_present * 100 // total) if total > 0 else 0
            
            pdf_data.append({
                'rollno': rollno,
                'name': name,
                'present': total_present,
                'absent': total_absent,
                'percentage': percentage
            })
        
        # Generate PDF
        pdf_buffer = generate_pdf_report(stream, from_month, to_month, pdf_data)
        
        return send_file(
            pdf_buffer,
            as_attachment=True,
            download_name=f'Attendance_{stream}_{from_month}_to_{to_month}.pdf',
            mimetype='application/pdf'
        )
        
    except Exception as e:
        return jsonify({'success': False, 'error': str(e)})

def get_months_between(start, end):
    """Get list of months between start and end (format: YYYY-MM)"""
    from datetime import datetime
    from dateutil.relativedelta import relativedelta
    
    months = []
    start_date = datetime.strptime(start, '%Y-%m')
    end_date = datetime.strptime(end, '%Y-%m')
    
    current = start_date
    while current <= end_date:
        months.append(current.strftime('%Y-%m'))
        current += relativedelta(months=1)
    
    return months

def generate_pdf_report(stream, from_month, to_month, data):
    """Generate PDF report using ReportLab"""
    buffer = io.BytesIO()
    
    doc = SimpleDocTemplate(buffer, pagesize=A4)
    elements = []
    
    # Styles
    styles = getSampleStyleSheet()
    title_style = ParagraphStyle(
        'CustomTitle',
        parent=styles['Heading1'],
        fontSize=24,
        textColor=colors.HexColor('#226EAC'),
        spaceAfter=30,
        alignment=TA_CENTER
    )
    
    # Title
    title = Paragraph("Attendance Report", title_style)
    elements.append(title)
    
    # Subtitle
    subtitle = Paragraph(f"Stream: {stream} | Period: {from_month} to {to_month}", styles['Normal'])
    elements.append(subtitle)
    elements.append(Spacer(1, 20))
    
    # Table data
    table_data = [['Roll No', 'Name', 'Present', 'Absent', 'Percentage']]
    
    for row in data:
        table_data.append([
            row['rollno'],
            row['name'],
            str(row['present']),
            str(row['absent']),
            f"{row['percentage']}%"
        ])
    
    # Create table
    table = Table(table_data)
    table.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#226EAC')),
        ('TEXTCOLOR', (0, 0), (-1, 0), colors.whitesmoke),
        ('ALIGN', (0, 0), (-1, -1), 'CENTER'),
        ('FONTNAME', (0, 0), (-1, 0), 'Helvetica-Bold'),
        ('FONTSIZE', (0, 0), (-1, 0), 14),
        ('BOTTOMPADDING', (0, 0), (-1, 0), 12),
        ('BACKGROUND', (0, 1), (-1, -1), colors.beige),
        ('GRID', (0, 0), (-1, -1), 1, colors.black)
    ]))
    
    elements.append(table)
    
    # Build PDF
    doc.build(elements)
    buffer.seek(0)
    
    return buffer

if __name__ == '__main__':
    app.run(debug=True, host='0.0.0.0', port=5000)
