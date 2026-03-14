package it.polimi.tiw.controllers;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;

import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringEscapeUtils;

import it.polimi.tiw.dao.TiwDAO;
import jakarta.json.Json;
import jakarta.json.JsonObject;

/**
 * Servlet implementation class PostRegistrationServlet
 */
@MultipartConfig
@WebServlet("/PostRegistrationServlet")
public class PostRegistrationServlet extends HttpServlet {
	// minima lunghezza della password
	private final int minChar;
	private static final long serialVersionUID = 1L;
	private TiwDAO dao;
	private Connection connection;
	private static final String EMAIL_PATTERN = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$";
	private static final Pattern pattern = Pattern.compile(EMAIL_PATTERN);

	public PostRegistrationServlet() {
		super();
		minChar = 6;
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

		} catch (SQLException e) {
			e.printStackTrace();

		}

	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		doPost(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// RICAVO I DATI DAL FORM
		String name = StringEscapeUtils.escapeJava(request.getParameter("name")).trim();
		String surname = StringEscapeUtils.escapeJava(request.getParameter("surname")).trim();
		String username = StringEscapeUtils.escapeJava(request.getParameter("usernameReg")).trim();
		String email = StringEscapeUtils.escapeJava(request.getParameter("email")).trim();
		String password = StringEscapeUtils.escapeJava(request.getParameter("passwordReg"));
		String confirmPassword = StringEscapeUtils.escapeJava(request.getParameter("confirmPassword"));

		if (name.length() == 0 || surname.length() == 0 || username.length() == 0 || email.length() == 0
				|| password.length() == 0 || confirmPassword.length() == 0) {
			JsonObject jsonResponse = Json.createObjectBuilder()
					.add("status", "unsuccess")
					.add("message", "Riempi tutti i campi!").build();
			response.setStatus(HttpServletResponse.SC_OK);

			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write(jsonResponse.toString());
			return;
		}
		
		// CONTROLLO FORMATO EMAIL
		Matcher matcher = pattern.matcher(email);
        if(!matcher.matches() || !containsOnlyLetters(name) || !containsOnlyLetters(surname) ) {
        	JsonObject jsonResponse = Json.createObjectBuilder().add("status", "unsuccess")
					.add("message", "Campo/i non validi").build();
			response.setStatus(HttpServletResponse.SC_OK);

			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write(jsonResponse.toString());
			return;
        };

		// PASSWORD TROPPO CORTA
		if (password.length() < minChar) {
			JsonObject jsonResponse = Json.createObjectBuilder().add("status", "unsuccess")
					.add("message", "Password troppo corta! La password deve contenere un minimo di 6 caratteri").build();
			response.setStatus(HttpServletResponse.SC_OK);

			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write(jsonResponse.toString());
			return;
		}

		dao = new TiwDAO(connection);

		// REGISTRATO
		if (dao.registrationChecker(email, confirmPassword, name, surname, username)) {
			JsonObject jsonResponse = Json.createObjectBuilder().add("status", "success")

					.build();
			response.setStatus(HttpServletResponse.SC_OK);

			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write(jsonResponse.toString());
			return;

			// USERNAME O EMAIL GIA PRESENTI
		} else {
			JsonObject jsonResponse = Json.createObjectBuilder()
					.add("status", "unsuccess")
					.add("message", "Un altro account utilizza già la stessa email e/o username")
					.build();
			response.setStatus(HttpServletResponse.SC_OK);

			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write(jsonResponse.toString());
		}

	}
	
	public static boolean containsOnlyLetters(String input) {
        return input.matches("[a-zA-Z]+");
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
