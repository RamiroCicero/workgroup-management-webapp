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

import beans.Details;
import it.polimi.tiw.dao.TiwDAO;

/**
 * Servlet implementation class GetGroupDetails
 */
@WebServlet("/GetGroupDetails")
public class GetGroupDetails extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private Connection connection;
	private TemplateEngine templateEngine;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public GetGroupDetails() {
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
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		TiwDAO dao = new TiwDAO(connection);
		String group_id = request.getParameter("id");
		if(!isNumeric(group_id)) {
			
			request.getSession().setAttribute("erroreGenerale", true);
			RequestDispatcher dispatcher = request.getRequestDispatcher("/GetHome");
			dispatcher.forward(request, response);
			return;
		}
		Details details = dao.getDetails(Integer.parseInt(request.getParameter("id")));
		 WebContext context = new WebContext(request, response, getServletContext(), request.getLocale());
		 
         context.setVariable("users", details.getUsers());
         context.setVariable("group", details.getGroup());
        
         templateEngine.process("GroupDetails", context, response.getWriter());
		
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}
	public static boolean isNumeric(String str) {
		for (int i = 0; i < str.length(); i++) {
			//Character.isDigit restituisce true se il parametro passato è -> un carattere numerico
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
			} catch (SQLException e){
				
			}
		}
	}
}
