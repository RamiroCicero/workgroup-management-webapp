package it.polimi.tiw.listener;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;



public class UpdateGroupStatusTask implements Runnable {
	final String DB_URL = "jdbc:mysql://localhost:3306/progetto3?serverTimezone=UTC";
    final String USER = "root";
    final String PASS = "1234";
    //seleziono la tabella workgroups con gli attributi necessari per sapere se un gruppo dovrà essere ACTIVE o INACTIVE
    String selectQuery = "SELECT group_id, creation_date, activity_duration FROM workgroups";
    Connection connection = null;
    PreparedStatement preparedStatement = null;
    ResultSet resultSet = null;
    @Override
    public void run() {
        try {
        	System.out.println("UpdateGroupStatusTask: Controllo in corso...");
            Class.forName("com.mysql.cj.jdbc.Driver");
            //connessione al db
            connection = DriverManager.getConnection(DB_URL, USER, PASS);
            preparedStatement = connection.prepareStatement(selectQuery);
            resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                int groupId = resultSet.getInt("group_id");
                
                int activityDuration = resultSet.getInt("activity_duration");
                java.sql.Date sqlDate = resultSet.getDate("creation_date");
                LocalDate creationLocalDate = sqlDate.toLocalDate();
                LocalDate expiryLocalDate = creationLocalDate.plusDays(activityDuration);

                String status;
                if (LocalDate.now().isAfter(expiryLocalDate)) {
                	//SCADUTO
                    status = "INACTIVE";
                } else {
                	//NON ANCORA SCADUTO
                    status = "ACTIVE";
                }

                String updateQuery = "UPDATE workgroups SET status = ? WHERE group_id = ?";
                PreparedStatement updatePreparedStatement = connection.prepareStatement(updateQuery);
                updatePreparedStatement.setString(1, status);
                updatePreparedStatement.setInt(2, groupId);
                updatePreparedStatement.executeUpdate();
                updatePreparedStatement.close();
               
            }
            System.out.println("UpdateGroupStatusTask: Controllo completato.");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (resultSet != null) {
                    resultSet.close();
                }
                if (preparedStatement != null) {
                    preparedStatement.close();
                }
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }


	}

