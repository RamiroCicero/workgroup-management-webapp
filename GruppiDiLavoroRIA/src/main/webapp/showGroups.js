(function() {

	//QUANDO SI CARICA LA PAGINA
	document.addEventListener("DOMContentLoaded", function() {
		showGroups();
	});


	//LISTENER DEL BOTTONE BACK
	document.getElementById("back").addEventListener("click", function() {

		//SVUOTO LE TABELLE DI UNO SPECIFICO GRUPPO E FACCIO COMPARIRE LA LISTA DEGLI INVITI E GRUPPI CREATI
		var table = document.getElementById('details')
		table.getElementsByTagName('tbody')[0].innerHTML = '';
		table = document.getElementById('participants')
		table.getElementsByTagName('tbody')[0].innerHTML = '';
		document.getElementById("container").style.display = "none";
		showGroups();


	})

	//LISTENER DELLE RIGHE DELLA TABELLA INVITI
	document.getElementById("grpInv").addEventListener("click", grpInvList);



	//LISTENER DELLE RIGHE DELLA TABELLA DEI GRUPPI CREATI
	document.getElementById("grpCrt").addEventListener("click", grpCrtList);
})();


function grpInvList(event) {
	var target = event.target;
	if (target.tagName === "TD") {
		// Estrai l'ID del gruppo selezionato dalla cella
		var groupId = target.parentNode.querySelector("td:last-child").textContent;

		// Accesso ai valori all'interno della struttura
		var homeRecords = JSON.parse(sessionStorage.getItem("homeRecords"))
		//PRELEVO I DETTAGLI DEI GRUPPI A CUI L'UTENTE E' STATO INVITATO
		var groups = homeRecords.groups



		var selectedGroup = null;
		for (var i = 0; i < groups.length; i++) {
			if (groups[i].group.group_id == groupId) {

				selectedGroup = groups[i];
				break;
			}
		}

		if (selectedGroup == null) {
			document.getElementById("generalError").textContent = "Errore nel gruppo selezionato"
			return;
		} else {
			document.getElementById("grpInv").style.display = "none";
			document.getElementById("grpCrt").style.display = "none";
			document.getElementById("container").style.display = "block";
		}



		// Ottieni il riferimento alla tabella
		var tableBody = document.querySelector("#details tbody");

		//INSERISCO LE RIGHE 
		var row = tableBody.insertRow();

		var cellId = row.insertCell(0);
		var cellCreator = row.insertCell(1);
		var cellTitle = row.insertCell(2);
		var cellDate = row.insertCell(3);
		var cellDuration = row.insertCell(4);
		var cellMin = row.insertCell(5);
		var cellMax = row.insertCell(6);


		cellId.textContent = selectedGroup.group.group_id;
		cellCreator.textContent = selectedGroup.group.creatorUsername;
		cellTitle.textContent = selectedGroup.group.title;
		cellDate.textContent = selectedGroup.group.date;
		cellDuration.textContent = selectedGroup.group.duration;
		cellMin.textContent = selectedGroup.group.minParticipants;
		cellMax.textContent = selectedGroup.group.maxParticipants;



		sessionStorage.setItem("minPrc", selectedGroup.group.minParticipants)
		sessionStorage.setItem("group_id", selectedGroup.group.group_id)


		// Ottieni il riferimento alla tabella
		var tableBody2 = document.querySelector("#participants tbody");
		var users = selectedGroup.users
		// Per ogni utente, aggiungi una riga alla tabella

		users.forEach(function(user) {
			var row = tableBody2.insertRow();
			var cellNome = row.insertCell(0);
			var cellCognome = row.insertCell(1);
			var cellId = row.insertCell(2);


			//GLI INVITI NON DEVONO ESSERE DRAGGABLE
			row.setAttribute('draggable', 'false');


			cellNome.textContent = user.name; // Assicurati che il campo sia corretto
			cellCognome.textContent = user.surname; // Assicurati che il campo sia corretto
			cellId.textContent = user.id;

		});








	}














}
function grpCrtList(event) {
	var target = event.target;
	if (target.tagName === "TD") {
		// Estraggo l'ID del gruppo selezionato dalla cella
		var groupId = target.parentNode.querySelector("td:last-child").textContent;



		// Accesso ai valori all'interno della struttura
		var homeRecords = JSON.parse(sessionStorage.getItem("homeRecords"))

		var mygroups = homeRecords.myGroups




		var selectedGroup = null;
		for (var i = 0; i < mygroups.length; i++) {


			if (mygroups[i].group.group_id == groupId) {

				selectedGroup = mygroups[i];
				break;
			}
		}

		if (selectedGroup == null) {
			document.getElementById("generalError").textContent = "Errore nel gruppo selezionato"
			setTimeout(function(){
				document.getElementById("generalError").textContent = ""
			},3500)
			return;
		} else {
			
		document.getElementById("grpCrt").style.display = "none";
		document.getElementById("grpInv").style.display = "none";
		document.getElementById("container").style.display = "block";
		}

		// Ottengo il riferimento alla tabella
		var tableBody = document.querySelector("#details tbody");
		var table = document.getElementById('details')
		table.getElementsByTagName('tbody')[0].innerHTML = '';
		// Per ogni utente, aggiungi una riga alla tabella 

		var row = tableBody.insertRow();

		var cellId = row.insertCell(0);
		var cellCreator = row.insertCell(1);
		var cellTitle = row.insertCell(2);
		var cellDate = row.insertCell(3);
		var cellDuration = row.insertCell(4);
		var cellMin = row.insertCell(5);
		var cellMax = row.insertCell(6);


		cellId.textContent = selectedGroup.group.group_id;
		cellCreator.textContent = selectedGroup.group.creatorUsername;
		cellTitle.textContent = selectedGroup.group.title;
		cellDate.textContent = selectedGroup.group.date;
		cellDuration.textContent = selectedGroup.group.duration;
		cellMin.textContent = selectedGroup.group.minParticipants;
		cellMax.textContent = selectedGroup.group.maxParticipants;

		//SALVO IL GROUPID E IL MINIMO DEI PARTECIPANTI(SERVE NEL DRAG&DROP)
		sessionStorage.setItem("minPrc", selectedGroup.group.minParticipants)

		sessionStorage.setItem("group_id", selectedGroup.group.group_id)

		// Ottieni il riferimento alla tabella
		var tableBody2 = document.querySelector("#participants tbody");
		table = document.getElementById('participants')
		table.getElementsByTagName('tbody')[0].innerHTML = '';
		var users = selectedGroup.users
		// Per ogni utente, aggiungi una riga alla tabella 

		users.forEach(function(user) {
			var row = tableBody2.insertRow();
			var cellNome = row.insertCell(0);
			var cellCognome = row.insertCell(1);
			var cellId = row.insertCell(2);

			if (sessionStorage.getItem("id") == user.id) {
				//IL CREATORE NON DEVE ESSERE DRAGGABLE
				row.setAttribute('draggable', 'false');
			} else {
				row.setAttribute('draggable', 'true');
			}
			// Rendo la riga cliccabile
			row.classList.add("clickable");

			cellNome.textContent = user.name;
			cellCognome.textContent = user.surname;
			cellId.textContent = user.id;


		});






	}


}
function showGroups() {

	//prendo il riferimento alla tabella degli inviti
	var table = document.getElementById('grpInv');


	//la svuoto e la mostro
	table.getElementsByTagName('tbody')[0].innerHTML = '';
	table.style.display = "block";
	//prendo il riferimento alla tabella dei gruppi creati
	table = document.getElementById('grpCrt');
	//la svuoto e la mostro
	table.getElementsByTagName('tbody')[0].innerHTML = '';
	table.style.display = "block";
	// Invio i dati alla servlet
	var xhr = new XMLHttpRequest();
	xhr.open("POST", "GetHome", true);
	xhr.setRequestHeader("Content-Type", "application/json");
	xhr.onreadystatechange = function() {
		if (xhr.readyState === XMLHttpRequest.DONE) {
			if (xhr.status === 200) {

				// Prendo la risposta dal server
				var responseText = xhr.responseText;

				// Parsing della risposta JSON
				var homeRecords = JSON.parse(responseText);

				//salvo la risposta
				sessionStorage.setItem("homeRecords", JSON.stringify(homeRecords))

				// Accesso ai valori all'interno della struttura
				var groups = homeRecords.groups;
				var myGroups = homeRecords.myGroups;



				// Ottiengo il riferimento alla tabella degli inviti
				var tableBody = document.querySelector("#grpInv tbody");
				// Per ogni utente, aggiungi una riga alla tabella 
				groups.forEach(function(group) {
					var row = tableBody.insertRow();
					var cellTitle = row.insertCell(0);
					var cellId = row.insertCell(1);



					cellTitle.textContent = group.group.title;

					cellId.textContent = group.group.group_id;

					//nascondo la colonna degli id
					cellId.style.display = 'none';



					// Rendo la riga cliccabile
					row.classList.add("clickable");

				})

				// Ottieni il riferimento alla tabella dei gruppi creati
				var tableBody2 = document.querySelector("#grpCrt tbody");
				myGroups.forEach(function(mygroup) {
					var row2 = tableBody2.insertRow();
					var cellTitle2 = row2.insertCell(0);
					var cellId2 = row2.insertCell(1);



					cellTitle2.textContent = mygroup.group.title;

					cellId2.textContent = mygroup.group.group_id;
					cellId2.style.display = 'none';

					// Rendo la riga cliccabile
					row2.classList.add("clickable");
				})
			}
		}
	}

	//invio la richiesta
	xhr.send();
}