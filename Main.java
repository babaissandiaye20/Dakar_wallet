import java.math.BigDecimal;

/**
 * Tests de robustesse du modele riche Dakar-Tech Wallet.
 * On verifie que :
 *  - un montant negatif est rejete a la creation ;
 *  - un transfert avec devises differentes echoue ;
 *  - un debit superieur au solde echoue ;
 *  - les operations valides reussissent et le solde reste coherent.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== DAKAR-TECH WALLET  ===\n");

        // --- Setup : deux comptes valides ---
        Account aminata = new Account(
            new PhoneNumber("+22177 123 4567"),
            "Aminata Diop",
            new Money(new BigDecimal("50000"), "XOF")
        );
        Account moussa = new Account(
            new PhoneNumber("+221781234567"),
            "Moussa Sow",
            new Money(new BigDecimal("10000"), "XOF")
        );
        System.out.println("Comptes initiaux :");
        System.out.println("  " + aminata);
        System.out.println("  " + moussa);
        System.out.println();

        // --- TEST 1 : montant negatif a la creation ---
        System.out.println("TEST 1 : creation d'un Money negatif (doit echouer)");
        try {
            Money mauvais = new Money(new BigDecimal("-1000"), "XOF");
            System.out.println("  ECHEC du test : aucune exception levee, obtenu " + mauvais);
        } catch (IllegalArgumentException ex) {
            System.out.println("  OK rejete : " + ex.getMessage());
        }
        System.out.println();

        // --- TEST 1 bis : montant zero ---
        System.out.println("TEST 1 bis : creation d'un Money a zero (doit echouer)");
        try {
            new Money(BigDecimal.ZERO, "XOF");
            System.out.println("  ECHEC : zero accepte alors qu'il devrait etre refuse");
        } catch (IllegalArgumentException ex) {
            System.out.println("  OK rejete : " + ex.getMessage());
        }
        System.out.println();

        // --- TEST 2 : transfert avec devises differentes ---
        System.out.println("TEST 2 : transfert XOF -> EUR (doit echouer)");
        try {
            Money montantEuro = new Money(new BigDecimal("50"), "EUR");
            aminata.transfererVers(moussa, montantEuro);
            System.out.println("  ECHEC du test : transfert accepte malgre devises differentes");
        } catch (IllegalArgumentException ex) {
            System.out.println("  OK rejete : " + ex.getMessage());
        }
        System.out.println();

        // --- TEST 3 : debit superieur au solde ---
        System.out.println("TEST 3 : debit de 100 000 XOF sur compte de 50 000 XOF (doit echouer)");
        try {
            aminata.debiter(new Money(new BigDecimal("100000"), "XOF"));
            System.out.println("  ECHEC du test : debit accepte malgre solde insuffisant");
        } catch (IllegalStateException ex) {
            System.out.println("  OK rejete : " + ex.getMessage());
        }
        System.out.println();

        // --- TEST 4 : numero de telephone invalide ---
        System.out.println("TEST 4 : creation d'un PhoneNumber non senegalais (doit echouer)");
        try {
            new PhoneNumber("+33612345678");
            System.out.println("  ECHEC du test : numero etranger accepte");
        } catch (IllegalArgumentException ex) {
            System.out.println("  OK rejete : " + ex.getMessage());
        }
        System.out.println();

        // --- TEST 5 : operations VALIDES ---
        System.out.println("TEST 5 : transfert valide de 5 000 XOF (doit reussir)");
        try {
            aminata.transfererVers(moussa, new Money(new BigDecimal("5000"), "XOF"));
            System.out.println("  OK transfert effectue.");
            System.out.println("  Aminata : " + aminata.balance());
            System.out.println("  Moussa  : " + moussa.balance());
        } catch (RuntimeException ex) {
            System.out.println("  ECHEC inattendu : " + ex.getMessage());
        }
        System.out.println();

        // --- TEST 6 : credit valide ---
        System.out.println("TEST 6 : credit de 2 500 XOF sur le compte de Moussa (doit reussir)");
        try {
            moussa.crediter(new Money(new BigDecimal("2500"), "XOF"));
            System.out.println("  OK Moussa : " + moussa.balance());
        } catch (RuntimeException ex) {
            System.out.println("  ECHEC inattendu : " + ex.getMessage());
        }
        System.out.println();

        // --- TEST 7 : impossible de transferer a soi-meme ---
        System.out.println("TEST 7 : auto-transfert (doit echouer)");
        try {
            aminata.transfererVers(aminata, new Money(new BigDecimal("100"), "XOF"));
            System.out.println("  ECHEC du test : auto-transfert accepte");
        } catch (IllegalArgumentException ex) {
            System.out.println("  OK rejete : " + ex.getMessage());
        }
        System.out.println();

        System.out.println("=== Etat final ===");
        System.out.println("  " + aminata);
        System.out.println("  " + moussa);
    }
}
