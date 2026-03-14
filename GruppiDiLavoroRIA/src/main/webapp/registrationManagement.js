/**
 * Registration management
 */

(function() {

	//LISTENER DEL BOTTONE DI REGISTRAZIONE
	document.getElementById("registrationbutton").addEventListener('click', (e) => {
		var form = e.target.closest("form")
		if (form.checkValidity()) {


			var password1 = document.getElementById('passwordReg').value;
			var password2 = document.getElementById('confirmPassword').value;


			// Controlla se le password coincidono
			if (password1 !== password2) {
				//LE PASSWORD NON CORRISPONDONO 
				document.getElementById("error-messageReg").textContent = "Passwords don't match"

				return;
			}

			//CHIAMO LA SERVLET
			makeCall("POST", 'PostRegistrationServlet', e.target.closest("form"),
				function(x) {
					if (x.readyState == XMLHttpRequest.DONE) {



						var response = JSON.parse(x.responseText)
						var message = response.message
						switch (response.status) {
							case 'success':
								//REGISTRAZIONE COMPLETATA

								//FACCIO COMPARIRE IL LOGIN
								document.getElementById("registrationForm").style.display = "none"
								document.getElementById("loginForm").style.display = "block"
								var form = document.getElementById("registrationForm")
								var inputs = form.querySelectorAll('input[type="text"], input[type="password"], input[type="email"]');

								//SVUOTO GLI INPUT DELLA REGISTRAZIONE
								inputs.forEach(function(input) {
									input.value = '';
								});
								break;

							case 'unsuccess': 

								//REGISTRAZIONE FALLITA
								document.getElementById("error-messageReg").textContent = message;

								setTimeout(function() {
									document.getElementById("error-messageReg").textContent = "";
								}, 5000);

								break;

						}
					}
				}
			);
		} else {
			form.reportValidity();
		}
	});


	//LISTENER DEL LOGIN-LINK
	document.getElementById("login-link").addEventListener('click', () => {

		//SVUOTO I CAMPI DI REGISTRAZIONE E MOSTRO IL LOGIN
		document.getElementById("registrationForm").style.display = "none"
		document.getElementById("loginForm").style.display = "block"
		document.getElementById("error-messageReg").textContent = "";
		var form = document.getElementById("registrationForm")
		var inputs = form.querySelectorAll('input[type="text"], input[type="password"], input[type="email"]');

		inputs.forEach(function(input) {
			input.value = '';
		});

	})


})();