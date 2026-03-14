CREATE DATABASE IF NOT EXISTS `progetto3` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `progetto3`;

CREATE TABLE IF NOT EXISTS users (
 user_id INT AUTO_INCREMENT PRIMARY KEY,
 username VARCHAR(255) NOT NULL UNIQUE,
 password VARCHAR(255) NOT NULL,
 name VARCHAR(255) NOT NULL,
 surname VARCHAR(255) NOT NULL,
 email VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS workgroups (
 group_id INT AUTO_INCREMENT PRIMARY KEY,
 title VARCHAR(255) NOT NULL,
 creator_user_id INT NOT NULL,
 creation_date DATE NOT NULL,
 activity_duration INT NOT NULL,
 min_participants INT NOT NULL CHECK (min_participants >= 2),
 max_participants INT NOT NULL CHECK (max_participants >= 2),
 status ENUM('ACTIVE', 'INACTIVE') NOT NULL,
 FOREIGN KEY (creator_user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS group_participants (
 user_id INT NOT NULL,
 group_id INT NOT NULL,
 FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
 FOREIGN KEY (group_id) REFERENCES workgroups(group_id) ON DELETE CASCADE
);
