package it.polimi.tiw.listener;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

//listener per il contesto della servlet.
@WebListener
public class AppContextListener implements ServletContextListener {

    // Definizione di una costante per il flag di inizializzazione del pianificatore.
    private static final String SCHEDULER_INIT_FLAG = "schedulerInitFlag";
    // Dichiarazione di una variabile per il servizio di esecuzione pianificato.
    private ScheduledExecutorService scheduler;

    // Questo metodo viene chiamato quando il contesto della servlet viene inizializzato.
    @Override
    public void contextInitialized(ServletContextEvent event) {
        // Utilizzo di un blocco synchronized per garantire che il codice sia eseguito in modo thread-safe.
        synchronized (AppContextListener.class) {
            // Recupero il flag di inizializzazione dal contesto della servlet.
            Boolean alreadyInitialized = (Boolean) event.getServletContext().getAttribute(SCHEDULER_INIT_FLAG);
            // Controllo se il pianificatore non è stato ancora inizializzato.
            if (alreadyInitialized == null || !alreadyInitialized) {
                // Creo un servizio di esecuzione pianificato a thread singolo.
                scheduler = Executors.newSingleThreadScheduledExecutor();
                // Pianifico l'esecuzione periodica di un compito, inizialmente subito, e poi ogni giorno.
                scheduler.scheduleAtFixedRate(new UpdateGroupStatusTask(), 0, 1, TimeUnit.DAYS);
                // Imposto il flag di inizializzazione del pianificatore a true nel contesto della servlet.
                event.getServletContext().setAttribute(SCHEDULER_INIT_FLAG, true);
                System.out.println("Scheduler initialized.");
            } else {
                // Se il pianificatore è già stato inizializzato, stampo un messaggio e salto l'inizializzazione.
                System.out.println("Scheduler already initialized, skipping initialization.");
            }
        }
    }

    // Questo metodo viene chiamato quando il contesto della servlet viene distrutto.
    @Override
    public void contextDestroyed(ServletContextEvent event) {
        // Se il pianificatore è stato creato e non è già stato chiuso, lo chiude immediatamente.
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
            // Imposta il flag di inizializzazione del pianificatore a false nel contesto della servlet.
            event.getServletContext().setAttribute(SCHEDULER_INIT_FLAG, false);
        }
    }
}
