CREATE TABLE test_users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  scenario VARCHAR(100) NOT NULL,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(50) NOT NULL,
  expected_result VARCHAR(20) NOT NULL,
  expected_message VARCHAR(200)
);

INSERT INTO test_users (scenario, username, password, expected_result, expected_message) VALUES
  ('Valid user can log in', 'standard_user', 'secret_sauce', 'SUCCESS', NULL),
  ('Locked-out user is blocked', 'locked_out_user', 'secret_sauce', 'FAILURE', 'locked out'),
  ('Wrong password is rejected', 'standard_user', 'wrong_password', 'FAILURE', 'do not match');

CREATE TABLE expected_users (
  id INT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  email VARCHAR(100) NOT NULL
);

INSERT INTO expected_users (id, username, email) VALUES
  (1, 'Bret', 'Sincere@april.biz'),
  (2, 'Antonette', 'Shanna@melissa.tv');