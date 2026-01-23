# Boat App (autoBoat)

An Android application designed for boat management and monitoring. The app provides a centralized command center to track devices, manage security, and interact with boat-related data.

## Features

-   **User Authentication**: Secure login and signup powered by Firebase Authentication.
-   **Command Center**: A central dashboard to monitor and control your boat's systems.
-   **Device Management**: List and manage connected devices via `DevicesActivity`.
-   **Security**: Integrated security features including password updates and account management.
-   **Navigation**: Intuitive navigation using a modern Navigation Drawer and Material Design components.

## Tech Stack

-   **Language**: Java
-   **Architecture**: Android MVC/MVVM (Standard Android components)
-   **Backend**: 
    -   Firebase Authentication
    -   Firebase Realtime Database
    -   Firebase Storage
    -   Firebase Analytics
-   **UI/UX**: 
    -   Material Design Components
    -   Navigation Components
    -   Glide (Image loading)
-   **Build System**: Gradle (Kotlin DSL)

## Getting Started

### Prerequisites

-   Android Studio (Ladybug or newer recommended)
-   JDK 11 or higher
-   A Firebase project (see [Setup](#firebase-setup))

### Installation

1.  Clone the repository:
    ```bash
    git clone https://github.com/yourusername/autoBoat.git
    ```
2.  Open the project in Android Studio.
3.  Sync the project with Gradle files.

### Firebase Setup

1.  Create a project in the [Firebase Console](https://console.firebase.google.com/).
2.  Add an Android app with the package name `com.example.autoboat`.
3.  Download the `google-services.json` file and place it in the `app/` directory.
4.  Enable **Email/Password** authentication in the Firebase Auth section.
5.  Enable **Realtime Database** and **Storage**.

## Project Structure

-   `MainActivity`: The main landing screen/dashboard.
-   `LoginActivity` & `SignupActivity`: User account management.
-   `DevicesActivity`: Management of connected hardware/sensors.
-   `SplashActivity`: Branded launch screen.

## Screenshots
*(Add screenshots here once available)*

https://github.com/user-attachments/assets/3e1d8f9f-c6ff-4f87-a5f0-a3c0a2a3c565
https://github.com/user-attachments/assets/38cc674c-5b39-4730-a159-696ef5cda1f5
https://github.com/user-attachments/assets/6b3fba43-6c52-45a2-8e1c-b90ce1b93d3c
https://github.com/user-attachments/assets/a723781e-ed8c-4d34-b798-b105026b5d23
https://github.com/user-attachments/assets/73db45d1-154a-46df-aa0b-78d328adfb3b
https://github.com/user-attachments/assets/3fc0eeb7-e576-44e7-9627-6c19c69b81e5
https://github.com/user-attachments/assets/ceb17e1f-b052-4644-9778-551b6cdea8ad
https://github.com/user-attachments/assets/f2a0a5b5-73b1-4f7b-b3bd-ae74a50e8042
https://github.com/user-attachments/assets/bd31034f-2300-4503-b5a2-a90287f1b2d5
https://github.com/user-attachments/assets/bada8661-3ca2-4a7b-8e59-9522dcb73355
https://github.com/user-attachments/assets/ebf62b83-a470-44b7-9a98-512b17e0fbe1




## License

This project is licensed under the MIT License - see the LICENSE file for details.
