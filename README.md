# Campus Companion — Smart Native Android Campus Ecosystem

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9%20%2F%202.0-blue.svg)](https://kotlinlang.org)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-26%20(Oreo)-orange.svg)](https://developer.android.com)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-34%20(Android%2014)-brightgreen.svg)](https://developer.android.com)
[![Firebase](https://img.shields.io/badge/Backend-Firebase%20Suite-ffca28.svg)](https://firebase.google.com)
[![Architecture](https://img.shields.io/badge/Architecture-Clean%20MVVM-purple.svg)](https://developer.android.com/topic/architecture)
[![SDG](https://img.shields.io/badge/SDG-4%20Quality%20Education-red.svg)](https://sdgs.un.org/goals/goal4)

> **MCA 3rd Semester Capstone Project**  
> **Domain:** Native Mobile Application Development  
> **Primary SDG:** SDG 4 (Quality Education)  
> **Supporting SDGs:** SDG 9 (Industry, Innovation & Infrastructure), SDG 11 (Sustainable Cities & Communities)

---

## 1. Project Overview

**Campus Companion** is an enterprise-grade, native Android mobile application designed to unify and elevate student engagement, academic resource sharing, and administrative workflows within higher education institutions.

Historically, university communication is fractured across physical notice boards, ad-hoc chat channels, social media groups, and disconnected paperwork. Campus Companion consolidates this fragmented ecosystem into a secure, responsive, and human-designed mobile platform built around real student and faculty workflows.

The application delivers two specialized user modules:
1. **Student Module:** An informative, distraction-free companion providing personalized dashboards, categorized announcements, real-time event booking, verified club profiles, safe lost-and-found reporting, interactive Google Maps campus exploration, one-tap emergency speed-dialing, transparent grievance tracking, and curated academic notes.
2. **Administrator Module:** A centralized management portal for authorized faculty coordinators and college staff to broadcast announcements, schedule events with seat caps, moderate student grievances, inspect attendee rosters, and curate study materials.

---

## 2. Key Modules & Functional Highlights

- **Authentication & Role-Based Access Control (RBAC):** Firebase Auth email/password authentication, self-service password reset, and strict server-side role verification separating Student and Administrator experiences.
- **Dynamic Student Hub:** Prioritized alert banners for urgent circulars, personalized semester greetings, upcoming event carousels, and quick action shortcuts.
- **College Announcements:** Multi-category filtering (`Academic`, `Examination`, `Placement`, `Events`, `General`, `Urgent`), keyword search, rich body text, and admin publishing.
- **Events & Concurrency-Safe Registration:** Event catalog with venue details, capacity progress bars, duplicate prevention, and atomic Firestore transactions (`runTransaction`) preventing overbooking.
- **Clubs & Societies Directory:** Profiles for university technical, cultural, sports, and literary clubs, including advisor contacts and activity schedules.
- **Lost & Found Community Board:** Reporting misplaced or found campus articles with image uploads and an anonymous in-app claim routing handshake protecting student phone numbers from public exposure.
- **Interactive Campus Map:** Google Maps SDK integration styled in Deep Navy with categorized POI pins (Labs, Libraries, Canteen, Auditorium) and expandable building directories with turn-by-turn routing shortcuts.
- **Emergency Speed-Dial:** One-tap calling via Android dialer intent for Campus Security (24x7), Ambulance, Anti-Ragging helpline, and Hostel Wardens.
- **Student Grievances & Complaints:** Structured grievance reporting with photo evidence, tracking IDs (`GRV-2026-XXXX`), and a 4-stage transparent status lifecycle (`Submitted` $\rightarrow$ `Under Review` $\rightarrow$ `In Progress` $\rightarrow$ `Resolved`).
- **Academic Notes & Question Banks:** Course/semester/subject repository for lecture notes and previous year papers with secure PDF downloading.

---

## 3. Technology Stack & Architecture

- **Operating System:** Android 8.0 Oreo (API 26) through Android 14 (API 34).
- **Core Language:** 100% Kotlin with Coroutines & StateFlow.
- **UI Framework:** Android XML Layouts conforming to **Material Design 3** with Jetpack **View Binding**. *(No Jetpack Compose; clean native XML architecture).*
- **Architecture:** Clean Architecture with **MVVM (Model-View-ViewModel)** and the **Repository Pattern**.
- **Backend & Cloud:** Google Firebase Suite:
  - **Firebase Authentication:** User identity & session lifecycle.
  - **Cloud Firestore:** Document-oriented real-time NoSQL cloud database.
  - **Firebase Storage:** Binary asset storage for student photos, notices, and PDF notes.
  - **Firebase Cloud Messaging (FCM):** High-priority push notifications and topical alerts.
- **Geospatial:** Google Maps Android SDK v2 & Google Play Services Location.
- **Image Pipeline:** Glide / Coil for asynchronous image loading, caching, and downsampling.

---

## 4. UI/UX Design System ("Premium Minimal Academic")

Campus Companion eschews generic template cliches, excessive gradients, and over-rounded cards in favor of a clean, human-crafted academic aesthetic:

| Color Token | Hex Code | Visual Application |
| :--- | :--- | :--- |
| **Deep Navy (Primary)** | `#172B4D` | App bars, prominent headers, primary action buttons |
| **Dark Navy** | `#10213A` | Splash surface, status bar, dark contrast elements |
| **Accent Teal** | `#168C88` | Active tab indicators, selection chips, highlight icons |
| **Soft Background** | `#F6F8FA` | Neutral non-distracting screen background |
| **Surface White** | `#FFFFFF` | Content card surfaces, bottom navigation bar, dialogs |
| **Primary Text** | `#202938` | High-contrast headline and body typography |
| **Secondary Text** | `#687386` | Metadata timestamps, subtitles, field labels |
| **Success Green** | `#23865B` | Confirmed passes, resolved grievance pills |
| **Warning Amber** | `#D99A35` | Under review pills, capacity warnings |
| **Urgent Red** | `#C74747` | Urgent circular banners, emergency cards, delete actions |

- **Grid System:** Consistent 4dp / 8dp margin and padding hierarchy.
- **Typography Scale:** Material 3 Type System (`HeadlineMedium`, `TitleMedium`, `BodyMedium`, `LabelMedium`).
- **Touch Targets:** Accessible minimum 48dp $\times$ 48dp interactable bounds.

---

## 5. Repository Documentation Index

Comprehensive project engineering blueprints are maintained in the [`docs/`](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/) directory:

- [**PRD.md**](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/PRD.md): Product Requirements Document (Vision, Personas, Pain Points, MoSCoW, SDG alignment).
- [**SRS.md**](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/SRS.md): IEEE 830 Software Requirements Specification with numbered testable requirements (`FR-*` and `NFR-*`).
- [**ARCHITECTURE.md**](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/ARCHITECTURE.md): System architecture, MVVM data flow, concurrency locking, and FCM pipeline.
- [**DATABASE_DESIGN.md**](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/DATABASE_DESIGN.md): Cloud Firestore NoSQL schema, indexes, and Storage folder hierarchies.
- [**SECURITY.md**](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/SECURITY.md): Threat modeling, RBAC model, and verified production `firestore.rules` and `storage.rules`.
- [**SCREEN_INVENTORY.md**](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/SCREEN_INVENTORY.md): Comprehensive catalog of 25+ screens with loading, empty, and error states.
- [**USER_FLOWS.md**](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/USER_FLOWS.md): Detailed user journeys with Mermaid sequence and flowcharts.
- [**DEVELOPMENT_ROADMAP.md**](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/DEVELOPMENT_ROADMAP.md): 10-phase execution roadmap with deliverables and acceptance criteria.
- [**TESTING.md**](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/TESTING.md): Multi-tier testing strategy and comprehensive Test Case Matrix.
- [**CHANGELOG.md**](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/CHANGELOG.md): Project revision and engineering milestones log.
- [**diagrams/**](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/diagrams/): Standalone Mermaid architecture and data model diagram files.

---

## 6. Setup & Build Instructions

### Prerequisites
1. **Android Studio:** Ladybug (2024.2.1+) or Hedgehog (2023.1.1+).
2. **Java Development Kit:** JDK 17 (Eclipse Adoptium OpenJDK 17 recommended).
3. **Android SDK:** Platforms 26 through 34 installed via SDK Manager.
4. **Physical Device or AVD:** Running Android 8.0+ with Google Play Services enabled.

### Firebase Configuration Setup
1. Open the [Firebase Console](https://console.firebase.google.com/) and create a project named `campus-companion`.
2. Add an **Android Application** with Package Name: `com.campus.companion`.
3. Generate your local debug SHA-1 signing certificate fingerprint:
   ```powershell
   ./gradlew signingReport
   ```
4. Register the SHA-1 fingerprint in the Firebase Console.
5. Download `google-services.json` and place it in the application module root:
   ```
   CampusAndroidApp/
   └── app/
       └── google-services.json
   ```
6. In Firebase Console, enable:
   - **Authentication:** Email/Password provider.
   - **Cloud Firestore:** Production mode (deploy rules from [`docs/SECURITY.md`](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/SECURITY.md)).
   - **Firebase Storage:** Default bucket (deploy rules from [`docs/SECURITY.md`](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/SECURITY.md)).

### Google Maps API Configuration
1. Open [Google Cloud Console](https://console.cloud.google.com/) under the same project.
2. Enable **Maps SDK for Android**.
3. Create an API Key and restrict it to:
   - Application restrictions: **Android apps** (Package: `com.campus.companion`, SHA-1: your fingerprint).
   - API restrictions: **Maps SDK for Android**.
4. Create or edit `local.properties` in your repository root and add:
   ```properties
   MAPS_API_KEY=AIzaSyYourGeneratedGoogleMapsKeyHere
   ```

### Building the Project
From the repository root in PowerShell:
```powershell
# Clean build artifacts
./gradlew clean

# Compile and assemble debug APK
./gradlew assembleDebug

# Install on connected device or emulator
./gradlew installDebug
```

---

## 7. Project Directory Structure

```
CampusAndroidApp/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/campus/companion/
│   │   │   │   ├── data/
│   │   │   │   │   ├── models/           # Data transfer & Firestore entity models
│   │   │   │   │   ├── repositories/     # Repository implementations
│   │   │   │   │   └── remote/           # Firebase & Maps remote data sources
│   │   │   │   ├── domain/               # Domain models & critical Use Cases
│   │   │   │   ├── presentation/
│   │   │   │   │   ├── auth/             # Login, Register, Forgot Password
│   │   │   │   │   ├── dashboard/        # Student Home Dashboard & Quick Actions
│   │   │   │   │   ├── announcements/    # Announcements list & detail
│   │   │   │   │   ├── events/           # Events catalog, detail, registration
│   │   │   │   │   ├── clubs/            # Clubs directory & profile
│   │   │   │   │   ├── lostfound/        # Lost & Found listings & report item
│   │   │   │   │   ├── campusmap/        # Google Maps & POI bottom sheets
│   │   │   │   │   ├── emergency/        # Emergency helplines & speed-dial
│   │   │   │   │   ├── complaints/       # Grievance submission & tracking
│   │   │   │   │   ├── resources/        # Academic notes repository
│   │   │   │   │   ├── profile/          # Student profile & settings
│   │   │   │   │   └── admin/            # Admin Management Suite & moderation
│   │   │   │   ├── navigation/           # NavHost & deep-link routing
│   │   │   │   └── utils/                # Extensions, formatters, image helpers
│   │   │   └── res/
│   │   │       ├── layout/               # Material 3 XML layouts
│   │   │       ├── drawable/             # Vector icons & background shapes
│   │   │       ├── values/               # colors.xml, strings.xml, dimens.xml, styles.xml
│   │   │       ├── menu/                 # Bottom navigation & toolbar menus
│   │   │       └── navigation/           # Jetpack navigation graph XML
│   │   └── test/                         # Unit tests
│   ├── build.gradle.kts
│   └── google-services.json
├── docs/                                 # Complete engineering documentation
│   ├── PRD.md
│   ├── SRS.md
│   ├── ARCHITECTURE.md
│   ├── DATABASE_DESIGN.md
│   ├── SECURITY.md
│   ├── SCREEN_INVENTORY.md
│   ├── USER_FLOWS.md
│   ├── DEVELOPMENT_ROADMAP.md
│   ├── TESTING.md
│   ├── CHANGELOG.md
│   └── diagrams/                         # Standalone Mermaid diagrams
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 8. Testing & Validation Strategy

The project utilizes a structured test pyramid documented in [`docs/TESTING.md`](file:///d:/MCA_3rd_Sem/CampusAndroidApp/docs/TESTING.md):
- **Unit Tests:** ViewModels, Use Cases, input validation logic using JUnit 4 and Turbine.
- **UI Tests:** Navigation graph backstack tests and layout inflation using Espresso.
- **Security Validation:** Backend Firestore security rules tested against the Firebase Local Emulator Suite.

Execute unit tests via:
```powershell
./gradlew testDebugUnitTest
```

---

## 9. Academic Project Metadata & SDG Alignment

- **Course:** Master of Computer Applications (MCA) — 3rd Semester
- **Subject:** Mobile Application Development / Capstone Project
- **United Nations Sustainable Development Goals:**
  - **SDG 4 (Quality Education):** Equitable access to academic resources, notices, and skill-building workshops.
  - **SDG 9 (Industry, Innovation & Infrastructure):** Modern native mobile infrastructure replacing paper notices and manual registers.
  - **SDG 11 (Sustainable Cities & Communities):** Safer, responsive campus environments through emergency speed-dialing and physical campus navigation.

---

## 10. Future Enhancements

- Biometric authentication (Fingerprint & Face Unlock) via Android BiometricPrompt API.
- Offline-first caching with Room Database synchronization.
- Multi-floor indoor beacon navigation for complex academic blocks.
- Real-time university bus tracking using live GPS beacons.
