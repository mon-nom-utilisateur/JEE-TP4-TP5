package ma.eniad.app.dao;

/**
 * Exception métier (vérifiée) : la quantité demandée dépasse le stock disponible.
 * Ce n'est pas une panne : le contrôleur doit la traiter et afficher un message.
 */
public class StockInsuffisantException extends Exception {

    private final int stockDisponible;

    public StockInsuffisantException(int stockDisponible, int quantiteDemandee) {
        super("Stock insuffisant : " + quantiteDemandee + " demandé(s), " + stockDisponible + " disponible(s).");
        this.stockDisponible = stockDisponible;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }
}
