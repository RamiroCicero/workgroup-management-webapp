package it.polimi.tiw.dao;

import java.sql.Connection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import beans.Details;
import beans.Group;
import beans.HomeRecords;
import beans.Pair;

import beans.User;

public class TiwDAO {
	private Connection connection;

	public TiwDAO(Connection connection) {
		this.connection = connection;
	}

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
			// Impostazione del parametro della query
			preparedStatementEmail.setString(1, email);

			preparedStatementUsername.setString(1, username);

			// Esecuzione della query di selezione
			resultSetEmail = preparedStatementEmail.executeQuery();
			resultSetUsername = preparedStatementUsername.executeQuery();
			// Verifica se ci sono risultati
			if (!resultSetEmail.next() && !resultSetUsername.next()) {
				// Chiudo il result set, il prepared statement e la connessione
				resultSetEmail.close();
				preparedStatementEmail.close();
				resultSetUsername.close();
				preparedStatementUsername.close();

				// Preparo la query per l'inserimento
				preparedStatementEmail = connection.prepareStatement(insertQuery);
				// Impostazione dei parametri della query per l'inserimento
				preparedStatementEmail.setString(1, email);
				preparedStatementEmail.setString(2, password);
				preparedStatementEmail.setString(3, name);
				preparedStatementEmail.setString(4, surname);
				preparedStatementEmail.setString(5, username);

				// Esecuzione della query di inserimento
				preparedStatementEmail.executeUpdate();
				return true;
			} else {
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			// Chiudo tutte le risorse in finally per garantire che vengano chiuse anche in
			// caso di eccezione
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

	public boolean loginChecker(String username, String password) {
		String selectQuery = "SELECT user_id, username, password FROM users WHERE username = ?";
		PreparedStatement preparedStatement = null;
		ResultSet resultSet = null;
		try {
			preparedStatement = connection.prepareStatement(selectQuery);
			// Impostazione del parametro della query
			preparedStatement.setString(1, username);

			// Esecuzione della query di selezione
			resultSet = preparedStatement.executeQuery();
			if (!resultSet.next()) {
				return false;
			} else {
				String storedPassword = resultSet.getString("password");
				if (!password.equals(storedPassword)) {
					return false;
				} else {
					return true;
				}
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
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
		return false;
	}

	public HomeRecords getHomeTable(Integer userId) {
		
		ResultSet resultSet = null;

		String selectQuery_2 = "SELECT workgroups.* FROM workgroups JOIN group_participants ON workgroups.group_id = group_participants.group_id WHERE group_participants.user_id = ? AND workgroups.status = 'ACTIVE' AND workgroups.creator_user_id != ? ;";
		String selectQuery_3 = "SELECT title, group_id FROM workgroups WHERE creator_user_id = ? AND workgroups.status = 'ACTIVE'";
		List<Pair> myGroups = null, groups = null;
		int id = -1;

		id = userId;

		try {
			PreparedStatement preparedStatement_2 = connection.prepareStatement(selectQuery_2);
			preparedStatement_2.setInt(1, id);
			preparedStatement_2.setInt(2, id);
			resultSet = preparedStatement_2.executeQuery();
			groups = new ArrayList<>();
			while (resultSet.next()) {
				groups.add(new Pair(Integer.parseInt(resultSet.getString("group_id")), resultSet.getString("title")));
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
				myGroups.add(new Pair(Integer.parseInt(resultSet.getString("group_id")), resultSet.getString("title")));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return new HomeRecords(groups, myGroups, id);
	}

	public List<User> getRegistry(int id) {
		ResultSet resultSet = null;
		String selectQuery = "SELECT name,surname,user_id FROM users WHERE user_id != ? ORDER BY surname ASC;";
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

	public void addGroup(String title, int id, int periodActivity, int minPartecipants, int maxPartecipants,
			String[] selectedUsers) {
		String selectQuery = "INSERT INTO workgroups (title, creation_date, min_participants, max_participants,"
				+ " creator_user_id, activity_duration, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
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
				groupId = rs.getInt(1);
			}
			rs.close();
			preparedStatement.close();

			PreparedStatement preparedStatement_2 = connection.prepareStatement(selectQuery_2);
			preparedStatement_2.setInt(1, groupId);
			preparedStatement_2.setInt(2, id);
			preparedStatement_2.executeUpdate();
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

	public Details getDetails(int id) {
		Group group = null;
		String groupDataQuery = "SELECT workgroups.*, users.username AS creator_username " + "FROM workgroups "
				+ "JOIN users ON workgroups.creator_user_id = users.user_id " + "WHERE workgroups.group_id = ?;";

		String participantDataQuery = "SELECT users.name, users.surname, users.user_id " + "FROM users "
				+ "JOIN group_participants ON users.user_id = group_participants.user_id "
				+ "WHERE group_participants.group_id = ?;";
		ResultSet resultSet = null;
		PreparedStatement preparedStatement = null;
		Details details = null;

		List<User> users = new ArrayList<>();

		try {

			preparedStatement = connection.prepareStatement(participantDataQuery);
			preparedStatement.setInt(1, id);
			// Esecuzione della query di selezione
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
			preparedStatement.setInt(1, id);
			// Esecuzione della query di selezione
			resultSet = preparedStatement.executeQuery();

			while (resultSet.next()) {
				group = new Group(resultSet.getInt("group_id"), resultSet.getString("title"),
						resultSet.getString("creation_date"), resultSet.getInt("activity_duration"),
						resultSet.getInt("min_participants"), resultSet.getInt("max_participants"),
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

	public int getIdByUsername(String username) {
		String query = "SELECT user_id FROM users WHERE username = ?";
		try {
			PreparedStatement preparedStatement = connection.prepareStatement(query);
			preparedStatement.setString(1, username);
			// Esecuzione della query di selezione
			ResultSet resultSet = preparedStatement.executeQuery();
			resultSet.next();
			return resultSet.getInt("user_id");

		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return -1;
	}
}
