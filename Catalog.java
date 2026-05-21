import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Catalogue des produits (Aggregate Root du module Inventory).
 * Regle : un SKU ne peut etre enregistre qu'une seule fois.
 * Acces aux produits uniquement via les methodes metier du catalogue.
 */
public final class Catalog {

    private final Map<Sku, Product> products = new LinkedHashMap<>();

    /** Ajoute un produit. Refuse les doublons de SKU. */
    public void ajouterProduit(Product product) {
        Objects.requireNonNull(product, "Le produit est obligatoire");
        if (products.containsKey(product.sku())) {
            throw new IllegalStateException("Produit deja present : " + product.sku());
        }
        products.put(product.sku(), product);
    }

    /** Retourne tous les produits dont le stock est sous le seuil critique. */
    public List<Product> produitsEnAlerte(int seuil) {
        if (seuil < 0) throw new IllegalArgumentException("Le seuil doit etre positif");
        List<Product> alertes = new ArrayList<>();
        for (Product p : products.values()) {
            if (p.estEnAlerte(seuil)) alertes.add(p);
        }
        return alertes;
    }

    /** Recherche un produit par son SKU. */
    public Optional<Product> rechercherParSku(Sku sku) {
        Objects.requireNonNull(sku, "Le SKU est obligatoire");
        return Optional.ofNullable(products.get(sku));
    }

    public int nombreDeProduits() { return products.size(); }
}
