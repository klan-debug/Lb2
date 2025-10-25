package domain.enums;

public enum ExhibitionType {
    STANDARD(1.0),
    PREMIUM(1.5),
    VIP(2.0);

    private final double priceMultiplier;

    ExhibitionType(double priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }
}