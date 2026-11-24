# Changelog — Campus Companion

All notable changes to the **Campus Companion** project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [0.1.0] - 2026-11-24

### Added
- **Repository Inspection:** Completed initial repository audit confirming clean, uncommitted workspace state at `D:\MCA_3rd_Sem\CampusAndroidApp`.
- **Environment Discovery:** Detected active Java 17 JDK (`jdk-17.0.9.9-hotspot`), Android SDK at `C:\Users\Lenovo\AppData\Local\Android\Sdk`, and Git version control.
- **Product Requirements Document (PRD):** Authored exhaustive 23-section PRD covering Product Overview, Vision, Problem Statement, Solution, Goals, Personas, Pain Points, MoSCoW Prioritization, and SDG 4, 9, 11 alignment (`docs/PRD.md`).
- **Software Requirements Specification (SRS):** Authored IEEE 830-compliant SRS with unique testable identifiers (`FR-AUTH-*`, `FR-DASH-*`, `FR-ANNC-*`, `FR-EVNT-*`, `FR-CLUB-*`, `FR-LOST-*`, `FR-MAP-*`, `FR-EMRG-*`, `FR-COMP-*`, `FR-ACAD-*`, `FR-ADMN-*`, and `NFR-*`) in `docs/SRS.md`.
- **System Architecture Blueprint:** Defined Clean MVVM Architecture, Presentation/Data layering, Unidirectional Data Flow (`UiState`), Concurrency-safe event registration, Google Maps SDK, and Push Notification pipelines in `docs/ARCHITECTURE.md`.
- **Cloud Firestore Database Design:** Created comprehensive NoSQL data model specifications for 11 collections (`users`, `announcements`, `events`, `eventRegistrations`, `clubs`, `lostAndFound`, `campusLocations`, `emergencyContacts`, `complaints`, `resources`, `notifications`) with JSON schemas and Firebase Storage folder architecture in `docs/DATABASE_DESIGN.md`.
- **Security & Authorization Rules:** Documented Zero-Trust Threat Model, Role-Based Access Control (RBAC), and production-ready `firestore.rules` and `storage.rules` in `docs/SECURITY.md`.
- **Screen Inventory & UI States:** Documented exhaustive screen catalog covering 25+ screens across Student and Administrator experiences with defined loading, empty, and error states in `docs/SCREEN_INVENTORY.md`.
- **User Flows & Interaction Diagrams:** Authored end-to-end user workflows with Mermaid sequence and flowcharts in `docs/USER_FLOWS.md`.
- **Development Roadmap:** Established 10-phase execution plan with explicit deliverables, dependencies, and acceptance criteria in `docs/DEVELOPMENT_ROADMAP.md`.
- **Testing Strategy & Matrix:** Formulated multi-tier testing strategy (Unit, UI, Integration, Security, Network) with 25+ planned test cases in `docs/TESTING.md`.
