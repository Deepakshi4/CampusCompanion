# Product Requirements Document (PRD) — Campus Companion

## 1. Product Overview
**Application Name:** Campus Companion  
**Domain:** Native Mobile Application Development (Higher Education & Campus Life)  
**Target Platform:** Native Android (Min SDK 26 - Android 8.0 Oreo, Target SDK 34 - Android 14)  
**Academic Context:** Master of Computer Applications (MCA) — 3rd Semester Capstone Project  
**Primary SDG Alignment:** SDG 4 (Quality Education)  
**Supporting SDG Alignment:** SDG 9 (Industry, Innovation & Infrastructure), SDG 11 (Sustainable Cities & Communities)  
**Architecture:** Clean Architecture with MVVM (Model-View-ViewModel), Repository Pattern, Jetpack View Binding, and Coroutines/StateFlow.

Campus Companion is a centralized, secure, native Android digital ecosystem that unites college administration, academic departments, clubs, student welfare services, and students into one unified platform.

---

## 2. Product Vision
To empower college students and campus administrators with an intuitive, unified, and dependable digital companion that streamlines campus communication, academic resource discovery, event participation, emergency response, and facility navigation—transforming disjointed university workflows into a frictionless academic journey.

---

## 3. Problem Statement
Contemporary college campuses suffer from severely fragmented information dissemination:
1. **Scattered Information Channels:** Notices are distributed across physical pin-boards, ad-hoc WhatsApp groups, mass emails, and disparate social media pages, leading to missed deadlines and poor awareness.
2. **Event Disconnect:** Campus workshops, technical fests, and cultural seminars rely on manual Google Forms or paper sheets, resulting in registration bottlenecks, missing ticket confirmations, and duplicate registrations.
3. **Clubs & Activities Obscurity:** Students struggle to identify active clubs, core office-bearers, meeting schedules, and recruitment drives.
4. **Inefficient Lost & Found Procedures:** Lost belongings are advertised through unstructured group chats where posts quickly get buried, with zero security for student contact privacy.
5. **Navigational Anxiety:** New students, guest lecturers, and visitors struggle to find lecture halls, departmental labs, cafeterias, and administrative desks.
6. **Inaccessible Emergency Channels:** Medical assistance numbers, campus security desks, and anti-ragging helplines are rarely readily accessible when seconds matter.
7. **Disorganized Grievance Redressal:** Student complaints regarding campus facilities, labs, and cleanliness are submitted informally with no tracking or status transparency.
8. **Academic Material Scarcity:** Access to lecture notes, lab manuals, and previous year question papers is reliant on personal peer networks rather than structured repository access.

---

## 4. Proposed Solution
Campus Companion resolves these friction points through a cohesive native Android mobile application with two strictly separated, role-governed experiences:
- **Student Module:** An informative, distraction-free companion providing personalized dashboards, categorized announcements, real-time event booking, verified club profiles, safe lost-and-found listing, interactive Google Maps campus exploration, emergency speed-dialing, transparent grievance tracking, and curated academic repositories.
- **Administrator Module:** A management console allowing authorized department heads, faculty coordinators, and campus administrators to broadcast announcements, curate events and registrations, moderate clubs, inspect lost-and-found claims, review and resolve student grievances, and upload verified study material.

---

## 5. Product Goals
- **G-1 (Centralization):** 100% aggregation of official campus circulars, events, and resources into one verified digital source.
- **G-2 (Timeliness):** Deliver immediate notice updates and emergency alerts with sub-second retrieval using Cloud Firestore and Firebase Cloud Messaging (FCM).
- **G-3 (Usability & Design Polish):** Adhere to Human-Crafted "Premium Minimal Academic" design principles with an intuitive typography hierarchy, 8dp grid spacing, high accessibility, and zero generic template clutter.
- **G-4 (Reliability & Security):** Enforce strict server-side Role-Based Access Control (RBAC) preventing unauthorized privilege escalation.
- **G-5 (Academic Excellence):** Serve as an exemplar MCA capstone project exhibiting industry-grade Android software engineering and architectural best practices.

---

## 6. Target Users
1. **Undergraduate & Postgraduate Students:** Enrolled students across all semesters and departments seeking timely campus notices, study resources, club activities, event participation, and grievance resolution.
2. **Freshmen / New Entrants:** Newly admitted students requiring campus navigation, facility discovery, and community onboarding.
3. **Student Club Leads & Representatives:** Student coordinators seeking to broadcast club events and recruitment announcements under administrative moderation.
4. **Faculty Coordinators & Department Heads:** Academic personnel who publish official course notices, examination schedules, and subject study materials.
5. **Campus Administrative Officers & Helpdesk:** Administrative staff responsible for grievance tracking, emergency contact maintenance, and campus safety monitoring.

---

## 7. User Personas

### Persona 1: Rohan Sharma (Student — MCA 1st Year)
- **Background:** Newly admitted MCA student unfamiliar with the vast university campus and departmental offices.
- **Needs:** Needs to quickly locate Computer Science Lab 3, download Data Structures lecture notes, and track examination timetable notices.
- **Pain Points:** Misses crucial notices posted on WhatsApp due to message spam; gets lost finding seminar halls.
- **App Usage:** Daily dashboard visits, checking announcements filtered by 'Academic' and 'Examination', campus map navigation, downloading PDF notes.

### Persona 2: Dr. Sunita Mehra (Faculty Coordinator / Administrator)
- **Background:** Associate Professor and Departmental Event Coordinator.
- **Needs:** Needs to publish workshop circulars, enforce a strict cap of 120 seats for a Cloud Computing seminar, and verify registered participants without paper registers.
- **Pain Points:** Overwhelmed by duplicate Google Form submissions; students complaining they never received venue updates.
- **App Usage:** Admin Console, posting categorized announcements, setting event registration caps, monitoring live registrations, updating complaint resolution statuses.

---

## 8. User Pain Points vs Solution Matrix

| Pain Point | Root Cause | Campus Companion Solution |
| :--- | :--- | :--- |
| Missed Examination Circulars | Unstructured social chat groups | Dedicated Announcements module with category filters, priority flags, and FCM push notifications |
| Overbooked Seminars / Lost Passes | Unmonitored Google Forms | Atomically capped Event Registration with instant digital pass confirmation and duplicate protection |
| PII Exposure in Lost & Found | Sharing personal phone numbers on public boards | Safe controlled contact workflow where inquiries are routed securely without broadcasting personal phone numbers |
| Disorientation on Campus | Large multi-block university layout | Interactive Google Maps SDK integration with categorized campus POIs, building highlights, and navigation routes |
| Delayed Grievance Action | Paper complaints or lost emails | Structured Student Grievance tracker with 5-stage status workflow (Submitted, Review, In Progress, Resolved, Rejected) |
| Inaccessible Study Notes | Dependent on individual student notes | Subject-wise, semester-organized Academic Resource repository powered by Cloud Storage and Firestore |

---

## 9. Functional Requirements Overview
- **FR-AUTH:** Authentication & Profile (Email/Password, Forgot Password, Secure Session, Role Resolution).
- **FR-DASH:** Dynamic Personalized Student Dashboard (Priority notices, upcoming registered events, quick action pills, academic shortcuts).
- **FR-ANNC:** College Announcements (Categorized list, urgent flags, rich body, publication dates, administrative CRUD).
- **FR-EVNT:** Event Management & Registration (Event listing, capacity validation, 1-click registration, cancellation, admin attendee export).
- **FR-CLUB:** Clubs & Societies (Club directories, lead contact, activities schedule, admin management).
- **FR-LOST:** Lost & Found Directory (Item reporting with image uploads, status toggles, safe masked contact initiation, admin moderation).
- **FR-MAP:** Interactive Campus Map (Google Maps SDK, categorized POIs: Labs, Libraries, Auditoriums, Canteen, Admin Blocks).
- **FR-EMRG:** Emergency Contacts Directory (Instant one-touch phone dialer for Security, Medical Unit, Warden, Anti-Ragging).
- **FR-COMP:** Grievance & Complaint Redressal (Structured category reporting, photo attachments, status tracking, admin audit responses).
- **FR-ACAD:** Academic Notes & Learning Resources (Semester and subject filtering, PDF previewing, secure download links).
- **FR-ADMN:** Administrative Console (Metrics overview, content moderation, user role validation, grievance disposition).

---

## 10. Non-Functional Requirements
- **NFR-PERF (Performance):** Cold app startup time < 2.0s on standard Android devices. Firestore query response time < 800ms under 4G connectivity.
- **NFR-SEC (Security):** Strict Firestore Security Rules validating `request.auth != null` and role verification via verified Firestore records; no reliance on client-side state for authorization.
- **NFR-REL (Reliability):** 99.5% uptime backed by Google Firebase infrastructure. Graceful offline network detection and caching.
- **NFR-USE (Usability):** Adherence to Material Design 3 guidelines, 8dp touch target grid, minimum 48x48dp clickable targets, WCAG AA color contrast compliance.
- **NFR-COMPAT (Compatibility):** Support for Android OS 8.0 (API Level 26) through Android OS 14 (API Level 34), accommodating varied screen densities (hdpi to xxhdpi).

---

## 11. Student User Journey
1. **Onboarding & Auth:** Student opens app $\rightarrow$ Splash Screen validates existing token $\rightarrow$ If unauthenticated, displays Welcome/Login $\rightarrow$ Student signs in with college email.
2. **Dashboard Overview:** Student lands on Home Dashboard $\rightarrow$ Sees personalized greeting, top urgent campus alert, next upcoming event countdown, and quick service shortcuts.
3. **Service Discovery:** Student switches to Bottom Navigation tabs (`Home`, `Explore`, `Events`, `Resources`, `Profile`) or taps Quick Actions for Lost & Found, Complaints, Map, or Emergency.
4. **Action Fulfillment:**
   - Registers for an IEEE Seminar with immediate confirmation.
   - Submits a broken lab equipment complaint and receives a tracking ticket.
   - Downloads 3rd Sem Distributed Systems lecture slides.

---

## 12. Administrator User Journey
1. **Privileged Auth:** Administrator logs in $\rightarrow$ System verifies `role == 'admin'` in `users` collection $\rightarrow$ Directs to Admin Portal with management privileges.
2. **Operations Dashboard:** Admin views real-time metrics (Total Active Students, Open Complaints, Today's Events, Active Announcements).
3. **Content Publishing & Moderation:**
   - Publishes End-Term Examination Timetable with category `Examination` and `isUrgent = true`.
   - Reviews incoming student grievances, updates ticket status from `Submitted` to `In Progress`, and appends an administrative remark.
   - Moderates a suspicious Lost & Found item.

---

## 13. Complete Feature Breakdown

### 13.1 Authentication & Role Management
- Firebase Auth Email/Password integration.
- Automated role assignment: default new self-registrations receive `role: "student"`. Administrator accounts are provisioned via verified backend seed or administrative invitation.
- Password reset email delivery through Firebase Auth.
- Profile picture uploads to Firebase Storage with thumbnail generation.

### 13.2 Student Dashboard
- High-priority banner alert carousel (filtered where `isUrgent == true`).
- Quick-access service grid: Campus Map, Emergency SOS, Lost & Found, Complaints.
- Upcoming events horizontal preview.
- Latest academic announcements list with "View All" transition.

### 13.3 Announcements System
- Categories: Academic, Examination, Placement, Events, General, Urgent.
- Search by keyword and category chips filtering.
- Admin creation dialog with category selector, urgency switch, and attachment options.

### 13.4 Events & Registration Workflow
- Event details: Title, description, banner image, date, start/end time, venue, coordinator contact, total seats, registered count.
- Concurrency-safe registration: checks `registeredCount < capacity` before committing.
- Prevention of duplicate registrations per student UID.
- Student "My Registrations" view with pass cancellation support.

### 13.5 Clubs & Societies
- Profiles for Technical Club, Cultural Club, Sports Club, Photography Club, Literary Club, Entrepreneurship Cell.
- Member lead information, social links, recurring activities, and upcoming club-hosted events.

### 13.6 Lost & Found
- Tabbed interface: "Lost Items" and "Found Items".
- Report Submission form: item title, category (Electronics, Documents, Personal, Books, Keys), date lost/found, campus location, description, photo upload.
- Safe Contact: Inquirer sends an in-app claim request routed to the finder's registered account without disclosing raw phone numbers.

### 13.7 Interactive Campus Map
- Google Maps SDK v2 implementation with custom map styling matching the Deep Navy palette.
- Categorized campus POI markers (Academic Blocks, Labs, Library, Canteen, Auditorium, Sports Complex, Medical Unit).
- POI detail bottom sheet with photos, opening hours, floor directory, and navigation route link.

### 13.8 Emergency Directory
- One-touch direct dialing via Android `ACTION_DIAL` intent (safe, non-invasive permission).
- Categorized emergency desks: Campus Security Main Gate, Health Center / Ambulance, Women's Helpline / Anti-Ragging, Chief Proctor Office, IT Helpdesk.

### 13.9 Grievance & Complaint Redressal
- Category selection: Infrastructure, Academic, Laboratory, Hostel, Canteen, Sanitation.
- Photo attachment proof via Firebase Storage.
- Real-time status tracker timeline with visual status indicators (Submitted $\rightarrow$ Under Review $\rightarrow$ In Progress $\rightarrow$ Resolved / Rejected).
- Admin resolution comments visible to the reporting student.

### 13.10 Academic Notes & Resources
- Multi-tier filtering by Course/Degree (MCA, B.Tech, etc.), Semester (1 through 6), and Subject.
- Material item attributes: Title, Subject, Uploaded By, File Size, File Format (PDF), Upload Date.
- Embedded PDF Viewer intent or secure download via Android DownloadManager.

---

## 14. User Stories

| ID | As a... | I want to... | So that... |
| :--- | :--- | :--- | :--- |
| **US-01** | Student | Register with my college email | I have an authenticated account to access campus services |
| **US-02** | Student | View urgent examination notices on my home dashboard | I never miss mandatory exam registration deadlines |
| **US-03** | Student | Register for a campus hackathon with a single tap | My seat is confirmed and I receive a digital event pass |
| **US-04** | Student | Report a lost student ID card with location details | Anyone who finds it can securely notify me |
| **US-05** | Student | Find the Central Library on the interactive map | I can navigate directly without asking around |
| **US-06** | Student | Call the campus medical room with one tap | I can get immediate first-aid assistance in an emergency |
| **US-07** | Student | Submit a complaint regarding broken computers in Lab 2 | Lab technicians can repair them and I can track progress |
| **US-08** | Student | Download Cloud Computing lecture notes | I can prepare for internal assessments offline |
| **US-09** | Admin | Post an official placement drive announcement | All eligible students receive immediate notification |
| **US-10** | Admin | Review pending student complaints and mark them Resolved | The campus maintenance team remains accountable |

---

## 15. Acceptance Criteria (Examples)

### AC-EVNT-01: Event Registration Limit Enforcement
- **Given** an event has a capacity of 100 participants and currently 99 students are registered.
- **When** student A registers, their registration must succeed, and `registeredCount` becomes 100.
- **Then** when student B attempts to register, the UI button must display "Event Full", disable submission, and return an explanatory message "Registration Closed: Maximum capacity reached".

### AC-AUTH-02: Role Privilege Verification
- **Given** a registered user with `role: "student"`.
- **When** the user attempts to invoke administrator Firestore write operations (e.g. creating an announcement).
- **Then** the Firestore backend Security Rules must immediately reject the operation with `permission-denied`, even if the client app was tampered with.

---

## 16. Feature Priorities (MoSCoW)
- **Must Have (MVP):**
  - Firebase Authentication (Login, Register, Reset, Profile, Role Enforcement).
  - Student Dashboard with announcements, quick actions, and upcoming events.
  - College Announcements (Categorized, search, admin CRUD).
  - Events Management & Registration (Browse, detail, 1-click register, capacity check).
  - Emergency Contacts with 1-tap dialer.
  - Campus Map with marked campus landmarks.
  - Academic Resources repository (subject/semester filtering, PDF download).
  - Student Complaints Redressal with 5-stage status tracking.
  - Admin Dashboard & moderation controls for notices, events, and complaints.
- **Should Have:**
  - Lost & Found directory with image uploads and safe contact messaging.
  - Clubs & Societies directory with activity schedules.
  - FCM push notifications for urgent alerts.
- **Could Have:**
  - In-app PDF viewer rendering.
  - Dark mode support tailored to Deep Navy aesthetic.
- **Won't Have in MVP:**
  - In-app payment gateway for paid events (all campus events are free in MVP).
  - Full peer-to-peer real-time chat (avoiding security/moderation risks).

---

## 17. MVP Scope
The initial MVP will deliver a fully functional native Android app containing all **Must Have** and **Should Have** modules, connected to live Firebase services (Auth, Firestore, Storage) with verified sample campus data for demonstration.

---

## 18. Future Enhancements
- Biometric authentication (Fingerprint / Face Unlock).
- Integration with University ERP / Attendance Management API.
- Offline-first Room database sync for cached announcement reading.
- Dynamic indoor map navigation for multi-floor academic blocks.

---

## 19. Assumptions
- Students possess Android devices running Android 8.0 (API 26) or higher.
- Reliable internet connectivity is available across campus via Wi-Fi or cellular networks.
- A single Google Cloud / Firebase project will host Auth, Firestore, and Storage.

---

## 20. Constraints
- Must be a Native Android application written in Kotlin using XML layouts and Material Design 3.
- No Jetpack Compose, Flutter, or React Native.
- Must operate within Firebase Spark/Blaze free tier quotas during academic development and evaluation.

---

## 21. Success Metrics
- 0 critical crashes during full workflow regression runs.
- 100% test pass rate for authentication, event registration, and role enforcement.
- Sub-200ms UI response time on standard recycler list scrolls.
- Complete adherence to MCA Capstone evaluation rubrics.

---

## 22. Risks and Mitigation
- **Risk 1:** Firebase quota exhaustion during testing.  
  *Mitigation:* Implement Firestore query limits (e.g., `.limit(20)`) and local in-memory caching.
- **Risk 2:** Unintended administrative access.  
  *Mitigation:* Backend Firestore security rules enforcing verified `users/{uid}` role claims.
- **Risk 3:** Google Maps API Key exposure.  
  *Mitigation:* Restrict API Key in Google Cloud Console by Android package name (`com.campus.companion`) and SHA-1 certificate fingerprint.

---

## 23. SDG Alignment

```mermaid
flowchart TD
    SDG4["SDG 4: Quality Education"]
    SDG9["SDG 9: Industry, Innovation & Infrastructure"]
    SDG11["SDG 11: Sustainable Cities & Communities"]
    
    SDG4 --> A["Equitable academic resource sharing"]
    SDG4 --> B["Centralized notices & workshop participation"]
    
    SDG9 --> C["Modern native mobile campus infrastructure"]
    SDG9 --> D["Paperless digital grievance & registration workflows"]
    
    SDG11 --> E["Safe campus environment via Emergency SOS"]
    SDG11 --> F["Efficient physical campus navigation"]
```
