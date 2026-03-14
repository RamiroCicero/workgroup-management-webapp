package it.polimi.tiw.controllers;


import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang.StringEscapeUtils;

import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.TiwDAO;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;

/**
 * Servlet implementation class NewGroupServlet
 */

@WebServlet("/NewGroupServlet")
@MultipartConfig
public class NewGroupServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	RequestDispatcher dispatcher;
	private Connection connection;
	private List<User> users;
	private TiwDAO dao = null;

	
	public NewGroupServlet() {
		super();
		// TODO Auto-generated constructor stub
	}

	public void init() throws ServletException {
		try {
			// connessione al DB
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
		HttpSession session = request.getSession();

		// Prelevo i dati dal form
		String groupName = StringEscapeUtils.escapeJava(request.getParameter("groupName"));
		String duration = StringEscapeUtils.escapeJava(request.getParameter("periodActivity"));
		String minPartecipants = StringEscapeUtils.escapeJava(request.getParameter("minPartecipants"));
		String maxPartecipants = StringEscapeUtils.escapeJava(request.getParameter("maxPartecipants"));
        
		
		if(groupName.equals("")||duration.equals("")||minPartecipants.equals("")||maxPartecipants.equals("")) {
			JsonObject jsonResponse = Json.createObjectBuilder()
					.add("status", "unsuccess")
					.add("message", "Compila tutti i campi").build();
			response.setStatus(HttpServletResponse.SC_OK);
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write(jsonResponse.toString());
			return;
		}
		// Ottiengo l'attributo di sessione
		int id = (int) session.getAttribute("id");

		// numero di partecipanti inserito -> errato
		if (!isNumeric(duration)||!isNumeric(minPartecipants)||!isNumeric(maxPartecipants)||Integer.parseInt(maxPartecipants) < Integer.parseInt(minPartecipants) || Integer.parseInt(maxPartecipants) < 2 ||  Integer.parseInt(minPartecipants)<2) {
			JsonObject jsonResponse = Json.createObjectBuilder()
					.add("status", "unsuccess")
 					.add("message", "Inserimento non valido!").build();
			response.setStatus(HttpServletResponse.SC_OK);
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write(jsonResponse.toString());
			return;
		}
		dao = new TiwDAO(connection);

		users = dao.getRegistry(id);

		// Creo un array JSON di utenti (ANAGRAFICA)
		JsonArrayBuilder userArrayBuilder = Json.createArrayBuilder();
		users.forEach(user -> {
			JsonObjectBuilder userBuilder = Json.createObjectBuilder();
			userBuilder.add("id", user.getId());
			userBuilder.add("nome", user.getName());
			userBuilder.add("cognome", user.getSurname());
			// Aggiungi altri campi se necessario
			userArrayBuilder.add(userBuilder);
		});
		
		//SETTO IL NUMERO DI TENTATIVI A 0
		request.getSession().setAttribute("fails", 0);
		JsonArray usersJsonArray = userArrayBuilder.build();

		// Costruisci l'oggetto JSON completo con lo stato e l'array di utenti
		JsonObject jsonResponse = Json.createObjectBuilder()
				.add("status", "success")
				.add("users", usersJsonArray)
				.build();
		response.setStatus(HttpServletResponse.SC_OK);
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(jsonResponse.toString());

	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		doGet(request, response);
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
