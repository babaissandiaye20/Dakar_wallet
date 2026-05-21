import java.util.Objects;

/**
 * Value Object : identifiant unique d'un produit du catalogue.
 * Exemple valide : "TEL-4G-128", "CABLE-USB"
 */
public record Sku(String value) {

    public Sku {
        Objects.requireNonNull(value, "Le SKU est obligatoire");
        value = value.strip().toUpperCase();

        if (value.isBlank()) {
            throw new IllegalArgumentException("Le SKU ne peut pas etre vide");
        }
        if (!value.matches("[A-Z0-9\\-]{3,20}")) {
            throw new IllegalArgumentException(
                "SKU invalide : « " + value + " » — attendu 3 a 20 caracteres (A-Z, 0-9, tirets)");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
