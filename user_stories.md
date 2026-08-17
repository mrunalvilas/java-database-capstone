# User Story Template 

# Admin User Stories
## story Number 1
**Title:**
_As a [Admin], I want [Admin to be able to login], so that [Admin role is set up]._

**Acceptance Criteria:**
1. Able to see username and password fields to accept Admin details
2. Successfull login procedure

**Priority:** [High]
**Story Points:** 2
**Notes:**
- [implement UI validation for both username and password form]


## story Number 2
**Title:**
_As a [Admin], I want [Admin to be able to add a doctor], so that [doctor an be registered in database]._

**Acceptance Criteria:**
1. Admin must be able to add a 'Doctor' to the portal
2. Accepts and save all the doctor details

**Priority:** [High]
**Story Points:** 3
**Notes:**
- [implement CRUD for addingdoctor to the portal]

## story Number 3
**Title:**
_As a [Admin], I want [Admin to be able to  logout], so that [Admin role is set up]._

**Acceptance Criteria:**
1. Successfull logout procedure

**Priority:** [High]
**Story Points:** 2
**Notes:**
- [implement UI validation for logout]

## story Number 4
**Title:**
_As a [Admin], I want [Admin to be able to delete a doctor], so that [doctor an be removed from database]._

**Acceptance Criteria:**
1. Admin must be able to remove a 'Doctor' to the portal

**Priority:** [High]
**Story Points:** 2
**Notes:**
- [implement remove for doctor in the portal]

## story Number 5
**Title:**
_As a [Admin], I want [Admin to be able Run a stored procedure in MySQL CLI to get the number of appointments per month], so that [admin can track usage statistics]._

**Acceptance Criteria:**
1. Admin must be able to arun a stored procedure to get number of appointment per month


**Priority:** [Medium]
**Story Points:** 3
**Notes:**
- [Create and run stored procedure based on role]

# Patient User Stories
## Story Number 1

**Title**:
_As a [Patient], I want [to view a list of doctors without logging in], so that [I can explore available doctors before registering]._

**Acceptance Criteria**:

1. Patient must be able to view the list of available doctors without logging in.
2. Patient must be able to view basic doctor information such as name, specialization, and availability.

**Priority**: [High]
**Story Points**: 3
**Notes**:

- Doctor listing should be accessible to unauthenticated users.

## Story Number 2

**Title**:
_As a [Patient], I want [to sign up using my email and password], so that [I can create an account and book appointments]._

**Acceptance Criteria**:

1. Patient must be able to register using a valid email and password.
2. The system must validate the email format.
3. The system must prevent registration with an email that is already registered.
4. Patient must receive confirmation that registration was successful.

**Priority**: [High]
**Story Points**: 5
**Notes**:

- Store patient registration details securely.
- Password must not be stored as plain text.

## Story Number 3

**Title**:
_As a [Patient], I want [to log into the portal], so that [I can manage my account and appointments]._

**Acceptance Criteria**:

1. Patient must be able to log in using their registered email and password.
2. The system must authenticate the patient's credentials.
3. Patient must be shown an appropriate error message when invalid credentials are entered.
4. Successfully authenticated patients must be redirected to the patient portal.

**Priority**: [High]
**Story Points**: 5
**Notes**:

- Implement secure authentication.
- Restrict appointment management features to logged-in patients.

## Story Number 4

**Title**:
_As a [Patient], I want [to log out of the portal], so that [I can secure my account after finishing my session]._

**Acceptance Criteria**:

1. Patient must be able to log out from the portal.
2. The patient's active session must be invalidated after logout.
3. Patient must not be able to access protected pages after logging out without logging in again.

**Priority**: [Medium]
**Story Points**: 2
**Notes**:

- Clear the authentication/session information during logout.

## Story Number 5

**Title**:
_As a [Patient], I want [to book an hour-long appointment with a doctor], so that [I can consult with the doctor at a scheduled time]._

**Acceptance Criteria**:

1. Patient must be logged in before booking an appointment.
2. Patient must be able to select a doctor and available appointment time.
3. Each appointment must have a duration of one hour.
4. The system must prevent booking an already occupied time slot.
5. Patient must receive confirmation after successfully booking an appointment.

**Priority**: [High]
**Story Points**: 8
**Notes**:

- Appointment availability should be checked before confirming the booking.
Only available time slots should be displayed.

# Doctor User Stories
## Story Number 1
**Title:**  
_As a [Doctor], I want [to log into the portal], so that [I can manage my appointments]._  

**Acceptance Criteria:**
1. Doctor must be able to log in using their registered email and password.
2. The system must authenticate the doctor's credentials.
3. Doctor must receive an appropriate error message when invalid credentials are entered.
4. Successfully authenticated doctors must be redirected to the doctor portal.

**Priority:** [High]  
**Story Points:** 5  
**Notes:**
- Implement secure authentication for doctors.
- Only authenticated doctors should be able to access appointment management features.

## Story Number 2
**Title:**  
_As a [Doctor], I want [to log out of the portal], so that [I can protect my data]._  

**Acceptance Criteria:**
1. Doctor must be able to log out from the portal.
2. The doctor's active session must be invalidated after logout.
3. Doctor must not be able to access protected pages after logging out without logging in again.

**Priority:** [Medium]  
**Story Points:** 2  
**Notes:**
- Clear the authentication/session information during logout.


## Story Number 3
**Title:**  
_As a [Doctor], I want [to view my appointment calendar], so that [I can stay organized]._  

**Acceptance Criteria:**
1. Doctor must be logged in to view the appointment calendar.
2. Doctor must be able to view upcoming appointments in the calendar.
3. Each appointment should display the patient name, date, and time.
4. Appointments should be displayed in chronological order.
5. Doctor should be able to identify available and booked time slots.

**Priority:** [High]  
**Story Points:** 5  
**Notes:**
- Calendar should provide a clear view of the doctor's schedule.
- Only the logged-in doctor's appointments should be displayed.

## Story Number 4
**Title:**  
_As a [Doctor], I want [to mark myself as unavailable for specific dates or time slots], so that [patients can only see and book available slots]._  

**Acceptance Criteria:**
1. Doctor must be able to select a date and time slot as unavailable.
2. The system must prevent patients from booking unavailable slots.
3. Unavailable slots must not be displayed as bookable slots to patients.
4. Doctor must be able to update or remove an existing unavailability period.

**Priority:** [High]  
**Story Points:** 5  
**Notes:**
- Availability changes should be reflected when patients search for appointment slots.
- Existing confirmed appointments should not be automatically cancelled when availability is changed.


## Story Number 5
**Title:**  
_As a [Doctor], I want [to update my profile with my specialization and contact information], so that [patients have up-to-date information]._  

**Acceptance Criteria:**
1. Doctor must be able to view their existing profile information.
2. Doctor must be able to update their specialization.
3. Doctor must be able to update their contact information.
4. The system must validate the updated information before saving it.
5. Updated profile information must be visible to patients.

**Priority:** [Medium]  
**Story Points:** 3  
**Notes:**
- Profile information should be editable only by the logged-in doctor.
- Changes should be saved and reflected immediately after successful update.