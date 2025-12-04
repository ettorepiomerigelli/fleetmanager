package com.fleetmanager.config;

import com.fleetmanager.scheduler.StatoScheduler;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class StatoInitializer implements ApplicationListener<ApplicationReadyEvent> {

    private final StatoScheduler statoScheduler;

    // Iniettiamo lo scheduler esistente
    public StatoInitializer(StatoScheduler statoScheduler) {
        this.statoScheduler = statoScheduler;
    }

    /**
     * Eseguito DOPO che tutti i bean (incluso StatoScheduler) sono stati caricati e il contesto è pronto.
     */
    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        System.out.println("--- Avvio dell'applicazione completato. Eseguo riallineamento stato veicoli (sicuro) ---");

        // Chiama direttamente il metodo del tuo scheduler esistente
        statoScheduler.dailyVehicleStatusUpdate();
    }
}
