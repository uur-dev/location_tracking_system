# Location Tracker System

A professional Android application designed for real-time location tracking and background monitoring. The app ensures robust data persistence using Room database and provides a smooth map-based visualization using OSMDroid.

## Features

- **Real-time Tracking:** Seamlessly track your location while walking or driving with high-accuracy updates.
- **Background Monitoring:** Continues to track location even when the app is in the background or the screen is off via a Foreground Service.
- **Permission Management:** A dedicated Splash screen ensures all necessary permissions (Foreground Location, Background Location and Notifications) are granted before use.
- **Map Visualization:** View your current position on a smooth, interactive map using OSMDroid.
- **Data Persistence:** Automatically saves every location update to a local Room database for historical tracking.
- **Battery Efficient:** Intelligent tracking strategies that adjust update frequency based on battery levels.
- **Professional UI/UX:** Clean, resource-driven architecture with state-managed buttons and real-time status updates.

## 🛠 Technical Stack

- **Language:** Kotlin
- **Architecture:** MVVM (Model-View-ViewModel) + Clean Architecture principles
- **UI Framework:** XML (View Binding) & Jetpack Compose (Configured)
- **Dependency Injection:** Hilt
- **Database:** Room Persistence Library
- **Location Services:** Google Play Services Fused Location Provider
- **Maps:** OSMDroid (OpenStreetMap)
- **Concurrency:** Kotlin Coroutines & Flow
- **Logging:** Timber

## 🏗 Project Structure

- `data/`: Contains Local Database (Room), Entities, DAOs and Repository implementations.
- `domain/`: Contains Business Logic models and Repository interfaces.
- `presentation/`: Contains UI components (Activities), ViewModels and UI States.
- `service/`: Contains the `LocationService` for background tracking.
- `utils/`: Helper classes for Permissions, Battery status, GPS and Notifications.

## 🔑 Permissions Required

To function correctly, the app requests:
1. `ACCESS_FINE_LOCATION`: For accurate GPS coordinates.
2. `ACCESS_BACKGROUND_LOCATION`: To maintain tracking when the app is closed.
3. `POST_NOTIFICATIONS`: To keep the tracking service active and visible on Android 13+.
4. `FOREGROUND_SERVICE_LOCATION`: To run the location service in the foreground.

##  Getting Started

1. **Clone the repository:**
   ```bash
   git clone https://github.com/uur-dev/location_tracking_system.git
   ```
2. **Open in Android Studio:**
   Wait for Gradle sync to complete.
3. **Run the App:**
   Ensure you are using a device or emulator with Google Play Services.
4. **Grant Permissions:**
   Upon first launch, follow the Splash screen prompts to allow location and background tracking.

## Usage

- **Start Tracking:** Click the "Start" button to begin the Foreground Service. The map will automatically zoom to your location.
- **Stop Tracking:** Click the "Stop" button to halt the service and stop database writes.
- **Live Status:** The "LIVE" badge and coordinates update in real-time as you move.

---
Developed with ❤️ by Ubaid ur Rahman [UuR](http://uur-dev.com/)
