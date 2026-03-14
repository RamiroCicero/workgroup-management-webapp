package it.polimi.tiw.controllers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


import javax.servlet.ServletContext;
import javax.servlet.ServletException;

import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;




import it.polimi.tiw.dao.TiwDAO;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;

/**
 * Servlet implementation class AddGroupServlet
 */
@WebServlet("/AddGroupServlet")
@MultipartConfig
public class AddGroupServlet extends HttpServlet {
	
	private static final long serialVersionUID = 1L;
	private Connection connection;
	
       
    
    public AddGroupServlet() {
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


	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		TiwDAO dao = new TiwDAO(connection);
		
		 // Prelevo i dati dall'utente
        BufferedReader reader = new BufferedReader(new InputStreamReader(request.getInputStream()));
        JsonReader jsonReader = Json.createReader(reader);
        JsonObject jsonObject = jsonReader.readObject();
        jsonReader.close();

        JsonArray userIDsArray = jsonObject.getJsonArray("userIDs");
        
        JsonObject data = jsonObject.getJsonObject("data");
        
        //PRELEVO I NUMERI DI TENTATIVI
        int fails = (int) request.getSession().getAttribute("fails");
        String[] userIds = new String[userIDsArray.size()];
        
        for (int i = 0; i < userIDsArray.size(); i++) {
            userIds[i]= userIDsArray.getString(i);
            if(!isNumeric(userIds[i])) {
            	//SETTO NUOVAMENTE I TENTATIVI A 0 PER LA PROSSIMA CREAZIONE
        		request.getSession().setAttribute("fails", 0);
        		String message = "ERRORE";
        		JsonObject jsonResponse = Json.createObjectBuilder()
    					.add("status", "stop")
    					.add("message", message ).build();
    			response.setStatus(HttpServletResponse.SC_OK);
    			response.setContentType("application/json");
    			response.setCharacterEncoding("UTF-8");
    			response.getWriter().write(jsonResponse.toString());
    			return;
            }
        }
        
        if(userIds.length + 1 < Integer.parseInt(data.getString("minPartecipants"))) {
        	//TROPPI POCHI PARTECIPANTI
        	if(fails == 2) {
        		//TROPPI TENTATIVI
        		
        		//SETTO NUOVAMENTE I TENTATIVI A 0 PER LA PROSSIMA CREAZIONE
        		request.getSession().setAttribute("fails", 0);
        		String message = "Tre tentativi di definire un gruppo con un numero di partecipanti errato, il gruppo non sarà creato";
        		JsonObject jsonResponse = Json.createObjectBuilder()
    					.add("status", "stop")
    					.add("message", message ).build();
    			response.setStatus(HttpServletResponse.SC_OK);
    			response.setContentType("application/json");
    			response.setCharacterEncoding("UTF-8");
    			response.getWriter().write(jsonResponse.toString());
    			return;
        	} else {
        		
        		//SE I TENTATIVI NON SONO FINITI, CHIEDO ALL'UTENTE DI AGGIUNGERE PARTECIPANTI
        		int remaining = Integer.parseInt(data.getString("minPartecipants")) - (userIds.length + 1);
        		String message = "Troppi pochi utenti selezionati, selezionarne almeno " + String.valueOf(remaining) ;
        		request.getSession().setAttribute("fails", fails + 1);
        		
        		
        		JsonObject jsonResponse = Json.createObjectBuilder()
    					.add("status", "unsuccess")
    					.add("message", message )
    					.add("selectedIds", userIDsArray)
    					.build();
        		
    			response.setStatus(HttpServletResponse.SC_OK);
    			response.setContentType("application/json");
    			response.setCharacterEncoding("UTF-8");
    			response.getWriter().write(jsonResponse.toString());
    			return;
        	}
        } else if(userIds.length + 1 > Integer.parseInt(data.getString("maxPartecipants"))) {
        	//TROPPI POCHI PARTECIPANTI
    		
        	if(fails == 2) {
        		//TROPPI TENTATIVI
        		
        		//SETTO NUOVAMENTE I TENTATIVI A 0 PER LA PROSSIMA CREAZIONE
        		request.getSession().setAttribute("fails", 0);
        		String message = "Tre tentativi di definire un gruppo con un numero di partecipanti errato, il gruppo non sarà creato";
        		JsonObject jsonResponse = Json.createObjectBuilder()
    					.add("status", "stop")
    					.add("message", message ).build();
    			response.setStatus(HttpServletResponse.SC_OK);
    			response.setContentType("application/json");
    			response.setCharacterEncoding("UTF-8");
    			response.getWriter().write(jsonResponse.toString());
    			return;
        	} else {
        		//SE I TENTATIVI NON SONO FINITI, CHIEDO ALL'UTENTE DI RIMUOVERE PARTECIPANTI
        		request.getSession().setAttribute("fails", fails + 1);
        		int tooMuch =(userIds.length + 1) - Integer.parseInt(data.getString("maxPartecipants"));
        		String message = "Troppi utenti selezionati, eliminarne almeno " + String.valueOf(tooMuch) ;
        		JsonObject jsonResponse = Json.createObjectBuilder()
        				.add("selectedIds", userIDsArray)
    					.add("status", "unsuccess")
    					.add("message", message ).build();
    			response.setStatus(HttpServletResponse.SC_OK);
    			response.setContentType("application/json");
    			response.setCharacterEncoding("UTF-8");
    			response.getWriter().write(jsonResponse.toString());
    			return;
        	}
        }

        //SE ARRIVO QUA , ALLORA AGGIUNGO IL GRUPPO AL DB
        
        String title = data.getString("title");
        String minPartecipants = data.getString("minPartecipants");
        String maxPartecipants = data.getString("maxPartecipants");
        String periodActivity = data.getString("periodActivity");
        
        
        //aggiungo il gruppo al DB
        dao.addGroup(title, (int) request.getSession().getAttribute("id"),Integer.parseInt( periodActivity), Integer.parseInt(minPartecipants),Integer.parseInt( maxPartecipants), userIds);
        JsonObject jsonResponse = Json.createObjectBuilder()
				
				.add("status", "success")
				.build();
		response.setStatus(HttpServletResponse.SC_OK);
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(jsonResponse.toString());
    }
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doPost(request, response);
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
