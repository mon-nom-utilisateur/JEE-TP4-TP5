package ma.eniad.app.service;

/** TP 5 : devient une RegleMetierException (non vérifiée, rollback = true par héritage). */
public class StockInsuffisantException extends RegleMetierException {

    private static final long serialVersionUID = 1L;

    private final int stockDisponible;

    public StockInsuffisantException(String nomProduit, int stockDisponible, int quantiteDemandee) {
        super("Stock insuffisant pour « " + nomProduit + " » : " + quantiteDemandee
                + " demandé(s), " + stockDisponible + " disponible(s). Rien n'a été modifié.");
        this.stockDisponible = stockDisponible;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }
}
