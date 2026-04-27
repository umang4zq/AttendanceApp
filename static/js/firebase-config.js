// Firebase Web SDK Configuration
import { initializeApp } from "https://www.gstatic.com/firebasejs/12.8.0/firebase-app.js";
import { getAuth, signInWithEmailAndPassword, createUserWithEmailAndPassword, signOut } from "https://www.gstatic.com/firebasejs/12.8.0/firebase-auth.js";
import { getFirestore, doc, setDoc, getDoc, query, where, collection, getDocs } from "https://www.gstatic.com/firebasejs/12.8.0/firebase-firestore.js";

// Firebase configuration
const firebaseConfig = {
    apiKey: "AIzaSyCsOe6Txt64ZolZmhCHyX-YgKfZDIsKdDk",
    authDomain: "attendanceapp-13c18.firebaseapp.com",
    projectId: "attendanceapp-13c18",
    storageBucket: "attendanceapp-13c18.firebasestorage.app",
    messagingSenderId: "941118636878",
    appId: "1:941118636878:web:5d86b182001af03035d41f"
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);
const auth = getAuth(app);
const db = getFirestore(app);

// Export for use in other scripts
window.firebaseApp = app;
window.firebaseAuth = auth;
window.firebaseDb = db;
window.firebaseModules = {
    signInWithEmailAndPassword,
    createUserWithEmailAndPassword,
    signOut,
    doc,
    setDoc,
    getDoc,
    query,
    where,
    collection,
    getDocs
};

console.log('Firebase initialized successfully');
