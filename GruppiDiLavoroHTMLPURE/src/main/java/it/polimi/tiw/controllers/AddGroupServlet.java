package it.polimi.tiw.controllers;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;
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
 * Servlet implementation class PostGroupServlet
 */
@WebServlet("/PostGroupServlet")
public class AddGroupServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private TemplateEngine templateEngine;
	private Connection connection;
	private TiwDAO dao;
	private List<User> users;

	public AddGroupServlet() {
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

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String minPartecipantsString = (String) request.getSession().getAttribute("minPartecipants");
		String maxPartecipantsString = (String) request.getSession().getAttribute("maxPartecipants");
		String durationString =  (String) request.getSession().getAttribute("periodActivityValue");
		int minPartecipants = Integer.parseInt(minPartecipantsString);
		int maxPartecipants = Integer.parseInt(maxPartecipantsString);
		int duration = Integer.parseInt(durationString);
		RequestDispatcher dispatcher;
		int fails = (int) request.getSession().getAttribute("fails");
		String title = (String) request.getSession().getAttribute("titleValue");
		int id = (int) request.getSession().getAttribute("id");

		WebContext context = new WebContext(request, response, getServletContext(), request.getLocale());
		String[] selectedUsers = request.getParameterValues("selectedUsers");
		if (selectedUsers != null) {
			for (String user : selectedUsers) {

				if (!isNumeric(user)) {

					request.getSession().setAttribute("invalidNumbers", true);
					request.getSession().setAttribute("emptyField", false);
					dispatcher = request.getRequestDispatcher("/GetHome");
					dispatcher.forward(request, response);
					return;
				}
			}
		}

		int numberOfSelectedUsers = 0;
		if (selectedUsers != null) {
			numberOfSelectedUsers = selectedUsers.length;
		}

		if (numberOfSelectedUsers + 1 < minPartecipants || numberOfSelectedUsers + 1 > maxPartecipants) {

			if (fails == 2) {
				templateEngine.process("Cancellation", context, response.getWriter());
				return;
			} else {
				if (numberOfSelectedUsers + 1 < minPartecipants) {
					int remaining = minPartecipants - (numberOfSelectedUsers + 1);

					request.getSession().setAttribute("fails", fails + 1);
					context.setVariable("remaining", String.valueOf(remaining));
					context.setVariable("minError", true);

					context.setVariable("maxError", false);
					dao = new TiwDAO(connection);

					users = dao.getRegistry(id);
					// Itera attraverso la lista di utenti

					if (selectedUsers != null) {
						for (User user : users) {
							// Controlla se l'id dell'utente è presente nel vettore selectedUsers
							if (Arrays.asList(selectedUsers).contains(String.valueOf(user.getId()))) {
								user.setIsSelected(true);
							}
						}
					}
					context.setVariable("users", users);

					context.setVariable("titleValue", title);
					context.setVariable("minPartecipants", minPartecipants);
					context.setVariable("maxPartecipants", maxPartecipants);
					context.setVariable("periodActivityValue", duration);
					templateEngine.process("Registry", context, response.getWriter());
					return;

				} else {
					int tooMuch = numberOfSelectedUsers + 1 - (maxPartecipants);

					request.getSession().setAttribute("fails", fails + 1);
					context.setVariable("minError", false);

					context.setVariable("maxError", true);
					context.setVariable("tooMuch", String.valueOf(tooMuch));

					dao = new TiwDAO(connection);

					users = dao.getRegistry(id);
					// Itera attraverso la lista di utenti
					for (User user : users) {
						// Controlla se l'id dell'utente è presente nel vettore selectedUsers
						if (Arrays.asList(selectedUsers).contains(String.valueOf(user.getId()))) {
							user.setIsSelected(true);
						}
					}
					context.setVariable("users", users);

					context.setVariable("titleValue", title);
					context.setVariable("minPartecipants", minPartecipants);
					context.setVariable("maxPartecipants", maxPartecipants);
					context.setVariable("periodActivityValue", duration);
					templateEngine.process("Registry", context, response.getWriter());
					return;
				}

			}

		}

		dao = new TiwDAO(connection);

		dao.addGroup(title, (int) request.getSession().getAttribute("id"),
				Integer.parseInt((String) (request.getSession().getAttribute("periodActivityValue"))), 
				minPartecipants, maxPartecipants,
				selectedUsers);
		request.getSession().setAttribute("emptyField", false);
		request.getSession().setAttribute("invalidNumbers", false);
		request.getSession().setAttribute("erroreGenerale", false);
		dispatcher = request.getRequestDispatcher("/GetHome");
		dispatcher.forward(request, response);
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
			} catch (SQLException e) {

			}
		}
	}

}
