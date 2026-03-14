/**
 * Login management
 */

(function() {
	//LISTENER DEL BOTTONE DI LOGIN
	document.getElementById("loginbutton").addEventListener('click', (e) => {
		var form = e.target.closest("form");
		if (form.checkValidity()) {

			//CHIAMO LA SERVLET
			makeCall("POST", 'PostLoginServlet', e.target.closest("form"),
				function(x) {
					if (x.readyState == XMLHttpRequest.DONE) {
						var response = JSON.parse(x.responseText)
						var message = response.message
						switch (response.status) {
							case 'success':
								//LOGIN OK!

								sessionStorage.setItem('click', 0);

								//SALVO L'ID
								sessionStorage.setItem('id', message);
								//HOME
								window.location.href = "Home.html";
								break;

							case 'unsuccess':
								//LOGIN FALLITO

								document.getElementById("error-message").textContent = message;

								setTimeout(function() {
									// Azione da eseguire dopo 10 secondi

									// Qui puoi aggiungere qualsiasi azione tu voglia eseguire
									document.getElementById("error-message").textContent = "";
								}, 5000);

								break;

						}
					}
				}, {}
			);
		} else {
			form.reportValidity();
		}
	});


	//LISTENER DEL LINK DI REGISTRAZIONE
	document.getElementById("registration-link").addEventListener('click', () => {

		//SVUOTO I CAMPI DI LOGIN E VADO NELLA FASE DI REGISTRAZIONE
		document.getElementById("loginForm").style.display = "none"
		document.getElementById("registrationForm").style.display = "block"
		document.getElementById("error-message").textContent = "";
		var form = document.getElementById("loginForm")
		var inputs = form.querySelectorAll('input[type="text"], input[type="password"], input[type="email"]');

		inputs.forEach(function(input) {
			input.value = '';
		});
	})

})();


