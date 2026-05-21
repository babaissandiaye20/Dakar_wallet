import java.util.Objects;

/**
 * Entity : un produit du catalogue.
 * Identite = SKU (unique). Le stock est prive et ne change
 * qu'a travers les methodes metier recevoirStock / retirerStock.
 * Invariant : stockQuantity >= 0 (jamais negatif).
 */
public final class Product {

    private final Sku sku;
    private final String name;
    private final String description;
    private final Money unitPrice;
    private int stockQuantity;

    public Product(Sku sku, String name, String description, Money unitPrice, int stockInitial) {
        this.sku         = Objects.requireNonNull(sku, "SKU obligatoire");
        Objects.requireNonNull(name, "nom obligatoire");
        if (name.isBlank()) throw new IllegalArgumentException("Le nom ne peut pas etre vide");
        this.name        = name;
        this.description = Objects.requireNonNull(description, "description obligatoire");
        this.unitPrice   = Objects.requireNonNull(unitPrice, "prix obligatoire");
        if (stockInitial < 0) throw new IllegalArgumentException("Stock initial ne peut pas etre negatif");
        this.stockQuantity = stockInitial;
    }

    /** Reception d'un conteneur : on ajoute du stock. */
    public void recevoirStock(int quantite) {
        if (quantite <= 0) throw new IllegalArgumentException("La quantite a recevoir doit etre positive");
        this.stockQuantity += quantite;
    }

    /** Vente ou perte : on retire du stock. Invariant : jamais sous zero. */
    public void retirerStock(int quantite) {
        if (quantite <= 0) throw new IllegalArgumentException("La quantite a retirer doit etre positive");
        if (quantite > this.stockQuantity) {
            throw new IllegalStateException(
                "Stock insuffisant : disponible=" + stockQuantity + ", demande=" + quantite);
        }
        this.stockQuantity -= quantite;
    }

    /** Vrai si le stock est sous le seuil critique. */
    public boolean estEnAlerte(int seuil) {
        return this.stockQuantity < seuil;
    }

    public Sku sku()            { return sku; }
    public String name()        { return name; }
    public String description() { return description; }
    public Money unitPrice()    { return unitPrice; }
    public int stockQuantity()  { return stockQuantity; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product p)) return false;
        return sku.equals(p.sku);
    }

    @Override
    public int hashCode() { return sku.hashCode(); }

    @Override
    public String toString() {
        return "Product[" + sku + " stock=" + stockQuantity + " prix=" + unitPrice + "]";
    }
}
