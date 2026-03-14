package it.polimi.tiw.controllers;

import java.io.BufferedReader;
import java.io.IOException;

import java.io.StringReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;



import it.polimi.tiw.dao.TiwDAO;
import jakarta.json.Json;

import jakarta.json.JsonObject;
import jakarta.json.JsonReader;


@WebServlet("/RemoveUser")
public class RemoveUser extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private Connection connection;


	public RemoveUser() {
		super();
	}

	public void init() throws ServletException {
		try {
			//CONNESSIONE AL DB
			ServletContext servletContext = getServletContext();
			String driver = servletContext.getInitParameter("dbDriver");
			String url = servletContext.getInitParameter("dbUrl");
			String user = servletContext.getInitParameter("dbUser");
			String password = servletContext.getInitParameter("dbPassword");
			Class.forName(driver);
			connection = DriverManager.getConnection(url, user, password);

		} catch (ClassNotFoundException e) {
			e.printStackTrace();
			throw new UnavailableException("Can't load database driver");
		} catch (SQLException e) {
			e.printStackTrace();
			throw new UnavailableException("Couldn't get db connection");
		}

	}


	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		doPost(request, response);
	}

	
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		TiwDAO dao = new TiwDAO(connection);
        // RICEVO L'ID DELL'UTENTE DA RIMUOVERE, E IL GROUP_ID DA CUI RIMUOVERE
		
		
		StringBuilder buffer = new StringBuilder();
		
		//interfaccia di base per leggere flussi di caratteri
		BufferedReader reader = request.getReader();
		String line;
		while ((line = reader.readLine()) != null) {
			buffer.append(line);
		}
		String requestBody = buffer.toString();
        //interfaccia per leggere un oggetto json
		JsonReader jsonReader = Json.createReader(new StringReader(requestBody));
		//interfaccia per rappresentare un oggetto json
		JsonObject jsonObject = jsonReader.readObject();
		jsonReader.close();

		String userId = jsonObject.getString("userId");
		String groupId = jsonObject.getString("group_id");
		
		//CONTROLLO FORMATO RIMUOVO L'UTENTE DAL GRUPPO 
		if(!isNumeric(userId)||!isNumeric(groupId)||!dao.removeUser(Integer.parseInt(userId), Integer.parseInt(groupId))) {
			JsonObject jsonResponse = Json.createObjectBuilder()
					.add("message", "Errore: utente non rimosso").build();
			response.setStatus(HttpServletResponse.SC_OK);
	        response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write(jsonResponse.toString());
			return;
		};
		JsonObject jsonResponse = Json.createObjectBuilder()
				.add("message", "successo").build();
		response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(jsonResponse.toString());
	}
	
	public static boolean isNumeric(String str) {
        for (int i = 0; i < str.length(); i++) {
            if (!Character.isDigit(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }
	@Override
	public void destroy() {
		if (connection != null) {
			try {
				connection.close();
			} catch (SQLException e) {

			}
		}
	}

}
