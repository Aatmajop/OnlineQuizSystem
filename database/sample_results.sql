USE online_quiz_system;

INSERT INTO quiz_results (username, total_questions, correct_answers, wrong_answers, percentage, status, attempted_at)
VALUES ('sample_user', 5, 4, 1, 80.00, 'PASS', '2026-06-11 10:30:00');

SET @result_id = LAST_INSERT_ID();

INSERT INTO answer_reviews (result_id, question_text, selected_answer, correct_answer, is_correct) VALUES
(@result_id, 'Which keyword is used to inherit a class in Java?', 'B', 'B', TRUE),
(@result_id, 'Which collection class stores dynamic ordered elements?', 'B', 'B', TRUE),
(@result_id, 'Which method is the entry point of a Java application?', 'C', 'C', TRUE),
(@result_id, 'Which JDBC interface is used to execute parameterized SQL?', 'A', 'B', FALSE),
(@result_id, 'Which exception is checked in Java?', 'C', 'C', TRUE);
