# System Architecture — Campus Companion

## 1. Architectural Philosophy and Overview

Campus Companion is engineered as an enterprise-grade native Android mobile application adhering to the **Clean Architecture** principles and the official **Android Jetpack Guide to App Architecture**.

The system establishes a strict separation of concerns, unidirectional data flow (UDF), and lifecycle-aware state management. By decoupling the presentation layer from backend data sources, the codebase ensures testability, modularity, and maintainability tailored for an exemplary MCA Capstone Project.

```mermaid
flowchart TD
    subgraph PresentationLayer["Presentation Layer (UI & State)"]
        UI["Activities & Fragments (View Binding / Material 3)"]
        VM["ViewModels (StateFlow / LiveData)"]
        State["UI State / UI Event (Sealed Interfaces)"]
    end

    subgraph DomainLayer["Domain Layer (Optional / Business Rules)"]
        UC["Use Cases / Interactors"]
    end

    subgraph DataLayer["Data Layer (Single Source of Truth)"]
        Repo["Repositories (Repository Pattern)"]
        Remote["Remote Data Sources (Firebase SDKs & Google Maps)"]
        Local["Local Data Sources (EncryptedSharedPreferences / Datastore)"]
    end

    subgraph CloudServices["External Cloud & Services"]
        FAuth["Firebase Authentication"]
        FFirestore["Cloud Firestore"]
        FStorage["Firebase Storage"]
        FCM["Firebase Cloud Messaging"]
        GMaps["Google Maps SDK"]
    end

    UI -->|User Events| VM
    VM -->|Observes State| UI
    VM --> State
    VM -->|Calls| UC
    UC -->|Invokes| Repo
    VM -.->|Direct Repository Access where simple| Repo
    Repo --> Remote
    Repo --> Local
    Remote --> FAuth
    Remote --> FFirestore
    Remote --> FStorage
    Remote --> FCM
    Remote --> GMaps
```

---

## 2. Layered Architecture Implementation

### 2.1 Presentation Layer

The presentation layer is responsible for rendering visual elements and capturing user interactions. It is strictly passive and contains zero business or validation logic.

- **Activities:** Serve solely as entry containers and navigation hosts (`AuthActivity`, `MainActivity`, `AdminActivity`).
- **Fragments:** Represent distinct feature screens (`HomeFragment`, `AnnouncementsFragment`, `EventsFragment`, `ComplaintsFragment`, etc.).
- **Jetpack View Binding:** Replaces `findViewById` and deprecated Kotlin synthetics. Provides compile-time null-safety and type-safety across all XML layouts.
- **ViewModels:** Survive configuration changes (e.g. device rotation). They expose immutable `StateFlow<UiState<T>>` to the view and execute coroutines in `viewModelScope`.
- **Navigation Component:** Single-activity or multi-activity hosted `NavHostFragment` managing safe argument passing (`SafeArgs`), animations, and deep links.

#### Unidirectional Data Flow (UDF) & State Pattern
Each ViewModel exposes state via sealed interfaces:

```kotlin
sealed interface UiState<out T> {
    object Idle : UiState<Nothing>
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val throwable: Throwable? = null) : UiState<Nothing>
}
```

UI Events (one-time events like snackbars, toasts, or navigation actions) are delivered via Kotlin `Channel` or `SharedFlow` with `consumeAsFlow()` to prevent event re-triggering upon recomposition or configuration change.

---

### 2.2 Domain Layer

To maintain architectural clarity without introducing over-engineering for an academic project, the domain layer contains:
- **Domain Models:** Pure Kotlin data classes decoupled from Firebase Firestore serialization annotations.
- **Use Cases / Interactors:** Introduced for multi-step or transaction-critical business logic, such as `RegisterForEventUseCase` (which validates seat availability, checks existing registrations, increments attendee count, and writes the ticket atomically).

---

### 2.3 Data Layer

The data layer implements the **Repository Pattern**, presenting a clean, consistent API to the upper layers while abstracting data retrieval details.

- **Repositories (`AuthRepository`, `AnnouncementsRepository`, `EventsRepository`, `ComplaintsRepository`, etc.):** Coordinate remote Firebase data streams with local cached states.
- **Data Sources:**
  - `RemoteDataSource`: Handles Firebase Firestore queries, Firebase Auth API calls, and Firebase Storage uploads/downloads.
  - `LocalDataSource`: Manages session tokens, user preferences, and cached metadata via `EncryptedSharedPreferences`.
- **Network Resilience:** Uses Kotlin Coroutines with `flowOn(Dispatchers.IO)` and `catch` operators to safely handle network interruptions and Firestore offline caching.

---

## 3. Technology Stack & Key Dependencies

| Component | Library / Framework | Version / Specification | Justification |
| :--- | :--- | :--- | :--- |
| **Language** | Kotlin | 1.9.x / 2.0.x | Modern, concise, null-safe, coroutine-native |
| **UI System** | Android XML + Material Design 3 | `com.google.android.material:material:1.12.0` | Professional, native aesthetic; avoids Compose complexity for MCA submission |
| **Architecture** | Android Jetpack Lifecycle & ViewModel | 2.8.x | Lifecycle-aware, memory leak prevention |
| **Navigation** | Jetpack Navigation Component | 2.8.x | Centralized graph, backstack safety, type-safe arguments |
| **Concurrency** | Kotlin Coroutines & Flow | 1.8.x | Asynchronous non-blocking background operations |
| **Authentication** | Firebase Auth KTX | Firebase BOM (33.x) | Secure token management, self-service password reset |
| **Database** | Cloud Firestore KTX | Firebase BOM (33.x) | Real-time synchronization, document-oriented, scalable |
| **Cloud Storage** | Firebase Storage KTX | Firebase BOM (33.x) | Reliable binary storage for images and academic PDFs |
| **Notifications** | Firebase Cloud Messaging (FCM) | Firebase BOM (33.x) | Campus-wide broadcast & targeted ticket updates |
| **Maps & Location** | Google Play Services Maps & Location | 18.2.x | High-precision campus navigation & POI markers |
| **Image Loading** | Glide or Coil | 4.16.x | Memory-efficient bitmap decoding, caching, and placeholder support |

---

## 4. Authentication and Role-Based Access Control (RBAC)

Security in Campus Companion is enforced at two distinct tiers:

1. **Client-Side Routing:**
   - When a user logs in via `FirebaseAuth`, the `AuthRepository` reads the user's role from `/users/{uid}` in Firestore.
   - If `role == "admin"`, the app launches `AdminMainActivity`.
   - If `role == "student"`, the app launches `StudentMainActivity`.
   - Client-side routing is strictly for user experience and interface convenience.

2. **Backend Security Rules (Authoritative):**
   - The client is considered untrusted.
   - Cloud Firestore Security Rules inspect `request.auth.uid` and verify the user's role against the `/users/{uid}` document or Firebase Custom Claims before permitting any write, update, or delete operations on administrative collections (`announcements`, `events`, `clubs`, `resources`).

```mermaid
sequenceDiagram
    autonumber
    actor User as Student / Admin
    participant App as Android Client (AuthActivity)
    participant Auth as Firebase Auth
    participant Firestore as Cloud Firestore
    
    User->>App: Submits Email & Password
    App->>Auth: signInWithEmailAndPassword()
    Auth-->>App: Returns AuthResult (UID, Token)
    App->>Firestore: GET /users/{UID}
    Firestore-->>App: Returns UserDocument (role="student" | "admin")
    alt role == "admin"
        App->>User: Navigates to AdminMainActivity (Management Suite)
    else role == "student"
        App->>User: Navigates to StudentMainActivity (BottomNav Shell)
    end
```

---

## 5. Event Registration & Concurrency Architecture

A critical architectural challenge in campus event management is handling concurrent registrations when an event nears full capacity.

- **Naive Approach (Flawed):** Reading `registeredCount` on the client and writing a new registration if `registeredCount < capacity` creates a race condition where multiple users register simultaneously, exceeding capacity.
- **Campus Companion Approach (Robust):**
  1. The client executes a Firestore **Transaction** (`runTransaction`).
  2. Within the transaction, the current event document is read to obtain the latest `registeredCount` and `capacity`.
  3. If `registeredCount >= capacity`, the transaction aborts with an `EventFullException`.
  4. The transaction checks if `eventRegistrations/{eventId_userId}` already exists; if so, it aborts with a `DuplicateRegistrationException`.
  5. The transaction writes the new registration document and atomically increments `registeredCount` by 1.
  6. The transaction commits atomically on the Google Cloud Firestore backend.

```mermaid
sequenceDiagram
    autonumber
    actor Student
    participant App as EventsViewModel
    participant Firestore as Cloud Firestore
    
    Student->>App: Tap "Register for Event"
    App->>Firestore: Execute runTransaction()
    Firestore->>Firestore: Read event document (Check capacity & registeredCount)
    alt registeredCount >= capacity
        Firestore-->>App: Abort transaction (Error: "Event Full")
        App-->>Student: Display "Registration Closed: Event Full"
    else Already registered
        Firestore-->>App: Abort transaction (Error: "Already Registered")
        App-->>Student: Display "You have already registered"
    else Capacity Available & Unique
        Firestore->>Firestore: Increment registeredCount (+1)
        Firestore->>Firestore: Create /eventRegistrations/{eventId_userId}
        Firestore-->>App: Transaction Success
        App-->>Student: Display Confirmed Event Pass dialog
    end
```

---

## 6. Storage & Image Compression Architecture

To ensure fast uploads, optimize Firebase Storage quota usage, and avoid Out-Of-Memory (OOM) errors:
1. When a student attaches an image (for Lost & Found or Complaints), the file is intercepted in the `DataLayer`.
2. An asynchronous image compression pipeline scales high-resolution camera images down to a maximum dimension of 1280px (maintaining aspect ratio) and compresses them to JPEG format at 80% quality.
3. The compressed byte array is uploaded to Firebase Storage under structured folder paths:
   - `/profile_images/{uid}.jpg`
   - `/lost_found/{uuid}.jpg`
   - `/complaints/{uuid}.jpg`
   - `/announcements/{uuid}.jpg`
4. The resulting public download URL is written into the corresponding Firestore document.

---

## 7. Google Maps & Geolocation Architecture

- The Campus Map uses Google Maps Android SDK v2.
- A custom JSON map style (tailored to the Deep Navy palette) is applied in `onMapReady()`.
- Static campus building coordinates (Centroid: e.g., Latitude `28.6139`, Longitude `77.2090` or designated college campus coordinates) are pre-configured in a repository data class with sample fallback points:
  - Computer Science Block
  - Central Library
  - Administrative Block
  - Main Auditorium
  - Student Cafeteria
  - Health & First-Aid Center
  - Sports Complex
- Custom SVG/vector map marker pins are rendered for each facility category.
- Tapping a pin raises a persistent `BottomSheetDialogFragment` with full building info and an intent launcher for external turn-by-turn navigation via `geo:0,0?q=lat,lng(BuildingName)`.

---

## 8. Push Notification Pipeline (FCM)

- Upon initial sign-in, the client retrieves the device FCM registration token via `FirebaseMessaging.getInstance().token`.
- The token is stored in the student's Firestore user document (`/users/{uid}/fcmToken`).
- Students automatically subscribe to standard Firebase Notification Topics:
  - `topic_general_announcements`
  - `topic_urgent_alerts`
  - `topic_events`
- Urgent announcements broadcast immediately to the `topic_urgent_alerts` topic.
- A custom `CampusFirebaseMessagingService` intercepts inbound FCM messages and generates high-priority Android Notification Channels (`channel_urgent`, `channel_events`, `channel_complaints`) with custom heads-up banners and pending intents directing straight to the relevant screen.

---

## 9. Error Handling & Offline Strategy

- **Firestore Offline Persistence:** Enabled by default in the Android Firebase SDK, allowing students to access previously read notices, emergency numbers, and registered event passes even without network connectivity.
- **Network State Observer:** An active `NetworkStateObserver` using Android `ConnectivityManager.NetworkCallback` monitors connectivity transitions and displays a non-intrusive offline indicator badge on the top app bar.
- **Graceful Error Recovery:** All repository methods wrap responses in a `Result<T>` wrapper or `UiState.Error`. User-facing errors are mapped to friendly localized strings rather than raw exception stack traces.
