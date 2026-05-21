import java.util.Objects;
import java.util.UUID;

/**
 * Entity Account.
 * - Identite stable (UUID), egalite basee sur l'identite.
 * - Etat encapsule : le solde est un champ prive, JAMAIS expose en ecriture.
 * - Aucune methode setX. Toutes les mutations passent par des verbes metier
 *   (crediter, debiter, transfererVers) qui protegent l'invariant.
 */
public final class Account {

    private final UUID id;
    private final PhoneNumber phoneNumber;
    private final String holderName;
    private Money balance;

    /**
     * Constructeur : un compte neuf est valide des sa creation.
     * Le solde initial est obligatoire et doit etre strictement positif
     * (Money l'impose deja).
     */
    public Account(PhoneNumber phoneNumber, String holderName, Money initialBalance) {
        this.id = UUID.randomUUID();
        this.phoneNumber = Objects.requireNonNull(phoneNumber, "phoneNumber obligatoire");
        Objects.requireNonNull(holderName, "holderName obligatoire");
        if (holderName.isBlank()) {
            throw new IllegalArgumentException("holderName ne peut pas etre vide");
        }
        this.holderName = holderName;
        this.balance = Objects.requireNonNull(initialBalance, "initialBalance obligatoire");
    }

    /** Credite le compte d'un montant. Verifie la devise via Money.add(). */
    public void crediter(Money montant) {
        Objects.requireNonNull(montant, "Le montant est obligatoire");
        // Money.add() refusera deja les devises incompatibles.
        this.balance = this.balance.add(montant);
    }

    /**
     * Debite le compte. Verifie :
     *  - la devise (via Money) ;
     *  - la suffisance du solde.
     * En cas d'echec, aucune mutation n'a lieu.
     */
    public void debiter(Money montant) {
        Objects.requireNonNull(montant, "Le montant est obligatoire");
        if (!this.balance.currency().equals(montant.currency())) {
            throw new IllegalArgumentException(
                "Devises incompatibles : compte en " + this.balance.currency()
                + ", debit en " + montant.currency());
        }
        if (!this.balance.isGreaterOrEqual(montant)) {
            throw new IllegalStateException(
                "Solde insuffisant : disponible " + this.balance
                + ", demande " + montant);
        }
        this.balance = this.balance.subtract(montant);
    }

    /**
     * Transfere un montant vers un autre compte.
     * Atomicite metier : on debite d'abord (verifie le solde), puis on credite.
     * Si le credit echoue (devise destinataire incompatible), on annule le debit
     * pour preserver l'invariant.
     */
    public void transfererVers(Account destinataire, Money montant) {
        Objects.requireNonNull(destinataire, "Le destinataire est obligatoire");
        Objects.requireNonNull(montant, "Le montant est obligatoire");
        if (this.id.equals(destinataire.id)) {
            throw new IllegalArgumentException("Impossible de transferer vers soi-meme");
        }
        // Pre-validation des devises avant tout effet de bord.
        if (!this.balance.currency().equals(montant.currency())) {
            throw new IllegalArgumentException(
                "Devises incompatibles cote source : compte en "
                + this.balance.currency() + ", transfert en " + montant.currency());
        }
        if (!destinataire.balance.currency().equals(montant.currency())) {
            throw new IllegalArgumentException(
                "Devises incompatibles cote destinataire : compte en "
                + destinataire.balance.currency() + ", transfert en " + montant.currency());
        }
        // Debit puis credit. Si le debit echoue (solde), rien n'est mute.
        this.debiter(montant);
        destinataire.crediter(montant);
    }

    // --- Lecture seule ---
    public UUID id()                  { return id; }
    public PhoneNumber phoneNumber()  { return phoneNumber; }
    public String holderName()        { return holderName; }
    public Money balance()            { return balance; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Account other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }

    @Override
    public String toString() {
        return "Account[" + holderName + " " + phoneNumber + " solde=" + balance + "]";
    }
}
