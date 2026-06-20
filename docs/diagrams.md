# Online Quiz System Diagrams

## Flowchart

```mermaid
flowchart TD
    A["Start Application"] --> B["Initialize MySQL Tables"]
    B --> C["Main Menu"]
    C --> D{"Choose Module"}
    D --> E["Admin Login"]
    D --> F["Start Quiz"]
    D --> G["Exit"]
    E --> H{"Valid Credentials?"}
    H -->|No| C
    H -->|Yes| I["Admin Dashboard"]
    I --> J["Add Question"]
    I --> K["View Questions"]
    I --> L["Remove Question"]
    I --> M["View Result History"]
    J --> I
    K --> I
    L --> I
    M --> I
    F --> N["Load Questions"]
    N --> O["Start Countdown Timer"]
    O --> P["Display One Question"]
    P --> Q{"User Action"}
    Q -->|Answer| P
    Q -->|Next/Previous| P
    Q -->|Submit| R["Calculate Score"]
    O -->|Time Expired| R
    R --> S["Save Result and Reviews"]
    S --> T["Show Score and Answer Review"]
    T --> C
    G --> U["End"]
```

## UML Class Diagram

```mermaid
classDiagram
    class OnlineQuizSystem {
        +main(String[] args) void
    }

    class Main {
        +main(String[] args) void
    }

    class DatabaseConfig {
        +getConnection() Connection
    }

    class DatabaseInitializer {
        +initialize() void
    }

    class Person {
        -int id
        -String username
        +getId() int
        +getUsername() String
    }

    class Admin
    class User

    class Question {
        -int id
        -String questionText
        -String optionA
        -String optionB
        -String optionC
        -String optionD
        -char correctAnswer
        +getCorrectOptionText() String
    }

    class QuizResult {
        -String username
        -int totalQuestions
        -int correctAnswers
        -int wrongAnswers
        -double percentage
        -String status
        -LocalDateTime attemptedAt
    }

    class AdminDAO {
        +authenticate(String username, String password) Optional~Admin~
    }

    class QuestionDAO {
        +addQuestion(Question question) void
        +findAll() List~Question~
        +deleteById(int id) boolean
    }

    class ResultDAO {
        +saveResult(QuizResult result, List~AnswerReview~ reviews) int
        +findAll() List~QuizResult~
    }

    class AdminService {
        +login(TimedInput input) Optional~Admin~
        +showDashboard(TimedInput input, Admin admin) void
    }

    class QuizService {
        +startQuiz(TimedInput input) void
    }

    class AnswerReview {
        +Question question
        +char selectedAnswer
        +boolean isCorrect
    }

    class InputValidator
    class PasswordUtil
    class TimedInput

    Person <|-- Admin
    Person <|-- User
    Main --> OnlineQuizSystem
    OnlineQuizSystem --> AdminService
    OnlineQuizSystem --> QuizService
    OnlineQuizSystem --> DatabaseInitializer
    DatabaseInitializer --> DatabaseConfig
    AdminDAO --> DatabaseConfig
    QuestionDAO --> DatabaseConfig
    ResultDAO --> DatabaseConfig
    AdminService --> AdminDAO
    AdminService --> QuestionDAO
    AdminService --> ResultDAO
    QuizService --> QuestionDAO
    QuizService --> ResultDAO
    QuizService --> AnswerReview
    AnswerReview --> Question
```
