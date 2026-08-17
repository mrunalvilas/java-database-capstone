**Section 1: Architecture summary**
- This Spring Boot application uses both MVC and REST controllers. 
- Thymeleaf templates are used for the Admin and Doctor dashboards, while REST APIs serve all other modules. 
- The application interacts with two databases—MySQL (for patient, doctor, appointment, and admin data) and MongoDB (for prescriptions). 
- All controllers route requests through a common service layer, which in turn delegates to the appropriate repositories. 
- MySQL uses JPA entities while MongoDB uses document models.
- It is a role based portal displaying deep understanding of java development with spring boot.

**Section 2: Numbered flow of data and control**
- 1. User accesses AdminDashboard or Appointment pages.
- 2. The action is routed to the appropriate Thymeleaf or REST controller.
- 3. The controller calls the service layer, since service layer is using 2 kinds of repositories for different response types
- 4. It calls Mysql and mongoDB repo
- 5. the repo Mysql is sending JPA entities for patient, doctor, appointment and admin, 
- 6. while mongoDB is sending document objects for prescription
- 7. to retrieve both these responses DB access is essential