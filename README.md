# Automated Examination System

## Introduction
Welcome to the **Automated Examination System**, a cutting-edge software designed to simplify the creation and management of exams. This system caters to educators, trainers, HR personnel, and certification administrators by providing an efficient solution for generating assessments, managing questions, and tracking results.

**🔒 Note:** This version includes critical security enhancements and modernization improvements. See [Security & Recent Updates](#security--recent-updates) below.

## Table of Contents
- [General Description](#general-description)
- [Features](#features)
- [Entities](#entities)
- [Usage](#usage)
  - [Examples of Use Cases](#examples-of-use-cases)
  - [User Types](#user-types)
- [Installation Instructions](#installation-instructions)
- [Security & Recent Updates](#security--recent-updates)
- [Environment Setup](#environment-setup)
- [Logging & Monitoring](#logging--monitoring)
- [Project Structure](#project-structure)
- [Contribution Guidelines](#contribution-guidelines)
- [License](#license)

## General Description
The Automated Examination System is a comprehensive tool that:
- Allows users to create exams manually or automatically.
- Supports open-ended and multiple-choice questions.
- Offers a database for storing, updating, and deleting questions and answers.
- Enables sorting questions in dictionary order.
- Includes functionality to display answers after each question in tests.

This software is ideal for creating assessments in educational settings, employee training programs, and online learning platforms. It provides flexibility and convenience for self-assessments, recruitment tests, and certification exams.

## Features
- **Manual and Automated Test Creation**: Generate tests with customizable formats, including American-style multiple-choice questions.
- **Question Management**: Add, update, delete, and organize questions and answers.
- **Sorting and Display Options**: Sort questions alphabetically and show answers inline during tests.
- **User-Friendly Interface**: Intuitive menus for exam creation and management.

## Entities
- **Department**:
  - `Department_id`
  - `Department_name`
  - `Number_of_lecturers`
  - `Number_of_students`

- **Lecturers**:
  - `Lecturer_id`
  - `Lecturer_name`
  - `Department_id`
  - `Number_of_tests`

- **Questions**:
  - `Question_id`
  - `Question`
  - `Lecturer_id`
  - `Type_question`

- **Open Questions**:
  - `Question_id`
  - `Answer`

- **Multiple Choice Questions**:
  - `Question_id`
  - `Answer`

- **Exams**:
  - `Date_created`
  - `Title`
  - `Lecturer_id`

## Usage
### Examples of Use Cases
1. **Education and Training**: Generate quizzes for classrooms or corporate training.
2. **Recruitment**: Create certification exams or hiring assessments.
3. **Online Learning**: Support e-learning platforms with integrated exam creation tools.

### User Types
The primary users of this system are exam managers who can:
- Manage questions and answers.
- Generate exams manually or randomly.
- Update and delete existing questions.
- Create assessments for various purposes, including recruitment and certification.

## Installation Instructions

### Prerequisites
- Java 11 or higher
- Maven 3.6+
- MySQL 5.7 or higher
- Environment variables configured (see [Environment Setup](#environment-setup))

### Steps

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/Eliraz-Madar/Question-DB.git
   cd Question-DB/folder/Question-DB
   ```
<<<<<<< HEAD

2. **Set Up Environment Variables**:
   - Copy `.env.example` to `.env`:
     ```bash
     cp .env.example .env
     ```
   - Edit `.env` and configure your database credentials:
     ```
     DB_URL=jdbc:mysql://localhost:3306/your_database
     DB_USER=root
     DB_PASSWORD=your_password
     ```

3. **Build the Project**:
   ```bash
   mvn clean install
   ```

4. **Set Up the Database**:
   - Create your MySQL database
   - Use the provided SQL scripts to create tables and insert sample data
   - Ensure the database connection matches your `.env` configuration

5. **Run the Application**:
   ```bash
   mvn clean javafx:run
   ```
   Or run from your IDE (IntelliJ, Eclipse, VSCode)
=======
   
2. **Set Up the Database**:
   - Use the provided SQL scripts to create tables and insert sample data.
   - Ensure the database connection is properly configured in the application settings.

3. **Run the Application**:
   - Compile and execute the project using your preferred IDE or command line.
   - make sure to include the necessery javaFX jar's
   - past this arguments in the run inviroment if needed
   - modify %PATH_TO_FX% to the lib of the javaFX sdk
     ```VM arguments
     javac --module-path %PATH_TO_FX% --add-modules javafx.controls HelloFX.java
     ```
     
>>>>>>> 9fd41e6adbed6105cb60822b5354a9ac7e477db9

## Contribution Guidelines
We welcome contributions to improve the Automated Examination System! To contribute:
1. Fork this repository.
2. Create a new branch for your changes:
   ```bash
   git checkout -b feature-name
   ```
3. Commit your changes and push to your branch:
   ```bash
   git commit -m "Description of changes"
   git push origin feature-name
   ```
4. Submit a pull request for review.

---

## Security & Recent Updates

### 🔐 Critical Security Fixes (2024)

#### SQL Injection Prevention
- **Issue**: All database queries were vulnerable to SQL injection attacks via string concatenation
- **Solution**: Converted to `PreparedStatement` with parameterized queries
- **Files Updated**: `sqlConnection.java`, `Database.java`
- **Methods Fixed**: 11 total queries across the codebase

#### Credentials Protection
- **Issue**: Database credentials were hardcoded as public static fields
- **Solution**: Moved to environment variables using `System.getenv()`
- **Files Updated**: `sqlConnection.java`, `.env.example` (template)
- **Impact**: Credentials never stored in source code

#### Resource Management
- **Issue**: Statement and ResultSet objects were not being closed, causing memory leaks
- **Solution**: Implemented try-with-resources for automatic resource closure
- **Files Updated**: `sqlConnection.java`, `Database.java`
- **Benefit**: Automatic garbage collection and connection pooling

#### Exception Handling
- **Issue**: Generic exception handling with `System.out.println()`
- **Solution**: Custom `DataAccessException` class with proper logging
- **Files Created**: `DataAccessException.java`
- **Files Updated**: `sqlConnection.java`, `Database.java`

#### Logging Framework
- **Issue**: No structured logging, debugging difficult
- **Solution**: Integrated SLF4J + Logback framework
- **Files Created**: `logback.xml` (configuration)
- **Dependencies Added**: 
  - `org.slf4j:slf4j-api:2.0.5`
  - `ch.qos.logback:logback-classic:1.4.6`

#### Database Driver Updates
- **Issue**: Old MySQL connector, missing dependency
- **Solution**: Updated to MySQL Connector/J 8.0.33
- **Files Updated**: `pom.xml`

#### Driver Initialization
- **Issue**: `Class.forName()` called in every method causing performance overhead
- **Solution**: Moved to static initializer block for single-time loading
- **Files Updated**: `sqlConnection.java`

### 📊 Improvements Summary

| Issue | Severity | Status | File |
|-------|----------|--------|------|
| SQL Injection | CRITICAL | ✅ Fixed | Database.java, sqlConnection.java |
| Credentials Exposure | CRITICAL | ✅ Fixed | sqlConnection.java |
| Resource Leaks | HIGH | ✅ Fixed | sqlConnection.java, Database.java |
| Exception Handling | HIGH | ✅ Fixed | DataAccessException.java |
| Logging Missing | MEDIUM | ✅ Fixed | logback.xml |
| MySQL Driver | MEDIUM | ✅ Updated | pom.xml |
| Driver Loading | MEDIUM | ✅ Optimized | sqlConnection.java |
| Architecture Issues | MEDIUM | ⚠️ Noted | Database.java |
| Hardcoded Values | LOW | ✅ Fixed | .env configuration |
| ResultSet Handling | LOW | ✅ Improved | Database.java |

---

## Environment Setup

### Configuration Files

#### `.env` File
Create a `.env` file in the project root with your database credentials:
```
DB_URL=jdbc:mysql://localhost:3306/question_db
DB_USER=root
DB_PASSWORD=your_secure_password
```

**Security Note**: Never commit `.env` to version control. It's in `.gitignore`.

#### `.env.example`
A template file is provided as reference. Copy and customize for your environment.

### Database Connection
The application loads credentials from environment variables at runtime:
- `DB_URL` - MySQL JDBC connection string
- `DB_USER` - Database username
- `DB_PASSWORD` - Database password

If environment variables are not set, the application will fail to connect (intentionally, for security).

---

## Logging & Monitoring

### Logback Configuration
Logs are configured in `src/main/resources/logback.xml` with the following features:

- **Console Output**: Real-time logs in IDE/console
- **File Output**: Persistent logs in `logs/app.log`
- **Rolling Policy**: Log files rotate daily or at 10MB
- **Retention**: Logs kept for 30 days

### Accessing Logs
1. **Console Logs**: View in IDE output or terminal
2. **File Logs**: Check `logs/app.log` in project root
3. **Log Levels**: INFO (default), DEBUG (verbose), ERROR (errors only)

### Troubleshooting
- If logs directory doesn't exist, it's created automatically
- Check file permissions if logs cannot be written
- Review `logback.xml` to adjust log levels or output

---

## Project Structure

```
Question-DB/
├── folder/Question-DB/
│   ├── src/
│   │   ├── main/java/model/
│   │   │   ├── sqlConnection.java          (Updated: SQL injection fix)
│   │   │   ├── Database.java               (Updated: PreparedStatement)
│   │   │   ├── DataAccessException.java    (New: Custom exception)
│   │   │   └── ... (other models)
│   │   └── main/resources/
│   │       └── logback.xml                 (New: Logging config)
│   ├── pom.xml                             (Updated: Dependencies)
│   ├── .env.example                        (New: Template credentials)
│   ├── .gitignore                          (Updated: Security files)
│   └── README.md                           (This file)
├── logs/                                   (Created at runtime)
│   └── app.log                             (Application logs)
└── target/                                 (Maven build output)
```

### Key Classes

#### `sqlConnection.java`
- **Purpose**: Database connection management
- **Updates**: Environment-based credentials, PreparedStatements, try-with-resources
- **Methods**: `getConnection()`, `executeQuery()`, `executeUpdate()`, `saveQuestionToDB()`

#### `Database.java`
- **Purpose**: Core data access operations
- **Updates**: 4 methods with parameterized queries and null checking
- **Methods**: `handleAQuestion()`, `handleDeleteFromDB()`, `handleDeleteAns()`, `saveAllTestToData()`

#### `DataAccessException.java`
- **Purpose**: Custom exception for database errors
- **Features**: Multiple constructors, stack trace logging, cause propagation

---

## Dependencies

### Maven Dependencies (pom.xml)
```xml
<!-- MySQL Database Driver -->
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>8.0.33</version>
</dependency>

<!-- SLF4J API -->
<dependency>
    <groupId>org.slf4j</groupId>
    <artifactId>slf4j-api</artifactId>
    <version>2.0.5</version>
</dependency>

<!-- Logback Implementation -->
<dependency>
    <groupId>ch.qos.logback</groupId>
    <artifactId>logback-classic</artifactId>
    <version>1.4.6</version>
</dependency>
```

### Version Requirements
- **Java**: 11+
- **Maven**: 3.6+
- **MySQL**: 5.7+
- **JavaFX**: 15+ (via Maven)

---

## Frequently Asked Questions

### Q: How do I update the database credentials?
**A**: Edit the `.env` file with your database URL, username, and password. Never hardcode credentials in the code.

### Q: What if I see SQL errors?
**A**: Check the logs in `logs/app.log`. Enable DEBUG logging in `logback.xml` for more details.

### Q: How do I build without running?
**A**: Use `mvn clean install` to build without starting the application.

### Q: Where are the application logs?
**A**: Logs are written to `logs/app.log` and also displayed in console output.

### Q: Can I run this on a remote database?
**A**: Yes! Set `DB_URL` in `.env` to your remote MySQL server: `jdbc:mysql://host:3306/database`

---
This project is licensed under the MIT License. See the LICENSE file for details.

---
Thank you for using the Automated Examination System. We hope it simplifies your exam creation and management needs!

## Support & Documentation

For detailed information about the security updates and improvements, see:
- **Quick Start**: Review this README and follow Installation Instructions
- **Security Details**: Check the security fixes section above
- **Configuration**: See Environment Setup section
- **Troubleshooting**: Review Logging & Monitoring section
- **Additional Documentation**: See project documentation files (if available)

**Last Updated**: December 2024  
**Version**: 2.0 (Security Enhanced)

