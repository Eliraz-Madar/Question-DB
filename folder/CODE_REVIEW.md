# קוד ביקורת - 10 בעיות ותיקונים

## 1. 🔴 **SQL INJECTION VULNERABILITY (עדיפות קריטית)**

### בעיה
הקוד משתמש ב-String concatenation ישירה לבניית SQL queries, למשל ב-`Database.java`:
```java
String str = "INSERT INTO questions (questionID, question,lecturerID,typeQuestion) VALUES ( '" +
        tempQ.questionID +"', '" +tempQ.question +"', '"+ lecturerID + "', '" + tempQ.type +"')"
```

### הסכנה
משתמש זדוני יכול להזריק קוד SQL, למשל:
```
Input: ' OR '1'='1
הSQL המתבצע: SELECT * FROM questions WHERE questionID = '' OR '1'='1
```

### הפתרון
שימוש ב-PreparedStatement עם parameters:
```java
String sql = "INSERT INTO questions (questionID, question, lecturerID, typeQuestion) VALUES (?, ?, ?, ?)";
PreparedStatement stmt = con.prepareStatement(sql);
stmt.setInt(1, tempQ.questionID);
stmt.setString(2, tempQ.question);
stmt.setInt(3, lecturerID);
stmt.setInt(4, tempQ.type);
stmt.executeUpdate();
```

---

## 2. ⚠️ **דליפת Credentials בקוד**

### בעיה
בקובץ `sqlConnection.java`:
```java
public static String url = "jdbc:mysql://localhost:3306/my_question";
public static String userName = "root";
public static String password = "Dvgl2206";
```

### הסכנה
- הקוד נמצא ב-repository ציבורי
- סיסמה חשופה לכל אחד שיש גישה לקוד

### הפתרון
שימוש ב-environment variables או configuration file:
```java
public static String url = System.getenv("DB_URL");
public static String userName = System.getenv("DB_USER");
public static String password = System.getenv("DB_PASSWORD");
```

---

## 3. ❌ **אי-טיפול בחריגות (Exception Handling)**

### בעיה
```java
catch (Exception ex) {
    System.out.println("Error execute from DB in executeQuery!");
}
```

### הבעיות
- לא מודפס ה-stack trace
- לא יודעים מה בדיוק קרה
- לא ניתן להעביר מידע שגיאה למשתמש

### הפתרון
```java
catch (SQLException ex) {
    logger.error("Error executing query: " + query, ex);
    ex.printStackTrace();
    throw new RuntimeException("Database error occurred", ex);
}
```

---

## 4. 🔄 **Connection Management - Resource Leak**

### בעיה
בקובץ `sqlConnection.java`, ה-Connection לא סגורה כמו שצריך וה-Statement לא סגור:
```java
public void executeQuery(String query) {
    try {
        Statement st = con.createStatement();
        st.execute(query);
        // st לא סגור!
    }
}
```

### הפתרון
שימוש ב-try-with-resources:
```java
public void executeQuery(String query) {
    try (Statement st = con.createStatement()) {
        st.execute(query);
    } catch (SQLException ex) {
        logger.error("Error executing query", ex);
    }
}
```

---

## 5. 📦 **Missing MySQL Driver Dependency**

### בעיה
בקובץ `pom.xml`, חסר ה-MySQL JDBC driver:
```xml
<!-- לא קיים! -->
```

יש file `mysql-connector-java-8.0.27.jar` בחוץ מה-Maven

### הפתרון
הוסף ל-`pom.xml`:
```xml
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>8.0.33</version>
</dependency>
```

---

## 6. 🔧 **Class.forName() - Unnecessary Calls**

### בעיה
```java
public void executeQuery(String query) {
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        Statement st = con.createStatement();
```

### בעיות
- ה-driver טוען בכל פעם
- זה לא נחוץ במודרני JDBC
- נעשה 100 פעמים שלא צריך

### הפתרון
טען רק פעם אחת בתחילת התוכנה:
```java
static {
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
    } catch (ClassNotFoundException e) {
        throw new RuntimeException("Driver not found", e);
    }
}
```

---

## 7. 🗃️ **Architecture - Single Responsibility Principle**

### בעיה
`sqlConnection.java` עושה הרבה דברים:
- יצירת Connection
- ביצוע queries
- ביצוע updates
- שמירת Questions

### הפתרון
לחלק ל-classes:
- `DatabaseConnection` - רק Connection
- `QuestionRepository` - שמירה/קריאה של Questions
- `QueryExecutor` - ביצוע generic queries

---

## 8. 🚫 **Hardcoded Database Name**

### בעיה
בקובץ `Database.java`:
```java
private final String databaseName = "Name";
```

### הפתרון
העבר ל-configuration:
```java
private String databaseName;

public Database(String name) {
    this.databaseName = name;
}
```

---

## 9. 📝 **Logging - Nesting System.out.println()**

### בעיה
```java
System.out.println("Error execute from DB in executeQuery!");
System.out.println(ex);
```

### בעיות
- לא פשוט להפעיל/כבות
- לא ניתן לשנות log level
- Output לא structured

### הפתרון
שימוש ב-Logger (SLF4J or Log4j):
```xml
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
```

```java
private static final Logger logger = LoggerFactory.getLogger(sqlConnection.class);
logger.error("Error executing query", ex);
```

---

## 10. 📊 **Inefficient ResultSet Handling**

### בעיה
בקובץ `Database.java`:
```java
while(firstRS.next()) {
    int lecturerID = firstRS.getInt(3);
    if(firstRS.getInt("typeQuestion") == 1){
        // ...
        if(multiChoiceResult.next()){
            // משתמש ב-multiChoiceResult בתוך לולאה של firstRS
        }
    }
}
```

### בעיות
- שימוש במספר ResultSets בעת ובעונה אחת
- סדר ה-data לא מובטח

### הפתרון
טען את כל ה-data ל-memory structures תחילה:
```java
Map<Integer, String> multiChoiceMap = new HashMap<>();
PreparedStatement multiChoice = con.prepareStatement("SELECT * FROM multiple_choice;");
try (ResultSet multiChoiceResult = multiChoice.executeQuery()) {
    while(multiChoiceResult.next()) {
        multiChoiceMap.put(multiChoiceResult.getInt("questionID"), 
                          multiChoiceResult.getString("answer"));
    }
}
```

---

## סיכום ופריוריטות

| עדיפות | בעיה | השפעה |
|--------|------|-------|
| 🔴 קריטי | SQL Injection | אבטחה מתפשטת |
| 🔴 קריטי | Credentials חשופות | הפצת סודות |
| 🟡 גבוהה | Resource Leaks | זליגת זיכרון |
| 🟡 גבוהה | Poor Exception Handling | Debugging קשה |
| 🟠 בינוני | Missing Logger | Maintainability |
| 🟠 בינוני | Architecture Issues | סקלביליות |
| 🟢 נמוכה | Hardcoded Values | Flexibility |

