# Screen Inventory & UI States Specification — Campus Companion

## 1. Overview
This document specifies every screen designed for the Campus Companion Android application across both Student and Administrator experiences. Each screen is assigned a unique tracking identifier, defined UI components, supported interactions, target navigation routes, and explicit handling for loading, empty, and error states.

---

## 2. Authentication & Onboarding Module

### SCR-AUTH-01: Splash Screen
- **Role:** Shared (All users)
- **Purpose:** Brand presentation, environment verification, and automated session/token routing.
- **Main UI Elements:** Campus Companion crest/logo, app title ("Campus Companion"), minimal typography tag line ("Smart Campus Ecosystem"), linear progress indicator.
- **User Actions:** None (automatic transition).
- **Navigation Destination:** If authenticated $\rightarrow$ checks role $\rightarrow$ `SCR-MAIN-01` (Student) or `SCR-ADM-01` (Admin); if unauthenticated $\rightarrow$ `SCR-AUTH-02`.
- **Loading State:** Smooth fade-in logo with indeterminate progress bar.
- **Empty State:** N/A.
- **Error State:** Network failure banner with "Retry Connection" button.

### SCR-AUTH-02: Login Screen
- **Role:** Shared
- **Purpose:** Email/password credential verification and role redirection.
- **Main UI Elements:** Header branding, email text field (with format validation), password text field (with toggle password visibility), "Sign In" Material button, "Forgot Password?" text button, "New Student? Register" link.
- **User Actions:** Enter credentials, trigger login, tap forgot password, navigate to registration.
- **Navigation Destination:** On success $\rightarrow$ Role Router; "Forgot Password" $\rightarrow$ `SCR-AUTH-04`; "Register" $\rightarrow$ `SCR-AUTH-03`.
- **Loading State:** Button text replaced with centered CircularProgressIndicator; input fields disabled.
- **Empty State:** N/A.
- **Error State:** Inline error text on input fields ("Invalid email format", "Wrong password"), Snackbar for account lockout or network failure.

### SCR-AUTH-03: Student Registration Screen
- **Role:** Student
- **Purpose:** Self-service registration for college students.
- **Main UI Elements:** Form fields: Full Name, College Email, Roll Number, Department dropdown, Semester dropdown, Password, Confirm Password; "Create Account" button.
- **User Actions:** Input profile details, select department/semester from native bottom sheet / dropdown, submit registration.
- **Navigation Destination:** On success $\rightarrow$ automatically logs in and transitions to `SCR-MAIN-01` (Student Shell).
- **Loading State:** Modal loading dialog or disabled inputs with button progress bar.
- **Empty State:** N/A.
- **Error State:** Highlighted invalid input borders, helper error text under offending fields.

### SCR-AUTH-04: Forgot Password Screen
- **Role:** Shared
- **Purpose:** Dispatching self-service password reset emails.
- **Main UI Elements:** Descriptive instructional header, email input field, "Send Reset Link" button, "Back to Login" navigation icon.
- **User Actions:** Submit email address, return to login.
- **Navigation Destination:** On success $\rightarrow$ shows confirmation banner and returns to `SCR-AUTH-02`.
- **Loading State:** Button progress spinner.
- **Empty State:** N/A.
- **Error State:** "Email not registered" alert or "Network timeout" snackbar.

---

## 3. Student Core & Dashboard Module

### SCR-MAIN-01: Student Main Shell & Bottom Navigation
- **Role:** Student
- **Purpose:** Primary application frame hosting the `NavHostFragment` and Material Design 3 `BottomNavigationView`.
- **Main UI Elements:** Top App Bar (Campus Companion title, notification bell icon, profile avatar), Fragment container, Bottom Navigation Bar with 5 destinations:
  1. `Home` (`SCR-HOME-01`)
  2. `Explore` (`SCR-EXPL-01`)
  3. `Events` (`SCR-EVNT-01`)
  4. `Resources` (`SCR-RES-01`)
  5. `Profile` (`SCR-PROF-01`)
- **User Actions:** Tap bottom navigation items, tap notification icon, tap profile avatar.
- **Navigation Destination:** Transitions between root tab fragments.

### SCR-HOME-01: Student Home Dashboard
- **Role:** Student
- **Purpose:** High-density, personalized campus overview with prioritized information hierarchy.
- **Main UI Elements:**
  - Personalized Greeting Card: "Good Morning, Rohan", semester subtitle, date.
  - Priority Urgent Alert Banner (shown only when `isUrgent == true` notices exist).
  - Quick Action Service Grid (4 circular icon buttons: Campus Map, Emergency SOS, Lost & Found, Complaints).
  - Upcoming Events Horizontal Carousel (cards with date badge, title, venue, and "Register" shortcut).
  - Latest Announcements Section (compact cards showing category badge, title, time ago, "View All" header link).
- **User Actions:** Tap urgent alert $\rightarrow$ open notice detail; tap quick action $\rightarrow$ open respective service; tap event card $\rightarrow$ open event detail; pull down to refresh.
- **Loading State:** Shimmer placeholder cards matching exact dimensions.
- **Empty State:** Clean empty state illustration: "No urgent alerts today. You are all caught up!"
- **Error State:** "Unable to sync dashboard" card with a prominent "Tap to Retry" button.

---

## 4. Announcements Module

### SCR-ANNC-01: Announcements List Screen
- **Role:** Student / Admin
- **Purpose:** Comprehensive browsing, category filtering, and searching of campus circulars.
- **Main UI Elements:** Top search bar with clear button, horizontal scrolling filter chips (`All`, `Academic`, `Examination`, `Placement`, `Events`, `Urgent`), RecyclerView of announcement cards, swipe-to-refresh layout.
- **User Actions:** Filter by category, type search keyword, tap announcement card to view details.
- **Navigation Destination:** Tap item $\rightarrow$ `SCR-ANNC-02`.
- **Loading State:** 4 shimmer placeholder cards.
- **Empty State:** Vector icon with copy: "No announcements found in this category".
- **Error State:** Offline retry banner with error description.

### SCR-ANNC-02: Announcement Detail Screen
- **Role:** Student / Admin
- **Purpose:** Reading the full text and metadata of a specific announcement.
- **Main UI Elements:** Category chip, urgency indicator tag, headline, publication timestamp, publishing department/authority name, full rich text content, attachment button (if PDF/image exists), share icon.
- **User Actions:** Read content, tap attachment to open/download PDF, share notice text via external apps.
- **Loading State:** Centered progress spinner.
- **Empty State:** N/A.
- **Error State:** "Notice not found or deleted" screen with back button.

---

## 5. Events & Registration Module

### SCR-EVNT-01: Events Catalog Screen
- **Role:** Student / Admin
- **Purpose:** Discover upcoming campus workshops, fests, seminars, and technical conferences.
- **Main UI Elements:** Segmented button / tabs: "Upcoming Events" vs "My Registrations", category filter chips, RecyclerView with cards (banner image, date chip, event title, venue, seats remaining badge).
- **User Actions:** Switch between upcoming and registered, filter categories, tap event card.
- **Navigation Destination:** Tap event $\rightarrow$ `SCR-EVNT-02`; tap "My Registrations" $\rightarrow$ `SCR-EVNT-03`.
- **Loading State:** Shimmer image cards with placeholder text lines.
- **Empty State:** "No upcoming events scheduled right now. Check back soon!"
- **Error State:** "Could not load events" error view with retry action.

### SCR-EVNT-02: Event Detail & Registration Screen
- **Role:** Student / Admin
- **Purpose:** Full event agenda, venue details, capacity indicator, and registration gateway.
- **Main UI Elements:** Full-width hero banner image, date & time card, physical venue with "View on Map" shortcut, organizing club/department, detailed agenda, capacity progress bar (`78 / 100 Seats Filled`), floating bottom registration bar with primary CTA: "Register for Free" / "Already Registered" / "Registration Closed".
- **User Actions:** Register for event, cancel registration (if registered), view venue on campus map.
- **Navigation Destination:** On register $\rightarrow$ modal confirmation dialog showing pass details.
- **Loading State:** Shimmer layout over hero image and text blocks.
- **Empty State:** N/A.
- **Error State:** "Event details could not be retrieved" with retry button.

### SCR-EVNT-03: My Registered Events Screen
- **Role:** Student
- **Purpose:** Wallet of confirmed event passes and participation records.
- **Main UI Elements:** RecyclerView of digital passes styled with pass cutouts, event title, date, time, venue, QR code / pass identifier, "Cancel Registration" secondary button.
- **User Actions:** View pass, cancel registration.
- **Loading State:** Shimmer pass cards.
- **Empty State:** "You have not registered for any events yet. Explore upcoming campus fests!"
- **Error State:** Generic retry state.

---

## 6. Clubs & Societies Module

### SCR-CLUB-01: Clubs Directory Screen
- **Role:** Student / Admin
- **Purpose:** Explore official campus clubs, chapters, and societies.
- **Main UI Elements:** Grid or clean vertical list of clubs with emblem, club name, category badge (`Technical`, `Cultural`, `Sports`), student president name, "Learn More" chevron.
- **User Actions:** Tap club card to view profile.
- **Navigation Destination:** `SCR-CLUB-02`.
- **Loading State:** 4 shimmer club cards.
- **Empty State:** "No clubs found matching criteria".
- **Error State:** Retry screen.

### SCR-CLUB-02: Club Profile & Details Screen
- **Role:** Student / Admin
- **Purpose:** Detailed club biography, core leadership team, meeting schedules, and club-hosted events.
- **Main UI Elements:** Club banner and emblem, about narrative, faculty coordinator & student lead contact card, meeting time & room location, upcoming events hosted by this club list, "Contact Club" email intent button.
- **User Actions:** Read bio, launch email to club lead, tap hosted event $\rightarrow$ `SCR-EVNT-02`.
- **Loading State:** Standard shimmer layout.
- **Empty State:** Hosted events list shows "No upcoming events currently scheduled by this club".
- **Error State:** Error view.

---

## 7. Lost and Found Module

### SCR-LOST-01: Lost and Found Directory Screen
- **Role:** Student / Admin
- **Purpose:** Community board of reported misplaced or recovered items.
- **Main UI Elements:** Tab selector: "Lost Items" vs "Found Items", category filter chips (`Electronics`, `ID / Docs`, `Keys`, `Books`), item cards with photo thumbnail, title, location, date, status pill (`Open` / `Resolved`), Floating Action Button (FAB) "+" to report an item.
- **User Actions:** Toggle tabs, filter categories, tap item $\rightarrow$ `SCR-LOST-02`, tap FAB $\rightarrow$ `SCR-LOST-03`.
- **Loading State:** Shimmer item cards.
- **Empty State:** "No lost items reported currently. That's good news!"
- **Error State:** Error state with retry action.

### SCR-LOST-02: Lost/Found Item Detail Screen
- **Role:** Student / Admin
- **Purpose:** Full photographic and descriptive breakdown of reported item with safe claim button.
- **Main UI Elements:** Full photo viewer (or placeholder icon if no photo), status badge, title, detailed physical markers description, date reported, campus location, reporter display name (masked), "This is Mine / Claim Item" button (or "Mark as Resolved" for item owner/admin).
- **User Actions:** Tap claim button $\rightarrow$ opens secure in-app message prompt to verify ownership; owner marks item as resolved.
- **Loading State:** Shimmer container.
- **Empty State:** N/A.
- **Error State:** "Item not found or has been removed."

### SCR-LOST-03: Report Lost / Found Item Screen
- **Role:** Student
- **Purpose:** Submission form to report a misplaced or discovered campus article.
- **Main UI Elements:** Segmented toggle: "I Lost Something" vs "I Found Something", Title input field, Category dropdown, Date picker, Specific Location input, Detailed description input, Image picker button with live preview thumbnail, "Submit Report" button.
- **User Actions:** Fill details, select date, take or pick photo, submit report.
- **Loading State:** Uploading image progress bar with status text ("Uploading image...").
- **Empty State:** N/A.
- **Error State:** Field validation banners ("Please enter location", "Title is required").

---

## 8. Campus Map & Navigation Module

### SCR-MAP-01: Interactive Campus Map Screen
- **Role:** Student / Admin
- **Purpose:** Spatial navigation and landmark discovery across the college campus.
- **Main UI Elements:** Full-screen Google Map with Deep Navy map theme, top horizontal category filter pills (`All`, `Academic`, `Labs`, `Library`, `Canteen`, `Admin`), search building text bar, My Location floating button, Zoom controls, interactive custom POI marker pins.
- **User Actions:** Pan, pinch-zoom, filter categories, tap marker to reveal bottom sheet.
- **Navigation Destination:** Tap marker $\rightarrow$ expands `SCR-MAP-02` (POI Detail Bottom Sheet).
- **Loading State:** Centered progress spinner over map container.
- **Empty State:** N/A.
- **Error State:** "Google Play Services or Maps unavailable" placeholder with direct coordinates list fallback.

### SCR-MAP-02: Campus POI Detail Bottom Sheet
- **Role:** Student / Admin
- **Purpose:** Quick architectural and functional summary of a selected campus building.
- **Main UI Elements:** Building photo, building title (e.g. "Computer Science & IT Block"), block identifier, departments housed list, floor-by-floor directory, opening hours, "Navigate with Google Maps" primary action button.
- **User Actions:** Read floor directory, tap navigation button $\rightarrow$ launches Google Maps turn-by-turn navigation intent.
- **Loading State:** Bottom sheet shimmer placeholders.
- **Empty State:** N/A.
- **Error State:** N/A.

---

## 9. Emergency Services Module

### SCR-EMRG-01: Emergency Contacts Screen
- **Role:** Student / Admin
- **Purpose:** Direct access to life-safety, medical, security, and grievance helplines.
- **Main UI Elements:** Red urgency header banner: "Emergency Response & Campus Helplines", grouped cards:
  - Campus Security Control Room (24x7)
  - Campus Health Center & Ambulance
  - Women's Safety & Anti-Ragging Cell
  - Chief Proctor & Student Welfare Desk
  - Boys' & Girls' Hostel Wardens
  Each card features desk name, operating hours, phone number, physical room location, and a prominent red "Call Now" button.
- **User Actions:** Tap "Call Now" $\rightarrow$ launches Android dialer with number pre-filled.
- **Loading State:** Shimmer cards.
- **Empty State:** Fallback static emergency numbers if Firestore fails to load.
- **Error State:** Fallback cached numbers rendered with offline warning.

---

## 10. Student Grievances & Complaints Module

### SCR-COMP-01: Complaints Dashboard Screen
- **Role:** Student
- **Purpose:** Track status of submitted grievances and initiate new complaints.
- **Main UI Elements:** Filter chips by status (`All`, `Under Review`, `In Progress`, `Resolved`), list of complaint cards displaying tracking ID (`GRV-2026-1042`), category badge, submission date, status chip (color-coded), FAB "+" to file new complaint.
- **User Actions:** Tap complaint card $\rightarrow$ `SCR-COMP-02`, tap FAB $\rightarrow$ `SCR-COMP-03`.
- **Loading State:** Shimmer list items.
- **Empty State:** "No grievances submitted. Campus facilities are running smoothly!"
- **Error State:** Retry screen.

### SCR-COMP-02: Complaint Detail & Tracking Screen
- **Role:** Student / Admin
- **Purpose:** Step-by-step audit timeline of grievance resolution and admin remarks.
- **Main UI Elements:** Tracking ID header, status timeline widget with 4 nodes (`Submitted` $\rightarrow$ `Under Review` $\rightarrow$ `In Progress` $\rightarrow$ `Resolved`), category, location, issue description, attached photo proof (with zoom dialog), Administrator Disposition Remarks box with date.
- **User Actions:** View timeline, inspect photo, read official feedback.
- **Loading State:** Shimmer progress.
- **Empty State:** N/A.
- **Error State:** "Grievance details unavailable."

### SCR-COMP-03: New Complaint Submission Screen
- **Role:** Student
- **Purpose:** Formal submission of an infrastructure, academic, or facility issue.
- **Main UI Elements:** Category dropdown (`Infrastructure`, `Academic`, `Laboratory`, `Hostel`, `Canteen`, `Cleanliness`), specific campus location input, detailed description multi-line text field (minimum 10 characters), photo attachment box (camera or gallery), disclaimer on official complaints, "Submit Grievance" button.
- **User Actions:** Fill form, attach photo, submit grievance.
- **Loading State:** Disabled form with upload progress dialog.
- **Empty State:** N/A.
- **Error State:** Helper text on empty required fields.

---

## 11. Academic Resources Module

### SCR-RES-01: Academic Notes Catalog Screen
- **Role:** Student / Admin
- **Purpose:** Structured repository of course notes, syllabus copies, and previous year question papers.
- **Main UI Elements:** Search bar by subject or topic, hierarchical filter dropdowns: Course (`MCA`), Semester (`1` to `6`), Subject list chips, list of study material cards (title, subject, file type badge [PDF], file size, upload date, download icon button).
- **User Actions:** Filter semester and subject, search notes, tap download icon to save PDF.
- **Loading State:** Shimmer document cards.
- **Empty State:** "No study materials uploaded for this subject yet."
- **Error State:** Network retry view.

---

## 12. Student Profile & Settings Module

### SCR-PROF-01: Student Profile Screen
- **Role:** Student
- **Purpose:** View personal academic details, access app settings, and trigger secure sign-out.
- **Main UI Elements:** Profile avatar with edit button, student full name, roll number, department and semester subtitle, email address, phone number, quick links:
  - "My Event Registrations"
  - "My Submitted Grievances"
  - "App Preferences / Theme"
  - "About Campus Companion & SDG Commitment"
  - "Sign Out" red button
- **User Actions:** Tap edit profile $\rightarrow$ `SCR-PROF-02`, tap quick links, trigger sign-out with confirmation dialog.
- **Navigation Destination:** Sign out $\rightarrow$ returns to `SCR-AUTH-02` (Login).
- **Loading State:** Shimmer avatar and text lines.
- **Empty State:** N/A.
- **Error State:** Profile refresh error snackbar.

### SCR-PROF-02: Edit Profile Screen
- **Role:** Student
- **Purpose:** Update personal contact details and avatar photo.
- **Main UI Elements:** Avatar image selector, Full Name input, Semester selector, Phone Number input, "Save Changes" button. (Email and Roll Number remain read-only for academic integrity).
- **User Actions:** Pick avatar image, update details, save changes.
- **Loading State:** Button progress spinner.
- **Empty State:** N/A.
- **Error State:** Input validation warnings.

---

## 13. Administrator Management Suite Module

### SCR-ADM-01: Admin Main Dashboard Screen
- **Role:** Admin
- **Purpose:** Centralized operational overview and quick management actions.
- **Main UI Elements:** Admin greeting, metrics overview grid (4 cards: Active Announcements, Upcoming Events, Pending Complaints, Total Registrations), quick management action buttons (Create Notice, Schedule Event, Triage Complaints, Upload Study Notes), recent activity feed.
- **User Actions:** Tap metric card to open respective management list, tap quick action to launch creation modal.
- **Navigation Destination:** Announcements $\rightarrow$ `SCR-ADM-02`, Events $\rightarrow$ `SCR-ADM-03`, Complaints $\rightarrow$ `SCR-ADM-04`, Resources $\rightarrow$ `SCR-ADM-05`.
- **Loading State:** Shimmer grid.
- **Empty State:** N/A.
- **Error State:** Retry screen.

### SCR-ADM-02: Admin Announcements Management Screen
- **Role:** Admin
- **Purpose:** Authoring, publishing, editing, and deleting campus notices.
- **Main UI Elements:** List of active announcements with edit and delete action icons, FAB "+" to create new announcement, filter by category.
- **User Actions:** Tap FAB $\rightarrow$ open notice composer dialog, tap edit/delete.

### SCR-ADM-03: Admin Events & Attendee Management Screen
- **Role:** Admin
- **Purpose:** Event scheduling, capacity configuration, and participant roster auditing.
- **Main UI Elements:** List of scheduled events with live capacity indicators (`120 / 120 (Full)`), "View Participants" button, "Close Registration" toggle, FAB "+" to schedule new event.
- **User Actions:** View registered students list (names, roll numbers, emails), close event, add event.

### SCR-ADM-04: Admin Grievance Redressal Screen
- **Role:** Admin
- **Purpose:** Triage incoming complaints, update disposition statuses, and publish resolution responses.
- **Main UI Elements:** Segmented status tabs (`Submitted`, `In Progress`, `Resolved`), complaint list with student details and reported location, "Update Status" action dialog (select status, enter official remarks).
- **User Actions:** Change status to `In Progress` or `Resolved`, write explanation remarks.

### SCR-ADM-05: Admin Academic Resource Upload Screen
- **Role:** Admin
- **Purpose:** Publish lecture notes, syllabus guides, and lab manuals.
- **Main UI Elements:** Course dropdown, Semester picker, Subject input, Title input, PDF file attachment picker, "Upload to Repository" button.
- **User Actions:** Attach PDF, fill metadata, trigger upload to Firebase Storage and Firestore.
