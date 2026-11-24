package com.gna.campuscompanion.data.sample

import com.gna.campuscompanion.data.models.AcademicResource
import com.gna.campuscompanion.data.models.Announcement
import com.gna.campuscompanion.data.models.CampusLocation
import com.gna.campuscompanion.data.models.Club
import com.gna.campuscompanion.data.models.EmergencyContact
import com.gna.campuscompanion.data.models.Event

object GnaSampleData {

    fun getSampleAnnouncements(): List<Announcement> = listOf(
        Announcement(
            id = "annc_gna_01",
            title = "MCA 3rd Semester End-Term Examination Schedule Released",
            content = "The final theory and practical examination schedule for MCA 3rd Semester (Winter 2026) has been approved by the Office of the Controller of Examinations. All students must clear library dues and obtain admit cards from FCS Office by Dec 02, 2026.",
            category = "Examination",
            isUrgent = true,
            authorName = "Controller of Examinations, GNA University",
            publishedAt = System.currentTimeMillis() - 3600000L,
            attachmentUrl = "https://www.gnauniversity.edu.in/downloads/exam_schedule.pdf"
        ),
        Announcement(
            id = "annc_gna_02",
            title = "Campus Placement Drive — Cloud & Software Development Roles",
            content = "Leading MNC software development partners are conducting an on-campus placement drive for final year MCA and B.Tech CSE students. Eligible candidates (min 60% aggregate) must register before Friday 5:00 PM.",
            category = "Placement",
            isUrgent = false,
            authorName = "Career Counseling & Placement Cell (CCPC)",
            publishedAt = System.currentTimeMillis() - 86400000L,
            attachmentUrl = ""
        ),
        Announcement(
            id = "annc_gna_03",
            title = "Call for Participation: Innovate-GNA Annual Tech Fest 2026",
            content = "Faculty of Computational Science invites all students to participate in hackathons, web design, UI/UX sprints, and algorithmic problem solving. Cash prizes worth Rs 50,000 to be won.",
            category = "Events",
            isUrgent = false,
            authorName = "FCS Event Committee",
            publishedAt = System.currentTimeMillis() - 172800000L,
            attachmentUrl = ""
        ),
        Announcement(
            id = "annc_gna_04",
            title = "Academic Circular: Submission of Capstone Project Synopsis",
            content = "All 3rd Semester MCA candidates must submit their finalized software architecture blueprints and project synopses approved by designated faculty guides by Wednesday.",
            category = "Academic",
            isUrgent = false,
            authorName = "Head of Department, FCS",
            publishedAt = System.currentTimeMillis() - 259200000L,
            attachmentUrl = ""
        )
    )

    fun getSampleEvents(): List<Event> = listOf(
        Event(
            id = "evnt_gna_01",
            title = "GNA HackSprint 2026: 24-Hour Native App & AI Hackathon",
            description = "Compete with 200+ top student developers to build sustainable AI and Android solutions solving real campus and societal challenges. Mentors from top tech industries will guide teams.",
            category = "Technical",
            venue = "Computer Science Lab 3, FCS Block",
            eventDate = "Dec 10, 2026",
            startTime = "09:00 AM",
            endTime = "09:00 AM (Next Day)",
            capacity = 120,
            registeredCount = 84,
            bannerImageUrl = "https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&w=800&q=80",
            organizerName = "GNA Coding Society & FCS",
            status = "Open"
        ),
        Event(
            id = "evnt_gna_02",
            title = "Workshop: Industrial Robotics & Automation Showcase",
            description = "Hands-on industrial automation seminar hosted by FEDA. Learn programmable logic controllers (PLC), robotic arm manipulation, and IoT sensor integration.",
            category = "Workshop",
            venue = "Robotics & CAD/CAM Center, FEDA Wing",
            eventDate = "Dec 15, 2026",
            startTime = "10:30 AM",
            endTime = "03:30 PM",
            capacity = 60,
            registeredCount = 42,
            bannerImageUrl = "https://images.unsplash.com/photo-1485827404703-89b55fcc595e?auto=format&fit=crop&w=800&q=80",
            organizerName = "Faculty of Engineering & Design (FEDA)",
            status = "Open"
        ),
        Event(
            id = "evnt_gna_03",
            title = "GNA Srijan: Inter-Departmental Cultural & Music Festival",
            description = "Join the annual cultural evening celebrating music, folk dance, theater, and fine arts. Special performances by university student bands and guest artists.",
            category = "Cultural",
            venue = "GNA University Open-Air Amphitheater",
            eventDate = "Dec 22, 2026",
            startTime = "05:00 PM",
            endTime = "09:30 PM",
            capacity = 300,
            registeredCount = 210,
            bannerImageUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=800&q=80",
            organizerName = "Dean Student Welfare & Cultural Club",
            status = "Open"
        )
    )

    fun getSampleClubs(): List<Club> = listOf(
        Club(
            id = "club_fcs_coding",
            name = "GNA Coding Society (GCS)",
            category = "Technical",
            description = "The premier developer community at GNA University fostering competitive programming, open source contributions, Android development, and machine learning.",
            logoUrl = "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?auto=format&fit=crop&w=200&q=80",
            facultyAdvisor = "Dr. Vikrant Sharma (FCS)",
            studentLeadName = "Amanpreet Singh",
            contactEmail = "coding.society@gnauniversity.edu.in",
            meetingSchedule = "Every Wednesday, 04:00 PM — CS Lab 2",
            tags = listOf("Coding", "Android", "Web", "AI")
        ),
        Club(
            id = "club_feda_robotics",
            name = "GNA Robotics & Mechatronics Club",
            category = "Technical",
            description = "Hands-on club dedicated to building line-following bots, automated drones, and IoT automation hardware for national robotics competitions.",
            logoUrl = "https://images.unsplash.com/photo-1563770660941-20978e870e26?auto=format&fit=crop&w=200&q=80",
            facultyAdvisor = "Prof. Harpreet Singh (FEDA)",
            studentLeadName = "Gurkirat Singh",
            contactEmail = "robotics@gnauniversity.edu.in",
            meetingSchedule = "Every Friday, 03:30 PM — CAD Lab",
            tags = listOf("Robotics", "IoT", "Hardware", "Arduino")
        ),
        Club(
            id = "club_cultural",
            name = "GNA Cultural & Fine Arts Guild",
            category = "Cultural",
            description = "A creative home for musicians, folk dancers, actors, and artists to showcase regional and contemporary performing arts.",
            logoUrl = "https://images.unsplash.com/photo-1460723237483-7a6dc9d0b212?auto=format&fit=crop&w=200&q=80",
            facultyAdvisor = "Dr. Neetu Mahendru",
            studentLeadName = "Simran Kaur",
            contactEmail = "cultural.club@gnauniversity.edu.in",
            meetingSchedule = "Every Tuesday, 04:30 PM — Auditorium",
            tags = listOf("Dance", "Music", "Drama", "Arts")
        ),
        Club(
            id = "club_sports",
            name = "GNA Sports & Athletics Club",
            category = "Sports",
            description = "Promotes athletic excellence across Cricket, Football, Basketball, Badminton, and Table Tennis with inter-college sports tournaments.",
            logoUrl = "https://images.unsplash.com/photo-1461896836934-ffe607ba8211?auto=format&fit=crop&w=200&q=80",
            facultyAdvisor = "Coach Jagtar Singh",
            studentLeadName = "Navjot Singh",
            contactEmail = "sports@gnauniversity.edu.in",
            meetingSchedule = "Daily Training, 05:00 PM — Sports Complex",
            tags = listOf("Cricket", "Football", "Fitness", "Badminton")
        )
    )

    fun getSampleLocations(): List<CampusLocation> = listOf(
        CampusLocation(
            id = "loc_01",
            name = "Faculty of Computational Science (FCS)",
            category = "Academic",
            block = "Block B - Technology Wing",
            floorInfo = "Ground Floor to 3rd Floor (Computer Labs 1-6)",
            latitude = 31.2232,
            longitude = 75.7672,
            description = "Houses MCA, BCA, and Data Science lecture halls, faculty cabins, server room, and advanced computing laboratories.",
            operatingHours = "08:30 AM - 05:30 PM"
        ),
        CampusLocation(
            id = "loc_02",
            name = "Central University Library",
            category = "Library",
            block = "Main Academic Spine, 1st & 2nd Floor",
            floorInfo = "Digital Library Section & Reference Hall",
            latitude = 31.2235,
            longitude = 75.7670,
            description = "Over 40,000 volumes, IEEE digital access journals, quiet study cubicles, and multimedia research terminals.",
            operatingHours = "08:00 AM - 08:00 PM"
        ),
        CampusLocation(
            id = "loc_03",
            name = "GNA Main Auditorium",
            category = "Auditorium",
            block = "Central Administrative Complex",
            floorInfo = "Ground Floor (Seating Capacity: 800)",
            latitude = 31.2229,
            longitude = 75.7675,
            description = "Air-conditioned modern auditorium equipped with surround acoustic sound and projection systems for conferences and fests.",
            operatingHours = "Event Driven"
        ),
        CampusLocation(
            id = "loc_04",
            name = "FEDA Engineering & Robotics Complex",
            category = "Lab",
            block = "Block A - Engineering Wing",
            floorInfo = "Ground Floor to 2nd Floor",
            latitude = 31.2238,
            longitude = 75.7668,
            description = "Dedicated CAD/CAM workshops, CNC machinery, robotics simulation centers, and prototyping stations.",
            operatingHours = "09:00 AM - 05:00 PM"
        ),
        CampusLocation(
            id = "loc_05",
            name = "Student Cafeteria & Food Court",
            category = "Canteen",
            block = "Student Amenities Hub",
            floorInfo = "Ground Floor & Open Garden Terrace",
            latitude = 31.2226,
            longitude = 75.7678,
            description = "Hygienic multi-cuisine cafeteria providing breakfast, lunch, snacks, fresh fruit juices, and student seating.",
            operatingHours = "08:00 AM - 07:00 PM"
        ),
        CampusLocation(
            id = "loc_06",
            name = "GNA Health Care Unit & Dispensary",
            category = "Medical",
            block = "Hostel & Amenities Gate",
            floorInfo = "Ground Floor",
            latitude = 31.2224,
            longitude = 75.7680,
            description = "First aid treatment, emergency doctor consultation, round-the-clock nursing staff, and dedicated campus ambulance.",
            operatingHours = "24x7 Emergency Services"
        )
    )

    fun getSampleEmergencyContacts(): List<EmergencyContact> = listOf(
        EmergencyContact(
            id = "emrg_01",
            title = "GNA Main Gate Security Control Room",
            category = "Security",
            phoneNumber = "+91 1824 504999",
            alternateNumber = "+91 98762 00100",
            location = "Main Campus Entry Gate 1",
            availability = "24x7 Hours Active",
            priorityOrder = 1
        ),
        EmergencyContact(
            id = "emrg_02",
            title = "Campus Health Dispensary & Ambulance",
            category = "Medical",
            phoneNumber = "+91 1824 504998",
            alternateNumber = "+91 98762 00101",
            location = "Medical Center near Hostel Wing",
            availability = "24x7 Emergency on-call",
            priorityOrder = 2
        ),
        EmergencyContact(
            id = "emrg_03",
            title = "Anti-Ragging & Student Safety Helpline",
            category = "Anti-Ragging",
            phoneNumber = "+91 1824 504990",
            alternateNumber = "1800-180-5522",
            location = "Dean Student Welfare Office",
            availability = "09:00 AM - 06:00 PM",
            priorityOrder = 3
        ),
        EmergencyContact(
            id = "emrg_04",
            title = "Chief Proctor & Student Welfare Desk",
            category = "Admin",
            phoneNumber = "+91 1824 504910",
            alternateNumber = "",
            location = "Administrative Block Room 104",
            availability = "09:00 AM - 05:00 PM",
            priorityOrder = 4
        ),
        EmergencyContact(
            id = "emrg_05",
            title = "Boys' Hostel Chief Warden",
            category = "Hostel",
            phoneNumber = "+91 98762 00115",
            alternateNumber = "",
            location = "Boys Hostel Block C Office",
            availability = "06:00 PM - 08:00 AM",
            priorityOrder = 5
        ),
        EmergencyContact(
            id = "emrg_06",
            title = "Girls' Hostel Chief Warden",
            category = "Hostel",
            phoneNumber = "+91 98762 00116",
            alternateNumber = "",
            location = "Girls Hostel Block A Office",
            availability = "06:00 PM - 08:00 AM",
            priorityOrder = 6
        )
    )

    fun getSampleAcademicResources(): List<AcademicResource> = listOf(
        AcademicResource(
            id = "res_01",
            title = "Distributed Operating Systems — Unit 1 & 2 Lecture Notes",
            course = "MCA",
            semester = 3,
            subject = "Distributed Systems",
            fileUrl = "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf",
            fileType = "PDF",
            fileSize = "2.8 MB",
            uploadedByName = "Dr. Vikrant Sharma (FCS)"
        ),
        AcademicResource(
            id = "res_02",
            title = "Native Android Development with Kotlin & MVVM — Lab Manual",
            course = "MCA",
            semester = 3,
            subject = "Mobile Application Development",
            fileUrl = "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf",
            fileType = "PDF",
            fileSize = "3.4 MB",
            uploadedByName = "Prof. Rajesh Kumar (FCS)"
        ),
        AcademicResource(
            id = "res_03",
            title = "Advanced Database Management Systems (ADBMS) — Question Bank",
            course = "MCA",
            semester = 3,
            subject = "Advanced DBMS",
            fileUrl = "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf",
            fileType = "PDF",
            fileSize = "1.9 MB",
            uploadedByName = "Faculty of Computational Science"
        ),
        AcademicResource(
            id = "res_04",
            title = "Software Project Management & Agile Sprints — Study Notes",
            course = "MCA",
            semester = 3,
            subject = "Software Engineering & SPM",
            fileUrl = "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf",
            fileType = "PDF",
            fileSize = "2.1 MB",
            uploadedByName = "Prof. Neha Gupta"
        )
    )
}
