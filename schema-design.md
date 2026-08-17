# MySQL Database Design

### Table: patients
- id: INT, Primary Key, Auto Increment
- name: VARCHAR(100), Not Null
- email: VARCHAR(150), Not Null, Unique
- password: VARCHAR(255), Not Null
- phone: VARCHAR(20), Not Null
- created_at: DATETIME, Not Null
- updated_at: DATETIME

### Table: doctors
- id: INT, Primary Key, Auto Increment
- name: VARCHAR(100), Not Null
- email: VARCHAR(150), Not Null, Unique
- password: VARCHAR(255), Not Null
- specialization: VARCHAR(100), Not Null
- phone: VARCHAR(20), Not Null
- created_at: DATETIME, Not Null
- updated_at: DATETIME


### Table: appointments
- id: INT, Primary Key, Auto Increment
- doctor_id: INT, Foreign Key → doctors(id), Not Null
- patient_id: INT, Foreign Key → patients(id), Not Null
- appointment_time: DATETIME, Not Null
- status: INT (0 = Scheduled, 1 = Completed, 2 = Cancelled), Not Null
- created_at: DATETIME, Not Null

### Table: doctor_availability
- id: INT, Primary Key, Auto Increment
- doctor_id: INT, Foreign Key → doctors(id), Not Null
- available_date: DATE, Not Null
- start_time: TIME, Not Null
- end_time: TIME, Not Null
- status: INT (0 = Available, 1 = Unavailable), Not Null


### Table: admin
- id: INT, Primary Key, Auto Increment
- name: VARCHAR(100), Not Null
- email: VARCHAR(150), Not Null, Unique
- password: VARCHAR(255), Not Null
- created_at: DATETIME, Not Null

# MongoDB Collection Design
### Collection: prescriptions
```json
{
  "_id": "ObjectId('64abc123456')",
  "patientName": "John Smith",
  "appointmentId": 51,
  "medication": "Paracetamol",
  "dosage": "500mg",
  "doctorNotes": "Take 1 tablet every 6 hours.",
  "refillCount": 2,
  "pharmacy": {
    "name": "Walgreens SF",
    "location": "Market Street"
  }
}
```

### Collection: feedback

The `feedback` collection stores flexible patient feedback after an appointment. MongoDB is suitable because feedback can contain optional fields, ratings, tags, comments, and additional metadata without requiring a fixed schema.

### Example Document

```json
{
  "_id": "feedback_1001",
  "appointmentId": 501,
  "patientId": 101,
  "doctorId": 201,
  "rating": 5,
  "comment": "The doctor was very helpful and explained the treatment clearly.",
  "tags": [
    "professional",
    "friendly",
    "clear-explanation"
  ],
  "categories": {
    "communication": 5,
    "waitingTime": 4,
    "overallExperience": 5
  },
  "metadata": {
    "submittedFrom": "web",
    "language": "English",
    "anonymous": false
  },
  "submittedAt": "2026-08-17T10:30:00Z",
  "status": "Published"
}
```