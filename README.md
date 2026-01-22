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

## License

This project is licensed under the MIT License - see the LICENSE file for details.
