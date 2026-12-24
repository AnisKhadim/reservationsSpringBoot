package be.iccbxl.pid.reservationsspringboot.model;

/** Méthode de paiement */
public enum PaymentMethod {
    QR_CODE("QR code"),
    ON_SITE("Sur place");

    private final String description;

    PaymentMethod(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}