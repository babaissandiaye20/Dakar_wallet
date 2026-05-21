import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value Object PhoneNumber.
 * - Immuable (record).
 * - Valide a la naissance : format senegalais avec prefixe +221 et indicatif
 *   mobile autorise (77, 78, 70, 76, 75 pour completude operateurs courants).
 * - L'objet ne peut pas exister dans un etat invalide.
 */
public record PhoneNumber(String value) {

    /**
     * Format accepte :
     *   +221 suivi d'un indicatif mobile (77|78|70|76|75) puis 7 chiffres.
     *   Espaces internes tolerees, retirees a la normalisation.
     */
    private static final Pattern SENEGAL_MOBILE =
        Pattern.compile("^\\+221(77|78|70|76|75)\\d{7}$");

    public PhoneNumber {
        Objects.requireNonNull(value, "Le numero est obligatoire");
        // Normalisation : on retire espaces et tirets pour valider la forme canonique.
        value = value.replaceAll("[\\s-]", "");
        if (value.isBlank()) {
            throw new IllegalArgumentException("Le numero ne peut pas etre vide");
        }
        if (!SENEGAL_MOBILE.matcher(value).matches()) {
            throw new IllegalArgumentException(
                "Numero senegalais invalide : " + value
                + " (attendu : +221 suivi de 77/78/70/76/75 et 7 chiffres)");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
