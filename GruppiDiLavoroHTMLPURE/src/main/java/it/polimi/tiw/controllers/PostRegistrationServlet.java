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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

import it.polimi.tiw.dao.TiwDAO;


@WebServlet("/PostRegistrationServlet")
public class PostRegistrationServlet extends HttpServlet {
	private final int minChar;
	private static final long serialVersionUID = 1L;
	private TemplateEngine templateEngine;
	private final String EMAIL_REGEX = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    private final Pattern pattern = Pattern.compile(EMAIL_REGEX);
    private TiwDAO dao;
	private Connection connection;;
       
  
    public PostRegistrationServlet() {
    	super();
    	minChar= 6;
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
		doPost(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String name = request.getParameter("name").trim();
		String surname = request.getParameter("surname").trim();
		String username = request.getParameter("username").trim();
		String email = request.getParameter("email").trim();
		String password = request.getParameter("password");
		String confirmPassword = request.getParameter("confirmPassword");
		Matcher matcher = pattern.matcher(email);
		
		if(email.length() == 0 || password.length() == 0 || confirmPassword.length() == 0 || name.length() == 0 || surname.length() == 0 || username.length() == 0) {
			WebContext context = new WebContext(request, response, getServletContext(), request.getLocale());
			context.setVariable("emptyField", true);
			templateEngine.process("Registration", context, response.getWriter());
			return;
		}

		if (!(password.equals(confirmPassword))) {
			WebContext context = new WebContext(request, response, getServletContext(), request.getLocale());
			context.setVariable("notMatchPasswords", true);
			templateEngine.process("Registration", context, response.getWriter());
			return;
		}
		
		if(!matcher.matches() || !containsOnlyLetters(name) || !containsOnlyLetters(surname)) {
			WebContext context = new WebContext(request, response, getServletContext(), request.getLocale());
			context.setVariable("wrongFormat", true);
			templateEngine.process("Registration", context, response.getWriter());
			return;
		}
		if(password.length()<minChar) {
			WebContext context = new WebContext(request, response, getServletContext(), request.getLocale());
			context.setVariable("passwordTooShort", true);
			templateEngine.process("Registration", context, response.getWriter());
			return;
		}
		
		dao = new TiwDAO(connection);
		
		WebContext context = new WebContext(request, response, getServletContext(), request.getLocale());
		if(dao.registrationChecker(email, confirmPassword, name, surname, username)) {
			context.setVariable("registrationSuccessfully", true);
            templateEngine.process("Login", context, response.getWriter());
		} else {
			context.setVariable("emailAlreadyUsed", true);
            templateEngine.process("Registration", context, response.getWriter());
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
			} catch (SQLException e){
				
			}
		}
	}

}
