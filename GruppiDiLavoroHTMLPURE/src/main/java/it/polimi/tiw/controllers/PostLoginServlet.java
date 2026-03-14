package it.polimi.tiw.controllers;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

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

import it.polimi.tiw.dao.TiwDAO;

/**
 * Servlet implementation class FrontPage
 */
@WebServlet("/PostLoginServlet")
public class PostLoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private TemplateEngine templateEngine;
	 RequestDispatcher dispatcher; 
	  private TiwDAO dao;
		private Connection connection;;
	       
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public PostLoginServlet() {
        super();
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
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	
		String username = request.getParameter("username").trim();
		String password = request.getParameter("password");
		if(username.length() == 0 || password.length() == 0) {
        	WebContext context = new WebContext(request, response, getServletContext(), request.getLocale());
            context.setVariable("emptyField", true);
            templateEngine.process("Login", context, response.getWriter());
            return;
        }
		dao = new TiwDAO(connection);
		if(dao.loginChecker(username, password)) {
			request.getSession().setAttribute("id", dao.getIdByUsername(username));
			request.getSession().setAttribute("emptyField", false);
			request.getSession().setAttribute("invalidNumbers", false);
			dispatcher = request.getRequestDispatcher("/GetHome");
    		dispatcher.forward(request, response);
		} else {
			 WebContext context = new WebContext(request, response, getServletContext(), request.getLocale());
             context.setVariable("notPresent", true);
             templateEngine.process("Login", context, response.getWriter());
		}
        
		
       
        
    }
    @Override
	public void destroy() {
		if (connection != null) {
			try {
				connection.close();
			} catch (SQLException e){
				
			}
		}
	}

}
