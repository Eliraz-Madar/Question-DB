package model;
import java.sql.SQLException;
import java.util.Vector;
import listeners.ExamEventListener;
import java.sql.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.io.PrintWriter;


public class Database implements Serializable {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public Vector <Question> allQ;
    public Vector <Test> allTests;
    private final Vector<ExamEventListener> listeners;
    private final String databaseName = "Name";

    private sqlConnection mySql = new sqlConnection();

    public Database() {
        allQ = new Vector <>();
        allTests = new  Vector <>();
        //this.databaseName = "N/A";
        listeners = new Vector<>();
    }

    public Database(String name) throws IOException, ClassNotFoundException {
        this.listeners = new Vector<>();
        this.allTests = new  Vector <>();
        this.allQ = new Vector <>();
        Connection con = mySql.con;
        try {
            PreparedStatement firstPS = con.prepareStatement("SELECT * FROM questions;");
            ResultSet firstRS = firstPS.executeQuery();
            PreparedStatement multiChoice = con.prepareStatement("SELECT * FROM multiple_choice;");
            ResultSet multiChoiceResult = multiChoice.executeQuery();
            PreparedStatement openChoice = con.prepareStatement("SELECT * FROM open_question;");
            ResultSet openQuestResult = openChoice.executeQuery();
            while(firstRS.next()){
                int lecturerID = firstRS.getInt(3);
                if(firstRS.getInt("typeQuestion") == 1){
                    Vector<Answer> mySet = new Vector<>();
                    if(multiChoiceResult.next()){
                        String answer = multiChoiceResult.getString("answer");
                        String[] answerList = answer.split("\n");
                        int numElements = answerList.length;
                        for (int i = 0 ; i < numElements ; i++){
                            String str = answerList[i].replace((i+1) + ". " ,"");
                            if(answerList[i].contains("true")){
                                String a = str.replace("- true","");
                                mySet.add(new Answer(a,true,lecturerID));
                            }
                            else{
                                String a = str.replace("- false","");
                                mySet.add(new Answer(a,false,lecturerID));
                            }
                        }
                    }
                    this.allQ.add(new AmericanQuestion(firstRS.getString(2),mySet,lecturerID));
                }
                else{
                    if(openQuestResult.next()){
                        String answer = openQuestResult.getString("answer");
                        this.allQ.add(new Question(firstRS.getString(2),answer.replace("- true", ""),lecturerID,0));
                    }
                }
            }
        }catch(Exception e) {
            System.out.println(e);
        }
    }

    public boolean UpdateDatabase(Question tempQ) throws FileNotFoundException, IOException {
        return handleAQuestion(tempQ);
    }

    public boolean handleAQuestion(Question tempQ) {
        if (tempQ == null) {
            return false;
        }
        
        int lecturerID = tempQ.lecturer;
        Connection con = mySql.con;
        
        try {
            String questionSql = "INSERT INTO questions (questionID, question, lecturerID, typeQuestion) " +
                               "VALUES (?, ?, ?, ?) " +
                               "ON DUPLICATE KEY UPDATE question = ?, typeQuestion = ?";
            
            try (PreparedStatement questionStmt = con.prepareStatement(questionSql)) {
                questionStmt.setInt(1, tempQ.questionID);
                questionStmt.setString(2, tempQ.question);
                questionStmt.setInt(3, lecturerID);
                questionStmt.setInt(4, tempQ.type);
                questionStmt.setString(5, tempQ.question);
                questionStmt.setInt(6, tempQ.type);
                questionStmt.executeUpdate();
            }
            
            if (tempQ.type == 1) {
                AmericanQuestion tempQuest = (AmericanQuestion) tempQ;
                String answerSql = "INSERT INTO multiple_choice (questionID, answer) " +
                                 "VALUES (?, ?) " +
                                 "ON DUPLICATE KEY UPDATE answer = ?";
                
                try (PreparedStatement answerStmt = con.prepareStatement(answerSql)) {
                    answerStmt.setInt(1, tempQ.questionID);
                    String answerList = tempQuest.ansList.toString();
                    answerStmt.setString(2, answerList);
                    answerStmt.setString(3, answerList);
                    answerStmt.executeUpdate();
                }
            } else {
                String answerSql = "INSERT INTO open_question (questionID, answer) " +
                                 "VALUES (?, ?) " +
                                 "ON DUPLICATE KEY UPDATE answer = ?";
                
                try (PreparedStatement answerStmt = con.prepareStatement(answerSql)) {
                    answerStmt.setInt(1, tempQ.questionID);
                    answerStmt.setString(2, tempQ.answer.toString());
                    answerStmt.setString(3, tempQ.answer.toString());
                    answerStmt.executeUpdate();
                }
            }
            
            return true;
        } catch (SQLException e) {
            System.err.println("Error updating question: " + tempQ.questionID);
            System.err.println(e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public void closeMySqlForDatabase(){
        mySql.closeMySql();
    }

    public boolean UpdateDatabase() throws FileNotFoundException, IOException {        
        for (Question tempQ : this.allQ){
            if(handleAQuestion(tempQ))
                return true;
        }
        return true;
    }

    public Question getQuestionByID(int ID){
        for(Question quest : allQ){
            if(quest.questionID == ID)
                return quest;
        }
        return null;
    }

    public void deleteQuestByIndex(int index) {
        Question q = this.allQ.get(index);
        handleDeleteFromDB(q);
        this.allQ.remove(index);
    }

    private void handleDeleteFromDB(Question q) {
        if (q == null) {
            return;
        }
        
        try {
            Connection con = mySql.con;
            int ID = q.questionID;
            
            if (q instanceof AmericanQuestion) {
                String sql = "DELETE FROM multiple_choice WHERE questionID = ?";
                try (PreparedStatement statement = con.prepareStatement(sql)) {
                    statement.setInt(1, ID);
                    statement.executeUpdate();
                }
            } else {
                String sql = "DELETE FROM open_question WHERE questionID = ?";
                try (PreparedStatement statement = con.prepareStatement(sql)) {
                    statement.setInt(1, ID);
                    statement.executeUpdate();
                }
            }
            
            String questionSql = "DELETE FROM questions WHERE questionID = ?";
            try (PreparedStatement questionStmt = con.prepareStatement(questionSql)) {
                questionStmt.setInt(1, ID);
                questionStmt.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("Error deleting from DB!");
            System.err.println(e.getMessage());
            e.printStackTrace();
        }
    }

    public void handleDeleteAns(Question q) {
        if (q == null) {
            return;
        }
        
        try {
            Connection con = mySql.con;
            if (q instanceof AmericanQuestion) {
                AmericanQuestion aQuestion = (AmericanQuestion) q;
                String sql = "UPDATE multiple_choice SET answer = ? WHERE questionID = ?";
                try (PreparedStatement statement = con.prepareStatement(sql)) {
                    statement.setString(1, aQuestion.getAnsList().toString());
                    statement.setInt(2, q.questionID);
                    statement.executeUpdate();
                }
            } else {
                String sql = "UPDATE open_question SET answer = NULL WHERE questionID = ?";
                try (PreparedStatement statement = con.prepareStatement(sql)) {
                    statement.setInt(1, q.questionID);
                    statement.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error deleting answer from DB!");
            System.err.println(e.getMessage());
            e.printStackTrace();
        }
    }
    public void deleteAmericanAns(int id, int ansId) {
        AmericanQuestion q = (AmericanQuestion) allQ.get(id);
        handleDeleteFromDB(q);
        q.getAnsList().remove(ansId);
    }

    public String getName() {
        return databaseName;
    }

    public Test getTestByID(int id) {
        return allTests.get(id);
    }

    public Question getQuestByIndex(int index) {
        return this.allQ.get(index);
    }

    public boolean saveTestSol(Test test) throws FileNotFoundException {
        LocalDate date = LocalDate.now();
        PrintWriter pw = new PrintWriter("solution_"+date+".txt");
        pw.println(test);
        pw.close();
        return true;
    }

    public boolean saveTestNoSol(Test test) throws FileNotFoundException {
        LocalDate date = LocalDate.now();
        PrintWriter pw = new PrintWriter("exam_"+date+".txt");
        pw.println(test.toStringNoAns());
        pw.close();
        return true;
    }

    public boolean saveTest(Test test) throws IOException {
        this.allTests.add(test);
        return saveTestSol(test);
    }

/*	private void firePrintDatabaseToModelEvent() {
		for (ExamEventListener l : listeners) {
			l.printDatabaseToModelEvent(this);
		}
	}

	private void fireAddNewQuestToModelEvent() {
		for (ExamEventListener l : listeners) {
			l.addNewQuestToModelEvent(this);
		}
	}

	private void fireEditAnswerToModelEvent() {
		for (ExamEventListener l : listeners) {
			l.editAnswerToModelEvent(this);
		}
	}

	private void fireEditQuestToModelEvent() {
		for (ExamEventListener l : listeners) {
			l.editQuestToModelEvent(this);
		}
	}*/

    public void sortByAnsLength() {
        Question temp;
        for (int i = this.allQ.size(); i > 0; i--) {
            for (int j = 0; j < i - 1; j++) {
                if (this.allQ.get(j).answerLength() > this.allQ.get(j + 1).answerLength()) {
                    temp = this.allQ.get(j);
                    this.allQ.set(j, this.allQ.get(j + 1));
                    this.allQ.set(j + 1, temp);
                }
            }
        }
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Database))
            return false;
        if (!(super.equals(other)))
            return false;
        Database ex = (Database) other;
        return ex.allQ == ex.allQ;
    }

    public String toStringNoAns() {
        StringBuffer str = new StringBuffer("The Database: \n\n");
        for (int i = 0; i < allQ.size(); i++) {
            str.append((i+1)+") "+ allQ.get(i).toStringNoAns() + "\n");

        }
        return str.toString();
    }

    public String showTests() {
        StringBuffer str = new StringBuffer("All the Tests: \n\n");
        for (int i = 0; i < allTests.size(); i++)
            str.append("Test Number : "+(i+1) +" ---- Name : "+ allTests.get(i) + " \n");
        return str.toString();
    }

    @Override
    public String toString() {
        StringBuffer str = new StringBuffer("The Database: \n\n");
        for (int i = 0; i < allQ.size(); i++) {
            str.append((i + 1) + ") " + allQ.get(i) + "\n");
        }
        return str.toString();
    }

    public void registerListener(ExamEventListener listener) {
        listeners.add(listener);
    }

    public void saveAllTestToData() {
        Connection con = mySql.con;

        for (Test test : allTests) {
            try {
                String sql = "INSERT INTO exam (dateCreated, title) VALUES (?, ?)";
                try (PreparedStatement questionStat = con.prepareStatement(sql)) {
                    questionStat.setString(1, test.getDate().toString());
                    questionStat.setString(2, test.getName());
                    questionStat.executeUpdate();
                }
            } catch (SQLException e) {
                System.err.println("Error saving test to data: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
