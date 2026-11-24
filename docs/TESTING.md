# Testing Strategy & Test Case Specification — Campus Companion

## 1. Testing Philosophy and Strategy

To ensure that **Campus Companion** meets the highest standards of reliability, performance, security, and usability expected of a professional native Android application and an MCA 3rd Semester Capstone project, a multi-tier testing strategy is enforced.

```mermaid
flowchart TD
    subgraph TestingPyramid["Testing Pyramid"]
        E2E["End-to-End System Tests (Firebase & Device Flows)"]
        UI["UI & Navigation Tests (Espresso & Roborazzi)"]
        Integration["Integration Tests (Repository & Local Cache)"]
        Unit["Unit Tests (ViewModels, Use Cases, Validators)"]
    end
    
    Unit --> Integration
    Integration --> UI
    UI --> E2E
```

### Testing Tiers:
1. **Unit Testing:** Validates business logic, state emission in ViewModels, input validation rules, and domain models in isolation using JUnit 4/5, Mockito/MockK, and Turbine for Coroutine Flow testing.
2. **Integration Testing:** Tests interactions between Repositories, Firebase SDK abstractions, and local storage.
3. **UI & Navigation Testing:** Ensures layouts render correctly without clipping, touch targets comply with 48dp guidelines, and navigation backstacks behave predictably using Espresso.
4. **Security & Authorization Testing:** Tests Firestore Security Rules using the Firebase Local Emulator Suite to verify that unauthorized reads/writes are denied.
5. **Network Resilience & Edge Testing:** Evaluates application behavior under Airplane mode, flaky 3G networks, and sudden server error responses.

---

## 2. Test Execution Policy
> [!IMPORTANT]
> In accordance with project integrity rules, **no test case is marked as "Passed" unless it has been physically executed on an active emulator or test suite**. Prior to execution, all test cases remain in **"Planned"** or **"Pending Execution"** status.

---

## 3. Comprehensive Test Case Matrix

| Test Case ID | Module | Test Scenario | Preconditions | Steps | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-AUTH-001** | Auth | Student registration with valid details | App installed, on Registration screen | 1. Enter valid Name, College Email, Roll No, Dept, Semester.<br>2. Enter matching passwords ($\ge 6$ chars).<br>3. Tap "Create Account". | User created in Firebase Auth, `/users/{uid}` created with `role: 'student'`, user navigated to Student Home. | Not executed yet | Planned |
| **TC-AUTH-002** | Auth | Registration with invalid email format | App on Registration screen | 1. Enter invalid email (e.g. `rohan@`).<br>2. Fill other fields.<br>3. Tap "Create Account". | Submission blocked, inline error displayed: "Please enter a valid email address". | Not executed yet | Planned |
| **TC-AUTH-003** | Auth | Registration with mismatched passwords | App on Registration screen | 1. Enter password `Pass@123`.<br>2. Enter confirm password `Pass@456`.<br>3. Tap "Create Account". | Submission blocked, inline error on Confirm Password: "Passwords do not match". | Not executed yet | Planned |
| **TC-AUTH-004** | Auth | Valid login redirecting to Student Dashboard | Student account exists | 1. Enter registered email and password.<br>2. Tap "Sign In". | User authenticated, role verified as `student`, transitions to `StudentMainActivity`. | Not executed yet | Planned |
| **TC-AUTH-005** | Auth | Valid login redirecting to Admin Dashboard | Admin account exists (`role: 'admin'`) | 1. Enter admin credentials.<br>2. Tap "Sign In". | User authenticated, role verified as `admin`, transitions to `AdminMainActivity`. | Not executed yet | Planned |
| **TC-AUTH-006** | Auth | Login with incorrect password | Registered account exists | 1. Enter valid email.<br>2. Enter incorrect password.<br>3. Tap "Sign In". | Error snackbar: "Invalid credentials. Please verify your email and password." | Not executed yet | Planned |
| **TC-AUTH-007** | Auth | Password reset dispatch | Registered account exists | 1. Tap "Forgot Password".<br>2. Enter registered email.<br>3. Tap "Send Reset Link". | Firebase Auth reset email sent, toast confirmation shown, returns to login. | Not executed yet | Planned |
| **TC-AUTH-008** | Auth | Session persistence on app restart | User logged in | 1. Close app from recent apps.<br>2. Re-launch app. | Splash screen detects active token, bypasses login, navigates directly to Home. | Not executed yet | Planned |
| **TC-DASH-001** | Dashboard | Urgent announcement banner visibility | Urgent announcement exists (`isUrgent == true`) | 1. Launch Student Dashboard. | Red priority alert banner appears at top of dashboard with headline and "Read More". | Not executed yet | Planned |
| **TC-DASH-002** | Dashboard | Urgent announcement banner hidden when none | No urgent announcements exist | 1. Launch Student Dashboard. | Urgent banner is hidden; standard layout renders cleanly without awkward gaps. | Not executed yet | Planned |
| **TC-DASH-003** | Dashboard | Quick actions navigation | Dashboard loaded | 1. Tap "Campus Map" icon.<br>2. Tap "Emergency SOS" icon.<br>3. Tap "Lost & Found" icon.<br>4. Tap "Complaints" icon. | Each button transitions directly to the respective feature screen without crashing. | Not executed yet | Planned |
| **TC-ANNC-001** | Announcements | Category chip filtering | Announcements loaded | 1. Tap "Examination" chip.<br>2. Tap "Placement" chip. | List updates immediately to show only notices matching the selected category. | Not executed yet | Planned |
| **TC-ANNC-002** | Announcements | Search keyword filter | Announcements loaded | 1. Enter keyword "Timetable" into search bar. | List filters in real-time to show only notices containing "Timetable" in title/body. | Not executed yet | Planned |
| **TC-EVNT-001** | Events | Single-tap event registration | Event has available seats ($< capacity$) | 1. Open Event Detail.<br>2. Tap "Register for Free". | Atomic transaction commits, seat count increments by 1, button changes to "Registered". | Not executed yet | Planned |
| **TC-EVNT-002** | Events | Overbooking prevention on full event | Event at full capacity (`registeredCount == capacity`) | 1. Open Event Detail. | Button is disabled with label "Registration Closed (Full)"; tap does not submit. | Not executed yet | Planned |
| **TC-EVNT-003** | Events | Duplicate registration prevention | Student already registered for event | 1. Open Event Detail for previously registered event. | Button displays "Already Registered" (disabled) or allows "Cancel Registration". | Not executed yet | Planned |
| **TC-EVNT-004** | Events | Registration cancellation | Student is registered | 1. Tap "Cancel Registration" on ticket pass.<br>2. Confirm dialog. | Registration deleted, event `registeredCount` decrements by 1, pass removed. | Not executed yet | Planned |
| **TC-LOST-001** | Lost & Found | Submit new lost item report | Student logged in | 1. Open "Report Item".<br>2. Select "Lost", enter title, location, date.<br>3. Tap Submit. | Item saved to Firestore `/lostAndFound`, appears immediately in "Lost Items" tab. | Not executed yet | Planned |
| **TC-LOST-002** | Lost & Found | Masked contact initiation | Lost item listed | 1. Open item detail.<br>2. Tap "Claim / Contact". | In-app notification prompt sent; reporter's raw phone number is NOT displayed. | Not executed yet | Planned |
| **TC-MAP-001** | Campus Map | Map initialization & POI rendering | Google Play Services available | 1. Open Campus Map tab. | Google Map renders with Deep Navy theme; custom POI marker pins appear. | Not executed yet | Planned |
| **TC-MAP-002** | Campus Map | Marker tap expands building bottom sheet | Map loaded with markers | 1. Tap "Computer Science Block" marker pin. | Bottom sheet expands showing building photo, floor directory, and "Navigate" button. | Not executed yet | Planned |
| **TC-EMRG-001** | Emergency | One-touch speed dialer trigger | On Emergency screen | 1. Tap "Call Security" button on Security card. | Android Phone Dialer opens with campus security number pre-filled in keypad. | Not executed yet | Planned |
| **TC-COMP-001** | Complaints | Submit grievance with description $\ge 10$ chars | Student logged in | 1. Open New Complaint.<br>2. Select category "Laboratory", enter room "CS Lab 3", enter 20-word description.<br>3. Tap Submit. | Grievance created with status `submitted` and tracking ID (e.g. `GRV-2026-1042`). | Not executed yet | Planned |
| **TC-COMP-002** | Complaints | Submit grievance with short description | Student logged in | 1. Enter description "broken".<br>2. Tap Submit. | Validation error: "Description must be at least 10 characters long". | Not executed yet | Planned |
| **TC-COMP-003** | Complaints | Admin updates grievance to Resolved | Admin logged in, grievance submitted | 1. Admin opens grievance in Admin Portal.<br>2. Selects status "Resolved", enters remarks "Replaced switch".<br>3. Saves. | Status updates to `resolved`, resolution timestamp recorded, student timeline reflects change. | Not executed yet | Planned |
| **TC-ACAD-001** | Academic | Filter resources by Semester and Subject | Notes available in database | 1. Select Semester "3".<br>2. Select Subject "Distributed Systems". | List displays only PDFs belonging to Semester 3 Distributed Systems. | Not executed yet | Planned |
| **TC-SEC-001** | Security | Student attempts unauthorized Admin write | Student logged in | 1. Client attempts direct write to `/announcements` without admin role. | Cloud Firestore Rules deny operation with `permission-denied` error. | Not executed yet | Planned |
| **TC-OFF-001** | Offline | Offline cached reading | Notices previously loaded | 1. Enable Airplane mode.<br>2. Open Announcements tab. | Previously loaded notices display from Firestore cache with an "Offline" banner. | Not executed yet | Planned |

---

## 4. Device Compatibility Matrix

The application will be evaluated across the following Android configurations:

| Device Profile | Screen Resolution & Density | Android OS Version | API Level | Target Architecture |
| :--- | :--- | :--- | :--- | :--- |
| **Pixel 7 / 8** (Reference Phone) | 1080 $\times$ 2400 (xxhdpi) | Android 14 | API 34 | arm64-v8a / x86_64 |
| **Pixel 4a** (Mid-Range Phone) | 1080 $\times$ 2340 (440dpi) | Android 13 | API 33 | arm64-v8a / x86_64 |
| **Generic 5.5" HD** (Budget Phone) | 720 $\times$ 1280 (xhdpi) | Android 11 | API 30 | arm64-v8a / x86_64 |
| **Minimum Supported Device** | 720 $\times$ 1280 (hdpi) | Android 8.0 (Oreo) | API 26 | arm64-v8a / x86_64 |
| **Pixel Tablet / Large Screen** | 2560 $\times$ 1600 (xhdpi) | Android 14 | API 34 | arm64-v8a / x86_64 |
