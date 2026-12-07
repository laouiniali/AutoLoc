package tn.esprit.autoloc.order.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class OrderNotificationListener {
    private static final Logger log =
            LoggerFactory.getLogger(OrderNotificationListener.class);

    @EventListener
    public void onOrderPlaced(OrderPlacedEvent event) {
        // Observer : point d'extension pour un futur service d'e-mail.
        // Aucun envoi SMTP réel n'est exécuté dans cet atelier.
        log.info("Order placed: id={}, email={}",
                event.orderId(), event.customerEmail());
    }
}
