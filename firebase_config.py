import firebase_admin
from firebase_admin import credentials, firestore, auth
import os

# Initialize Firebase Admin SDK
def initialize_firebase():
    """Initialize Firebase with service account credentials"""
    if not firebase_admin._apps:
        # Use environment variable or default path
        cred_path = os.getenv('FIREBASE_CREDENTIALS_PATH', 'serviceAccountKey.json')
        
        if os.path.exists(cred_path):
            cred = credentials.Certificate(cred_path)
            firebase_admin.initialize_app(cred)
        else:
            raise FileNotFoundError(f"Firebase credentials file not found at: {cred_path}")
    
    return firestore.client()

# Get Firestore database instance
def get_db():
    """Get Firestore database instance"""
    return firestore.client()

# Authentication helpers
def create_user(email, password):
    """Create a new Firebase user"""
    try:
        user = auth.create_user(
            email=email,
            password=password
        )
        return user
    except Exception as e:
        raise Exception(f"Failed to create user: {str(e)}")

def verify_user(email, password):
    """Verify user credentials (Note: Firebase Admin SDK doesn't support password verification)
    This is a simplified version - in production, use Firebase Client SDK or token verification"""
    try:
        user = auth.get_user_by_email(email)
        return user
    except Exception as e:
        return None

def get_user_by_email(email):
    """Get user by email"""
    try:
        user = auth.get_user_by_email(email)
        return user
    except Exception as e:
        return None
