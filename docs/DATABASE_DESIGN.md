# Database Design & Data Model Specification — Campus Companion

## 1. Overview and Design Philosophy

Campus Companion utilizes **Google Cloud Firestore** as its primary NoSQL cloud database. Cloud Firestore provides real-time document synchronization, horizontal scalability, expressive querying, and native offline persistence.

### Key Design Principles:
1. **Document-Oriented Architecture:** Data is organized into top-level collections containing structured documents and sub-collections where tightly coupled.
2. **Denormalization for Fast Reads:** Critical display fields (e.g., student name and student roll number in event registrations and complaints) are selectively denormalized into child documents to avoid multi-document relational joins and latency.
3. **Atomic State & Concurrency:** Concurrency-critical states (such as event participant counts and ticket deduplication) utilize deterministic composite document IDs (`eventId_userId`) and atomic transaction increments (`FieldValue.increment(1)`).
4. **Auditability & Integrity:** Every entity incorporates standard auditing metadata: `createdAt`, `updatedAt`, and `createdBy`.

---

## 2. Cloud Firestore Schema Specification

```mermaid
erDiagram
    USERS ||--o{ EVENT_REGISTRATIONS : registers
    USERS ||--o{ COMPLAINTS : submits
    USERS ||--o{ LOST_AND_FOUND : reports
    USERS ||--o{ NOTIFICATIONS : receives
    EVENTS ||--o{ EVENT_REGISTRATIONS : contains
    CLUBS ||--o{ EVENTS : hosts

    USERS {
        string uid PK
        string email
        string fullName
        string role
        string department
        string semester
        string phone
        string profileImageUrl
        string fcmToken
        timestamp createdAt
    }

    ANNOUNCEMENTS {
        string id PK
        string title
        string description
        string category
        boolean isUrgent
        string authorId
        string authorName
        string attachmentUrl
        timestamp publishedAt
    }

    EVENTS {
        string id PK
        string title
        string description
        string category
        string venue
        timestamp eventDate
        string startTime
        string endTime
        int capacity
        int registeredCount
        string bannerImageUrl
        string organizerClubId
        string organizerName
        string status
        timestamp createdAt
    }

    EVENT_REGISTRATIONS {
        string id PK "composite: eventId_userId"
        string eventId FK
        string userId FK
        string studentName
        string studentRollNo
        string studentEmail
        timestamp registeredAt
        string status "confirmed | cancelled"
    }

    CLUBS {
        string id PK
        string name
        string category
        string description
        string logoUrl
        string facultyAdvisor
        string studentLeadName
        string contactEmail
        string meetingSchedule
        array tags
    }

    LOST_AND_FOUND {
        string id PK
        string title
        string description
        string type "lost | found"
        string category
        string location
        timestamp dateReported
        string imageUrl
        string reportedByUserId FK
        string reporterName
        string status "open | resolved"
        timestamp createdAt
    }

    CAMPUS_LOCATIONS {
        string id PK
        string name
        string category
        string block
        string floorInfo
        double latitude
        double longitude
        string description
        string imageUrl
        string operatingHours
    }

    EMERGENCY_CONTACTS {
        string id PK
        string title
        string category
        string phoneNumber
        string alternateNumber
        string location
        string availability
        int priorityOrder
    }

    COMPLAINTS {
        string id PK
        string trackingId
        string userId FK
        string studentName
        string category
        string description
        string location
        string imageUrl
        string status "submitted | under_review | in_progress | resolved | rejected"
        string adminRemarks
        timestamp submittedAt
        timestamp resolvedAt
    }

    RESOURCES {
        string id PK
        string title
        string course
        int semester
        string subject
        string fileUrl
        string fileType
        long fileSizeBytes
        string uploadedByUserId FK
        string uploadedByName
        timestamp uploadedAt
    }

    NOTIFICATIONS {
        string id PK
        string userId FK
        string title
        string body
        string type
        string targetId
        boolean isRead
        timestamp timestamp
    }
```

---

## 3. Detailed Collection Schemas

### 3.1 Collection: `users`
- **Path:** `/users/{uid}`
- **Purpose:** Manages core profile and authorization details for students and administrators.
- **Document ID:** Firebase Auth UID.

| Field Name | Data Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `uid` | String | Yes | Unique Firebase Authentication User ID |
| `email` | String | Yes | Official college email address |
| `fullName` | String | Yes | User's full name |
| `role` | String | Yes | Role identifier: `'student'` or `'admin'` |
| `department` | String | Yes | Department (e.g. "Computer Applications", "IT") |
| `semester` | String | No | Current semester (e.g. "MCA 3rd Sem", "N/A" for admin) |
| `rollNumber` | String | No | College roll / enrollment number |
| `phone` | String | No | Contact phone number (kept private) |
| `profileImageUrl` | String | No | Cloud Storage URL for user avatar |
| `fcmToken` | String | No | Device token for push notifications |
| `createdAt` | Timestamp | Yes | Account creation timestamp |
| `updatedAt` | Timestamp | Yes | Last profile update timestamp |

**Sample Document:**
```json
{
  "uid": "a9Z1xK8vB0QW4e2R3tY5u7I9o1P",
  "email": "rohan.sharma@campus.edu",
  "fullName": "Rohan Sharma",
  "role": "student",
  "department": "Computer Applications",
  "semester": "MCA 3rd Sem",
  "rollNumber": "MCA/2024/042",
  "phone": "+91 98765 43210",
  "profileImageUrl": "https://firebasestorage.googleapis.com/.../profile.jpg",
  "fcmToken": "eK3x9...device_token",
  "createdAt": "2026-08-15T09:30:00Z",
  "updatedAt": "2026-11-20T14:15:00Z"
}
```

---

### 3.2 Collection: `announcements`
- **Path:** `/announcements/{announcementId}`
- **Purpose:** College-wide or departmental notices published by administrators.
- **Document ID:** Auto-generated Firestore ID.

| Field Name | Data Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `id` | String | Yes | Unique announcement identifier |
| `title` | String | Yes | Headline / title of the announcement |
| `content` | String | Yes | Detailed announcement description / body text |
| `category` | String | Yes | `Academic`, `Examination`, `Placement`, `Events`, `General`, `Urgent` |
| `isUrgent` | Boolean | Yes | Priority flag; true triggers prominent dashboard banner |
| `authorId` | String | Yes | UID of publishing administrator |
| `authorName` | String | Yes | Display name of publishing authority |
| `attachmentUrl`| String | No | Optional PDF or image circular URL |
| `publishedAt` | Timestamp | Yes | Date and time published |
| `expiresAt` | Timestamp | No | Optional expiration date for display filtering |

**Sample Document:**
```json
{
  "id": "annc_2026_exam_01",
  "title": "MCA 3rd Semester End-Term Examination Schedule Released",
  "content": "The final theory and practical examination timetable for MCA 3rd Sem has been approved. Students must clear dues by Dec 5, 2026.",
  "category": "Examination",
  "isUrgent": true,
  "authorId": "adm_829104",
  "authorName": "Office of the Controller of Examinations",
  "attachmentUrl": "https://firebasestorage.googleapis.com/.../timetable.pdf",
  "publishedAt": "2026-11-22T10:00:00Z",
  "expiresAt": "2026-12-31T23:59:59Z"
}
```

---

### 3.3 Collection: `events`
- **Path:** `/events/{eventId}`
- **Purpose:** University events, workshops, cultural fests, and technical seminars.
- **Document ID:** Auto-generated Firestore ID.

| Field Name | Data Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `id` | String | Yes | Unique event ID |
| `title` | String | Yes | Event title |
| `description` | String | Yes | Comprehensive agenda and overview |
| `category` | String | Yes | `Technical`, `Cultural`, `Sports`, `Workshop`, `Seminar` |
| `venue` | String | Yes | Physical campus venue (e.g. "Main Auditorium") |
| `eventDate` | Timestamp | Yes | Scheduled date of event |
| `startTime` | String | Yes | Formatted start time (e.g. "10:00 AM") |
| `endTime` | String | Yes | Formatted end time (e.g. "04:30 PM") |
| `capacity` | Integer | Yes | Maximum permissible student registrations |
| `registeredCount`| Integer | Yes | Current confirmed registrations count |
| `bannerImageUrl`| String | Yes | Promotional cover banner URL |
| `organizerClubId`| String | No | Associated club ID if hosted by a club |
| `organizerName`| String | Yes | Organizing department or club name |
| `status` | String | Yes | `Open`, `Closed`, `Completed`, `Cancelled` |
| `registrationDeadline` | Timestamp | Yes | Cutoff timestamp for registrations |
| `createdAt` | Timestamp | Yes | Creation timestamp |

---

### 3.4 Collection: `eventRegistrations`
- **Path:** `/eventRegistrations/{registrationId}`
- **Purpose:** Audit record and confirmed digital pass for a student registering for an event.
- **Document ID:** Deterministic composite ID: `{eventId}_{userId}` (guarantees uniqueness).

| Field Name | Data Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `id` | String | Yes | Composite ID: `{eventId}_{userId}` |
| `eventId` | String | Yes | Target event ID |
| `eventTitle` | String | Yes | Denormalized event title for pass display |
| `eventDate` | Timestamp | Yes | Denormalized event date |
| `eventVenue` | String | Yes | Denormalized event venue |
| `userId` | String | Yes | Enrolled student's Firebase UID |
| `studentName` | String | Yes | Denormalized student full name |
| `studentRollNo`| String | Yes | Denormalized student roll number |
| `studentEmail` | String | Yes | Registered email |
| `registeredAt` | Timestamp | Yes | Timestamp registration was confirmed |
| `status` | String | Yes | `Confirmed`, `Cancelled` |

---

### 3.5 Collection: `clubs`
- **Path:** `/clubs/{clubId}`
- **Purpose:** Campus societies, technical chapters, and student clubs.
- **Document ID:** Canonical club slug (e.g. `tech-club`, `cultural-society`).

| Field Name | Data Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `id` | String | Yes | Unique club slug |
| `name` | String | Yes | Official club name |
| `category` | String | Yes | `Technical`, `Cultural`, `Sports`, `Arts`, `Literary` |
| `description` | String | Yes | Mission statement and activities summary |
| `logoUrl` | String | Yes | Club emblem / logo URL |
| `bannerUrl` | String | No | Cover image URL |
| `facultyAdvisor`| String | Yes | Supervising faculty professor name |
| `studentLeadName`| String | Yes | Current student president / secretary |
| `contactEmail` | String | Yes | Official club inquiry email |
| `meetingSchedule`| String | No | e.g. "Every Wednesday, 4:00 PM, CS Lab 2" |
| `tags` | Array<String> | No | Search keywords (`["Coding", "Robotics", "AI"]`) |

---

### 3.6 Collection: `lostAndFound`
- **Path:** `/lostAndFound/{itemId}`
- **Purpose:** Community reporting for misplaced or retrieved personal items on campus.
- **Document ID:** Auto-generated Firestore ID.

| Field Name | Data Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `id` | String | Yes | Unique item ID |
| `title` | String | Yes | Concise item summary (e.g. "Blue HP Scientific Calculator") |
| `description` | String | Yes | Distinctive physical markers, room number, context |
| `type` | String | Yes | Item status: `'lost'` or `'found'` |
| `category` | String | Yes | `Electronics`, `Documents`, `Keys`, `Books`, `Clothing`, `Other` |
| `location` | String | Yes | Specific campus spot (e.g. "Library 2nd Floor Reading Hall") |
| `dateReported` | Timestamp | Yes | Date item was misplaced or discovered |
| `imageUrl` | String | No | Cloud Storage photograph URL |
| `reportedByUserId`| String | Yes | UID of the reporting student |
| `reporterName` | String | Yes | Display name of the reporter |
| `status` | String | Yes | `'open'` or `'resolved'` |
| `createdAt` | Timestamp | Yes | System upload timestamp |

---

### 3.7 Collection: `campusLocations`
- **Path:** `/campusLocations/{locationId}`
- **Purpose:** Geospatial landmarks and points of interest across the campus.
- **Document ID:** Auto-generated or building slug.

| Field Name | Data Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `id` | String | Yes | Location identifier |
| `name` | String | Yes | Building / facility title |
| `category` | String | Yes | `Academic`, `Lab`, `Library`, `Canteen`, `Admin`, `Auditorium`, `Sports`, `Medical` |
| `block` | String | No | Campus block (e.g. "Block B - Technology Wing") |
| `floorInfo` | String | No | Floor details (e.g. "Ground to 3rd Floor") |
| `latitude` | Double | Yes | GPS latitude coordinate |
| `longitude` | Double | Yes | GPS longitude coordinate |
| `description` | String | Yes | Purpose and primary departments housed |
| `imageUrl` | String | No | Exterior photograph URL |
| `operatingHours`| String | No | e.g. "08:30 AM - 06:00 PM" |

---

### 3.8 Collection: `emergencyContacts`
- **Path:** `/emergencyContacts/{contactId}`
- **Purpose:** Directory of vital campus emergency responders and safety desks.
- **Document ID:** Auto-generated or identifier.

| Field Name | Data Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `id` | String | Yes | Contact identifier |
| `title` | String | Yes | Desk name (e.g. "Campus Security Control Room") |
| `category` | String | Yes | `Security`, `Medical`, `Anti-Ragging`, `Administration`, `Hostel` |
| `phoneNumber` | String | Yes | Primary phone number formatted for tel: intent |
| `alternateNumber`| String | No | Secondary backup phone number |
| `location` | String | Yes | Physical desk location on campus |
| `availability` | String | Yes | e.g. "24x7 Hours" or "09:00 AM - 05:00 PM" |
| `priorityOrder`| Integer | Yes | Sorting index for display prioritization |

---

### 3.9 Collection: `complaints`
- **Path:** `/complaints/{complaintId}`
- **Purpose:** Formal student grievance submission and administrative resolution lifecycle.
- **Document ID:** Auto-generated Firestore ID.

| Field Name | Data Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `id` | String | Yes | Unique grievance ID |
| `trackingId` | String | Yes | Human-readable ticket number (e.g. "GRV-2026-1042") |
| `userId` | String | Yes | Student's Firebase Auth UID |
| `studentName` | String | Yes | Student full name |
| `studentDepartment`| String | Yes | Student department |
| `category` | String | Yes | `Infrastructure`, `Academic`, `Laboratory`, `Hostel`, `Canteen`, `Cleanliness` |
| `description` | String | Yes | Detailed description of the grievance |
| `location` | String | Yes | Location where issue exists |
| `imageUrl` | String | No | Photographic evidence URL in Firebase Storage |
| `status` | String | Yes | `submitted`, `under_review`, `in_progress`, `resolved`, `rejected` |
| `adminRemarks` | String | No | Official disposition response from administration |
| `submittedAt` | Timestamp | Yes | Date and time filed |
| `resolvedAt` | Timestamp | No | Date and time marked resolved or rejected |

---

### 3.10 Collection: `resources`
- **Path:** `/resources/{resourceId}`
- **Purpose:** Course-wise and semester-wise academic study materials and question banks.
- **Document ID:** Auto-generated Firestore ID.

| Field Name | Data Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `id` | String | Yes | Resource unique ID |
| `title` | String | Yes | Topic or document title (e.g. "Cloud Computing Unit 1 Notes") |
| `course` | String | Yes | Course program (e.g. "MCA", "B.Tech CSE") |
| `semester` | Integer | Yes | Academic semester (1 through 6) |
| `subject` | String | Yes | Subject name (e.g. "Advanced Database Systems") |
| `fileUrl` | String | Yes | Firebase Storage download URL for PDF |
| `fileType` | String | Yes | Format (`PDF`, `DOCX`, `ZIP`) |
| `fileSizeBytes`| Long | Yes | Size of file in bytes |
| `uploadedByUserId`| String | Yes | UID of the faculty/admin uploader |
| `uploadedByName`| String | Yes | Faculty or department display name |
| `uploadedAt` | Timestamp | Yes | Upload timestamp |

---

## 4. Firestore Composite Indexes

To ensure sub-second query performance without query errors, the following composite indexes are configured:

1. **`announcements` Collection:**
   - Fields: `category` (Ascending) + `publishedAt` (Descending)
   - Fields: `isUrgent` (Descending) + `publishedAt` (Descending)
2. **`events` Collection:**
   - Fields: `status` (Ascending) + `eventDate` (Ascending)
3. **`complaints` Collection:**
   - Fields: `userId` (Ascending) + `submittedAt` (Descending)
   - Fields: `status` (Ascending) + `submittedAt` (Descending)
4. **`lostAndFound` Collection:**
   - Fields: `type` (Ascending) + `dateReported` (Descending)
5. **`resources` Collection:**
   - Fields: `course` (Ascending) + `semester` (Ascending) + `subject` (Ascending)

---

## 5. Firebase Storage Directory Architecture

```
gs://<firebase-project-id>.appspot.com/
│
├── profile_images/
│   └── {uid}.jpg
│
├── announcements/
│   └── {announcementId}_{uuid}.pdf | .jpg
│
├── lost_found/
│   └── {itemId}_{uuid}.jpg
│
├── complaints/
│   └── {complaintId}_{uuid}.jpg
│
├── campus_locations/
│   └── {locationId}.jpg
│
└── academic_resources/
    └── {course}/
        └── {semester}/
            └── {subject}/
                └── {resourceId}.pdf
```
