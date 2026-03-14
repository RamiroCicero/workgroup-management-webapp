function makeCall(method, url, formElement, cback, reset = true, extraData = null) {
    // Creo un nuovo oggetto XMLHttpRequest per effettuare richieste HTTP
	var req = new XMLHttpRequest();
    
    // Definisco una funzione di callback che verrà chiamata ogni volta che cambia lo stato della richiesta
	req.onreadystatechange = function() {
		cback(req);
	};
    
    // Inizializzo la richiesta specificando il metodo (GET, POST, ecc.) e l'URL
	req.open(method, url);
    
    // Creo un oggetto FormData dall'elemento del modulo passato come argomento
	var formData = new FormData(formElement);
    
    // Se vengono forniti dati extra, li aggiungo all'oggetto FormData
	if (extraData) {
        // Itero sugli elementi di extraData e li aggiungo a formData
		for (var key in extraData) {
			formData.append(key, extraData[key]);
		}
	}
    
    // Invio la richiesta con i dati del modulo (e i dati extra, se presenti)
	req.send(formData);
    
    
}
