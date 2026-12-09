-- TP 5 (bonus) : à exécuter SEULEMENT si la base du TP 4 existe déjà
-- (ajoute la table audit sans effacer vos produits ni vos ventes)
USE boutique;
CREATE TABLE IF NOT EXISTS audit (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    message     VARCHAR(255) NOT NULL,
    date_action TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE = InnoDB;
