# דוגמות קוד - פתרון ל-SQL Injection ובעיות אחרות

## 1. SQL Injection - Before & After

### ❌ לפני (עם הפגיעות)

```java
// sqlConnection.java
public void saveQuestionToDB(Question question) {
    if(question == null) return;
    try {
        Statement st = con.createStatement();
        if(question instanceof AmericanQuestion) {
            AmericanQuestion temp = (AmericanQuestion)question;
            // ⚠️ VULNERABLE TO SQL INJECTION!
            st.executeQuery("INSERT INTO multiple_choice (questionID, answer) values" +
                "( " + temp.getQuestionID() +"," + temp.getAnsList() + ");");
        }
    } catch(Exception e) {
        System.out.println("Error saving question to DB");
    }
}
```

### ✅ אחרי (מאובטח)

```java
public void saveQuestionToDB(Question question) {
    if(question == null) return;
    
    String sql = "INSERT INTO multiple_choice (questionID, answer) VALUES (?, ?)";
    
    try (PreparedStatement ps = con.prepareStatement(sql)) {
        if(question instanceof AmericanQuestion) {
            AmericanQuestion temp = (AmericanQuestion)question;
            ps.setInt(1, temp.getQuestionID());
            ps.setString(2, temp.getAnsList().toString());
            ps.executeUpdate();  // ✅ NOT executeQuery!
            logger.info("Question saved successfully: " + temp.getQuestionID());
        }
    } catch(SQLException e) {
        logger.error("Error saving question to DB", e);
        throw new DataAccessException("Failed to save question", e);
    }
}
```

---

## 2. Database.java - HandelAQuestion Method

### ❌ לפני

```java
public boolean HandelAQuestion(Question tempQ) {
    int lecturerID = tempQ.lecturer;
    Connection con = mySql.con;
    try {
        // ⚠️ MULTIPLE SQL INJECTION VULNERABILITIES!
        String str = "INSERT INTO questions (questionID, question,lecturerID,typeQuestion) VALUES ( '" +
                tempQ.questionID +"', '" +tempQ.question +"', '"+ lecturerID + "', '" + tempQ.type +"')" +
                "ON DUPLICATE KEY UPDATE question = ' " +tempQ.question + "' ;" ;
        PreparedStatement questionStat = con.prepareStatement(str);
        questionStat.executeUpdate();
        
        if(tempQ.type == 1) {
            AmericanQuestion tempQuest = (AmericanQuestion)tempQ;
            // ⚠️ ANOTHER VULNERABILITY!
            PreparedStatement multipleChoiceStat = con.prepareStatement(
                "INSERT INTO multiple_choice ( questionID, answer ) VALUES ( '" +
                        tempQ.questionID +"' , '" + tempQuest.ansList.toString() + "' )" +
                        "ON DUPLICATE KEY UPDATE answer = ' "+ tempQuest.ansList.toString() + "';");
            multipleChoiceStat.executeUpdate();
        }
    } catch(SQLException e) {
        System.out.println(e);
        System.out.println("problem to update whit question 1");
    }
    return true;
}
```

### ✅ אחרי

```java
public boolean handleAQuestion(Question tempQ) {
    int lecturerID = tempQ.lecturer;
    Connection con = mySql.con;
    
    try {
        // Handle questions table
        String questionSql = "INSERT INTO questions (questionID, question, lecturerID, typeQuestion) " +
                           "VALUES (?, ?, ?, ?) " +
                           "ON DUPLICATE KEY UPDATE question = ?, typeQuestion = ?";
        
        try (PreparedStatement questionStmt = con.prepareStatement(questionSql)) {
            questionStmt.setInt(1, tempQ.questionID);
            questionStmt.setString(2, tempQ.question);
            questionStmt.setInt(3, lecturerID);
            questionStmt.setInt(4, tempQ.type);
            questionStmt.setString(5, tempQ.question);  // For update
            questionStmt.setInt(6, tempQ.type);         // For update
            questionStmt.executeUpdate();
        }
        
        // Handle question answers
        if(tempQ.type == 1) {
            AmericanQuestion tempQuest = (AmericanQuestion)tempQ;
            
            String answerSql = "INSERT INTO multiple_choice (questionID, answer) " +
                             "VALUES (?, ?) " +
                             "ON DUPLICATE KEY UPDATE answer = ?";
            
            try (PreparedStatement answerStmt = con.prepareStatement(answerSql)) {
                answerStmt.setInt(1, tempQ.questionID);
                String answerList = tempQuest.ansList.toString();
                answerStmt.setString(2, answerList);
                answerStmt.setString(3, answerList);  // For update
                answerStmt.executeUpdate();
            }
        } else {
            String answerSql = "INSERT INTO open_question (questionID, answer) " +
                             "VALUES (?, ?) " +
                             "ON DUPLICATE KEY UPDATE answer = ?";
            
            try (PreparedStatement answerStmt = con.prepareStatement(answerSql)) {
                answerStmt.setInt(1, tempQ.questionID);
                answerStmt.setString(2, tempQ.answer);
                answerStmt.setString(3, tempQ.answer);  // For update
                answerStmt.executeUpdate();
            }
        }
        
        logger.info("Question handled successfully: " + tempQ.questionID);
        return true;
        
    } catch(SQLException e) {
        logger.error("Error updating question: " + tempQ.questionID, e);
        throw new DataAccessException("Failed to update question", e);
    }
}
```

---

## 3. sqlConnection.java - Refactored Version

### ✅ מלא ומאובטח

```java
package model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;

public class DatabaseConnection {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    
    private static final String URL = System.getenv("DB_URL") != null ? 
        System.getenv("DB_URL") : "jdbc:mysql://localhost:3306/my_question";
    private static final String USER = System.getenv("DB_USER") != null ? 
        System.getenv("DB_USER") : "root";
    private static final String PASSWORD = System.getenv("DB_PASSWORD") != null ? 
        System.getenv("DB_PASSWORD") : "";
    
    private Connection connection;
    
    // Static initializer - טען driver פעם אחת
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            logger.info("MySQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            logger.error("Failed to load MySQL JDBC Driver", e);
            throw new RuntimeException("MySQL Driver not found", e);
        }
    }
    
    public DatabaseConnection() {
        this.connection = getConnection();
        if (this.connection == null) {
            logger.error("Failed to establish database connection");
            throw new RuntimeException("Could not establish database connection");
        }
    }
    
    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            conn.setAutoCommit(true);
            logger.debug("Database connection established");
            return conn;
        } catch(SQLException e) {
            logger.error("Error getting connection to database", e);
            return null;
        }
    }
    
    public void executeQuery(String query) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be null or empty");
        }
        
        try (Statement st = connection.createStatement()) {
            st.execute(query);
            logger.debug("Query executed successfully");
        } catch (SQLException ex) {
            logger.error("Error executing query: " + query, ex);
            throw ex;
        }
    }
    
    public void executeUpdate(String query) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be null or empty");
        }
        
        try (Statement st = connection.createStatement()) {
            int rowsAffected = st.executeUpdate(query);
            logger.debug("Update executed, rows affected: " + rowsAffected);
        } catch (SQLException ex) {
            logger.error("Error executing update: " + query, ex);
            throw ex;
        }
    }
    
    public ResultSet executeQueryAndGetResult(String query) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be null or empty");
        }
        
        try {
            Statement st = connection.createStatement();
            ResultSet rs = st.executeQuery(query);
            logger.debug("Query executed, results retrieved");
            return rs;
        } catch (SQLException ex) {
            logger.error("Error executing query and retrieving results: " + query, ex);
            throw ex;
        }
    }
    
    public void closeMySql() {
        if (connection != null) {
            try {
                connection.close();
                logger.info("Database connection closed");
            } catch (SQLException e) {
                logger.error("Error closing database connection", e);
            }
        }
    }
    
    public Connection getConnection() {
        return connection;
    }
    
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            logger.error("Error checking connection status", e);
            return false;
        }
    }
}
```

---

## 4. pom.xml - שיפור ההוספות

### ✅ Dependencies שצריכים להיות

```xml
<dependencies>
    <!-- JavaFX -->
    <dependency>
        <groupId>org.openjfx</groupId>
        <artifactId>javafx-controls</artifactId>
        <version>17.0.2</version>
    </dependency>
    <dependency>
        <groupId>org.openjfx</groupId>
        <artifactId>javafx-fxml</artifactId>
        <version>17.0.2</version>
    </dependency>
    
    <!-- MySQL Database Driver -->
    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.33</version>
    </dependency>
    
    <!-- Logging -->
    <dependency>
        <groupId>org.slf4j</groupId>
        <artifactId>slf4j-api</artifactId>
        <version>2.0.5</version>
    </dependency>
    <dependency>
        <groupId>ch.qos.logback</groupId>
        <artifactId>logback-classic</artifactId>
        <version>1.4.6</version>
    </dependency>
    
    <!-- Testing -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter-api</artifactId>
        <version>${junit.version}</version>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter-engine</artifactId>
        <version>${junit.version}</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## 5. logback.xml - Configuration File

יצור קובץ: `src/main/resources/logback.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <appender name="FILE" class="ch.qos.logback.core.FileAppender">
        <file>logs/app.log</file>
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <logger name="model" level="DEBUG"/>
    <logger name="view" level="INFO"/>
    
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>
</configuration>
```

---

## 6. Exception Handling - Custom Exception Class

```java
// model/DataAccessException.java
package model;

public class DataAccessException extends RuntimeException {
    public DataAccessException(String message) {
        super(message);
    }
    
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

---

## 7. Environment Variables Setup

### Windows (.env.example)
```
DB_URL=jdbc:mysql://localhost:3306/my_question
DB_USER=root
DB_PASSWORD=your_secure_password_here
```

### Linux/Mac (.env.example)
```bash
export DB_URL="jdbc:mysql://localhost:3306/my_question"
export DB_USER="root"
export DB_PASSWORD="your_secure_password_here"
```

### Application.java - Load Environment
```java
package Application;

import java.nio.file.Files;
import java.nio.file.Paths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HelloApplication extends Application {
    private static final Logger logger = LoggerFactory.getLogger(HelloApplication.class);
    
    @Override
    public void start(Stage stage) throws IOException {
        // Load environment variables from .env file if exists
        try {
            String envFile = ".env";
            if (Files.exists(Paths.get(envFile))) {
                Files.lines(Paths.get(envFile))
                    .filter(line -> line.contains("="))
                    .forEach(line -> {
                        String[] parts = line.split("=", 2);
                        if (parts.length == 2) {
                            System.setProperty(parts[0].trim(), parts[1].trim());
                        }
                    });
            }
        } catch (Exception e) {
            logger.warn("Could not load .env file", e);
        }
        
        // ... rest of your code
    }
}
```

---

## 🎯 Checklist Implementation

- [ ] בדוק כל `executeQuery()` ב-Database.java
- [ ] החלף ל-PreparedStatement בכל מקום
- [ ] הוסף MySQL driver ל-pom.xml
- [ ] קבע environment variables
- [ ] הוסף logging framework
- [ ] חזור על unit tests

