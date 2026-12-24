# הגדרת Environment Variables

## Windows (Command Prompt)

```batch
set DB_URL=jdbc:mysql://localhost:3306/my_question
set DB_USER=root
set DB_PASSWORD=your_secure_password
```

## Windows (PowerShell)

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/my_question"
$env:DB_USER="root"
$env:DB_PASSWORD="your_secure_password"
```

## Linux/Mac (Bash)

```bash
export DB_URL="jdbc:mysql://localhost:3306/my_question"
export DB_USER="root"
export DB_PASSWORD="your_secure_password"
```

## או שימוש בקובץ .env

1. העתק את `.env.example` ל-`.env`
2. עדכן את הערכים בקובץ
3. קרא את הערכים בתחילת התוכנה

## ב-IDE (IntelliJ IDEA / VS Code)

### IntelliJ IDEA:
1. Run → Edit Configurations
2. בחר את ה-configuration שלך
3. Environment variables
4. הוסף את המשתנים

### VS Code:
1. יצור `launch.json` בתיקייה `.vscode`
2. הוסף environment variables בחלק `env`

```json
{
    "version": "0.2.0",
    "configurations": [
        {
            "name": "Java Application",
            "type": "java",
            "name": "Current File",
            "request": "launch",
            "mainClass": "${file}",
            "cwd": "${workspaceFolder}",
            "args": "",
            "env": {
                "DB_URL": "jdbc:mysql://localhost:3306/my_question",
                "DB_USER": "root",
                "DB_PASSWORD": "your_secure_password"
            }
        }
    ]
}
```

## חשוב!

⚠️ **אל תקום commit של `.env` ל-repository!**

קובץ זה מכיל סודות וצריך להישמר מאובטח.

✅ `.env.example` יכול להיות committed - הוא מכיל רק template

✅ `.gitignore` כבר מגנה על `.env` (בחנו ב-`.gitignore` שנוצר)
