/**
 * SelectionManager
 */

(function() {


	//LISTENER DEL BOTTONE INVIA (NELLA ANAGRAFICA)
	document.getElementById("inviaBtn").addEventListener('click', () => {
		var checkboxes = document.querySelectorAll('.user-checkbox');
		var count = 0;

		// Scansione di tutte le caselle di controllo
		checkboxes.forEach(function(checkbox) {
			// Se la casella di controllo è selezionata, aumenta il contatore
			if (checkbox.checked) {
				count++;
			}
		});


		//TROPPI PARTECIPANTI
		if (count + 1 > sessionStorage.getItem("maxPartecipants")) {

			var newClick = sessionStorage.getItem("click");
			newClick++;

			sessionStorage.setItem('click', newClick);
			if (newClick == 3) {
				//TROPPI TENTATIVI

				//RESETTO CLICK
				sessionStorage.setItem('click', 0);

				document.getElementById("error-message").textContent = "Tre tentativi di definire un gruppo con un numero di partecipanti errato, il gruppo non sarà creato";
				setTimeout(function() {
					document.getElementById("error-message").textContent = "";
				}, 5000)
				var modal = document.getElementById('myModal');
				// Seleziono la tabella
				var table = document.getElementById("userTable");

				// RimuovO tutte le righe dalla tabella
				while (table.rows.length > 0) {
					table.deleteRow(0);
				}

				modal.style.display = 'none';

				var form = document.getElementById("newGroupForm");
				var inputs = form.getElementsByTagName("input");

				// abilitO tutti gli input
				for (var i = 0; i < inputs.length; i++) {
					inputs[i].disabled = false;

					

				}

				return
			}
			var tooMuch = count + 1 - sessionStorage.getItem("maxPartecipants")
			document.getElementById("error-message").textContent = "troppi utenti selezionati eliminarne almeno "+ tooMuch;
			return;
		} else if (count + 1 < sessionStorage.getItem("minPartecipants")) {
			//TROPPI POCHI UTENTI SELEZIONATI
			var newClick = sessionStorage.getItem("click");
			newClick++;

			sessionStorage.setItem('click', newClick);
			if (newClick == 3) {
				//TROPPI TENTATIVI

				//RESETTO IL NUMERO DI CLICK
				sessionStorage.setItem('click', 0);
				document.getElementById("error-message").textContent = "Tre tentativi di definire un gruppo con un numero di partecipanti errato, il gruppo non sarà creato";
				setTimeout(function() {
					document.getElementById("error-message").textContent = "";
				}, 5000)
				var modal = document.getElementById('myModal');
				// Seleziono la tabella
				var table = document.getElementById("userTable");

				// Rimuovo tutte le righe dalla tabella
				while (table.rows.length > 0) {
					table.deleteRow(0);
				}
				modal.style.display = 'none';

				var form = document.getElementById("newGroupForm");
				var inputs = form.getElementsByTagName("input");

				// abilito tutti gli input
				for (var i = 0; i < inputs.length; i++) {
					inputs[i].disabled = false;
					
				}

				return;

			}
			var remaining = sessionStorage.getItem("minPartecipants") - count - 1 
			document.getElementById("error-message").textContent = "troppi pochi utenti selezionati aggiungerne almeno "+remaining;
			return;
		}


		//gruppo aggiunto correttamente

		// Recupera i nomi degli utenti selezionati
		var selectedUserIDs = [];
		var checkboxes = document.querySelectorAll("#userTable input[type='checkbox']:checked");
		checkboxes.forEach(function(checkbox) {
			var row = checkbox.closest("tr"); // Trova la riga padre della casella di controllo
			var id = row.querySelector("td:nth-child(4)").textContent;
			selectedUserIDs.push(id.trim()); // AggiungO l'ID alla lista (rimuovo eventuali spazi bianchi extra)
		});






		var form = document.getElementById("newGroupForm");
		var data = {
			'title': form.getElementsByTagName("input")[0].value,
			'minPartecipants': form.getElementsByTagName("input")[1].value,
			'maxPartecipants': form.getElementsByTagName("input")[2].value,
			'periodActivity': form.getElementsByTagName("input")[3].value
		};

		// Creo l'oggetto da inviare alla servlet
		var dataToSend = {
			'userIDs': selectedUserIDs,
			'data': data
		};



		// Invio i dati alla servlet
		var xhr = new XMLHttpRequest();
		xhr.open("POST", "AddGroupServlet", true);
		xhr.setRequestHeader("Content-Type", "application/json");
		xhr.onreadystatechange = function() {
			if (xhr.readyState === XMLHttpRequest.DONE) {
				var response = JSON.parse(xhr.responseText)
				var message = response.message
				if (xhr.status === 200) {

					switch (response.status) {
						case 'success':
							var checkboxes = document.querySelectorAll("#userTable input[type='checkbox']");
							checkboxes.forEach(function(checkbox) {
								checkbox.checked = false;

							});
							// Chiudo la finestra modale
							var modal = document.getElementById("myModal");
							var table = document.getElementById("userTable");

							// Rimuovi tutte le righe dalla tabella
							while (table.rows.length > 0) {
								table.deleteRow(0);
							}
							modal.style.display = "none";
							document.getElementById("error-message").textContent = "";

							var form = document.getElementById("newGroupForm");
							var inputs = form.getElementsByTagName("input");

							// abilito tutti gli input
							for (var i = 0; i < inputs.length; i++) {
								inputs[i].disabled = false;
								if (i != 4) {
									inputs[i].value = "";
								}
							}
							sessionStorage.setItem('click', 0);
							document.getElementById("loadGroup").textContent = "Gruppo Aggiunto Correttamente!"
							showGroups();

							setTimeout(function() {
								document.getElementById("loadGroup").textContent = ""; // Cancella il testo dopo 10 secondi
							}, 5000);



							break;

						case 'unsuccess':
							document.getElementById("error-message").textContent = message;
							var selectedUserIDs = JSON.parse(response.selectedIds)

							var checkboxes = document.querySelectorAll("#userTable input[type='checkbox'");
							checkboxes.forEach(function(checkbox) {
								var row = checkbox.closest("tr"); // Trovo la riga padre della casella di controllo
								var id = row.querySelector("td:nth-child(4)").textContent;
								if (selectedUserIDs.includes(id)) {
									checkbox.checked = true;
								} else {
									checkbox.checked = false;
								}
							});

							break;

						case 'stop':
							//troppi tentativi
							var checkboxes = document.querySelectorAll("#userTable input[type='checkbox']");
							checkboxes.forEach(function(checkbox) {
								checkbox.checked = false;

							});
							// Chiudi la finestra modale
							var modal = document.getElementById("myModal");
							var table = document.getElementById("userTable");

							// Rimuovi tutte le righe dalla tabella
							while (table.rows.length > 0) {
								table.deleteRow(0);
							}
							modal.style.display = "none";
							document.getElementById("error-message").textContent = "";

							var form = document.getElementById("newGroupForm");
							var inputs = form.getElementsByTagName("input");

							// abilita tutti gli input
							for (var i = 0; i < inputs.length; i++) {
								inputs[i].disabled = false;
								if (i != 4) {
									inputs[i].value = "";
								}
							}
							sessionStorage.setItem('click', 0);

							showGroups();

							document.getElementById("loadGroup").textContent = message


							setTimeout(function() {
								document.getElementById("loadGroup").textContent = "";
							}, 5000);


							break;

					}
				}
			}
		};
		xhr.send(JSON.stringify(dataToSend));
	});
})();








(function() {


	document.getElementById("CancellBtn").addEventListener('click', () => {

		var checkboxes = document.querySelectorAll("#userTable input[type='checkbox']");
		checkboxes.forEach(function(checkbox) {
			checkbox.checked = false;
		});


	});

})();







(function() {


	// Seleziona l'elemento della "x" in alto a sinistra
	var closeButton = document.querySelector(".modal-header .close");

	// Aggiungi un gestore di eventi per il clic sulla "x"
	closeButton.addEventListener("click", function() {
		// Chiudi la finestra modale
		var modal = document.getElementById("myModal");
		var table = document.getElementById("userTable");

		// Rimuovi tutte le righe dalla tabella
		while (table.rows.length > 0) {
			table.deleteRow(0);
		}
		modal.style.display = "none";
		document.getElementById("error-message").textContent = "";

		var form = document.getElementById("newGroupForm");
		var inputs = form.getElementsByTagName("input");

		// abilita tutti gli input
		for (var i = 0; i < inputs.length; i++) {
			inputs[i].disabled = false;
		}
		sessionStorage.setItem('click', 0);

	});

})();


