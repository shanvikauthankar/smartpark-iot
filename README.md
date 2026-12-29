# 🚗 SmartPark – IoT-Based Smart Parking Management System

An intelligent IoT-based parking management solution designed to monitor parking slot availability, simplify vehicle entry and exit, and improve parking space utilization through real-time monitoring and automation.

## 📌 Project Overview

SmartPark is an IoT-based smart parking management system that integrates Arduino UNO, ultrasonic sensors, Firebase and an Android application.

The system detects vehicle presence in parking slots using ultrasonic sensors. Arduino UNO processes the readings and communicates with Firebase through a laptop-based Python bridge. The Android application displays parking information and provides reservation and parking management features.

## 🎯 Objectives

- Monitor parking slot availability.
- Detect vehicle presence using ultrasonic sensors.
- Reduce manual parking management.
- Provide parking reservation functionality.
- Maintain vehicle entry and exit history.
- Integrate hardware with a cloud-connected Android application.

## ✨ Key Features

- **Real-Time Slot Monitoring:** Detects available and occupied parking spaces.
- **Availability Dashboard:** Displays available and occupied slot counts.
- **Parking Reservation:** Allows users to reserve parking slots.
- **Automatic Detection:** Uses ultrasonic sensors to identify vehicle presence.
- **Manual Check-In/Check-Out:** Supports manual parking management.
- **Automatic Check-In/Check-Out:** Supports automated parking activity tracking.
- **Entry/Exit History:** Maintains parking activity records.
- **Parking-Full Alert:** Notifies users when all slots are occupied.
- **Firebase Integration:** Stores and synchronizes parking information.

## 🛠️ Technologies Used

### Hardware
- Arduino UNO
- Ultrasonic Sensors
- Servo Motor
- LCD Display
- Jumper Wires

### Software
- Arduino IDE
- Python
- Android Studio
- Kotlin
- Firebase Realtime Database
- USB Serial Communication

## ⚙️ Working Principle

1. Ultrasonic sensors detect vehicles in parking slots.
2. Arduino UNO processes sensor readings.
3. Parking information is transmitted to the laptop through USB serial communication.
4. A Python bridge running on the laptop sends the information to Firebase.
5. The Android application retrieves parking information from Firebase.
6. Users can view parking availability and manage reservations.
7. Entry and exit activities are maintained in the application.

## 🏗️ System Architecture

**Ultrasonic Sensors → Arduino UNO → USB Serial Communication → Python Bridge (Laptop) → Firebase → Android Application**

## 📱 Android Application

- Parking dashboard
- Live parking slot status
- Available and occupied slot count
- Parking reservation
- Manual and automatic check-in/check-out
- Entry and exit history
- Parking alerts

## 🚀 Future Enhancements

- Automatic number plate recognition.
- Online parking payments.
- GPS-based parking location assistance.
- Advanced parking analytics.
- Improved automated vehicle entry and exit management.

## 📌 Project Status

Currently under development, with hardware integration, Firebase connectivity and Android application features being implemented and tested.

## 👩‍💻 Developer

**Shanvi Shrihari Kauthankar**

Computer Science Undergraduate

## 📄 License

This project is developed for educational and academic purposes.
