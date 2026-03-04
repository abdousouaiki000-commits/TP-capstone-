# Application de Gestion et de Réservation de Salles

## 1. Présentation du projet

Cette application est un projet Java basé sur **JPA et Hibernate** permettant de gérer un système de **réservation de salles** dans une organisation (entreprise, université, centre de formation, etc.).

L’objectif principal est de permettre la gestion des salles, des utilisateurs, des équipements et des réservations tout en intégrant des fonctionnalités avancées telles que :

* recherche de salles disponibles
* recherche multi-critères
* pagination des résultats
* gestion de la concurrence avec optimistic locking
* génération de rapports de performance
* migration de base de données

Le projet démontre l'utilisation des technologies **Hibernate ORM, JPA, MySQL et Maven** dans une architecture organisée et professionnelle.

---

# 2. Technologies utilisées

* Java JDK 17+ (le projet fonctionne aussi avec Java 21 / 25)
* Hibernate ORM 5.6
* JPA (Java Persistence API)
* MySQL
* Maven
* IntelliJ IDEA
* JDBC
* Hibernate Validator

---

# 3. Architecture du projet

Le projet suit une architecture modulaire organisée par responsabilité.

``(voir le fichier docs)
Chaque package possède un rôle spécifique dans l’application.

---

# 4. Description des entités

## 4.1 Salle

Représente une salle pouvant être réservée.

Principales propriétés :

* id
* nom
* capacite
* batiment
* etage
* numero
* description
* version (optimistic locking)

Relations :

* ManyToMany avec Equipement
* OneToMany avec Reservation

---

## 4.2 Utilisateur

Représente une personne pouvant effectuer des réservations.

Principales propriétés :

* id
* nom
* prenom
* email
* telephone
* departement
* version

Relations :

* OneToMany avec Reservation

---

## 4.3 Equipement

Représente un équipement disponible dans une salle.

Exemples :

* projecteur
* tableau blanc
* système audio
* ordinateur
* écran interactif

Principales propriétés :

* id
* nom
* description
* reference
* version

Relations :

* ManyToMany avec Salle

---

## 4.4 Reservation

Représente la réservation d'une salle.

Principales propriétés :

* id
* dateDebut
* dateFin
* motif
* statut
* version

Relations :

* ManyToOne avec Salle
* ManyToOne avec Utilisateur

---

## 4.5 StatutReservation

Enumération représentant l'état d'une réservation.

Valeurs possibles :

* CONFIRMEE
* EN_ATTENTE
* ANNULEE

---

# 5. Fonctionnalités principales

## Initialisation automatique des données

La classe **DataInitializer** permet de générer automatiquement des données de test.

Elle crée :

* 10 équipements
* 20 utilisateurs
* 15 salles
* 100 réservations aléatoires

Cela facilite les tests de l'application.

---

## Recherche de salles disponibles

La méthode :

```
findAvailableRooms(LocalDateTime debut, LocalDateTime fin)
```

permet de trouver les salles disponibles sur une période donnée.

Elle exclut automatiquement les salles déjà réservées sur l'intervalle demandé.

---

## Recherche multi-critères

L'application permet de rechercher des salles selon plusieurs critères :

* capacité minimale
* capacité maximale
* bâtiment
* étage
* équipement spécifique

Cette recherche utilise des requêtes JPQL dynamiques.

---

## Pagination

Pour améliorer la performance lors de la récupération de nombreuses salles, l'application implémente un système de pagination.

Fonctions principales :

* getPaginatedRooms()
* countRooms()
* getTotalPages()

La classe **PaginationResult** facilite la gestion des pages.

---

## Optimistic Locking

Le projet utilise le mécanisme **Optimistic Locking** grâce à l'annotation :

```
@Version
```

Cela permet d'éviter les conflits lorsque plusieurs utilisateurs modifient la même réservation simultanément.

Un test multithread simule deux utilisateurs modifiant une réservation en même temps.

---

## Migration de base de données

La classe **DatabaseMigrationTool** permet d'exécuter un script SQL de migration.

Le script de migration ajoute :

* nouvelles colonnes
* index
* contraintes
* vue SQL
* procédure stockée

Cela permet de mettre à jour une base existante sans perdre les données.

---

## Rapport de performance

La classe **PerformanceReport** analyse les performances de plusieurs opérations :

* recherche de salles
* requêtes avec jointures
* pagination
* accès répétés avec cache

Elle génère un fichier texte contenant :

* temps d'exécution
* nombre de requêtes
* utilisation du cache
* recommandations d'optimisation

---

# 6. Configuration de la base de données

Créer la base de données MySQL :

```
CREATE DATABASE reservation_salles;
```

Configuration dans **persistence.xml** :

* driver JDBC
* URL de connexion
* utilisateur
* mot de passe
* dialecte Hibernate

Hibernate est configuré avec :

```
hibernate.hbm2ddl.auto = update
```

ce qui permet de créer automatiquement les tables.

---

# 7. Exécution du projet

L'application se lance via la classe principale :

```
App.java
```

Un menu interactif apparaît dans la console :

```
1 Initialiser les données
2 Exécuter les scénarios de test
3 Exécuter la migration SQL
4 Générer un rapport de performance
5 Quitter
```

---

# 8. Étapes de test recommandées

Pour tester complètement l'application :

1. lancer l'application
2. choisir l'option 1 pour initialiser les données
3. choisir l'option 2 pour exécuter les scénarios de test
4. choisir l'option 4 pour générer un rapport de performance

---

# 9. Résultats attendus

Après l'exécution :

La base de données contient :

* utilisateurs
* salles
* équipements
* réservations

Les fonctionnalités suivantes sont vérifiées :

* disponibilité des salles
* filtrage avancé
* gestion de la concurrence
* pagination
* analyse des performances

---

# 10. Conclusion

Ce projet démontre l'utilisation avancée de **Hibernate et JPA** dans une application Java orientée base de données.

Les concepts suivants sont mis en œuvre :

* mapping objet-relationnel
* relations entre entités
* requêtes JPQL
* transactions
* gestion de concurrence
* optimisation des performances

Il constitue un exemple complet d'application de gestion de réservations utilisant les bonnes pratiques de développement avec Hibernate.
