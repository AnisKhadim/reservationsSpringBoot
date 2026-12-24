package be.iccbxl.pid.reservationsspringboot.model;

/** Méthode d'envoi des tickets */
public enum DeliveryMethod {
    EMAIL("Par e-mail"),
    PICKUP("À retirer au guichet");

    private final String description;

    DeliveryMethod(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}