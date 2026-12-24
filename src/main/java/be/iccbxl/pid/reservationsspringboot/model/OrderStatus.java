package be.iccbxl.pid.reservationsspringboot.model;

/** État d'une commande */
public enum OrderStatus {
    PENDING("En attente de paiement"),
    PAID("Payée");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}