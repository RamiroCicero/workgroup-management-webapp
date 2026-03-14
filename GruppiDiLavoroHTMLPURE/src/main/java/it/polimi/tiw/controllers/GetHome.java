package it.polimi.tiw.controllers;

import java.io.IOException;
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


import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

import beans.HomeRecords;
import it.polimi.tiw.dao.TiwDAO;

/**
 * Servlet implementation class GetHome
 */
@WebServlet("/GetHome")
public class GetHome extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private Connection connection;
	private TemplateEngine templateEngine;
	private TiwDAO dao;
	private HomeRecords homeRecords;

	/**
	 * @see HttpServlet#HttpServlet()
	 */
	public GetHome() {
		super();
		// TODO Auto-generated constructor stub
	}

	public void init() throws ServletException {
		try {
			ServletContext servletContext = getServletContext();
			String driver = servletContext.getInitParameter("dbDriver");
			String url = servletContext.getInitParameter("dbUrl");
			String user = servletContext.getInitParameter("dbUser");
			String password = servletContext.getInitParameter("dbPassword");
			Class.forName(driver);
			connection = DriverManager.getConnection(url, user, password);
			ServletContextTemplateResolver templateResolver = new ServletContextTemplateResolver(servletContext);
			templateResolver.setTemplateMode(TemplateMode.HTML);
			this.templateEngine = new TemplateEngine();

			this.templateEngine.setTemplateResolver(templateResolver);
			templateResolver.setSuffix(".html");
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
			throw new UnavailableException("Can't load database driver");
		} catch (SQLException e) {
			e.printStackTrace();
			throw new UnavailableException("Couldn't get db connection");
		}

	}

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		dao = new TiwDAO(connection);
		
		homeRecords = dao.getHomeTable((int) request.getSession().getAttribute("id"));


		WebContext context = new WebContext(request, response, getServletContext(), request.getLocale());
		context.setVariable("groups", homeRecords.getGroups());
		context.setVariable("myGroups", homeRecords.getMyGroups());

		// attributi di sessione settati a true da NewGroupServlet nel caso di errore
		if (request.getSession().getAttribute("invalidNumbers") != null) {
			if ((boolean) request.getSession().getAttribute("invalidNumbers")) {
				context.setVariable("invalidNumbers", true);
			}
		}
		if (request.getSession().getAttribute("emptyField") != null) {
			if ((boolean) request.getSession().getAttribute("emptyField")) {
				context.setVariable("emptyField", true);
			}
		}
		
		
		if (request.getSession().getAttribute("erroreGenerale") != null) {
			if ((boolean) request.getSession().getAttribute("erroreGenerale")) {
				context.setVariable("erroreGenerale", true);
			}
		}
		templateEngine.process("Home", context, response.getWriter());
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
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
