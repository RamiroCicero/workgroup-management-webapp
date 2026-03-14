/**
 * newGroup
 */

(function() {


	document.getElementById("newGroupButton").addEventListener('click', (e) => {

		var form = e.target.closest("form");
		if (form.checkValidity()) {
			makeCall("POST", 'NewGroupServlet', e.target.closest("form"),
				function(x) {
					if (x.readyState == XMLHttpRequest.DONE) {

						
						var response = JSON.parse(x.responseText)
						var message = response.message
						switch (response.status) {
							case 'success':
								sessionStorage.setItem("click",0);
							
								document.getElementById("error-message").textContent = "";
								var modal = document.getElementById('myModal');
								modal.style.display = 'block';

								sessionStorage.setItem('minPartecipants', form.querySelector("input[name='minPartecipants']").value);
								sessionStorage.setItem('maxPartecipants', form.querySelector("input[name='maxPartecipants']").value);

								// Estrai gli utenti dalla risposta
								var users = response.users;

								sessionStorage.setItem('users', JSON.stringify(users));

								// Ottiengo il riferimento alla tabella
								var tableBody = document.querySelector("#userTable tbody");

								// Per ogni utente, aggiungo una riga alla tabella con il nome e il cognome e l'ID
								users.forEach(function(user) {
									var row = tableBody.insertRow();
									var cellNome = row.insertCell(0);
									var cellCognome = row.insertCell(1);
									var cellId = row.insertCell(2);


									cellNome.textContent = user.nome; // Assicurati che il campo sia corretto
									cellCognome.textContent = user.cognome; // Assicurati che il campo sia corretto
									cellId.textContent = user.id;
									cellId.style.display = 'none';

								});
								aggiungiCheckboxARighe();




								// Ottengo tutti gli input nel form
								var inputs = form.getElementsByTagName("input");

								// Disabilito tutti gli input
								for (var i = 0; i < inputs.length; i++) {
									inputs[i].disabled = true;
								}
								

								break;

							case 'unsuccess': // bad request
								document.getElementById("error-message").textContent = message;
								break;

						}
					}
				}, {}

			);
		} else {
			form.reportValidity();
		}
	});

})();


// Funzione per aggiungere una casella di controllo a ciascuna riga della tabella
function aggiungiCheckboxARighe() {
	// Ottieni tutte le righe della tabella
	var righe = document.querySelectorAll("#userTable tbody tr");

	// Per ogni riga della tabella, aggiungo una casella di controllo come prima colonna
	righe.forEach(function(riga) {
		// Creo una nuova casella di controllo
		var checkbox = document.createElement("input");
		checkbox.type = "checkbox";
		// Aggiungi classe per il riferimento successivo
		checkbox.className = "user-checkbox"; 
		var cellCheckbox = riga.insertCell(2);
		cellCheckbox.appendChild(checkbox);
	});
}





