package it.polimi.tiw.controllers;

import java.io.IOException;

import java.sql.*;
import java.sql.DriverManager;
import java.sql.SQLException;
import jakarta.json.*;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;

import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringEscapeUtils;

import it.polimi.tiw.dao.TiwDAO;

@MultipartConfig

@WebServlet("/PostLoginServlet")
public class PostLoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	RequestDispatcher dispatcher;
	private TiwDAO dao;
	private Connection connection;;

	public PostLoginServlet() {
		super();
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

	@Override

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// RICEVO I DATI DAL FORM
		String username = StringEscapeUtils.escapeJava(request.getParameter("username")).trim();
		String password = StringEscapeUtils.escapeJava(request.getParameter("password"));
		
		if(username.length()==0||password.length()==0) {
			JsonObject jsonResponse = Json.createObjectBuilder()
					.add("status", "unsuccess")
					.add("message", "Riempi tutti i campi!")
					.build();
			response.setStatus(HttpServletResponse.SC_OK);
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write(jsonResponse.toString());
			return;

		}

		dao = new TiwDAO(connection);

		// CREDENZIALI CORRETTE
		if (dao.loginChecker(username, password)) {
			int id = dao.getId(username);
			// SALVO L'ID NELLA SESSIONE
			request.getSession().setAttribute("id", id);
			
			JsonObject jsonResponse = Json.createObjectBuilder()
					.add("status", "success")
					.add("message", id).build();
			response.setStatus(HttpServletResponse.SC_OK);
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write(jsonResponse.toString());

		} else
		// CREDENZIALI NON CORRETTE
		{

			JsonObject jsonResponse = Json.createObjectBuilder().add("status", "unsuccess")
					.add("message", "Username e/o Password errati").build();
			response.setStatus(HttpServletResponse.SC_OK);

			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write(jsonResponse.toString());
		}
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		doPost(request, response);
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
