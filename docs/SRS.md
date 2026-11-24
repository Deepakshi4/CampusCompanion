# Software Requirements Specification (SRS) — Campus Companion

## 1. Introduction

### 1.1 Purpose
This Software Requirements Specification (SRS) defines the functional, non-functional, interface, and security requirements for **Campus Companion**, a native Android mobile application. It serves as the primary technical specification for developers, quality assurance engineers, system architects, and academic evaluators during the MCA 3rd Semester project lifecycle.

### 1.2 Scope
Campus Companion provides a centralized digital campus platform comprising a Student Module and an Administrator Module. Key capabilities include Firebase-authenticated access, role-governed data visibility, campus announcements, event management with capacity locking, verified club directories, lost-and-found listings with masked communications, interactive Google Maps campus exploration, one-tap emergency services, student grievance tracking, and curated academic resource dissemination.

### 1.3 Definitions, Acronyms, and Abbreviations
- **ANNC:** Announcements Module
- **EVNT:** Events & Registration Module
- **FCM:** Firebase Cloud Messaging
- **Firestore:** Cloud Firestore NoSQL Database
- **F&F:** Lost and Found Module
- **MVVM:** Model-View-ViewModel Architectural Pattern
- **POI:** Point of Interest (on Campus Map)
- **RBAC:** Role-Based Access Control
- **SDG:** Sustainable Development Goal (United Nations)
- **UID:** Unique Identifier (Firebase Authentication User ID)
- **ViewBinding:** Android Jetpack library for type-safe XML view interaction

### 1.4 References
- IEEE Std 830-1998: Recommended Practice for Software Requirements Specifications.
- Android Jetpack Architecture Guide (Google Developers).
- Material Design 3 Guidelines (Google).
- Firebase Security Rules & Architecture Documentation.

---

## 2. Overall Description

### 2.1 Product Perspective
Campus Companion operates as a standalone native mobile client interacting with Google Firebase cloud services (Firebase Authentication, Cloud Firestore, Firebase Storage, and Cloud Messaging) and the Google Maps Android SDK.

```mermaid
flowchart LR
    Client["Campus Companion Android Client (Kotlin / MVVM)"]
    Auth["Firebase Auth"]
    DB["Cloud Firestore"]
    Storage["Firebase Storage"]
    Maps["Google Maps Platform SDK"]
    
    Client --> Auth
    Client --> DB
    Client --> Storage
    Client --> Maps
```

### 2.2 Product Functions
- **User Authentication:** Registration, verification, login, role determination, and secure session management.
- **Dynamic Student Hub:** Prioritized alerts, service shortcuts, upcoming event schedules, and recent announcements.
- **Announcements Distribution:** Multi-category broadcast, priority tagging, keyword search, and admin publication.
- **Event Scheduling & Registration:** Real-time event capacity validation, seat booking, ticket confirmation, and attendance listing.
- **Clubs Directory:** Club profiles, lead details, ongoing initiatives, and joining criteria.
- **Lost & Found Registry:** Safe item reporting, photo capture, and secured communication initiation.
- **Geospatial Campus Map:** Map rendering, landmark POI discovery, and routing directions.
- **Emergency Speed-Dial:** Direct intent dispatch to campus security, ambulance, anti-ragging, and administrative desks.
- **Grievance Redressal:** Ticket submission with image evidence, 5-stage lifecycle tracking, and administrative resolution logging.
- **Academic Material Repository:** Course-wise, semester-wise study material categorization, metadata display, and PDF retrieval.
- **Administrative Portal:** System telemetry, content moderation, grievance disposition, and user audit.

### 2.3 User Classes and Characteristics
1. **Student (Standard User):** Enrolled students. Authorized to read all public campus information, register for events, report lost/found items, file grievances, download academic notes, and update their personal profile. Cannot publish announcements, approve complaints, or modify master records.
2. **Administrator (Privileged User):** Faculty coordinators and authorized college staff. Authorized to create and moderate announcements, schedule events, review student registrations, modify grievance statuses, upload academic courseware, and manage campus POIs.

### 2.4 Operating Environment
- **Target OS:** Android 8.0 (API Level 26) through Android 14 (API Level 34).
- **Hardware Minimums:** 2 GB RAM, 100 MB free storage, quad-core processor, active network connection (4G/5G/Wi-Fi), GPS/Location hardware (for Campus Map).
- **Backend Infrastructure:** Google Cloud Platform / Firebase serverless environment.

### 2.5 Design and Implementation Constraints
- **Language:** 100% Kotlin.
- **UI Framework:** Android XML Layouts conforming strictly to Material Design 3. Jetpack Compose is explicitly prohibited.
- **Architecture:** MVVM with ViewBinding, Kotlin Coroutines, and Repository pattern.
- **Security:** Security must be enforced via backend Cloud Firestore Rules, not solely through UI visibility toggles.

---

## 3. Specific Functional Requirements

### 3.1 Authentication & User Management (FR-AUTH)

- **FR-AUTH-001:** The system shall authenticate users via email and password using Firebase Authentication.
- **FR-AUTH-002:** The system shall validate email syntax conforming to valid college domains (or general email syntax during development).
- **FR-AUTH-003:** The system shall enforce a minimum password length of 6 characters containing at least one alphanumeric character.
- **FR-AUTH-004:** The system shall create an associated document in the `users` Firestore collection upon successful student registration, defaulting the `role` field to `student`.
- **FR-AUTH-005:** The system shall verify user role (`student` vs `admin`) upon login by querying the `users/{uid}` document and direct the user to the appropriate navigation graph.
- **FR-AUTH-006:** The system shall support self-service password reset by dispatching a verification link to the registered email address.
- **FR-AUTH-007:** The system shall securely maintain session state across application restarts until explicit user logout.
- **FR-AUTH-008:** The system shall allow users to view and update their profile details (Full Name, Department, Semester, Phone Number, and Profile Image).

### 3.2 Student Dashboard (FR-DASH)

- **FR-DASH-001:** The system shall display a personalized greeting including the student's full name and current academic semester.
- **FR-DASH-002:** The system shall render a prioritized announcement banner highlighting notices where `isUrgent == true`.
- **FR-DASH-003:** The system shall provide quick-action navigation shortcuts to Campus Map, Emergency SOS, Lost & Found, and Grievance Submission.
- **FR-DASH-004:** The system shall display an upcoming events horizontal scroll view featuring active events scheduled within the next 14 days.
- **FR-DASH-005:** The system shall implement pull-to-refresh functionality to synchronize latest dashboard updates.

### 3.3 Announcements System (FR-ANNC)

- **FR-ANNC-001:** The system shall categorize announcements into: `Academic`, `Examination`, `Placement`, `Events`, `General`, and `Urgent`.
- **FR-ANNC-002:** The system shall allow users to filter announcements dynamically using category chip selectors.
- **FR-ANNC-003:** The system shall provide a search bar to filter announcements in real-time by title and content keywords.
- **FR-ANNC-004:** The system shall display detailed announcement views including title, publication timestamp, author name, rich description, and priority badge.
- **FR-ANNC-005:** The system shall restrict announcement creation, editing, and deletion exclusively to authenticated users with `role == 'admin'`.

### 3.4 Events Management & Registration (FR-EVNT)

- **FR-EVNT-001:** The system shall present a chronological list of upcoming campus events displaying title, banner image, date, time, venue, and registration status.
- **FR-EVNT-002:** The system shall display event details including complete description, registration deadline, capacity, current registration count, and coordinator contact.
- **FR-EVNT-003:** The system shall enforce registration capacity limits; if `registeredCount >= capacity`, the registration button shall be disabled with the label "Registration Closed / Housefull".
- **FR-EVNT-004:** The system shall prevent duplicate registrations by checking whether a document exists in `eventRegistrations` for the pair `(eventId, userId)`.
- **FR-EVNT-005:** The system shall atomicity increment `registeredCount` upon successful registration using Firestore transactions or field increments.
- **FR-EVNT-006:** The system shall provide a "My Registered Events" screen allowing students to view their confirmed event passes.
- **FR-EVNT-007:** The system shall permit students to cancel existing registrations prior to the event start time, automatically decrementing the `registeredCount`.
- **FR-EVNT-008:** The system shall allow administrators to create, update, and close events, as well as view a list of registered student participants.

### 3.5 Clubs and Societies (FR-CLUB)

- **FR-CLUB-001:** The system shall maintain directories for recognized campus clubs (e.g., Technical Club, Cultural Club, Sports Club, Photography Club, Literary Club, Entrepreneurship Cell).
- **FR-CLUB-002:** The system shall display club profiles containing club logo, descriptive bio, faculty advisor, student president, meeting schedules, and contact email.
- **FR-CLUB-003:** The system shall display an activities feed highlighting ongoing initiatives and workshops hosted by each club.
- **FR-CLUB-004:** The system shall enable administrators to manage club information and publish updates.

### 3.6 Lost and Found Management (FR-LOST)

- **FR-LOST-001:** The system shall provide two distinct listing streams: "Lost Items" and "Found Items".
- **FR-LOST-002:** The system shall allow students to post items with title, category (`Electronics`, `Documents`, `Personal`, `Books`, `Keys`, `Other`), date lost/found, campus location, description, and an optional image attachment.
- **FR-LOST-003:** The system shall store item photos in Firebase Storage under `/lost_found/` with unique GUID naming.
- **FR-LOST-004:** The system shall provide a secure "Claim / Contact" action that routes inquiries via in-app notification without publicly displaying the reporter's personal phone number.
- **FR-LOST-005:** The system shall allow the reporting user or an administrator to mark an item status as `Resolved` once returned.

### 3.7 Campus Map & Navigation (FR-MAP)

- **FR-MAP-001:** The system shall embed Google Maps SDK displaying the university campus perimeter.
- **FR-MAP-002:** The system shall render categorized POI markers for: `Academic Blocks`, `Laboratories`, `Libraries`, `Canteens`, `Auditorium`, `Sports Ground`, `Administrative Office`, and `Health Center`.
- **FR-MAP-003:** The system shall open an informative bottom sheet upon marker tap, showing building name, floor directory, operational timings, and a photo preview.
- **FR-MAP-004:** The system shall allow users to filter visible map markers by facility category.
- **FR-MAP-005:** The system shall trigger an external Google Maps navigation intent (`geo:` URI) directing the user to the selected building coordinates.

### 3.8 Emergency Services (FR-EMRG)

- **FR-EMRG-001:** The system shall display critical emergency contact cards categorized into: `Campus Security`, `Medical Unit / Ambulance`, `Women's Safety / Anti-Ragging`, `Chief Proctor Office`, and `Hostel Wardens`.
- **FR-EMRG-002:** The system shall initiate immediate phone dialing via Android `Intent.ACTION_DIAL` when an emergency card is tapped, pre-populating the verified emergency phone number.
- **FR-EMRG-003:** The emergency screen shall be directly accessible from the student dashboard with zero intermediate navigation steps.

### 3.9 Student Grievances & Complaints (FR-COMP)

- **FR-COMP-001:** The system shall enable students to lodge formal complaints under categories: `Infrastructure`, `Academic`, `Laboratory`, `Hostel`, `Canteen`, and `Cleanliness`.
- **FR-COMP-002:** The system shall allow optional attachment of image evidence captured via camera or selected from the device gallery.
- **FR-COMP-003:** The system shall assign a unique tracking ID and default status `Submitted` upon grievance creation.
- **FR-COMP-004:** The system shall provide a chronological status timeline displaying transitions: `Submitted` $\rightarrow$ `Under Review` $\rightarrow$ `In Progress` $\rightarrow$ `Resolved` (or `Rejected`).
- **FR-COMP-005:** The system shall allow students to inspect administrator resolution notes and timestamps on their submitted grievances.
- **FR-COMP-006:** The system shall allow administrators to filter complaints by status, update disposition states, and append formal responses.

### 3.10 Academic Notes & Resources (FR-ACAD)

- **FR-ACAD-001:** The system shall categorize academic study resources hierarchically by Course (`MCA`, `BCA`, etc.), Semester (`1` through `6`), and Subject.
- **FR-ACAD-002:** The system shall display resource metadata including subject name, topic title, file size, upload date, and instructor name.
- **FR-ACAD-003:** The system shall support secure PDF download via Android `DownloadManager` or display an in-app viewer intent.
- **FR-ACAD-004:** The system shall restrict study material uploading and deletion to administrators and authorized faculty members.

### 3.11 Administrator Management Suite (FR-ADMN)

- **FR-ADMN-001:** The system shall present an operational overview displaying aggregate statistics: Active Announcements, Upcoming Events, Pending Complaints, and Active Registrations.
- **FR-ADMN-002:** The system shall allow administrators to publish new announcements and flag urgent campus alerts.
- **FR-ADMN-003:** The system shall allow administrators to configure new events and inspect real-time participant rosters.
- **FR-ADMN-004:** The system shall allow administrators to triage, assign, and resolve student grievances.

---

## 4. Non-Functional Requirements

### 4.1 Security Requirements (NFR-SEC)
- **NFR-SEC-001:** All network communication must use Transport Layer Security (TLS 1.3/HTTPS).
- **NFR-SEC-002:** Administrator privileges must be verified server-side through Cloud Firestore Security Rules validating `exists(/databases/$(database)/documents/users/$(request.auth.uid))` with `role == 'admin'`.
- **NFR-SEC-003:** Private student information (phone numbers, email addresses) must not be exposed in public listings such as Lost & Found.
- **NFR-SEC-004:** The Google Maps Android API Key must be restricted in Google Cloud Console using the Android application package name and SHA-1 certificate fingerprint.
- **NFR-SEC-005:** File uploads to Firebase Storage must enforce MIME type whitelisting (images: `image/jpeg`, `image/png`; documents: `application/pdf`) and maximum size constraints (Images $\le 5$ MB, PDFs $\le 25$ MB).

### 4.2 Performance Requirements (NFR-PERF)
- **NFR-PERF-001:** The application cold startup time to the Home Dashboard shall not exceed 2.0 seconds on a standard device.
- **NFR-PERF-002:** List scrolling across Announcements and Events RecyclerViews shall maintain 60 frames per second (fps) without stuttering or dropped frames.
- **NFR-PERF-003:** Firestore queries shall fetch paginated result sets limited to 20 documents per page to conserve network bandwidth and device memory.

### 4.3 Reliability & Availability (NFR-REL)
- **NFR-REL-001:** The system shall leverage Firebase offline persistence to allow reading previously cached announcements and emergency contacts during temporary network drops.
- **NFR-REL-002:** The application shall gracefully handle network errors by displaying meaningful user-facing snackbars or retry views instead of crashing.

### 4.4 Usability & Accessibility (NFR-USE)
- **NFR-USE-001:** All interactive UI controls shall satisfy the minimum touch target dimensions of 48dp $\times$ 48dp.
- **NFR-USE-002:** Text elements shall adhere to WCAG 2.1 AA color contrast ratio (minimum 4.5:1 for normal text against background).
- **NFR-USE-003:** UI layouts shall dynamically adapt across screen densities ranging from hdpi (720p) to xxhdpi (1440p) without clipping text or overlapping views.

### 4.5 Maintainability & Extensibility (NFR-MAINT)
- **NFR-MAINT-001:** The codebase shall strictly follow MVVM architecture with separate Data, Domain (where applicable), and Presentation layers.
- **NFR-MAINT-002:** All layout dimensions, colors, and user-facing text strings must reside in external resource files (`dimens.xml`, `colors.xml`, `strings.xml`). Hardcoded string literals in Kotlin or XML are prohibited.

---

## 5. External Interface Requirements

### 5.1 User Interfaces
- **Theme:** Material Design 3 "Premium Minimal Academic" palette (Deep Navy `#172B4D`, Accent Teal `#168C88`, Soft Light Background `#F6F8FA`, Surface White `#FFFFFF`).
- **Typography:** Android Material Typography System (`HeadlineMedium`, `TitleMedium`, `BodyMedium`, `LabelMedium`).
- **Navigation:** BottomNavigationView for top-level student destinations (`Home`, `Explore`, `Events`, `Resources`, `Profile`) combined with Navigation Component backstack management.

### 5.2 Software Interfaces
- **Google Play Services SDK:** Google Maps API v2 (`com.google.android.gms:play-services-maps`).
- **Firebase Android BOM:**
  - Firebase Authentication (`com.google.firebase:firebase-auth-ktx`)
  - Cloud Firestore (`com.google.firebase:firebase-firestore-ktx`)
  - Firebase Storage (`com.google.firebase:firebase-storage-ktx`)
  - Firebase Cloud Messaging (`com.google.firebase:firebase-messaging-ktx`)
- **Image Loading:** Glide or Coil for image caching and asynchronous rendering.

---

## 6. Assumptions and Dependencies
- Development and evaluation will utilize Android Studio Ladybug/Hedgehog with JDK 17.
- Google Play Services are available on the physical test device or Android Virtual Device (AVD).
- Firebase project configuration file (`google-services.json`) will be provisioned with valid package credentials before live compilation.
