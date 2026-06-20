# Online Quiz System

Complete Java Online Quiz System with two interfaces in the same project:

- Console application, kept from the original version.
- Web application using Spring Boot and Thymeleaf.

Both versions use the same MySQL database, question table, admin table, result table, and answer-review table.

## Default Admin Login

```text
Username: admin
Password: admin123
```

## Technology Stack

- Java 17
- Maven
- MySQL
- JDBC
- Spring Boot 3
- Thymeleaf
- HTML, CSS, JavaScript

## Main Classes

Console application:

```text
com.quizsystem.app.OnlineQuizSystem
```

Web application:

```text
com.quizsystem.web.OnlineQuizWebApplication
```

## Run Console Application

```bash
mvn clean compile exec:java
```

Or run this class from Eclipse, IntelliJ IDEA, or VS Code:

```text
com.quizsystem.app.OnlineQuizSystem
```

## Run Web Application

```bash
mvn spring-boot:run
```

Or run this class from Eclipse, IntelliJ IDEA, or VS Code:

```text
com.quizsystem.web.OnlineQuizWebApplication
```

Open the browser:

```text
http://localhost:8080
```

## Database Setup

1. Install MySQL Server.
2. Start the MySQL service.
3. Keep default credentials as `root/root`, or set environment variables:

```text
QUIZ_DB_URL
QUIZ_DB_USER
QUIZ_DB_PASSWORD
```

Default connection:

```text
jdbc:mysql://localhost:3306/online_quiz_system
```

The application creates the database tables, default admin account, and sample questions automatically when it starts.

## Folder Structure

```text
OnlineQuizSystem/
├── pom.xml
├── database/
│   ├── schema.sql
│   ├── sample_questions.sql
│   └── sample_results.sql
├── docs/
│   └── diagrams.md
└── src/main/
    ├── java/com/quizsystem/
    │   ├── app/
    │   │   ├── Main.java
    │   │   └── OnlineQuizSystem.java
    │   ├── config/
    │   │   └── DatabaseConfig.java
    │   ├── dao/
    │   │   ├── AdminDAO.java
    │   │   ├── QuestionDAO.java
    │   │   └── ResultDAO.java
    │   ├── model/
    │   │   ├── Admin.java
    │   │   ├── Person.java
    │   │   ├── Question.java
    │   │   ├── QuizResult.java
    │   │   └── User.java
    │   ├── service/
    │   │   ├── AdminService.java
    │   │   ├── AnswerReview.java
    │   │   └── QuizService.java
    │   ├── util/
    │   │   ├── ConsoleUtil.java
    │   │   ├── DatabaseInitializer.java
    │   │   ├── InputValidator.java
    │   │   ├── PasswordUtil.java
    │   │   └── TimedInput.java
    │   └── web/
    │       ├── OnlineQuizWebApplication.java
    │       ├── controller/
    │       ├── dto/
    │       └── service/
    └── resources/
        ├── application.properties
        ├── static/
        │   ├── css/styles.css
        │   └── js/quiz.js
        └── templates/
            ├── index.html
            ├── admin/
            └── quiz/
```

## Web App Features

Admin Module:
Admin can log in securely, add questions, view questions, remove questions, and view result history.

User Module:
User enters a name, starts the quiz, sees one MCQ at a time, selects answers, navigates previous/next, submits the quiz, and sees final score immediately.

Timer System:
The quiz page displays a countdown timer continuously. JavaScript automatically submits the quiz form when time expires.

Data Storage:
MySQL stores admins, questions, quiz results, and answer reviews permanently. Tables are created automatically.

Result System:
The result screen displays total questions, correct answers, wrong answers, percentage, pass/fail status, and detailed answer review.

## Class Explanation

`OnlineQuizSystem`: Console application entry point.

`OnlineQuizWebApplication`: Spring Boot web application entry point.

`DatabaseConfig`: Provides JDBC connections using environment variables or defaults.

`DatabaseInitializer`: Creates required MySQL tables and inserts default sample data.

`Person`, `Admin`, `User`: Demonstrate inheritance and encapsulation for user identities.

`Question`: Stores MCQ question text, options A-D, and correct answer.

`QuizResult`: Stores score, percentage, status, and attempt date-time.

`AdminDAO`, `QuestionDAO`, `ResultDAO`: JDBC data access classes using prepared statements.

`AdminService`, `QuizService`: Console business logic.

`WebQuizService`: Web quiz scoring and result-saving logic.

`AdminWebController`: Handles web admin login, dashboard, add question, delete question, and logout.

`QuizWebController`: Handles quiz start, quiz display, submission, scoring, and result review.

`HomeController`: Displays the web home page.

`QuestionForm`: Validates admin question form input.

`AnswerReview`: Stores per-question review data for correct/incorrect display.

`PasswordUtil`, `InputValidator`, `TimedInput`: Utility classes for hashing, validation, and timed console input.

## SRS Mapping

- Secure admin login: `AdminDAO` and `AdminWebController`.
- Add/view/remove questions: `QuestionDAO`, `AdminService`, and `AdminWebController`.
- Permanent question storage: MySQL `questions` table.
- Start quiz and display one question at a time: `QuizWebController`, `take.html`, and `quiz.js`.
- Select answers and navigate: radio buttons and previous/next JavaScript controls.
- Submit quiz: `/quiz/submit` endpoint.
- Instant score and answer review: `WebQuizService` and `result.html`.
- Countdown timer and auto-submit: `quiz.js`.
- Result history: MySQL `quiz_results` and `answer_reviews` tables.
- Modular design: model, DAO, service, controller, template, and utility layers.

## Notes

- The console app is still present and runnable.
- The web app is added without removing the original console project.
- MySQL is mandatory for both versions.
- If your MySQL password is not `root`, set `QUIZ_DB_PASSWORD` before running.
