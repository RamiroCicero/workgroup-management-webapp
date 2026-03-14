(function() {
	const table = document.getElementById('participants');
	const trashCan = document.getElementById('trash-can');


	//partenza del 'drag'
	table.addEventListener('dragstart', function(event) {
		const row = event.target.closest('tr'); // Ottengo la riga completa
		const idCell = row.cells[2];
		const idValue = idCell.textContent; // Ottiengo il valore dell'ID
		event.dataTransfer.setData('text/plain', idValue); // Salva l'ID come dato del drag
    });

	trashCan.addEventListener('dragover', function(event) {
		// consento il drop solo se l'elemento trascinato proviene dalla tabella
		if (event.dataTransfer.types.includes('text/plain')) {
			//annullo l'azione
			event.preventDefault();
		}
	});
	
	//DROP
	trashCan.addEventListener('drop', function(event) {
		event.preventDefault();
		// Ottengo l'ID dalla riga trascinata
		var idValue = event.dataTransfer.getData('text/plain');
		var group_id = sessionStorage.getItem("group_id")

		if (sessionStorage.getItem("minPrc") == document.getElementById('participants').getElementsByTagName('tbody')[0].rows.length) {
			//TROPPI POCHI PARTECIPANTI COSI' !
			document.getElementById("prt-error").textContent = "Troppi pochi utenti!";

			setTimeout(function() {

				document.getElementById("prt-error").textContent = "";
			}, 5000);

			return;
		} else if (idValue != sessionStorage.getItem("id")) {
			//DRAG AND DROP OK !

			// Creo l'oggetto da inviare alla servlet
			var vector = {
				'userId': idValue,
				'group_id': group_id
			};
			// Invio i dati alla servlet
			var xhr = new XMLHttpRequest();
			xhr.open("POST", "RemoveUser", true);
			xhr.setRequestHeader("Content-Type", "application/json");

			xhr.onreadystatechange = function() {
				if (xhr.readyState === XMLHttpRequest.DONE) {
					if (xhr.status === 200) {
						var responseText = xhr.responseText;
						var jsonResponse = JSON.parse(responseText);

						// Accedo al campo "message"
						var message = jsonResponse.message;
						document.getElementById("rmvSucc").textContent = message;
						if (message == "successo") {
							var table = document.getElementById('participants');
							var tbody = table.getElementsByTagName('tbody')[0];


							//RIMUOVO DALLA TABELLA L'UTENTE RIMOSSO
							var rows = tbody.getElementsByTagName('tr');
							for (var i = 0; i < rows.length; i++) {
								var cells = rows[i].getElementsByTagName('td');
								if (cells[2].textContent === idValue) {
									tbody.removeChild(rows[i]);
									break;
								}
							}

						} 





						setTimeout(function() {

							document.getElementById("rmvSucc").textContent = "";
						}, 5000);

					}
				}
			};
			xhr.send(JSON.stringify(vector));

		}

	});

})();
