# User Flows & State Transitions — Campus Companion

## 1. Overview
This document specifies the interaction flows and state transitions for both Student and Administrator roles in Campus Companion. Every workflow illustrates user decisions, system validations, and backend state modifications using Mermaid sequence and flow diagrams.

---

## 2. Authentication & Onboarding Flow

```mermaid
flowchart TD
    Start(["Launch App"]) --> Splash["Splash Screen (Token Check)"]
    Splash --> AuthCheck{"Valid Session Token?"}
    
    AuthCheck -- Yes --> RoleCheck{"Check User Role in Firestore"}
    RoleCheck -- role == 'student' --> StudentHome["Student Shell (SCR-MAIN-01)"]
    RoleCheck -- role == 'admin' --> AdminHome["Admin Dashboard (SCR-ADM-01)"]
    
    AuthCheck -- No --> Login["Login Screen (SCR-AUTH-02)"]
    Login --> Action{"User Action"}
    
    Action -- "Sign In" --> ValidateCreds["Validate Email & Password Format"]
    ValidateCreds --> CallAuth["Firebase Auth signInWithEmailAndPassword()"]
    CallAuth --> AuthResult{"Auth Succeeded?"}
    AuthResult -- Yes --> RoleCheck
    AuthResult -- No --> ShowAuthErr["Display Error (Wrong Credentials / Network)"]
    
    Action -- "Register" --> RegScreen["Registration Screen (SCR-AUTH-03)"]
    RegScreen --> FillReg["Enter Name, Email, Roll No, Dept, Semester, Password"]
    FillReg --> CallReg["Firebase Auth createUserWithEmailAndPassword()"]
    CallReg --> CreateUserDoc["Firestore: Create /users/{uid} (role: 'student')"]
    CreateUserDoc --> StudentHome
    
    Action -- "Forgot Password" --> ForgotScreen["Forgot Password Screen (SCR-AUTH-04)"]
    ForgotScreen --> SendReset["Firebase Auth sendPasswordResetEmail()"]
    SendReset --> ShowToast["Show 'Reset Email Sent' & Return to Login"]
```

---

## 3. Student Daily Campus Routine Flow

```mermaid
flowchart TD
    StudentLanded["Student lands on Home Dashboard"] --> CheckUrgent{"Any Urgent Notices?"}
    
    CheckUrgent -- Yes --> RenderBanner["Display Top Red Alert Banner"]
    CheckUrgent -- No --> RenderStandard["Display Standard Campus Header"]
    
    RenderBanner --> ActionsGrid["Quick Action Grid & Event Carousel"]
    RenderStandard --> ActionsGrid
    
    ActionsGrid --> Choice{"Student Selection"}
    Choice -- "Campus Map" --> MapFlow["Interactive Map (SCR-MAP-01)"]
    Choice -- "Emergency SOS" --> EmergencyFlow["Speed-Dial Directory (SCR-EMRG-01)"]
    Choice -- "Lost & Found" --> LostFoundFlow["Lost & Found Directory (SCR-LOST-01)"]
    Choice -- "Complaints" --> ComplaintFlow["Grievances Tracker (SCR-COMP-01)"]
    Choice -- "Bottom Nav: Events" --> EventFlow["Events Catalog (SCR-EVNT-01)"]
    Choice -- "Bottom Nav: Resources" --> ResourceFlow["Academic Notes (SCR-RES-01)"]
```

---

## 4. Event Browsing & Atomic Registration Flow

```mermaid
sequenceDiagram
    autonumber
    actor Student
    participant App as Android Client
    participant VM as EventsViewModel
    participant Firestore as Cloud Firestore

    Student->>App: Opens "Events" Tab
    App->>VM: loadEvents()
    VM->>Firestore: GET /events where status == 'Open'
    Firestore-->>VM: Returns List<Event>
    VM-->>App: Emits UiState.Success(events)
    App-->>Student: Displays Event Cards

    Student->>App: Taps Event Card (e.g. "AI Hackathon")
    App->>Student: Opens Event Detail Screen (SCR-EVNT-02)
    App->>Firestore: GET /eventRegistrations/{eventId_userId}
    Firestore-->>App: Not Found (Student hasn't registered yet)
    App-->>Student: Shows active "Register for Free" button

    Student->>App: Taps "Register for Free"
    App->>VM: registerForEvent(eventId)
    VM->>Firestore: runTransaction(check capacity & write registration)
    
    alt Event Capacity Reached (registeredCount >= capacity)
        Firestore-->>VM: Transaction Aborted: "Housefull"
        VM-->>App: Emits UiState.Error("Registration Closed: Event Full")
        App-->>Student: Displays "Housefull" snackbar & disables button
    else Capacity Available
        Firestore->>Firestore: Increment registeredCount (+1)
        Firestore->>Firestore: Create /eventRegistrations/{eventId_userId}
        Firestore-->>VM: Transaction Success
        VM-->>App: Emits RegistrationSuccess
        App-->>Student: Displays Confirmed Digital Event Pass dialog
    end
```

---

## 5. Lost & Found Reporting & Safe Contact Flow

```mermaid
flowchart TD
    StartLF["Student taps Lost & Found on Dashboard"] --> ListLF["Browse Lost & Found Directory"]
    ListLF --> LFAction{"User Choice"}
    
    LFAction -- "Report New Item" --> FormLF["Open Report Form (SCR-LOST-03)"]
    FormLF --> InputLF["Select 'Lost' or 'Found', Title, Category, Location, Date"]
    InputLF --> HasPhoto{"Attach Photo?"}
    HasPhoto -- Yes --> UploadImg["Compress & Upload to Firebase Storage /lost_found/"]
    HasPhoto -- No --> SubmitLF["Save to Firestore /lostAndFound"]
    UploadImg --> SubmitLF
    SubmitLF --> ShowSuccessLF["Report Published Successfully"]
    
    LFAction -- "Found My Belonging" --> ViewDetailLF["Open Item Detail (SCR-LOST-02)"]
    ViewDetailLF --> TapClaim["Tap 'Claim Item / Safe Contact'"]
    TapClaim --> MaskedMsg["In-App Notification routed to Reporter's UID"]
    MaskedMsg --> Notify["Reporter receives notification without leaking phone number"]
```

---

## 6. Student Grievance Submission & Resolution Flow

```mermaid
flowchart TD
    OpenComp["Student opens Complaints (SCR-COMP-01)"] --> ClickNew["Tap '+' New Grievance"]
    ClickNew --> FillForm["Select Category, Location, Description (>= 10 chars)"]
    FillForm --> AddProof{"Attach Image Evidence?"}
    AddProof -- Yes --> UploadProof["Upload image to /complaints/"]
    AddProof -- No --> SaveGrievance["Firestore: Create /complaints/{id}"]
    UploadProof --> SaveGrievance
    SaveGrievance --> StatusSub["Status: 'submitted' (Ticket generated)"]
    
    StatusSub --> AdminReview["Administrator views in Admin Console"]
    AdminReview --> StatusProg["Admin updates status to 'in_progress'"]
    StatusProg --> ResolveAction["Admin resolves issue & writes remarks"]
    ResolveAction --> StatusRes["Status: 'resolved' with official remarks"]
    StatusRes --> StudentNotify["Student sees updated timeline on tracking screen"]
```

---

## 7. Administrator Management Workflow

```mermaid
flowchart TD
    AdminLogin["Administrator Logs In"] --> AdminDash["Admin Dashboard (SCR-ADM-01)"]
    AdminDash --> MetricCheck["Inspect Summary Metrics (Announcements, Events, Complaints)"]
    
    MetricCheck --> AdminAction{"Select Management Action"}
    
    AdminAction -- "Publish Announcement" --> NewAnnc["Open Notice Composer"]
    NewAnnc --> SetUrgency["Enter Title, Body, Category, Mark Urgent?"]
    SetUrgency --> PostAnnc["Write to Firestore & dispatch FCM push notification"]
    
    AdminAction -- "Schedule Event" --> NewEvnt["Open Event Scheduler"]
    NewEvnt --> SetCap["Set Title, Date, Venue, Max Capacity Cap"]
    SetCap --> PostEvnt["Write to /events"]
    
    AdminAction -- "Moderate Complaints" --> ListComp["Browse Complaints by Status"]
    ListComp --> SelectComp["Select Pending Complaint"]
    SelectComp --> UpdateStatus["Update Status & Append Admin Remarks"]
    
    AdminAction -- "Upload Study Notes" --> UploadRes["Select Semester, Subject, Attach PDF"]
    UploadRes --> StoragePDF["Upload to /academic_resources/ & update Firestore"]
```
