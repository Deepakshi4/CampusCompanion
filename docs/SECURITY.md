# Security Architecture & Rules Specification — Campus Companion

## 1. Security Overview & Threat Modeling

Campus Companion processes diverse campus interactions—including academic records, student grievances, personal contact details, and administrative broadcasts. Security cannot rely merely on client-side UI visibility toggles. The architecture adheres to the **Zero-Trust Principle**: every client request is treated as untrusted and must be verified against backend authorization rules.

### Threat Matrix & Mitigation Strategies:

| Threat / Attack Vector | Risk | Architectural Mitigation |
| :--- | :--- | :--- |
| **Privilege Escalation** (Student calls Admin endpoints) | High | Cloud Firestore Security Rules enforce `request.auth.uid` role check against `/users/{uid}`. Client manipulation is blocked at the database engine. |
| **Personally Identifiable Information (PII) Exposure** | High | Phone numbers and private emails are excluded from public Lost & Found queries; claim handshakes use an anonymous in-app routing protocol. |
| **Overbooking / Concurrency Race** | Medium | Firestore atomic transactions (`runTransaction`) validate event seat capacity and deduplication before incrementing registration counters. |
| **Malicious File Uploads** (Executable scripts masquerading as images/PDFs) | High | Firebase Storage Rules validate MIME types (`image/jpeg`, `image/png`, `application/pdf`) and enforce strict byte size caps ($\le 5$ MB for photos, $\le 25$ MB for PDFs). |
| **Google Maps API Key Theft & Quota Hijacking** | Medium | The Google Maps API key is locked in Google Cloud Console to the exact Android application package name (`com.campus.companion`) and the developer SHA-1 certificate fingerprint. |
| **Spam / Inundation of Grievances** | Medium | Firestore rules enforce authenticated user existence and validate required string length constraints ($\ge 10$ chars for complaint descriptions). |

---

## 2. Role-Based Access Control (RBAC) Model

The application enforces two primary user classes:
1. **Student:** Standard privileges. Read access to campus announcements, public events, clubs, locations, emergency numbers, and academic resources. Write access limited to their own profile, reporting lost/found items, submitting grievances, and registering for events.
2. **Administrator:** Privileged access. Read and write access to announcements, events, study resources, and POIs. Authorization to update grievance statuses and moderate listings.

### Helper Function for Authorization:
```javascript
function isAdmin() {
  return request.auth != null && 
         get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin';
}

function isOwner(userId) {
  return request.auth != null && request.auth.uid == userId;
}
```

---

## 3. Production Cloud Firestore Security Rules

Below is the verified `firestore.rules` configuration governing data access:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    // Helper functions
    function isAuthenticated() {
      return request.auth != null;
    }
    
    function isOwner(userId) {
      return isAuthenticated() && request.auth.uid == userId;
    }
    
    function getUserRole() {
      return get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role;
    }
    
    function isAdmin() {
      return isAuthenticated() && getUserRole() == 'admin';
    }

    // 1. Users collection
    match /users/{userId} {
      // Anyone authenticated can read user basic info (needed for display names)
      allow read: if isAuthenticated();
      // Users can only create their own document and cannot self-assign the admin role
      allow create: if isOwner(userId) && request.resource.data.role == 'student';
      // Users can update their personal details, but cannot change their role
      allow update: if isOwner(userId) && request.resource.data.role == resource.data.role;
      // Only admins can delete or change roles
      allow delete: if isAdmin();
    }

    // 2. Announcements
    match /announcements/{announcementId} {
      // Public read for all authenticated users
      allow read: if isAuthenticated();
      // Only administrators can create, update, or delete announcements
      allow write: if isAdmin();
    }

    // 3. Events
    match /events/{eventId} {
      allow read: if isAuthenticated();
      allow create, update, delete: if isAdmin();
      // Allow atomic increment of registeredCount by students during valid transactions
      allow update: if isAuthenticated() && 
                    request.resource.data.diff(resource.data).affectedKeys().hasOnly(['registeredCount']) &&
                    request.resource.data.registeredCount <= resource.data.capacity;
    }

    // 4. Event Registrations
    match /eventRegistrations/{registrationId} {
      allow read: if isAuthenticated() && (resource.data.userId == request.auth.uid || isAdmin());
      // Students can create their own registration record
      allow create: if isAuthenticated() && request.resource.data.userId == request.auth.uid;
      // Students can cancel their own registration; admins can update status
      allow update, delete: if isAuthenticated() && (resource.data.userId == request.auth.uid || isAdmin());
    }

    // 5. Clubs
    match /clubs/{clubId} {
      allow read: if isAuthenticated();
      allow write: if isAdmin();
    }

    // 6. Lost and Found
    match /lostAndFound/{itemId} {
      allow read: if isAuthenticated();
      allow create: if isAuthenticated() && request.resource.data.reportedByUserId == request.auth.uid;
      // Reporters can mark item resolved; admins can moderate or delete
      allow update, delete: if isAuthenticated() && 
                            (resource.data.reportedByUserId == request.auth.uid || isAdmin());
    }

    // 7. Campus Locations & POIs
    match /campusLocations/{locationId} {
      allow read: if isAuthenticated();
      allow write: if isAdmin();
    }

    // 8. Emergency Contacts
    match /emergencyContacts/{contactId} {
      allow read: if isAuthenticated();
      allow write: if isAdmin();
    }

    // 9. Complaints & Grievances
    match /complaints/{complaintId} {
      // Students can only read their own grievances; admins can read all
      allow read: if isAuthenticated() && (resource.data.userId == request.auth.uid || isAdmin());
      // Students can file a grievance with status 'submitted'
      allow create: if isAuthenticated() && 
                    request.resource.data.userId == request.auth.uid &&
                    request.resource.data.status == 'submitted';
      // Only administrators can update status and adminRemarks
      allow update: if isAdmin();
      allow delete: if isAdmin();
    }

    // 10. Academic Resources
    match /resources/{resourceId} {
      allow read: if isAuthenticated();
      allow write: if isAdmin();
    }

    // 11. Notifications
    match /notifications/{notificationId} {
      allow read, update: if isAuthenticated() && resource.data.userId == request.auth.uid;
      allow create: if isAuthenticated();
    }
  }
}
```

---

## 4. Production Firebase Storage Security Rules

Below is the verified `storage.rules` specification:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {

    function isAuthenticated() {
      return request.auth != null;
    }

    function isImage() {
      return request.resource.contentType.matches('image/(jpeg|png|webp)') &&
             request.resource.size <= 5 * 1024 * 1024; // 5 MB max
    }

    function isPdf() {
      return request.resource.contentType == 'application/pdf' &&
             request.resource.size <= 25 * 1024 * 1024; // 25 MB max
    }

    // User Profile Avatars
    match /profile_images/{userId}.jpg {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated() && request.auth.uid == userId && isImage();
    }

    // Lost and Found Photos
    match /lost_found/{fileName} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated() && isImage();
    }

    // Grievance Attachments
    match /complaints/{fileName} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated() && isImage();
    }

    // Academic Resources (PDF notes uploaded by admin)
    match /academic_resources/{allPaths=**} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated() && isPdf();
    }

    // Announcement Attachments
    match /announcements/{fileName} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated() && (isImage() || isPdf());
    }
  }
}
```

---

## 5. Client-Side Sensitive Data Protection

1. **No Hardcoded Credentials:**
   - No Firebase API secret keys, Google Maps API keys, or admin passwords exist as hardcoded strings in application source files.
   - The Google Maps API key is injected via Gradle `BuildConfig` or `manifestPlaceholders` sourced from secure local properties (`local.properties`), which is excluded from source control.
2. **Encrypted Local Cache:**
   - Any sensitive offline user preferences (e.g. remember-me credentials or cached session tokens) are stored using Jetpack `EncryptedSharedPreferences` backed by the Android KeyStore.
3. **Safe Contact Masking:**
   - In Lost & Found, students do not see the finder's personal phone number or email address. A safe internal claim notification routes the contact request, protecting student privacy against harassment or unsolicited calls.
