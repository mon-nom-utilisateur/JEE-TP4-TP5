# TP 5 – Réponses aux questions

---

### Q1. Et si `ProduitServlet` faisait `new CatalogueService()` au lieu de `@EJB` ?

On obtiendrait un **simple objet Java**, inconnu du conteneur. Ce ne serait plus un EJB :

- **Pas d'injection** : les champs `@Inject ProduitDao` et `@Inject VenteDao` resteraient `null`.
  Le premier appel (`lister`, `trouver`…) provoquerait une **`NullPointerException`**.
- **Pas de transaction** : même avec des DAO créés à la main, chaque requête SQL serait validée
  seule. L'atomicité de `supprimer` et `enregistrer` serait perdue.
- **Pas de services du conteneur** : pas de pool d'instances, pas de gestion de la concurrence
  (une servlet est partagée par tous les utilisateurs), pas d'intercepteurs ni de sécurité,
  pas de traitement des exceptions (`@ApplicationException`, rollback).

Avec `@EJB`, le conteneur injecte un **proxy**. Chaque appel passe d'abord par le conteneur, qui
ouvre la transaction, choisit une instance du pool, appelle la méthode, puis valide ou annule.
**Règle : on ne fait jamais `new` sur un composant géré par le conteneur.**

---

### Q2. `VenteDaoJdbc.vendre` (TP 4) contre `VenteService.vendre` (TP 5)

| TP 4 – `VenteDaoJdbc.vendre` | TP 5 – `VenteService.vendre` |
|---|---|
| `setAutoCommit(false)`, `commit()`, `rollback()`, `finally setAutoCommit(true)` écrits à la main | **aucune ligne** de code transactionnel |
| SQL et règle métier mélangés dans un seul DAO | règle métier dans le service, SQL dans deux DAO |
| impossible de vendre plusieurs produits dans une même transaction | `PanierService.commander()` appelle `vendre()` plusieurs fois, dans une seule transaction |

**Où sont passés `commit` et `rollback` ?** Dans le **conteneur EJB**. Une méthode d'un
`@Stateless` est par défaut en `@TransactionAttribute(REQUIRED)`. Avant l'appel, le conteneur
démarre une transaction JTA, ou rejoint celle de l'appelant. Après l'appel :
- la méthode se termine normalement → **commit** ;
- elle lève une exception système (`RuntimeException` non annotée, comme `DonneesException`)
  ou une `@ApplicationException(rollback = true)` → **rollback**.

C'est la **transaction déclarative** : on *déclare* le comportement, on ne l'écrit pas.

**Pourquoi deux connexions sont-elles dans la même transaction ?** Parce qu'elles viennent d'une
**DataSource gérée par le serveur** avec `JtaManaged = true`. Quand un DAO appelle
`dataSource.getConnection()`, TomEE regarde si une transaction JTA est active sur le thread.
Si oui, la connexion est **enrôlée** dans cette transaction : le serveur fournit la même
connexion physique, ou la rattache à la transaction. Le `close()` du DAO ne valide rien : il rend
seulement la connexion. Le commit global a lieu à la sortie de `VenteService.vendre()`.

C'est pour cela que `DriverManager` ne convient plus : une connexion ouverte par `DriverManager`
est inconnue du gestionnaire de transactions. Elle resterait en auto-commit et chaque requête
serait validée immédiatement.

---

### Q3. Sans `@ApplicationException` sur `RegleMetierException`

**Vente impossible : quelle exception reçoit la servlet ?**
`RegleMetierException` (et donc `StockInsuffisantException`) devient une `RuntimeException`
ordinaire, c'est-à-dire une **exception système**. Le conteneur :
1. annule la transaction (rollback) ;
2. détruit l'instance de l'EJB et journalise l'erreur ;
3. **enveloppe** l'exception dans une **`jakarta.ejb.EJBException`** (la `StockInsuffisantException`
   n'est plus que sa `getCause()`). Si l'appelant était lui-même dans une transaction, comme
   `PanierService.commander()`, il recevrait une `EJBTransactionRolledbackException`, sous-classe d'`EJBException`.

La servlet ne reçoit donc **pas** une `StockInsuffisantException`. Son
`catch (RegleMetierException e)` n'attrape rien, et l'utilisateur voit la page d'erreur technique,
qui affiche le type `…EJBException`, au lieu du message « stock insuffisant ». Les données restent
cohérentes, mais le refus métier ressemble à une panne. Il faudrait fouiller `getCause()` pour
retrouver le vrai message.

**Et si `StockInsuffisantException` était une exception vérifiée (`extends Exception`) non annotée ?**
Une exception vérifiée est une **exception d'application** par défaut, avec **`rollback = false`**.
Le conteneur la transmet telle quelle, mais **n'annule pas la transaction**.

Pour un panier de plusieurs produits (1 « Souris » puis 50 « Clavier ») :
1. `vendre(Souris, 1)` réussit : stock de Souris − 1 et une ligne dans `vente` ;
2. `vendre(Clavier, 50)` lève l'exception vérifiée ;
3. `commander()` la propage, mais la transaction **est validée (commit)**.

Résultat : **commande à moitié passée**. La Souris est vendue alors que le client voit
« commande refusée », et son panier est conservé (il risque de la recommander). La base est
**incohérente**. Pour l'éviter, il faudrait appeler `sessionContext.setRollbackOnly()` à la main,
ou annoter l'exception `@ApplicationException(rollback = true)`, ce que fait ce TP.

**Conclusion** : une exception métier doit être une `@ApplicationException(rollback = true)`.
Elle arrive intacte au client (message clair) **et** elle annule tout le travail de la transaction.

---

### Q4. Pourquoi pas `@EJB PanierService` dans un champ de `PanierServlet` ?

Le conteneur web ne crée **qu'une seule instance** de chaque servlet, partagée par **tous** les
utilisateurs et tous les threads. Un champ `@EJB PanierService panier` serait injecté **une seule
fois**, au démarrage. Il désignerait donc **un seul** bean `@Stateful` pour tout le monde :

- Avec Chrome (utilisateur A) et Firefox (utilisateur B), ce que A ajoute **apparaît dans le panier
  de B**, et inversement : un seul panier pour tous.
- Quand A commande, la méthode `@Remove` **détruit** le bean. Tous les utilisateurs reçoivent
  ensuite une `NoSuchEJBException`, sans possibilité d'avoir un nouveau panier sans redémarrer.
- Les accès simultanés au même bean Stateful sont sérialisés par le conteneur (attente, voire
  `ConcurrentAccessTimeoutException`).

Un `@Stateful` est **lié à un client**. Le « client » doit donc être l'utilisateur, et non la
servlet. D'où la solution du TP : une **recherche JNDI** (`java:module/PanierService`) crée un
**nouveau** bean à chaque recherche. On la fait **une fois par utilisateur**, et on range la
référence dans **sa session HTTP**. Chrome et Firefox ont deux sessions, donc deux paniers
indépendants (test 9).

Un `@Stateless` (comme `CatalogueService`) peut, lui, être injecté dans un champ de servlet sans
problème. Il ne garde aucun état client, et chaque appel est confié à une instance libre du pool.
