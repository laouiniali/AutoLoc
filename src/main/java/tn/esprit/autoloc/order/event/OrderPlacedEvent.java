package tn.esprit.autoloc.order.event;

public record OrderPlacedEvent(Long orderId, String customerEmail) { }
