package it.polimi.tiw.dao;

import java.sql.Connection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import it.polimi.tiw.beans.Details;
import it.polimi.tiw.beans.Group;
import it.polimi.tiw.beans.HomeRecords;
import it.polimi.tiw.beans.User;

public class TiwDAO {
	
	private Connection connection;

	//Costruttore per connettersi al DB
	public TiwDAO(Connection connection) {
		this.connection = connection;
	}

	//Verifica la validità della registrazione
	public boolean registrationChecker(String email, String password, String name, String surname, String username) {
		
		String selectQueryEmail = "SELECT email FROM users WHERE email = ?";
		String selectQueryUsername = "SELECT username FROM users WHERE username = ?";
		
		String insertQuery = "INSERT INTO users (email, password, name, surname, username) VALUES (?, ?, ?, ?, ?)";
		PreparedStatement preparedStatementEmail = null;
		PreparedStatement preparedStatementUsername = null;

		ResultSet resultSetEmail = null;
		ResultSet resultSetUsername = null;

		try {
			preparedStatementEmail = connection.prepareStatement(selectQueryEmail);
			preparedStatementUsername = connection.prepareStatement(selectQueryUsername);
			
			preparedStatementEmail.setString(1, email);

			preparedStatementUsername.setString(1, username);

			
			resultSetEmail = preparedStatementEmail.executeQuery();
			resultSetUsername = preparedStatementUsername.executeQuery();
			
			if (!resultSetEmail.next() && !resultSetUsername.next()) {
			//REGISTRAZIONE ANDATA A BUON FINE
				resultSetEmail.close();
				preparedStatementEmail.close();
				resultSetUsername.close();
				preparedStatementUsername.close();

				
				preparedStatementEmail = connection.prepareStatement(insertQuery);
				
				preparedStatementEmail.setString(1, email);
				preparedStatementEmail.setString(2, password);
				preparedStatementEmail.setString(3, name);
				preparedStatementEmail.setString(4, surname);
				preparedStatementEmail.setString(5, username);

				
				preparedStatementEmail.executeUpdate();
				return true;
			} else {
				//REGISTRAZIONE FALLITA
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			
			try {
				if (resultSetEmail != null) {
					resultSetEmail.close();
				}
				if (preparedStatementEmail != null) {
					preparedStatementEmail.close();
				}
				if (resultSetUsername != null) {
					resultSetUsername.close();
				}
				if (preparedStatementUsername != null) {
					preparedStatementUsername.close();
				}

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return false;

	}

	//Verifica la validità del login
	public boolean loginChecker(String username, String password) {
		String selectQuery = "SELECT user_id, username, password FROM users WHERE username = ?";
		PreparedStatement preparedStatement = null;
		ResultSet resultSet = null;
		try {
			preparedStatement = connection.prepareStatement(selectQuery);
			
			preparedStatement.setString(1, username);

			
			resultSet = preparedStatement.executeQuery();
			if (!resultSet.next()) {
				//NON ESISTE L'USERNAME -> LOGIN FALLITO
				return false;
			} else {
				//ESISTE L'USERNAME
				String storedPassword = resultSet.getString("password");
				if (!password.equals(storedPassword)) {
					//LA PASSWORD E' SBAGLIATA
					return false;
				} else {
					//LOGIN COMPLETATO
					return true;
				}
			}
		} catch (SQLException e) {
			
			e.printStackTrace();
		} finally {
			
			try {
				if (resultSet != null) {
					resultSet.close();
				}
				if (preparedStatement != null) {
					preparedStatement.close();
				}

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return false;
	}
    
	//Restituisce i gruppi creati e i gruppi a cui l'user è stato invitato
	public HomeRecords getHomeTable(Integer userId) {

		ResultSet resultSet = null;

		//query che selezione i group_id dei gruppi a cui l'utente partecipa, ai quali egli non ne è creatore e con stato ACTIVE
		String selectQuery_2 = "SELECT workgroups.group_id FROM workgroups JOIN group_participants ON workgroups.group_id = group_participants.group_id WHERE group_participants.user_id = ? AND workgroups.status = 'ACTIVE' AND workgroups.creator_user_id != ? ;";
		//seleziona i gruppi creati dell'user e con stato ACTIVE
		String selectQuery_3 = "SELECT group_id FROM workgroups WHERE creator_user_id = ? AND workgroups.status = 'ACTIVE'";
		
		List<Details> myGroups = null, groups = null;
		int id = -1;

		
		id = userId;

		try {
			PreparedStatement preparedStatement_2 = connection.prepareStatement(selectQuery_2);
			preparedStatement_2.setInt(1, id);
			preparedStatement_2.setInt(2, id);
			resultSet = preparedStatement_2.executeQuery();
			groups = new ArrayList<>();
			while (resultSet.next()) {
				groups.add(getDetails(Integer.parseInt(resultSet.getString("group_id"))));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		try {
			PreparedStatement preparedStatement_3 = connection.prepareStatement(selectQuery_3);
			preparedStatement_3.setInt(1, id);
			resultSet = preparedStatement_3.executeQuery();
			myGroups = new ArrayList<>();
			while (resultSet.next()) {
				myGroups.add(getDetails(Integer.parseInt(resultSet.getString("group_id"))));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return new HomeRecords(groups, myGroups, id);
	}

	//Restituisce la lista di utenti da poter invitare (escluso l'utente stesso)
	public List<User> getRegistry(int id) {
		ResultSet resultSet = null;
		
		//Seleziona tutti gli utenti tranne l'utente corrente (in ordine alfabetico)
		String selectQuery = "SELECT * FROM users WHERE user_id != ? ORDER BY surname ASC;";
		List<User> users = null;
		try {
			PreparedStatement preparedStatement = connection.prepareStatement(selectQuery);
			preparedStatement.setInt(1, id);
			// Esecuzione della query di selezione
			resultSet = preparedStatement.executeQuery();

			users = new ArrayList<>();
			while (resultSet.next()) {
				User user = new User(resultSet.getString("name"), resultSet.getString("surname"),
						resultSet.getInt("user_id"), false);
				users.add(user);
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return users;

	}

	//Aggiunge un gruppo al DB
	public void addGroup(String title, int id, int periodActivity, int minPartecipants, int maxPartecipants,
			String[] selectedUsers) {
		//inserisce il gruppo nel DB
		String selectQuery = "INSERT INTO workgroups (title, creation_date, min_participants, max_participants, creator_user_id, activity_duration, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
		//inserisce i partecipanti del gruppo nel DB
		String selectQuery_2 = "INSERT INTO group_participants (group_id, user_id) VALUES (?, ?)";

		int groupId = -1;
		try {
			PreparedStatement preparedStatement = connection.prepareStatement(selectQuery,
					Statement.RETURN_GENERATED_KEYS);
			preparedStatement.setString(1, title);
			preparedStatement.setDate(2, java.sql.Date.valueOf(LocalDate.now()));
			preparedStatement.setInt(3, minPartecipants);
			preparedStatement.setInt(4, maxPartecipants);
			preparedStatement.setInt(5, id);
			preparedStatement.setInt(6, periodActivity);
			preparedStatement.setString(7, "ACTIVE");
			preparedStatement.executeUpdate();
			ResultSet rs = preparedStatement.getGeneratedKeys();
			if (rs.next()) {
				//PRELEVO L'ID DEL GRUPPO
				groupId = rs.getInt(1);
			}
			rs.close();
			preparedStatement.close();

			PreparedStatement preparedStatement_2 = connection.prepareStatement(selectQuery_2);
			preparedStatement_2.setInt(1, groupId);
			preparedStatement_2.setInt(2, id);
			preparedStatement_2.executeUpdate();
			
			//AGGIUNGO TUTT I PARTEIPANTI SELEZIONATI
			for (String user : selectedUsers) {
				preparedStatement_2.setInt(1, groupId);
				preparedStatement_2.setInt(2, Integer.parseInt(user));
				preparedStatement_2.executeUpdate();
			}
			preparedStatement_2.close();

		} catch (NumberFormatException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	//Restituisce i dettagli di un gruppo (anche i partecipanti)
	public Details getDetails(int groupId) {
		Group group = null;
		
		//Seleziona i dettagli del gruppo e l'username del creatore del gruppo (creator_username)
		String groupDataQuery = "SELECT workgroups.*, users.username AS creator_username " + "FROM workgroups "
				+ "JOIN users ON workgroups.creator_user_id = users.user_id " + "WHERE workgroups.group_id = ?;";

		//Seleziona i partecipanti di un gruppo
		String participantDataQuery = "SELECT users.name, users.surname, users.user_id " + "FROM users "
				+ "JOIN group_participants ON users.user_id = group_participants.user_id "
				+ "WHERE group_participants.group_id = ?;";
		ResultSet resultSet = null;
		PreparedStatement preparedStatement = null;
		Details details = null;

		List<User> users = new ArrayList<>();

		try {
			

			preparedStatement = connection.prepareStatement(participantDataQuery);
			preparedStatement.setInt(1, groupId);
			
			resultSet = preparedStatement.executeQuery();

			while (resultSet.next()) {
				User user = new User(resultSet.getString("name"), resultSet.getString("surname"),
						resultSet.getInt("user_id"), false);
				users.add(user);
				
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			// Chiudo tutte le risorse in finally per garantire che vengano chiuse anche in
			// caso di eccezione
			try {
				if (resultSet != null) {
					resultSet.close();
				}
				if (preparedStatement != null) {
					preparedStatement.close();
				}

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		try {

			preparedStatement = connection.prepareStatement(groupDataQuery);
			preparedStatement.setInt(1, groupId);
			// Esecuzione della query di selezione
			resultSet = preparedStatement.executeQuery();

			while (resultSet.next()) {
				group = new Group(resultSet.getInt("group_id"), resultSet.getString("title"),
						resultSet.getString("creation_date"), resultSet.getInt("activity_duration"),
						resultSet.getInt("max_participants"), resultSet.getInt("min_participants"),
						resultSet.getString("creator_username"));

			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			// Chiudo tutte le risorse in finally per garantire che vengano chiuse anche in
			// caso di eccezione
			try {
				if (resultSet != null) {
					resultSet.close();
				}
				if (preparedStatement != null) {
					preparedStatement.close();
				}

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		details = new Details(users, group);
		return details;

	}

	//Restituisce l'ID di un tente, dato il suo username
	public int getId(String username) {
		try {
			String query = "SELECT user_id FROM users WHERE username = ?";
			PreparedStatement preparedStatement = connection.prepareStatement(query);
			preparedStatement.setString(1, username);
			
			ResultSet resultSet = preparedStatement.executeQuery();
			resultSet.next();
			int id = resultSet.getInt("user_id");
			try {
				if (resultSet != null) {
					resultSet.close();
				}
				if (preparedStatement != null) {
					preparedStatement.close();
				}

			} catch (SQLException e) {
				e.printStackTrace();
			}
			return id;
		} catch (SQLException e) {
			
			e.printStackTrace();
		}
		return -1;

	}

	//Rimuove un user da un determinato gruppo
	public boolean removeUser(int id, int groupId) {

		String query = "DELETE FROM group_participants WHERE group_id = ? AND user_id = ?;";
		
		//per verficare che il numero di utenti di un gruppo non sia già uguale al numero minimo di partecipanti consentito
		String verifyQuery = "SELECT g.group_id, g.min_participants, COUNT(gp.user_id) as actual_participants FROM workgroups g LEFT JOIN group_participants gp ON g.group_id = gp.group_id WHERE g.group_id = ? GROUP BY g.group_id, g.min_participants";
		try {
			PreparedStatement preparedStatement2 = connection.prepareStatement(verifyQuery);
			preparedStatement2.setInt(1, groupId);
			ResultSet rs = preparedStatement2.executeQuery();
			while (rs.next()) {
                
                int minParticipants = rs.getInt("min_participants");
                int actualParticipants = rs.getInt("actual_participants");
               
                if(actualParticipants == minParticipants) {
                	return false;
                }
			}
			
			//per verficare se esiste un user con un determinato id che partecipa ad un gruppo con un determinato group_id
			String sql = "SELECT 1 FROM group_participants WHERE user_id = ? AND group_id = ?";
		    try (PreparedStatement preparedStatement3 = connection.prepareStatement(sql)) {
		        preparedStatement3.setInt(1, id);
		        preparedStatement3.setInt(2, groupId);
		        try (ResultSet resultSet = preparedStatement3.executeQuery()) {
		            if(! resultSet.next()) {
		            	return false;
		            };
		        }
		    } 
		    
		    //in questo caso tutto è corretto, posso rimuovere l'user dal gruppo
			PreparedStatement preparedStatement = connection.prepareStatement(query);
			preparedStatement.setInt(1, groupId);
			preparedStatement.setInt(2, id);
			preparedStatement.executeUpdate();
			return true;
		} catch (SQLException e) {
			
			e.printStackTrace();
			return false;
		}
		

	}
}
