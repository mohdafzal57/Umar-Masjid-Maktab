# Supabase Backend Setup

A beginner-friendly guide to understanding and setting up the Supabase backend used by **Umar Masjid Maktab**.

This guide explains what the database contains, why each component exists, how the offline synchronization mechanism works, and what to verify before connecting the Android application.

> **Important:** This guide is written for developers setting up a new Supabase project. The SQL file is a setup script, not a migration. Do not run it blindly against an existing or production database.

---

## Table of contents

1. [What you are setting up](#1-what-you-are-setting-up)
2. [How the backend fits into the application](#2-how-the-backend-fits-into-the-application)
3. [Prerequisites](#3-prerequisites)
4. [Create a Supabase project](#4-create-a-supabase-project)
5. [Run the database setup script](#5-run-the-database-setup-script)
6. [Understand the database tables](#6-understand-the-database-tables)
7. [Understand the relationships](#7-understand-the-relationships)
8. [Understand offline delta synchronization](#8-understand-offline-delta-synchronization)
9. [Understand triggers and RPC functions](#9-understand-triggers-and-rpc-functions)
10. [Understand Row Level Security](#10-understand-row-level-security)
11. [Verify the setup](#11-verify-the-setup)
12. [Connect the Android application](#12-connect-the-android-application)
13. [Security checklist](#13-security-checklist)
14. [Common problems](#14-common-problems)
15. [Glossary](#15-glossary)

---

## 1. What you are setting up

Supabase provides the remote backend for the application. It uses PostgreSQL as its database and provides authentication and APIs that the Android application can communicate with.

The backend in this setup contains four tables:

| Table | Purpose |
|---|---|
| `students` | Stores students and identifies the teacher who owns each student. |
| `attendances` | Stores attendance records linked to students. |
| `payments` | Stores payment records linked to students. |
| `sync_changes` | Records changes so devices can synchronize incrementally. |

It also creates:

- Indexes to make common database lookups faster.
- Triggers to record changes automatically.
- RPC functions for synchronization operations.
- Row Level Security (RLS) policies to isolate each teacher's data.

### What does the SQL file do?

The file [`supabase-schema.sql`](supabase-schema.sql) contains the SQL statements that create these database objects.

You do not need to create each table manually. You run the script in the Supabase SQL Editor, and PostgreSQL executes the statements.

---

## 2. How the backend fits into the application

Umar Masjid Maktab follows a local-first approach.

The Android application uses its local Room database for normal application operations. Supabase is the remote backend used when the user chooses to connect an account and synchronize data.

A simplified architecture looks like this:

```text
                 ANDROID APPLICATION
              ┌────────────────────────┐
              │       UI / Compose     │
              └────────────┬───────────┘
                           │
              ┌────────────▼───────────┐
              │     ViewModel / Domain │
              └────────────┬───────────┘
                           │
              ┌────────────▼───────────┐
              │       Room Database   │
              │      Local Storage    │
              └────────────┬───────────┘
                           │
                    Sync Engine
                           │
              ┌────────────▼───────────┐
              │     Supabase API       │
              └────────────┬───────────┘
                           │
              ┌────────────▼───────────┐
              │ PostgreSQL Database   │
              │                        │
              │ students              │
              │ attendances           │
              │ payments              │
              │ sync_changes          │
              └────────────────────────┘
```

### Why use a local-first architecture?

A teacher should be able to manage students, attendance, and payments even when an internet connection is unavailable.

For example:

1. A teacher records attendance while offline.
2. The application saves the attendance record in Room.
3. The record remains available locally.
4. When synchronization becomes possible, the sync engine uploads pending changes.
5. The server records the change in `sync_changes`.
6. Other connected devices can retrieve changes they have not processed yet.

**The local database is not replaced by Supabase.** Supabase provides remote synchronization and backup functionality.

---

## 3. Prerequisites

Before starting, prepare the following:

- A Supabase account.
- A Supabase project.
- Access to the project's SQL Editor.
- The `supabase-schema.sql` file from this repository.

You do not need to install PostgreSQL locally to execute this script. Supabase provides a hosted PostgreSQL database and a browser-based SQL Editor.

---

## 4. Create a Supabase project

1. Open [Supabase](https://supabase.com/).
2. Sign in or create an account.
3. Create a new project.
4. Enter a project name.
5. Set a strong database password and store it securely.
6. Select a region appropriate for your users.
7. Wait for the database to finish provisioning.

Once the project is ready, open its dashboard.

### Understand the project credentials

The Android application needs the Supabase project URL and a client-safe publishable key (or the legacy anon key, if that is what the project uses).

You can find the project API details in the Supabase dashboard under the project's API settings.

Never put the `service_role` key in an Android application. It has elevated privileges and must remain on a trusted server.

---

## 5. Run the database setup script

Follow these steps carefully.

### Step 1 — Open the SQL Editor

In your Supabase project dashboard:

1. Find **SQL Editor** in the left navigation.
2. Open it.
3. Create a new query.

### Step 2 — Open the SQL file

Open `supabase-schema.sql` from this repository.

Copy the complete contents of the file.

### Step 3 — Execute the script

1. Paste the SQL into the Supabase SQL Editor.
2. Review that the complete script has been pasted.
3. Click **Run**.
4. Wait for execution to finish.
5. Check the result panel for errors.

If the script fails, read the first error carefully. Do not repeatedly execute the entire script without understanding the error.

### Step 4 — Inspect the database

Open **Table Editor** in Supabase.

You should see:

- `students`
- `attendances`
- `payments`
- `sync_changes`

The script also creates triggers, functions, indexes, and RLS policies. These are not all displayed as ordinary table rows.

### Important: fresh setup versus existing database

The script uses statements such as `CREATE TABLE`, `CREATE TRIGGER`, and `CREATE POLICY`. These can fail if the corresponding objects already exist.

If you already have a Supabase database containing application data, do not drop tables or rerun the setup script as a shortcut. Use versioned migrations that preserve existing records.

---

## 6. Understand the database tables

A database table is a structured collection of records. Each column describes one property of a record.

### 6.1 `students`

This table stores the students managed by a teacher.

| Column | Type | Meaning |
|---|---|---|
| `id` | UUID | Unique student identifier. |
| `teacher_id` | UUID | ID of the teacher who owns the student. |
| `name` | TEXT | Student's name. |
| `phone_number` | TEXT | Contact number. |
| `enrollment_date` | DATE | Enrollment date. |
| `created_at` | TIMESTAMPTZ | Creation timestamp. |
| `updated_at` | TIMESTAMPTZ | Last-update timestamp supplied by the application. |
| `deleted_at` | TIMESTAMPTZ | Soft-deletion timestamp; `NULL` means active. |

#### What is a UUID?

UUID stands for Universally Unique Identifier. It is a 128-bit identifier used to identify records.

Example:

```text
550e8400-e29b-41d4-a716-446655440000
```

UUIDs are useful when records are created on multiple devices because each device can generate an identifier without asking the server for the next integer ID.

#### What is `teacher_id`?

`teacher_id` identifies the Supabase Auth user who owns the student record.

The default value:

```sql
DEFAULT auth.uid()
```

asks Supabase/PostgreSQL to use the currently authenticated user's ID when the insert does not provide a value.

This is one part of the data-ownership model. RLS policies enforce the ownership restriction.

### 6.2 `attendances`

This table stores attendance for individual students.

| Column | Type | Meaning |
|---|---|---|
| `id` | UUID | Unique attendance identifier. |
| `student_id` | UUID | Student associated with the attendance. |
| `attendance_date` | DATE | Date of attendance. |
| `attendance_status` | TEXT | `PRESENT`, `ABSENT`, or `LATE`. |
| `created_at` | TIMESTAMPTZ | Creation timestamp. |
| `updated_at` | TIMESTAMPTZ | Last-update timestamp. |
| `deleted_at` | TIMESTAMPTZ | Soft-deletion timestamp. |

The database has this constraint:

```sql
UNIQUE (student_id, attendance_date)
```

It prevents duplicate attendance entries for the same student on the same date.

For example, the database will reject a second attendance row for Student A on the same date.

### 6.3 `payments`

This table stores payments associated with students.

| Column | Type | Meaning |
|---|---|---|
| `id` | UUID | Unique payment identifier. |
| `student_id` | UUID | Student associated with the payment. |
| `payment_date` | DATE | Date of payment. |
| `amount` | NUMERIC(10, 2) | Payment amount. |
| `note` | TEXT | Optional payment description. |
| `created_at` | TIMESTAMPTZ | Creation timestamp. |
| `updated_at` | TIMESTAMPTZ | Last-update timestamp. |
| `deleted_at` | TIMESTAMPTZ | Soft-deletion timestamp. |

Why use `NUMERIC(10, 2)` for money?

It stores decimal values accurately to two decimal places. Floating-point types such as `REAL` and `DOUBLE PRECISION` are generally unsuitable for storing monetary amounts.

### 6.4 `sync_changes`

This table records changes to synchronized records.

| Column | Type | Meaning |
|---|---|---|
| `version` | BIGINT | Automatically increasing change identifier. |
| `entity_type` | TEXT | Table/entity that changed. |
| `entity_id` | UUID | ID of the affected record. |
| `operation` | TEXT | `INSERT`, `UPDATE`, or `DELETE`. |
| `changed_at` | TIMESTAMPTZ | Time the change was logged. |

Example:

| version | entity_type | entity_id | operation |
|---:|---|---|---|
| 1 | STUDENTS | `...` | INSERT |
| 2 | ATTENDANCES | `...` | INSERT |
| 3 | PAYMENTS | `...` | UPDATE |

The values above are illustrative. Actual IDs and versions are generated by the database.

The change log stores metadata about changes. It does not store a complete copy of each student, attendance, or payment record.

---

## 7. Understand the relationships

The database uses foreign keys to connect related records.

```text
                 students
              ┌─────────────┐
              │ id (PK)     │
              │ teacher_id  │
              │ name        │
              └──────┬──────┘
                     │
           ┌─────────┴─────────┐
           │                   │
           ▼                   ▼
      attendances           payments
    ┌─────────────┐       ┌─────────────┐
    │ id (PK)     │       │ id (PK)     │
    │ student_id  │       │ student_id  │
    │ date        │       │ amount      │
    │ status      │       │ payment_date│
    └─────────────┘       └─────────────┘
```

### What is a primary key?

A primary key (PK) uniquely identifies a row in a table.

For example, `students.id` uniquely identifies a student.

### What is a foreign key?

A foreign key (FK) points to a primary key in another table.

For example:

```sql
student_id UUID REFERENCES public.students(id)
```

This ensures that an attendance or payment row references an existing student.

### What does `ON DELETE CASCADE` mean?

If a student row is physically deleted, PostgreSQL also deletes its related attendance and payment rows.

This is different from soft deletion. Setting `deleted_at` does not activate `ON DELETE CASCADE`; it only changes the timestamp.

---

## 8. Understand offline delta synchronization

### What is delta synchronization?

Delta synchronization means transferring only the changes that have occurred since the last successful synchronization.

Without delta synchronization, the application might need to download all records repeatedly.

With delta synchronization, it can ask:

> Which records have changed after version 150?

The server can then return only the relevant change-log entries.

### How it works

```text
       ANDROID DEVICE                         SUPABASE
    ┌─────────────────┐                  ┌─────────────────┐
    │ Last version: 10│                  │ sync_changes    │
    └────────┬────────┘                  │                 │
             │                           │ version 11      │
             │ Request changes > 10      │ version 12      │
             ├──────────────────────────>│ version 13      │
             │                           │                 │
             │ Return versions 11–13     │                 │
             │<──────────────────────────┤                 │
    ┌────────▼────────┐                  └─────────────────┘
    │ Apply changes   │
    │ to local Room   │
    └────────┬────────┘
             │
    ┌────────▼────────┐
    │ Save cursor: 13 │
    └─────────────────┘
```

### Example

Suppose a device has already processed version `10`.

While the device is offline, another device creates or updates records. The server records those changes as versions `11`, `12`, and `13`.

When the first device reconnects:

1. It requests changes after version `10`.
2. The server returns the available change-log entries.
3. The app identifies the affected entities and records.
4. The app retrieves and applies the corresponding data.
5. The app saves the new cursor only after successful processing.

### Why save the cursor after applying changes?

Imagine the app receives versions 11–13 but crashes before applying version 12.

If it saves cursor 13 too early, it may skip changes that were never applied.

The cursor should therefore represent the last change that the client has successfully processed, not merely the last version it received.

### What happens when a record is deleted?

A physical deletion removes the original row. The change log still contains the entity ID and operation `DELETE`, allowing the client to learn that the record was removed.

A soft deletion keeps the row and sets `deleted_at`. The trigger records that UPDATE operation.

The Android sync engine must understand both behaviors and handle them consistently.

---

## 9. Understand triggers and RPC functions

### 9.1 What is a trigger?

A trigger is a database action that runs automatically when an event occurs.

This project uses triggers on:

- `students`
- `attendances`
- `payments`

Each trigger runs after an INSERT, UPDATE, or DELETE operation.

For example:

1. The application inserts a student.
2. PostgreSQL stores the student.
3. The student trigger runs.
4. `log_sync_change()` inserts a row into `sync_changes`.
5. The sync log now contains the student's ID and operation.

The Android application does not have to manually write a change-log row for each operation.

### 9.2 What is an RPC function?

RPC means Remote Procedure Call. In Supabase, an exposed PostgreSQL function can be called through the API.

The setup script defines three functions.

| Function | Purpose |
|---|---|
| `get_current_sync_version()` | Returns the latest recorded version. |
| `get_changes_after_version(p_version, p_limit)` | Returns change-log entries after a given version. |
| `soft_delete_students(p_student_ids, p_timestamp)` | Sets the deletion timestamp for the specified students. |

The Android application must use the exact function names and parameter names expected by the database.

### Important distinction

`get_changes_after_version()` returns change metadata. It does not automatically return complete student, attendance, and payment objects.

The client needs a well-defined strategy for retrieving and applying the affected records.

The authorization of these RPC functions must also be configured and tested before exposing them to authenticated clients.

---

## 10. Understand Row Level Security

### What is RLS?

Row Level Security (RLS) is a PostgreSQL feature that controls which rows a database role can access.

It is especially important for applications where multiple teachers use the same backend.

Without ownership checks, one teacher could potentially access another teacher's records.

### How ownership works here

The `students` table has a `teacher_id` column.

The student policy checks:

```sql
auth.uid() = teacher_id
```

`auth.uid()` represents the authenticated user's Supabase ID.

For attendance and payments, the policy checks ownership through the related student.

This means:

- A teacher can access attendance belonging to their students.
- A teacher can access payments belonging to their students.
- A teacher cannot access another teacher's records through the same policies.

### Why enable RLS on every user-data table?

Enabling RLS activates PostgreSQL's row-level access checks for the table.

A policy then defines what a particular role is allowed to do.

The setup script enables RLS on:

- `students`
- `attendances`
- `payments`

The `sync_changes` table needs its own deliberate access design. It is not automatically protected by the policies on the other three tables.

**Do not assume that enabling RLS on the main tables automatically secures RPC functions or the change log.**

---

## 11. Verify the setup

After running the SQL script, use the Supabase dashboard to inspect the objects.

### Check the tables

Open **Table Editor** and verify that these tables exist:

```text
students
attendances
payments
sync_changes
```

### Check RLS

Open each user-data table and inspect its RLS status.

RLS should be enabled for:

- `students`
- `attendances`
- `payments`

### Check triggers

Open the database's trigger/function view and verify that these triggers exist:

```text
trg_students_sync
trg_attendances_sync
trg_payments_sync
```

### Check functions

Verify that these functions exist:

```text
get_current_sync_version
get_changes_after_version
soft_delete_students
log_sync_change
```

### Optional verification queries

Run these queries in the SQL Editor.

**List the application tables:**

```sql
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
  AND table_type = 'BASE TABLE'
ORDER BY table_name;
```

**Check RLS status:**

```sql
SELECT
    schemaname,
    tablename,
    rowsecurity
FROM pg_tables
WHERE schemaname = 'public'
  AND tablename IN (
      'students',
      'attendances',
      'payments',
      'sync_changes'
  )
ORDER BY tablename;
```

**List synchronization triggers:**

```sql
SELECT
    event_object_table AS table_name,
    trigger_name
FROM information_schema.triggers
WHERE trigger_schema = 'public'
ORDER BY event_object_table, trigger_name;
```

**Inspect the latest change-log entries:**

```sql
SELECT
    version,
    entity_type,
    entity_id,
    operation,
    changed_at
FROM public.sync_changes
ORDER BY version DESC
LIMIT 20;
```

---

## 12. Connect the Android application

The Android application needs the Supabase project URL and a client-safe API key.

Keep configuration outside source-controlled files where appropriate. Do not commit private credentials.

For this project, follow the repository's existing configuration approach rather than introducing a second configuration mechanism.

### Authentication requirement

The database uses `auth.uid()` to identify the current user.

Therefore, requests that depend on teacher ownership must be sent with a valid authenticated Supabase session.

A publishable/anon key identifies the application project; it does not identify the teacher. The user's access token/session provides the authenticated identity used by RLS.

### Local-first behavior

The application should continue to use Room for local operations.

Cloud synchronization should only run when the user has connected an account and the app's ownership/linking rules permit synchronization.

Do not automatically assign locally owned records to a newly signed-in account without an explicit and validated linking operation.

---

## 13. Security checklist

Before deploying this backend for real users, verify every item below.

- [ ] RLS is enabled on every table containing user-owned data.
- [ ] Policies are tested using at least two different authenticated users.
- [ ] `sync_changes` has an explicit authorization strategy.
- [ ] RPC functions have appropriate EXECUTE permissions.
- [ ] RPC functions cannot reveal another teacher's change metadata.
- [ ] Functions using `SECURITY DEFINER` have a safe, controlled `search_path`.
- [ ] The Android app never contains the `service_role` key.
- [ ] Soft-delete behavior is consistent between Room and Supabase.
- [ ] The sync cursor is saved only after changes are successfully applied.
- [ ] Existing production data is migrated rather than recreated or dropped.
- [ ] Database backups and recovery procedures are understood.

### Important note about the supplied schema

The SQL file documents the schema and sync approach supplied for this setup. It should not be treated as a complete production security review.

In particular, the change-log RPC functions require careful authorization. A change log can reveal identifiers and activity metadata even when the underlying tables have RLS enabled.

Before production use, restrict access to the change log and ensure each caller can retrieve only changes belonging to records they own. Also review the permissions of every exposed function.

---

## 14. Common problems

### Error: relation already exists

**Meaning:** The table or another database object already exists.

**What to do:** Check whether you are setting up a new project or modifying an existing database. For an existing project, write a migration instead of rerunning the initial setup script.

### Error: permission denied

**Meaning:** The current database role does not have the required permission, or an RLS policy rejected the operation.

**What to do:**

1. Confirm that the user is authenticated.
2. Check the user's Supabase session.
3. Inspect the relevant table's RLS policies.
4. Verify the permissions of the RPC function being called.

### Error: new row violates row-level security policy

**Meaning:** The inserted row does not satisfy the applicable INSERT policy.

**What to do:**

1. Confirm that the request has a valid user session.
2. Check that `teacher_id` matches the authenticated user's ID.
3. Confirm that the attendance/payment belongs to a student owned by that user.

### Changes are not appearing in `sync_changes`

**Meaning:** The trigger may not exist, may be disabled, or the original database operation may have failed.

**What to do:**

1. Verify that the relevant trigger exists.
2. Check that it is enabled.
3. Perform a test insert/update in a safe test environment.
4. Inspect the latest `sync_changes` entries.

### The app receives changes but does not receive full records

**Meaning:** `get_changes_after_version()` returns change metadata, not complete entity objects.

**What to do:** Implement and verify the corresponding entity-fetching and deletion-handling logic in the Android sync engine.

---

## 15. Glossary

| Term | Simple explanation |
|---|---|
| PostgreSQL | The relational database system used by Supabase. |
| Supabase | Backend platform providing PostgreSQL, authentication, APIs, and other services. |
| SQL | Language used to create, read, update, and delete database data and objects. |
| Table | A structured collection of records. |
| Row | One record in a table. |
| Column | One property of a record. |
| UUID | A unique identifier suitable for distributed record creation. |
| Primary key | A column or group of columns that uniquely identifies a row. |
| Foreign key | A reference to a row in another table. |
| Index | A data structure that helps the database find rows faster. |
| Trigger | Database code that runs automatically after or before a specified event. |
| Function | Reusable database code that performs an operation and may return a result. |
| RPC | A way for the application to call a remote function. |
| RLS | Row Level Security; controls which rows a database role can access. |
| `auth.uid()` | Supabase helper that returns the authenticated user's ID. |
| Soft delete | Marking a record as deleted without physically removing it. |
| Delta sync | Synchronizing only changes made since a previous sync point. |
| Sync cursor | The last successfully processed change version stored by a client. |
| `TIMESTAMPTZ` | PostgreSQL timestamp type that includes time-zone awareness. |
| `NUMERIC` | Exact decimal number type, useful for monetary values. |

---

## Final notes

This documentation is intended to help a developer understand the backend without needing to search for a separate explanation of every PostgreSQL or Supabase concept.

For the actual database definition, use [`supabase-schema.sql`](supabase-schema.sql). For the setup process and explanations, follow this README from top to bottom.

**Keep the SQL file and this README updated together whenever the database schema or synchronization contract changes.**
