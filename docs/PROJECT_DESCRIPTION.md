# CAMPUS COMPANION — PROJECT DESCRIPTION & SYNOPSIS
## Official Capstone Project Submission Document — MCA 3rd Semester
### GNA University, Sri Hargobindgarh, Phagwara, Punjab

---

## 1. Project Identification & Metadata

- **Project Title:** Campus Companion — Smart Native Android Campus Ecosystem
- **Academic Degree:** Master of Computer Applications (MCA) — 3rd Semester
- **Academic Year:** 2026 – 2027
- **Institution:** GNA University, Phagwara, Punjab
- **Department:** Faculty of Computational Science (FCS)
- **Primary Domain:** Mobile Application Development (Android Native)
- **Application Package ID:** `com.gna.campuscompanion`
- **Backend Infrastructure:** Google Firebase Suite (Project: `campuscompanion-c8061`)
- **Primary United Nations SDG:** **SDG 4 — Quality Education**
- **Supporting United Nations SDGs:** 
  - **SDG 9 — Industry, Innovation & Infrastructure**
  - **SDG 11 — Sustainable Cities & Communities**

---

## 2. Executive Summary & Project Need

In modern tertiary education institutions like GNA University, academic notices, event registrations, club directories, grievance reporting, and study material sharing are fragmented across informal social media groups, ad-hoc chat channels, paper circulars, and disconnected forms.

This fragmentation leads to:
1. **Communication Loss:** Students miss critical examination schedules, campus placement notices, and academic deadlines.
2. **Registration Chaos:** College events and technical workshops experience manual, chaotic registrations with no duplicate or capacity prevention.
3. **Ineffective Grievance Redressal:** Infrastructure complaints and administrative grievances remain untracked with zero accountability.
4. **Scattered Resources:** Verified lecture notes and previous-year question banks are difficult to locate across semesters.

**Campus Companion** addresses these challenges by delivering a secure, centralized, and robust native Android application that unifies student communication, academic resource access, campus navigation, and administrative workflows into a single ecosystem.

---

## 3. Core Modules & Functionality Breakdown

### 3.1 Authentication & Role-Based Access Control (RBAC)
- Secure email/password authentication using Firebase Authentication.
- Strict server-side role separation between `student` and `admin`.
- Self-service password recovery mechanism.
- Quick-fill demo credentials for seamless evaluator evaluation (`student@gna.edu.in` and `admin@gna.edu.in`).

### 3.2 Personalized Student Dashboard
- Prominent urgent alert banners for critical university circulars.
- Personalized welcome interface displaying student name and academic department.
- Quick-access shortcuts to Campus Map, Clubs, Lost & Found, and Grievance Desk.
- Horizontal carousel featuring upcoming college events with real-time seat availability counters.
- Reverse-chronological announcements feed with instant category filtering.

### 3.3 College Announcements & Circulars
- Filterable by 6 distinct categories: `Academic`, `Examination`, `Placement`, `Events`, `General`, and `Urgent`.
- Instant search filter by keyword or subject.
- Full announcement detail view with formatted description and publication date.
- Dedicated administrative interface to draft and broadcast new notices campus-wide.

### 3.4 Events Management & Digital Pass Wallet
- Comprehensive listing of upcoming technical hackathons, cultural festivals, and sports tournaments.
- Interactive detail screen displaying venue, date, time, total seats, and available capacity.
- **Concurrency-Safe Registration:** Driven by an **atomic Firestore transaction** that decrements seats safely and prevents duplicate or overbooked registrations.
- Digital ticket stored directly in the student's **My Passes** wallet tab.
- Admin dashboard to schedule new events, set seat limits, and view attendee lists.

### 3.5 Clubs & Student Societies Hub
- Verified profiles for GNA University clubs:
  - *GNA Coding Society* (Faculty of Computational Science)
  - *Robotics & Automation Club* (Faculty of Engineering, Design & Automation)
  - *Fine Arts & Cultural Forum*
  - *GNA Sports Academy*
- Detailed overview of club objectives, faculty advisor contact information, and upcoming workshops.

### 3.6 Lost & Found Community Hub
- Public board displaying lost and found articles with category filters (`Lost` vs `Found`).
- Item reporting form supporting camera/gallery photo attachments.
- Secure, privacy-preserving claim routing preventing public exposure of private student phone numbers.

### 3.7 Interactive Campus Building Directory & Navigation
- Directory of all key GNA University landmarks:
  - Main Academic Block A, Computing Science Block C, Central Library, Advanced Computing Lab, Cafeteria, Sports Ground, Medical Room.
- **Zero API Key Solution:** Tapping **"Navigate on Campus"** triggers an Android `Intent.ACTION_VIEW` (`geo:31.2232,75.7674?q=...`), immediately opening the official Google Maps app installed on the user's phone for turn-by-turn navigation without requiring paid API keys or credit cards.

### 3.8 24x7 Emergency Speed-Dialing
- High-contrast, easily accessible emergency helplines:
  - Campus Security Control (24x7)
  - University Medical & Health Centre
  - Chief Hostel Warden
  - National Anti-Ragging Helpline
- Tapping any card launches the phone's native dialer via `Intent.ACTION_DIAL`.

### 3.9 4-Stage Student Grievance Redressal
- Structured complaint filing across `Academic`, `Hostel`, `Infrastructure`, `Mess/Canteen`, and `Other` categories.
- Optional photo evidence attachment (compressed and stored via Spark-friendly Base64).
- Unique tracking reference assigned to each grievance (`GRV-2026-XXXX`).
- Visual 4-stage lifecycle timeline: `Submitted` $\rightarrow$ `Under Review` $\rightarrow$ `In Progress` $\rightarrow$ `Resolved`.
- Admin disposition portal to update complaint progress and write official resolution remarks.

### 3.10 Academic Notes & Syllabus Repository
- Subject-wise notes organized by semester (Semester 1 to Semester 6).
- Search study materials by title or course code.
- One-tap PDF preview and secure download.

### 3.11 Administrator Control Center
- Dedicated portal restricted to verified administrators (`admin@gna.edu.in`).
- Real-time telemetry dashboard (Total Notices, Upcoming Events, Open Grievances).
- Publishing controls for new notices, event capacities, grievance dispositions, and study materials.

---

## 4. Key Engineering Solutions to Technical Constraints

| Constraint / Challenge | Solution Implemented |
| :--- | :--- |
| **Google Maps SDK Without API Key** | Developed an in-app campus building directory in `CampusMapActivity.kt` coupled with an explicit Android `geo:` intent. Tapping navigation launches the official Google Maps app for live turn-by-turn routing with zero billing and zero API keys required. |
| **Firebase Storage Without Blaze Plan** | Overcame the paid Blaze plan barrier on the free Spark plan by engineering `ImageUtils.kt`. Images are downscaled to $\le 800\text{px}$ JPEG at 75% quality and stored as Base64 strings directly inside Firestore documents ($\approx 25\text{ KB} - 45\text{ KB}$, well within the 1 MB Firestore document limit). Academic notes use direct Drive links. |
| **Race Conditions in Event Registration** | Integrated `FirebaseFirestore.runTransaction` in `EventsRepository.kt`. The atomic transaction locks and re-reads the event's current registration count inside Firestore, ensures `availableSeats > 0`, decrements the count, and generates the registration record atomically. |

---

## 5. Technology Stack & Architecture

- **Architecture:** Clean Architecture + Model-View-ViewModel (MVVM) + Repository Pattern.
- **Programming Language:** Kotlin 1.9.0 with Kotlin Coroutines & StateFlow.
- **UI Toolkit:** Native Android XML Layouts conforming strictly to **Material Design 3** (M3) with Jetpack **ViewBinding**. *(Zero Jetpack Compose, preserving clean native XML conventions).*
- **Backend Services:** Google Firebase Suite:
  - **Firebase Authentication:** Secure tokenized user identity.
  - **Cloud Firestore:** Real-time NoSQL cloud database.
- **Networking & Media:** Glide 4.16.0 for efficient image caching and rendering.
- **Navigation:** Jetpack Navigation Component with `BottomNavigationView`.
- **Target OS Compatibility:** Min SDK 26 (Android 8.0 Oreo) to Target SDK 34 (Android 14 UpsideDownCake).

---

## 6. Pre-Seeded GNA University Sample Data

On first app initialization, `DataSeeder.kt` writes authentic GNA University records into Cloud Firestore:
- **Faculties:** Faculty of Computational Science (FCS), Faculty of Engineering, Design and Automation (FEDA), Faculty of Business Administration (FBA).
- **Notices:** End-Term Examination Schedule, GNA HackSprint 2026, Annual Sports Meet, Campus Placement Drive.
- **Clubs:** GNA Coding Society, Robotics Club, Cultural Forum.
- **Campus Buildings:** Academic Block A, Block C (FCS), Central Library, Advanced Computing Lab, Cafeteria.
- **Emergency Numbers:** Campus Security, University Medical Centre, Chief Warden.

---

## 7. Project Presentation & Viva Demonstration Script

When demonstrating the application to examiners:

1. **Demonstrate Student Login:**
   - Open app $\rightarrow$ Click **"Quick-Fill Student"** $\rightarrow$ Click **Sign In**.
   - Show the dynamic dashboard with the urgent notice banner and personalized greeting.
2. **Demonstrate Event Booking & Concurrency Protection:**
   - Tap **Events** tab $\rightarrow$ Open *GNA HackSprint 2026* $\rightarrow$ Tap **Register Now**.
   - Show available seats decrement in real time.
   - Switch to **My Passes** tab to show the generated digital pass.
3. **Demonstrate Grievance Lifecycle:**
   - Tap **Explore** $\rightarrow$ Open **Complaints Desk** $\rightarrow$ Tap **+ New Grievance**.
   - Select category `Infrastructure`, write description, attach photo $\rightarrow$ Tap **Submit Complaint**.
   - Open the submitted grievance and highlight the 4-stage visual progress timeline at status `Submitted`.
4. **Demonstrate Zero-API Campus Navigation:**
   - Tap **Explore** $\rightarrow$ Open **Campus Map**.
   - Select *Computing Science Block C* $\rightarrow$ Tap **Navigate on Campus**.
   - Show the device automatically launching Google Maps with the GPS coordinates of GNA University.
5. **Demonstrate Administrator Powers:**
   - Sign out from Profile $\rightarrow$ Click **"Quick-Fill Admin"** $\rightarrow$ Click **Sign In**.
   - Show live analytics dashboard.
   - Open **Manage Complaints** $\rightarrow$ Find the grievance submitted in Step 3 $\rightarrow$ Change status to `In Progress` or `Resolved` with resolution remarks.
   - Log back into the student account to prove the status timeline updated to `Resolved` in real time.

---

## 8. Verification & Compilation Metrics

- **Binary Output:** `D:\MCA_3rd_Sem\CampusAndroidApp\app\build\outputs\apk\debug\app-debug.apk`
- **Binary Size:** **11.37 MB** (11,372,391 bytes)
- **Unit Tests:** `ValidationUnitTest` — 100% Passed
- **Build Status:** `BUILD SUCCESSFUL in 5m 28s`

---

> **Prepared For:** MCA 3rd Semester Capstone Evaluation  
> **Faculty Guide / Coordinator:** Faculty of Computational Science (FCS), GNA University  
