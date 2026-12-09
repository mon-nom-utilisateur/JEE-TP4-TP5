# Stock Manager – TP 5 JEE : Couche métier avec EJB

Suite du TP 4. Une **couche service en EJB** s'insère entre les servlets et les DAO :
le conteneur gère les **transactions**, l'**injection** et le **cycle de vie** des objets.
L'application tourne maintenant sur **TomEE** (Tomcat + conteneur EJB).

## Architecture

```
Servlets (HTTP)      ProduitServlet      VenteServlet       PanierServlet
                          │ @EJB              │ @EJB              │ JNDI java:module/PanierService
                          ▼                   ▼                   ▼  (un panier par session HTTP)
EJB (métier + tx)   CatalogueService    VenteService  ◄──@EJB── PanierService   AuditService
                     @Stateless          @Stateless              @Stateful       @Stateless (REQUIRES_NEW)
                          │ @Inject           │ @Inject
                          ▼                   ▼
CDI (SQL)           ProduitDaoJdbc      VenteDaoJdbc        AuditDao     (@ApplicationScoped)
                          └──── @Resource(name = "jdbc/boutique") : DataSource JTA de TomEE ────┘
                                                   ▼
                                                 MySQL
```

## Ce qui change par rapport au TP 4

| Élément | TP 4 | TP 5 |
|---|---|---|
| Serveur | Tomcat 10.1 | **TomEE 10.3** (Web Profile) |
| Dépendances | Servlet + JSTL + pilote MySQL | `jakarta.jakartaee-web-api 10.0.0` + pilote, tous deux `provided` |
| Connexions | `FabriqueConnexion` + `db.properties` | DataSource `jdbc/boutique` dans `WEB-INF/resources.xml` |
| Création des objets | `AppInitListener` | le conteneur (`@Inject`, `@EJB`, `@Resource`) |
| DAO | classes simples | beans CDI `@ApplicationScoped` |
| Vente | `commit` / `rollback` écrits à la main | `VenteService` : transaction **déclarative** |
| Règles métier | dans le DAO / la servlet | `CatalogueService`, `VenteService`, `RegleMetierException` |
| Panier | — | `PanierService` `@Stateful`, `PanierServlet`, `panier.jsp` |

Supprimés : `FabriqueConnexion`, `db.properties`, `ProduitDaoMemoire`, `AppInitListener`,
`ContrainteException` (la règle « déjà vendu » est vérifiée avant par le service), `META-INF/context.xml`.

## Installation

### 1. TomEE
1. Télécharger **apache-tomee-10.3.0-webprofile.zip** sur tomee.apache.org et le décompresser dans `C:\apache-tomee-10`.
2. Copier **mysql-connector-j-9.1.0.jar** dans `C:\apache-tomee-10\lib`.
   (On le trouve dans `C:\Users\<vous>\.m2\repository\com\mysql\mysql-connector-j\9.1.0\` après le TP 4.)

### 2. Eclipse
1. **Window > Preferences > Server > Runtime Environments > Add… > Apache Tomcat v10.1**,
   nom « TomEE 10 », dossier `C:\apache-tomee-10`, JRE 17 ou plus.
2. Onglet **Servers** : clic droit > **New > Server** > Apache Tomcat v10.1 > runtime « TomEE 10 ».
3. Importer le projet : **File > Import > Maven > Existing Maven Projects** > dossier `tp5-produits`.
4. Clic droit sur le projet > **Maven > Update Project…** (cocher *Force Update*).
5. Clic droit sur le projet > **Properties > Targeted Runtimes** : cocher « TomEE 10 ».

### 3. Base de données
- Si la base du TP 4 existe déjà : exécuter seulement `sql/tp5-audit.sql` (bonus audit).
- Sinon (ou pour repartir de zéro) : exécuter `sql/schema.sql` en root.

### 4. Lancement
Clic droit sur le projet > **Run As > Run on Server** > TomEE 10, puis
`http://localhost:8080/tp5-produits/` (compte `admin` / `password`).

Dans la console, on doit voir les EJB déployés, par exemple :
`Jndi(name=java:module/PanierService)`, `Jndi(name=java:module/CatalogueService)`…

## Organisation du code

```
src/main/java/ma/eniad/app
├── model      Produit, ProduitValidator, Vente, LignePanier
├── dao        ProduitDao, ProduitDaoJdbc, VenteDao, VenteDaoJdbc, AuditDao, DonneesException
├── service    CatalogueService, VenteService, PanierService, AuditService,
│              RegleMetierException, StockInsuffisantException
├── web        ProduitServlet, VenteServlet, PanierServlet, DashboardServlet,
│              LoginServlet, LogoutServlet, ThemeServlet, Flash
└── filter     AuthFilter (+ /panier)

src/main/webapp/WEB-INF
├── resources.xml   DataSource jdbc/boutique (JtaManaged = true)
├── beans.xml       CDI
├── web.xml         + <error-page> pour EJBException
└── views           panier.jsp, layout/messages.jsp (nouveaux), produits/list.jsp (« Au panier »)
sql/                schema.sql (complet), tp5-audit.sql (ajout de la table audit)
```

## Bonus réalisés
- **Audit** : `AuditService.journaliser()` en `REQUIRES_NEW` enregistre chaque commande, validée
  ou refusée. Vérification : `SELECT * FROM audit;` après une commande refusée.
- **Expiration** : `@StatefulTimeout(20 minutes)` sur `PanierService` ; un panier expiré est
  détecté (`NoSuchEJBException`) et remplacé par un panier vide avec un message.

## Tests

| # | Test | Résultat attendu |
|---|---|---|
| 1 | Démarrage sur TomEE | les produits du TP 4 s'affichent |
| 2 | Créer, modifier, supprimer un produit jamais vendu | OK |
| 3 | Supprimer un produit déjà vendu | message rouge, rien n'est supprimé |
| 4 | Vente directe de 2 « Laptop » | stock − 2, une ligne dans `vente` |
| 5 | Vente directe > stock | « Stock insuffisant », rien ne change |
| 6 | Panier : 2 « Souris » + 1 « Clavier » | lignes et total corrects (1 549,00 MAD) |
| 7 | Commander ce panier | stocks diminués, 2 lignes dans `vente`, panier vidé |
| 8 | Panier : 1 « Souris » + 50 « Clavier », commander | refus, aucun stock modifié, panier conservé |
| 9 | Chrome et Firefox connectés en même temps | deux paniers indépendants |

Réponses aux questions : [REPONSES.md](REPONSES.md).

## Auteur

NOM Prénom – GINF2, ENIAD Berkane
