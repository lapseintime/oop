# Wired-In – Gym Membership System

Java Swing desktop app + MySQL for a fitness studio: members register, book a
membership plan and check in at the front desk; staff manage members on a dashboard.

## Setup
1. Run `schema.sql` in MySQL (phpMyAdmin → SQL tab, or `mysql -u root -p < schema.sql`).
2. Copy `db.properties.example` to `db.properties` and enter your MySQL user and password.
   (`db.properties` is git-ignored, so the password never goes to GitHub.)
3. In Eclipse: *File → Import → Existing Projects into Workspace*, pick this folder.
4. Run `gui.LoginPage`.

Default staff account: **ID `0000`, PIN `0000`** (change it: run `service.PinHasher <newPIN>`
and update the `pin_salt` / `pin_hash` of user `0000`).

## Architecture
`gui` (Swing pages) → `service` (validation, login, hashing) → `dao` (SQL) → MySQL.
No SQL is written inside the GUI classes.

| Package | Classes |
|---|---|
| `model` | `User`, `Admin`, `Member`, `MembershipPlan` + `AnnualPlan`, `QuarterlyPlan`, `MonthlyPlan`, `TwoWeekPlan`, `Booking`, `LoginCredentials` |
| `service` | `AuthService`, `RegistrationService`, `PinHasher` |
| `dao` | `UserDAO`, `BookingDAO`, `AttendanceDAO`, `RecordVisitor` |
| `database` | `DatabaseConnection` |
| `gui` | `LoginPage`, `RegisterPage`, `MemberPage`, `AdminPage`, `BookingsPage`, `Navigation`, `UI` |

## Four pillars of OOP
| Pillar | Where | How |
|---|---|---|
| Encapsulation | all `model` classes | private fields, read through getters; objects are built complete by constructors |
| Inheritance | `User` → `Admin`, `Member`; `MembershipPlan` → 4 plan classes | shared ID/name logic lives in `User`; shared plan lookup in `MembershipPlan` |
| Polymorphism | `User.canManageMembers()` / `getRole()`; `MembershipPlan.getDurationDays()` etc.; `RecordVisitor` | login opens the dashboard or the member page depending on the object; booking uses the plan's own duration (no switch); each page implements `visit()` its own way |
| Abstraction | abstract `User`, abstract `MembershipPlan`, interface `RecordVisitor` | callers use the abstract type and never need to know the concrete class |

## Database tables
`users` (PK `member_id`), `member_sequence`, `bookings` (FK → users), `attendance` (FK → users).

## Features
- Register (validated names, 4-digit PIN, hashed + salted)
- Login for staff and members; members with a running plan are checked in
- Member page: plan, status, days left, visits this month, booking history
- Booking: staff book for anyone, members book for themselves
- Dashboard: search by name/ID, filter by status and plan, sort, stats, summary of the day, delete
