# TP 4 – Réponses aux questions

---

### Q1. Classes modifiées et classes restées identiques depuis le TP 3

> Remarque : tout le code a été déplacé dans le package `ma.eniad.app` demandé par l'énoncé.
> Ce renommage mis à part, voici ce qui a réellement changé.

| Couche | Identiques | Modifiées | Nouvelles |
|---|---|---|---|
| Modèle | `Produit`, `ProduitValidator` | — (`ProduitDAO` devient `ProduitDaoMemoire`) | `Vente` (bonus) |
| DAO | — | — | `ProduitDao`, `ProduitDaoJdbc`, `VenteDao`, `VenteDaoJdbc`, `FabriqueConnexion`, 3 exceptions |
| Contrôleur | `LoginServlet`, `LogoutServlet`, `ThemeServlet` | `ProduitServlet` (type `ProduitDao`, `creer`/`modifier`, `ContrainteException`), `DashboardServlet` (statistiques calculées à partir de `trouverTous()`) | `VenteServlet` |
| Filtre / listener | — | `AuthFilter` (une URL ajoutée), `AppInitListener` (création des DAO) | — |
| Vue | `login.jsp`, `form.jsp` | `list.jsp` (tri + « Vendre »), `haut.jsp` (lien menu) | `erreur-bd.jsp`, `ventes/list.jsp` |

**Ce que cela montre :**
- Grâce au **MVC**, passer de la mémoire à MySQL n'a touché que le **modèle**. Les JSP, le filtre et la
  logique HTTP (PRG, validation, messages flash) n'ont pas changé.
- Grâce à **l'interface `ProduitDao`**, le contrôleur ne sait pas *où* sont stockés les produits.
  Changer d'implémentation se fait en **une seule ligne** dans `AppInitListener`
  (`new ProduitDaoMemoire()` ↔ `new ProduitDaoJdbc()`). Les autres modifications de `ProduitServlet`
  viennent du nouveau contrat (`Optional`, `creer`/`modifier`), pas de MySQL.
- On peut garder `ProduitDaoMemoire` pour tester sans base de données.

---

### Q2. Pourquoi pas `ORDER BY ?` ? Comment éviter l'injection par `tri` ? Test `' OR '1'='1`

**Pourquoi pas `ORDER BY ?`** : un paramètre `?` remplace une **valeur** (un littéral), jamais un
**identifiant** (nom de colonne, de table, mot-clé `DESC`). MySQL recevrait l'équivalent de
`ORDER BY 'prix'` : on trie sur une chaîne constante, identique pour toutes les lignes, donc
**aucun tri**. Pire, `prix DESC` ne peut pas du tout s'écrire avec un `?`.

**Protection** : on est obligé de concaténer le `ORDER BY`, mais **jamais avec la saisie de l'utilisateur**.
`ProduitDaoJdbc` utilise une **liste blanche** :

```java
private static final Map<String, String> ORDRES = Map.of(
        "nom", "nom, id",  "prix", "prix, id",
        "prix_desc", "prix DESC, id",  "stock", "stock, id");

String ordre = ORDRES.getOrDefault(tri, ORDRES.get("nom"));   // jamais "tri" lui-même
```

La chaîne ajoutée à la requête vient toujours de cette `Map`, écrite par le développeur.
`/produits?tri=nom;DROP TABLE produit` n'est pas une clé connue : on obtient le tri par nom,
et la table n'est pas touchée.

**Test `' OR '1'='1`** dans la recherche : **aucun produit ne s'affiche**.
Le mot-clé est passé par `ps.setString(1, "%' OR '1'='1%")`. Le pilote l'envoie comme une **valeur** :
MySQL cherche les produits dont le **nom contient** le texte `' OR '1'='1`. Aucun nom ne le contient,
donc la liste est vide. Les apostrophes ne peuvent pas « fermer » la chaîne SQL, car la requête est
compilée avant que la valeur soit fournie.
(Si on avait concaténé, `WHERE nom LIKE '%' OR '1'='1%'` aurait renvoyé **tous** les produits.)

En plus, les caractères `%` et `_` sont échappés : chercher `%` trouve les noms qui contiennent
vraiment `%`, au lieu de tout renvoyer.

---

### Q3. Faute dans le nom de la table (`ventes`) puis vente

L'`UPDATE` du stock réussit, puis l'`INSERT INTO ventes` échoue (*Table 'boutique.ventes' doesn't exist*).

**(a) Avec la transaction** (`setAutoCommit(false)`) : l'exception arrive dans le `catch`, qui appelle
`rollback()`. L'`UPDATE` déjà exécuté est **annulé** : **le stock ne change pas**, et aucune vente n'est enregistrée.
L'utilisateur voit la page d'erreur. La base reste **cohérente**.

**(b) Sans `setAutoCommit(false)`** : la connexion est en mode auto-commit, chaque requête est
validée **dès qu'elle s'exécute**. L'`UPDATE` est donc **définitif** avant l'échec de l'`INSERT` :
**le stock a diminué alors qu'aucune vente n'existe**. Le `rollback()` ne peut rien annuler (avec
Connector/J, il lève même une erreur *Can't call rollback when autocommit=true*).
Des produits « disparaissent » du stock sans trace : la base est **incohérente**.

Vérification faite : Souris, stock 20 → **20** avec transaction, 20 → **19** sans transaction.

**Conclusion** : dès qu'une opération métier fait **plusieurs écritures** qui n'ont de sens qu'ensemble,
il faut une **transaction** sur **une seule connexion** : `setAutoCommit(false)`, puis `commit()` si
tout réussit et `rollback()` à la moindre erreur. C'est le principe **tout ou rien** (atomicité, le « A » d'ACID).
On remet aussi `setAutoCommit(true)` dans un `finally`, pour rendre une connexion propre au pool.

---

### Q4. Pourquoi recopier le prix unitaire dans `vente` ?

Parce que le **prix d'un produit change** (promotion, hausse, correction), alors qu'une vente passée
est un **fait historique** qui ne doit plus bouger.

- Si on relisait `produit.prix` à l'affichage, une hausse du Laptop de 9 500 à 10 000 MAD
  **modifierait rétroactivement** toutes les anciennes ventes : historique, chiffre d'affaires et
  factures deviendraient faux.
- En recopiant le prix **au moment de la vente**, on fige ce que le client a réellement payé.
  C'est la même chose sur un ticket de caisse ou une facture, qui ne doivent jamais changer.

Ce n'est donc pas une redondance inutile : `produit.prix` est le **prix actuel**,
`vente.prix_unitaire` est le **prix payé à une date donnée**. Ce sont deux informations différentes.
