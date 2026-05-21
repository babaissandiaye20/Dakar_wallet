import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value Object Money.
 * - Immuable (record).
 * - Validé à la naissance : montant strictement positif, devise obligatoire.
 * - Comportement riche : add() vérifie la cohérence de devise.
 * Aucun setter, aucune mutation, aucune méthode externe ne peut casser l'invariant.
 */
public record Money(BigDecimal amount, String currency) {

    public Money {
        Objects.requireNonNull(amount, "Le montant est obligatoire");
        Objects.requireNonNull(currency, "La devise est obligatoire");
        if (currency.isBlank()) {
            throw new IllegalArgumentException("La devise ne peut pas etre vide");
        }
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException(
                "Le montant doit etre strictement positif (recu : " + amount + ")");
        }
    }

    /**
     * Additionne deux Money. Refuse les devises differentes.
     * Retourne une NOUVELLE instance (immuabilite).
     */
    public Money add(Money other) {
        Objects.requireNonNull(other, "L'autre montant est obligatoire");
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                "Devises incompatibles : " + this.currency + " vs " + other.currency);
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }

    /**
     * Indique si ce montant est superieur ou egal a un autre.
     * Sert au debit pour verifier la suffisance du solde.
     */
    public boolean isGreaterOrEqual(Money other) {
        Objects.requireNonNull(other, "L'autre montant est obligatoire");
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                "Devises incompatibles : " + this.currency + " vs " + other.currency);
        }
        return this.amount.compareTo(other.amount) >= 0;
    }

    /**
     * Soustrait un montant. Verifie la devise et que le resultat reste positif.
     * Retourne une nouvelle instance.
     */
    public Money subtract(Money other) {
        Objects.requireNonNull(other, "L'autre montant est obligatoire");
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                "Devises incompatibles : " + this.currency + " vs " + other.currency);
        }
        BigDecimal result = this.amount.subtract(other.amount);
        if (result.signum() <= 0) {
            throw new IllegalArgumentException(
                "Operation impossible : le resultat ne serait pas strictement positif");
        }
        return new Money(result, this.currency);
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " " + currency;
    }
}
