package it.polimi.tiw.controllers;

import java.io.IOException;
import java.util.Enumeration;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

/**
 * Servlet implementation class InitServlet
 */
@WebServlet("/GetLoginServlet")
public class GetLoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private TemplateEngine templateEngine;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public GetLoginServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

    public void init() throws ServletException {
   	 ServletContext servletContext = getServletContext();

   	  ServletContextTemplateResolver templateResolver = new ServletContextTemplateResolver(servletContext);
   	  templateResolver.setTemplateMode(TemplateMode.HTML);
   	  this.templateEngine = new TemplateEngine();
    
   	  this.templateEngine.setTemplateResolver(templateResolver);
   	  templateResolver.setSuffix(".html");
   }
	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession();
        Enumeration<String> attributeNames = session.getAttributeNames();

        while (attributeNames.hasMoreElements()) {
            String attributeName = attributeNames.nextElement();
            session.removeAttribute(attributeName);
        }
		WebContext context = new WebContext(request, response, getServletContext(), request.getLocale());
        templateEngine.process("Login", context, response.getWriter());
	}

	

}
