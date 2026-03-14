package it.polimi.tiw.controllers;

import java.io.IOException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import it.polimi.tiw.beans.HomeRecords;
import it.polimi.tiw.dao.TiwDAO;

import com.google.gson.Gson;


@WebServlet("/GetHome")
public class GetHome extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private Connection connection;

	private TiwDAO dao;
	private HomeRecords homeRecords;

	
	public GetHome() {
		super();
		
	}

	public void init() throws ServletException {
		try {
			
			//connessione al DB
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
		dao = new TiwDAO(connection);
        
		//Prelevo dal DB i gruppi creati e a cui sono stato invitato (ACTIVE)
		homeRecords = dao.getHomeTable((int) request.getSession().getAttribute("id"));
		
		

		Gson gson = new Gson();
		//SERIALIZZO L'OGGETTO HOMERECORDS IN UN JSON
		String jsonString = gson.toJson(homeRecords);
		 // Imposta il tipo di contenuto della risposta
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.setStatus(HttpServletResponse.SC_OK);
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(jsonString);


	}

	
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		
		doGet(request, response);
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
