# Online Quiz Application

A Full Stack Online Quiz Application developed using Java, Spring Boot, MySQL, HTML, CSS, and JavaScript.

This application provides separate portals for students and administrators. Students can attend online examinations, while administrators can manage subjects, exams, questions, and view student results.

## Features

### Student Portal
- Student registration and login.
- View available subjects and exams.
- Attend timed online examinations.
- Automatic answer saving.
- Automatic exam submission when time expires.
- Camera monitoring during examinations.
- Browser tab-switch and head-movement warnings.
- View exam history, scores, and results.

### Admin Portal
- Secure administrator login.
- Dashboard with summary information.
- Add and manage subjects.
- Create, update, and delete exams.
- Add, edit, and delete questions.
- View student examination results.
- View recent exam activity.

### Security
- Spring Security authentication and authorization.
- Role-based access control for Admin and Student.
- BCrypt password encryption.
- CSRF protection.
- Session management and logout.
- Exam-attempt ownership validation.

## Technologies Used

### Backend
- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- Maven

### Frontend
- HTML5
- CSS3
- JavaScript

### Database
- MySQL

### Tools
- Eclipse IDE
- Postman
- Git and GitHub

## Prerequisites

- Java 21
- MySQL Server
- Eclipse IDE or another Java IDE
- Maven

## Database Configuration

1. Create a MySQL database named `quizdb`.
2. Configure your database credentials using environment variables:

   - `DB_USERNAME`
   - `DB_PASSWORD`

3. Make sure the database connection settings are configured in `application.properties`.

## Run the Application

1. Clone the repository:

   ```bash
   git clone https://github.com/bindu-akula/quiz-application.git
   ```

2. Open the project in Eclipse as an existing Maven project.
3. Configure the database environment variables in your IDE run configuration.
4. Run `QuizApplication.java` as a Java application.
5. Open your browser and visit:

   ```text
   http://localhost:8080
   ```

   ## Application Workflow

1. Students register and log in to the Student Portal.
2. Students select a subject and available examination.
3. Students read the exam instructions and start the examination.
4. The system saves answers and monitors the examination session.
5. The exam is submitted manually or automatically when the time expires.
6. Students can view their scores and previous exam history.
7. Administrators manage subjects, exams, questions, and student results through the Admin Portal.

## Project Structure

```text
quiz-application/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/quiz/
│   │   └── resources/
│   │       ├── static/
│   │       └── application.properties
│   └── test/
├── pom.xml
└── README.md

```

## Author

**Bindu Akula**

GitHub: [bindu-akula](https://github.com/bindu-akula)

## License

This project is developed for learning and portfolio purposes.

## Application Screenshots

### Welcome Page
![Welcome Page](screenshots/welcome-page.png)

### Student Login
![Student Login](screenshots/Student-login.png)

### Subject Selection
![Subject Selection](screenshots/Subject-Selection.png)

### Exam Instructions
![Exam Instructions](screenshots/Exam-Instructions.png)

### Admin Login
![Admin Login](screenshots/Admin-login.png)

### Admin Dashboard
![Admin Dashboard](screenshots/Admin-Dashboard.png)

### Manage Subjects
![Manage Subjects](screenshots/Manage-Subjects.png)

### Manage Exams
![Manage Exams](screenshots/Manage-Exams.png)

### Manage Questions
![Manage Questions](screenshots/Manage-Questions.png)

### Student Results
![Student Results](screenshots/Student-Results.png)
