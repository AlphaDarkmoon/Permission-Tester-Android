# Android Permission Tester

An Android application designed to test and demonstrate various Android permissions and system-level access capabilities.

## Features

- **Notification Access Testing**: Tests notification listener service permissions
- **Accessibility Service Testing**: Demonstrates accessibility service functionality
- **SMS Reading Testing**: Tests SMS read permissions with proper user consent
- **Permission Status Monitoring**: Real-time permission status updates
- **Modular Architecture**: Extensible design for adding new permission types

## Technical Details

- **Language**: Kotlin
- **Minimum SDK**: API 26 (Android 8.0)
- **Target SDK**: API 34 (Android 14)
- **Architecture**: Modular design with service abstraction layer
- **UI Framework**: ViewBinding with RecyclerView for dynamic permission cards

## Project Structure

```
app/src/main/java/com/example/permissiontester/
├── MainActivity.kt                 # Main application entry point
├── modules/                        # Permission module implementations
│   ├── BasePermissionModule.kt     # Abstract base class for permissions
│   └── PermissionModuleRegistry.kt # Module registration and management
├── services/                       # Service layer implementations
├── navigation/                     # Navigation and routing logic
└── ui/                            # UI components and adapters
```

## Permissions Tested

- `POST_NOTIFICATIONS`: Notification posting capabilities
- `BIND_NOTIFICATION_LISTENER_SERVICE`: Notification access
- `BIND_ACCESSIBILITY_SERVICE`: Accessibility features
- `READ_SMS`: SMS message reading

## Build Requirements

- Android Studio Arctic Fox or later
- Android SDK API 34
- Kotlin 1.8+

## Building the Project

1. Clone the repository
2. Open in Android Studio
3. Sync project with Gradle files
4. Build and run on device/emulator

## Usage

1. Launch the application
2. Grant requested permissions when prompted
3. Use the permission cards to test different capabilities
4. Navigate to specific test activities for detailed testing

## Architecture Overview

The application uses a modular architecture where each permission type is implemented as a separate module extending `BasePermissionModule`. This design allows for easy addition of new permission types without modifying the core application logic.

## Security Note

This application is designed for educational and testing purposes to demonstrate Android permission systems. All permission requests include proper user consent and clear explanations of their purpose.