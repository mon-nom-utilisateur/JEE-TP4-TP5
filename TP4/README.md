# Stock Manager – TP 4 JEE : Persistance JDBC

Suite du TP 3 : le mini-site produits passe d'une `Map` en mémoire à une base **MySQL** via **JDBC**,
et gagne une fonctionnalité de **vente transactionnelle**.

## Ce qui change par rapport au TP 3

| Élément | TP 3 | TP 4 |
|---|---|---|
| Accès aux données | classe `ProduitDAO` (Map) | interface `ProduitDao` + `ProduitDaoMemoire` + `ProduitDaoJdbc` |
| Connexions | aucune | `FabriqueConnexion` + `db.properties` |
| Liste des produits | recherche par nom | recherche + tri (`nom`, `prix`, `prix_desc`, `stock`) |
| Ventes | — | `VenteDao`, `VenteDaoJdbc`, `VenteServlet`, transaction |
| Erreurs | — | `DonneesException`, `ContrainteException`, page `erreur-bd.jsp` |

## Organisation du code

```
src/main/java/ma/eniad/app
├── model      Produit, ProduitValidator (inchangés), Vente (bonus)
├── dao        ProduitDao, ProduitDaoMemoire, ProduitDaoJdbc,
│              VenteDao, VenteDaoJdbc, FabriqueConnexion,
│              DonneesException, ContrainteException, StockInsuffisantException
├── web        LoginServlet, LogoutServlet, ThemeServlet (inchangés),
│              ProduitServlet, DashboardServlet, VenteServlet, Flash
├── filter     AuthFilter (+ /ventes)
└── listener   AppInitListener (attributs produitDao et venteDao)

src/main/resources
├── db.properties           identifiants (ignoré par Git)
├── db.properties.exemple   modèle à copier
└── schema.sql              script de création de la base

src/main/webapp
├── META-INF/context.xml    bonus : pool de connexions (commenté)
└── WEB-INF
    ├── web.xml             + <error-page> pour DonneesException
    └── views
        ├── erreur-bd.jsp
        ├── produits/list.jsp   + tri et formulaire « Vendre »
        └── ventes/list.jsp     bonus : historique des ventes
```

## Démarrage

Prérequis : JDK 17, Maven, Apache Tomcat 10.1, MySQL 8.

1. **Base de données** : exécuter `src/main/resources/schema.sql` en tant que root
   (MySQL Workbench, ou `mysql -u root -p < src/main/resources/schema.sql`).
2. **Identifiants** : vérifier `src/main/resources/db.properties`
   (si le fichier manque, copier `db.properties.exemple`).
3. Importer le projet dans Eclipse : *File > Import > Maven > Existing Maven Projects*, puis *Maven > Update Project*
   (le pilote `mysql-connector-j 9.1.0` est téléchargé par Maven).
4. *Run As > Run on Server* (Tomcat 10.1), puis ouvrir `http://localhost:8080/tp4-produits/`.

Compte de démonstration : `admin` / `password`

Pour revenir au stockage en mémoire, il suffit de changer **une ligne** dans `AppInitListener` :
`new ProduitDaoJdbc()` → `new ProduitDaoMemoire()`.

## Points importants

- **PreparedStatement** pour toute valeur et **try-with-resources** partout : connexions toujours fermées.
- **Tri sans injection** : le `ORDER BY` vient d'une liste blanche (`Map`) dans `ProduitDaoJdbc`, jamais de la saisie.
- **id généré** récupéré avec `Statement.RETURN_GENERATED_KEYS`.
- **Vente** : `SELECT … FOR UPDATE`, `UPDATE stock`, `INSERT vente` sur **une seule connexion**
  avec `setAutoCommit(false)`, `commit()` et `rollback()`.
- **Erreurs** : chaque `SQLException` devient une `DonneesException` ; la violation de clé étrangère
  (produit déjà vendu) devient une `ContrainteException` transformée en message flash ;
  les autres erreurs affichent `erreur-bd.jsp`.

## Bonus réalisés

- **Pool de connexions** : décommenter la `Resource` de `META-INF/context.xml` et copier le pilote
  dans `tomcat/lib`. `FabriqueConnexion` utilise alors automatiquement la `DataSource` `jdbc/boutique`.
- **Historique des ventes** : `GET /ventes` (menu « Ventes »), une seule requête avec jointure.

## Tests réalisés

| # | Test | Résultat attendu |
|---|---|---|
| 1 | Ajouter, modifier, supprimer puis redémarrer Tomcat | modifications conservées |
| 2 | Créer un produit | le n° affiché dans le message = `id` dans MySQL |
| 3 | Nom « Écouteurs » | accents corrects en base et à l'écran |
| 4 | Recherche `sou` ; tri prix croissant / décroissant | seul « Souris » ; ordre correct |
| 5 | `' OR '1'='1` et `/produits?tri=nom;DROP TABLE produit` | aucun résultat / tri par nom, table intacte |
| 6 | Vendre 2 « Laptop » | stock 5 → 3, une ligne dans `vente` |
| 7 | Vendre 10 « Laptop » | « Stock insuffisant », rien ne change |
| 8 | Supprimer un produit déjà vendu | message rouge clair, pas d'exception |
| 9 | Arrêter MySQL puis ouvrir `/produits` | page `erreur-bd.jsp` |

Réponses aux questions : [REPONSES.md](REPONSES.md).

## Auteur

NOM Prénom – GINF2, ENIAD Berkane
