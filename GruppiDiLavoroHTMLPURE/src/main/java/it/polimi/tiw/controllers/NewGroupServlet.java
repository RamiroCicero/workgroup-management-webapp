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
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;


import beans.User;
import it.polimi.tiw.dao.TiwDAO;

/**
 * Servlet implementation class NewGroupServlet
 */
@WebServlet("/NewGroupServlet")
public class NewGroupServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private TemplateEngine templateEngine;
	RequestDispatcher dispatcher;
	private Connection connection;
	private List<User> users = null;
	private TiwDAO dao = null;

	/**
	 * @see HttpServlet#HttpServlet()
	 */
	public NewGroupServlet() {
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
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String minPartecipants = request.getParameter("minPartecipants");
		String maxPartecipants = request.getParameter("maxPartecipants");
		String groupName = request.getParameter("groupName").trim();
		String duration = request.getParameter("periodActivity");
		int id = (int) request.getSession().getAttribute("id");
		
		if(minPartecipants.length()==0 ||maxPartecipants.length()==0 ||groupName.length()==0 ||duration.length()==0 ) {
			
			request.getSession().setAttribute("emptyField", true);
			dispatcher = request.getRequestDispatcher("/GetHome");
			dispatcher.forward(request, response);
			
			return;
		}

		if (!isNumeric(duration)||!isNumeric(minPartecipants)||!isNumeric(maxPartecipants)||Integer.parseInt(maxPartecipants) < Integer.parseInt(minPartecipants) || Integer.parseInt(maxPartecipants) < 2 ||  Integer.parseInt(minPartecipants)<2) {
			request.getSession().setAttribute("invalidNumbers", true);
			

			dispatcher = request.getRequestDispatcher("/GetHome");
			dispatcher.forward(request, response);
			return;
		}
		//dati inseriti corretti 
		
		request.getSession().setAttribute("fails", 0);
		dao = new TiwDAO(connection);

		users = dao.getRegistry(id);

		WebContext context = new WebContext(request, response, getServletContext(), request.getLocale());
		
		request.getSession().setAttribute("titleValue", groupName);
		request.getSession().setAttribute("minPartecipants", minPartecipants);
		request.getSession().setAttribute("maxPartecipants", maxPartecipants);
		request.getSession().setAttribute("periodActivityValue",duration);
		
		context.setVariable("users", users);
		
       
		templateEngine.process("Registry", context, response.getWriter());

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
