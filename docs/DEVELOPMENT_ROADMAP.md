# Development Roadmap & Implementation Plan — Campus Companion

## 1. Roadmap Overview & Phasing Strategy

The development of **Campus Companion** is structured into **10 sequential phases**. Each phase is defined with clear deliverables, technical dependencies, completion criteria, and rigorous verification requirements.

This ensures a robust, production-grade Android application engineered with high quality, architectural stability, and visual polish for the MCA 3rd Semester Capstone submission.

```mermaid
flowchart LR
    P1["Phase 1: Blueprint & Foundation"] --> P2["Phase 2: Design System"]
    P2 --> P3["Phase 3: Auth & RBAC"]
    P3 --> P4["Phase 4: Student Dashboard"]
    P4 --> P5["Phase 5: Campus Core Services"]
    P5 --> P6["Phase 6: Academic Services"]
    P6 --> P7["Phase 7: Admin Portal"]
    P7 --> P8["Phase 8: Firebase Security"]
    P8 --> P9["Phase 9: QA & Testing"]
    P9 --> P10["Phase 10: Release & Submission"]
```

---

## 2. Detailed Phase Specifications

### Phase 1 — Repository Analysis, Foundation & Baseline Architecture
- **Objective:** Establish the verified project baseline, initialize Gradle build scripts, configure SDK targets, and establish directory modularity.
- **Deliverables:**
  - Complete repository inspection report (verified clean state).
  - Complete project blueprints and architectural specifications (`PRD.md`, `SRS.md`, `ARCHITECTURE.md`, `DATABASE_DESIGN.md`, `SECURITY.md`, `SCREEN_INVENTORY.md`, `USER_FLOWS.md`, `DEVELOPMENT_ROADMAP.md`, `TESTING.md`).
  - Standardized Android package structure (`data`, `domain`, `presentation`, `utils`, `navigation`).
  - Baseline `build.gradle.kts` / `build.gradle` configuration with dependencies for ViewBinding, Material 3, Navigation Component, Coroutines, and Firebase BOM.
- **Dependencies:** Android Studio, JDK 17, Android SDK API 34.
- **Completion Criteria:** Documentation finalized; baseline project compiles without syntax or dependency errors.
- **Verification:** `gradlew assembleDebug` or compilation dry-run check.

---

### Phase 2 — Design System, Theming & Reusable UI Components
- **Objective:** Establish the "Premium Minimal Academic" visual identity with strict adherence to Material Design 3 and human-crafted design guidelines.
- **Deliverables:**
  - Color palette resource definitions in `res/values/colors.xml` (Deep Navy `#172B4D`, Accent Teal `#168C88`, Soft Background `#F6F8FA`, Surface `#FFFFFF`, Semantic Success/Warning/Error).
  - Material 3 Typography system and text appearances in `res/values/typography.xml`.
  - Spacing and dimension scale (4dp/8dp grid) in `res/values/dimens.xml`.
  - Reusable component styles: Primary/Secondary Buttons, Input Fields (`TextInputLayout`), Filter Chips, Cards, Badges, and Bottom Sheets in `res/values/styles.xml` & `res/values/themes.xml`.
  - Shimmer placeholder drawable layouts for consistent loading states.
  - Standard empty-state and error-state layout includes (`layout_empty_state.xml`, `layout_error_state.xml`).
- **Dependencies:** Phase 1 completion.
- **Completion Criteria:** Design system resources compile cleanly; all preview layouts render the exact Deep Navy academic palette with proper contrast.
- **Verification:** Visual layout inspection and layout inflation tests.

---

### Phase 3 — Authentication, Session Management & Role Enforcement
- **Objective:** Implement complete student and administrator authentication lifecycle powered by Firebase Auth.
- **Deliverables:**
  - `SplashActivity` with session token verification and role-based routing.
  - `LoginActivity` with email/password validation and "Forgot Password" integration.
  - `RegisterActivity` for students with department and semester selection.
  - `ForgotPasswordActivity` for self-service password reset.
  - `AuthRepository` and `AuthViewModel` managing `UiState<User>`.
  - Firestore role retrieval (`/users/{uid}`) to navigate users to `StudentMainActivity` vs `AdminMainActivity`.
- **Dependencies:** Phase 2 completion.
- **Completion Criteria:** New students can register and immediately log in; password reset sends valid email; sessions persist across app restarts; role-based routing functions accurately.
- **Verification:** Unit tests for input validation; emulator verification of login, registration, and logout flows.

---

### Phase 4 — Student Shell, Bottom Navigation & Home Dashboard
- **Objective:** Build the primary student container and the dynamic, prioritized home dashboard.
- **Deliverables:**
  - `StudentMainActivity` hosting `NavHostFragment` and Material 3 `BottomNavigationView` with 5 main destinations (`Home`, `Explore`, `Events`, `Resources`, `Profile`).
  - `HomeFragment` and `HomeViewModel`.
  - Personalized student header (name, semester, greeting).
  - Dynamic Priority Alert Banner (rendered only when `isUrgent == true` notices exist).
  - Quick Action Service Grid (Campus Map, Emergency SOS, Lost & Found, Complaints).
  - Upcoming Events horizontal carousel with seat availability pills.
  - Latest Announcements preview with "View All" transition.
  - Pull-to-refresh synchronization.
- **Dependencies:** Phase 3 completion.
- **Completion Criteria:** Bottom navigation transitions smoothly without fragment re-creation; dashboard renders realistic sample campus data; urgent notices trigger visual urgency.
- **Verification:** Navigation backstack testing, shimmer loading verification, pull-to-refresh validation.

---

### Phase 5 — Campus Core Services
- **Objective:** Develop core campus engagement and facility modules.
- **Deliverables:**
  - **Announcements Module:** `AnnouncementsFragment`, category filtering chips (`All`, `Academic`, `Examination`, `Placement`, `Events`, `Urgent`), search filter, announcement detail screen with rich body text.
  - **Events Module:** `EventsFragment`, event card listing with seat indicators, `EventDetailFragment` with full description and venue info.
  - **Clubs Module:** `ClubsFragment`, club cards (`Technical`, `Cultural`, `Sports`, `Literary`), `ClubDetailFragment` with coordinator contacts and hosted events.
  - **Lost & Found Module:** `LostFoundFragment` with "Lost" vs "Found" tabs, `LostFoundDetailFragment` with safe claim masking, `ReportItemActivity` with photo attachment.
  - **Emergency Services Module:** `EmergencyFragment` with categorized helpline cards and 1-tap direct phone dialer intent (`Intent.ACTION_DIAL`).
  - **Campus Map Module:** `CampusMapFragment` embedding Google Maps SDK with Deep Navy style, categorized campus POIs (CS Block, Library, Canteen, Auditorium), and POI detail bottom sheet with navigation launcher.
- **Dependencies:** Phase 4 completion.
- **Completion Criteria:** All core campus screens operational; category filtering performs instantaneously; emergency dialer triggers phone app; map renders pins and building details cleanly.
- **Verification:** Filter state tests, Google Maps rendering checks, emergency dialer intent tests.

---

### Phase 6 — Academic & Student Welfare Services
- **Objective:** Implement academic resource discovery, complaint tracking, and concurrency-safe event registration.
- **Deliverables:**
  - **Event Registration System:** Atomic seat reservation transaction (`runTransaction`), duplicate registration check, digital event pass generation, and "My Registrations" view.
  - **Student Grievance System:** `ComplaintsFragment`, multi-status filter (`Submitted`, `Under Review`, `In Progress`, `Resolved`), `NewComplaintActivity` with category selection and optional image attachment, `ComplaintDetailFragment` with 4-stage visual progress timeline.
  - **Academic Notes System:** `AcademicResourcesFragment`, course/semester/subject selector, study material cards, secure download integration via Android `DownloadManager`.
- **Dependencies:** Phase 5 completion.
- **Completion Criteria:** Seat limits strictly enforced; duplicate registrations prevented; complaints transition smoothly through statuses with admin remarks; academic PDFs trigger download.
- **Verification:** Race-condition testing for event booking, grievance state transition testing, file download validation.

---

### Phase 7 — Administrator Module & Management Portal
- **Objective:** Build the privileged management portal for campus administrators and faculty coordinators.
- **Deliverables:**
  - `AdminMainActivity` with navigation drawer or segmented management hub.
  - `AdminDashboardFragment` with live metric summaries (Active Announcements, Upcoming Events, Pending Complaints, Total Registrations).
  - Announcement Management: Notice composer with category selector, urgency switch, and attachment options; notice delete/edit controls.
  - Event Management: Event creator with capacity configuration; participant roster view with student roll numbers and emails.
  - Grievance Redressal Portal: Complaint triage list, status updater (`In Progress`, `Resolved`, `Rejected`), and formal resolution remarks composer.
  - Academic Resource Uploader: Courseware upload screen with PDF attachment.
- **Dependencies:** Phase 6 completion.
- **Completion Criteria:** Administrator actions reflect immediately in the database; students see updated notices and resolved complaint statuses in real time.
- **Verification:** Admin RBAC verification, notice publishing tests, grievance resolution workflow validation.

---

### Phase 8 — Cloud Services Integration & Hardened Security Rules
- **Objective:** Deploy production Firebase Security Rules and integrate Cloud Messaging (FCM).
- **Deliverables:**
  - Verified `firestore.rules` preventing unauthorized writes and enforcing student/admin boundaries.
  - Verified `storage.rules` enforcing MIME type whitelisting and file size caps.
  - `CampusFirebaseMessagingService` handling incoming notifications and creating high-priority Android Notification Channels (`channel_urgent`, `channel_events`, `channel_complaints`).
  - Topic subscription logic (`topic_general_announcements`, `topic_urgent_alerts`).
- **Dependencies:** Phase 7 completion.
- **Completion Criteria:** Tampered client requests are rejected by Firestore; notifications display formatted heads-up alerts with deep-link navigation.
- **Verification:** Security rules simulator testing, unauthorized write rejection tests, push notification payload tests.

---

### Phase 9 — Testing, Quality Assurance & Refinement
- **Objective:** Conduct exhaustive functional, UI, and performance verification across physical devices and emulators.
- **Deliverables:**
  - Execution of complete Test Matrix defined in `TESTING.md`.
  - Memory leak detection and lifecycle verification using Android Profiler.
  - Offline resilience audit (behavior under Airplane mode).
  - Accessibility audit (color contrast, touch targets, screen reader labels).
  - Zero critical crashes or ANRs (Application Not Responding).
- **Dependencies:** Phase 8 completion.
- **Completion Criteria:** 100% of Must-Have test cases pass; no unhandled exceptions in logcat; smooth 60fps scrolling.
- **Verification:** Full automated and manual regression suite execution.

---

### Phase 10 — Final Build, Performance Audit & Submission Handover
- **Objective:** Finalize production debug build, compile project documentation, and prepare academic presentation artifacts.
- **Deliverables:**
  - Clean debug and release APK builds (`app-debug.apk`).
  - Final project documentation bundle (`PRD.md`, `SRS.md`, `ARCHITECTURE.md`, `DATABASE_DESIGN.md`, `SECURITY.md`, `SCREEN_INVENTORY.md`, `USER_FLOWS.md`, `DEVELOPMENT_ROADMAP.md`, `TESTING.md`, `CHANGELOG.md`, `README.md`).
  - Architecture diagrams in Mermaid.
  - Verified sample campus dataset (notices, events, clubs, locations, resources).
  - Academic MCA demonstration walkthrough guide.
- **Dependencies:** Phase 9 completion.
- **Completion Criteria:** Repository is self-contained, beautifully documented, builds cleanly from source with zero manual workarounds, and runs smoothly on test devices.
- **Verification:** Clean clone and build verification from terminal.
