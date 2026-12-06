---
title: "UniFind — Plateforme universitaire d'objets perdus et trouvés"
subtitle: "Rapport de mini-projet — Architecture orientée services (SOA)"
---

# 1. Introduction
Ce rapport présente **UniFind**, une application web réalisée dans le cadre du mini-projet SOA (3e année, génie logiciel). Elle met en œuvre les trois travaux pratiques du module : XML/XSD/XPath (TP1), service web SOAP avec JAX-WS et JAXB (TP2) et API REST avec JAX-RS/Jersey sur Tomcat (TP3), reliés par une base MySQL et une interface web.

# 2. Problématique
Sur un campus, les objets perdus sont déclarés de manière dispersée (affichage, bouche-à-oreille). Il manque (a) un registre unique et consultable, (b) un moyen de rapprocher automatiquement une déclaration de perte et une déclaration de découverte. **Question : comment concevoir une application distribuée, interopérable et simple qui centralise ces annonces et suggère des correspondances ?**

# 3. Présentation de UniFind
Un étudiant crée une annonce LOST (ex. « Portefeuille noir, bibliothèque, 28/11 »). Un autre crée une annonce FOUND similaire. UniFind compare les deux et renvoie un score de similarité (0-100 %), un niveau (HIGH/MEDIUM/LOW) et les raisons du rapprochement.

# 4. Objectifs
- Valider et interroger des données XML (XSD, XPath, JAXP).
- Publier et consommer un service SOAP (WSDL, JAXB, gestion des erreurs).
- Exposer une API REST complète (CRUD, filtres, codes HTTP, erreurs JSON).
- Persister dans MySQL via une couche DAO.
- Fournir une interface professionnelle en français, reliée au vrai backend.

# 5. Analyse des besoins
**Fonctionnels** : créer/consulter/modifier/supprimer une annonce ; filtrer et rechercher ; changer le statut (OPEN, MATCHED, RESOLVED) ; trouver des correspondances ; valider/interroger le XML ; tableau de bord statistique.
**Non fonctionnels** : séparation en couches, validation des entrées, absence d'injection SQL, pas de trace de pile côté client, indisponibilité du SOAP gérée proprement, aucun secret dans le code, interface responsive.
**Hors périmètre** : authentification, rôles, notifications, images.

# 6. Architecture générale
```mermaid
flowchart LR
  B[Navigateur] -- JSON --> R[REST Jersey]
  R --> S[Services] --> D[DAO JDBC] --> M[(MySQL)]
  S --> C[Client SOAP] -- SOAP/XML --> W[MatchingService :8081]
  R --> X[XML : XSD + XPath]
```
Le REST et le frontend forment un WAR sur Tomcat 10.1 ; le service SOAP est un processus Java séparé (port 8081). Détails : `docs/architecture.md`.

# 7. Modélisation des données
```mermaid
erDiagram
  REPORTS {
    BIGINT id PK
    ENUM type "LOST | FOUND"
    VARCHAR title
    VARCHAR category
    VARCHAR description
    VARCHAR location
    DATE incident_date
    VARCHAR reporter_name
    VARCHAR contact_email
    VARCHAR contact_phone "nullable"
    ENUM status "OPEN | MATCHED | RESOLVED"
    DATETIME created_at
    DATETIME updated_at
  }
```
Une seule table suffit : le « déclarant » est un attribut de l'annonce (pas de comptes utilisateurs). Index sur `type`, `status`, `category`, `incident_date`. Scripts : `database/schema.sql`, `database/seed.sql` (15 annonces fictives dont plusieurs paires correspondantes).

# 8. XML, XSD et XPath
- `reports.xml` : annonces ; `reports.xsd` : énumérations (type, statut, catégorie), longueurs minimales/maximales, motif d'e-mail et de téléphone, `xs:date`, `xs:unique` sur `@id`.
- `XmlValidator` utilise `SchemaFactory`, `Schema`, `Validator` et un `ErrorHandler` qui collecte toutes les erreurs (ligne, colonne, message).
- `XPathEngine` utilise `XPathFactory` et `XPathExpression`. Les requêtes prédéfinies : LOST, FOUND, bibliothèque, OPEN, par catégorie, par lieu, `count`. Les paramètres passent par un `XPathVariableResolver` (`$param`) : aucune concaténation, donc pas d'injection XPath.
- Le document peut aussi être **généré depuis MySQL** (DOM) puis validé : l'XSD contrôle ainsi des données réelles.
- Sécurité XML : traitement sécurisé activé, DOCTYPE interdit (protection XXE).
- Démonstrable dans le menu **Outils XML**.

# 9. Service SOAP et JAXB
- Interface `MatchingService` (`@WebService`, `@WebMethod`, `@WebParam`, `@WebResult`) ; implémentation `MatchingServiceImpl` ; publication par `Endpoint.publish("http://localhost:8081/ws/matching", …)` dans `SoapServer`.
- Objets JAXB : `ReportMatchInput` (entrée), `MatchResult` et `MatchLevel` (sortie), `MatchFault` (détail d'erreur).
- Erreur métier : `InvalidMatchRequestException` annotée `@WebFault` → *SOAP Fault* (ex. deux annonces LOST).
- Client : `MatchingClient` crée le proxy JAX-WS depuis le WSDL (`Service.create` + `getPort`) avec délais d'attente. Si le service est arrêté : `SoapUnavailableException` → HTTP 503 → message clair dans l'interface.
- Le calcul n'est jamais dupliqué dans le REST ni dans le frontend.

# 10. API REST et CRUD
Ressources `ReportResource`, `SystemResource`, `XmlResource` (annotations `@Path`, `@GET`, `@POST`, `@PUT`, `@DELETE`, `@PATCH`, `@Produces`, `@Consumes`, `@PathParam`, `@QueryParam`). Codes : 200, 201 (avec en-tête `Location`), 204, 400, 404, 500, et 503 pour SOAP indisponible. `GlobalExceptionMapper` produit toujours le même JSON d'erreur et ne divulgue pas de trace de pile. Les identifiants non numériques donnent 400. Une collection Postman accompagne le projet.

# 11. Persistance MySQL
**JDBC + `PreparedStatement`** a été préféré à JPA/Hibernate : modèle à une table, délai de 3 jours, SQL explicite facile à expliquer. Toutes les valeurs utilisateur sont liées par `?` ; les jokers `%`/`_` des recherches sont échappés. L'interface `ReportDao` isole la base du reste (implémentation `ReportDaoImpl`). Configuration par variables d'environnement (`UNIFIND_DB_*`), sans mot de passe dans le code.

# 12. Interface graphique
HTML/CSS/JavaScript natifs, style « tableau de bord » (marine/turquoise), responsive. Pages : tableau de bord (statistiques issues de la base), parcours avec filtres, formulaire (validation côté client et serveur), détails (modifier, supprimer avec confirmation, changer le statut), correspondances, outils XML, à propos. États de chargement, vides et d'erreur ; notifications (toasts). Tout texte utilisateur est échappé avant affichage (anti-XSS).

*Captures d'écran à insérer : voir la liste en fin de rapport.*

# 13. Algorithme de Smart Matching
Score = 40·catégorie + 25·lieu + 15·date + 20·description (chaque critère dans [0,1]).

| Critère | Calcul |
|---|---|
| Catégorie (40) | 1 si égales après normalisation, sinon 0 |
| Lieu (25) | 1 si textes égaux ; sinon coefficient de recouvrement des mots-clés |
| Date (15) | décroissance linéaire sur 14 jours (même jour = 1) |
| Description (20) | coefficient de Dice sur les mots-clés du titre + description |

Normalisation : minuscules, suppression des accents et de la ponctuation, mots vides (français/anglais) ignorés, pluriel simple retiré. Niveaux : 75-100 HIGH, 50-74 MEDIUM, 0-49 LOW. Algorithme déterministe, sans IA externe. Les annonces comparées doivent être une LOST (1er paramètre) et une FOUND (2e) ; sinon rejet.

# 14. Tests et résultats
> **Transparence.** L'environnement où le code a été écrit n'avait ni Maven Central, ni MySQL, ni Tomcat. Les résultats ci-dessous sont donc partiels et clairement séparés.

**Exécuté :** 34 tests JUnit 5 compilés avec `javac` (Java 17 en cible) et lancés avec la console JUnit : **34 réussis, 0 échec**. Ils couvrent : moteur de correspondance (même catégorie/lieu, descriptions proches, catégories différentes, grands écarts de dates, types invalides, seuils HIGH/MEDIUM/LOW, déterminisme), validation XSD (fichier valide, catégorie inconnue, e-mail/type invalides, élément manquant, XML mal formé), requêtes XPath (comptes attendus, scalaires, expression invalide, paramètre malveillant, DOCTYPE refusé), export XML depuis des objets, et couche service avec un DAO en mémoire (validation, 404, statuts, statistiques). *Limite : les annotations Jakarta (JAXB/JAX-WS/JAX-RS) étaient remplacées par des doublures minimales pour compiler ; les bibliothèques réelles n'ont pas été exécutées.*

**Non exécuté (à faire sur votre machine) :** `mvn clean package` complet ; exécution de `schema.sql`/`seed.sql` sur MySQL 8 ; publication réelle du service SOAP et lecture du WSDL ; appels SOAP via SoapUI ; déploiement sur Tomcat 10.1 ; collection Postman ; essai de l'interface dans un navigateur. Les résultats attendus sont décrits dans le README ; **ne rien déclarer comme réussi avant de l'avoir lancé.**

| Vérification | Statut |
|---|---|
| Tests unitaires (moteur, XML, service) | exécutés : 34/34 |
| Compilation de tout le code (avec doublures d'API) | exécutée |
| Syntaxe JavaScript (`node --check`) | exécutée |
| Maven, MySQL, SOAP réseau, Tomcat, Postman, SoapUI, navigateur | **à exécuter par vous** |

# 15. Choix techniques et justifications
- Jersey 3 + Tomcat 10.1 : espace de noms `jakarta.*` cohérent (pas de `javax.*`).
- JAX-WS RI (`jaxws-rt`) : fournit `Endpoint.publish` et le client.
- Proxy dynamique plutôt que `wsimport` : même principe, moins de complexité de build ; commande `wsimport` documentée.
- JSON-B (Yasson) : fourni avec Jersey, évite une dépendance supplémentaire.
- Frontend vanilla : léger et explicable ; pas de framework.
- Un WAR unique contient aussi les classes SOAP (client + interface partagée) ; le serveur SOAP s'exécute à part via `exec:java`.

# 16. Services web et applications distribuées
Un service web est une application distribuée accessible par des standards (HTTP, XML). Comme RMI et CORBA, il repose sur un contrat, un proxy côté client et un squelette côté serveur ; contrairement à eux il est indépendant du langage et traverse facilement les pare-feu. UniFind illustre le client/serveur à deux niveaux : navigateur → REST, puis REST → SOAP. Les contraintes distribuées sont visibles : indisponibilité (503), délais d'attente, sérialisation (JAXB/JSON).

# 17. Limitations
- Aucune authentification ; n'importe qui peut modifier une annonce.
- Algorithme lexical : pas de synonymes (« casque » ≠ « écouteurs »), pas de photos.
- Connexions JDBC sans pool ; un appel SOAP par candidat (acceptable pour quelques dizaines d'annonces).
- Une date « trouvé » antérieure à la date « perdu » n'est pas pénalisée.
- Un seul fichier `reports.xml` de démonstration, non modifiable depuis l'interface.
- Tests d'intégration REST/SOAP/MySQL non automatisés (Postman/SoapUI manuels).

# 18. Conclusion
UniFind relie XML/XSD/XPath, SOAP, REST et MySQL dans une architecture en couches où chaque technologie a un rôle réel. Les pistes d'évolution : authentification, notifications par e-mail, pool de connexions, similarité sémantique, tests d'intégration automatisés.

---

## Annexe — Captures d'écran à réaliser (depuis votre application en marche)

Insérer ici vos propres captures ; ne pas utiliser d'images fictives.

- [ ] **Fig. 1** — Tableau de bord (statistiques + annonces récentes) `[CAPTURE À INSÉRER]`
- [ ] **Fig. 2** — Parcours des annonces avec filtres `[CAPTURE À INSÉRER]`
- [ ] **Fig. 3** — Formulaire de déclaration avec erreur de validation `[CAPTURE À INSÉRER]`
- [ ] **Fig. 4** — Détail d'une annonce `[CAPTURE À INSÉRER]`
- [ ] **Fig. 5** — Boîte de confirmation de suppression `[CAPTURE À INSÉRER]`
- [ ] **Fig. 6** — Page Correspondances avec pourcentage et raisons `[CAPTURE À INSÉRER]`
- [ ] **Fig. 7** — Message « Service SOAP indisponible » (service arrêté) `[CAPTURE À INSÉRER]`
- [ ] **Fig. 8** — Outils XML : validation réussie `[CAPTURE À INSÉRER]`
- [ ] **Fig. 9** — Outils XML : validation avec erreurs (XML modifié volontairement) `[CAPTURE À INSÉRER]`
- [ ] **Fig. 10** — Outils XML : résultat XPath `[CAPTURE À INSÉRER]`
- [ ] **Fig. 11** — WSDL dans le navigateur (`?wsdl`) `[CAPTURE À INSÉRER]`
- [ ] **Fig. 12** — SoapUI : requête/réponse `compareReports` `[CAPTURE À INSÉRER]`
- [ ] **Fig. 13** — SoapUI : SOAP Fault (deux annonces LOST) `[CAPTURE À INSÉRER]`
- [ ] **Fig. 14** — Postman : exécution de la collection `[CAPTURE À INSÉRER]`
- [ ] **Fig. 15** — Console `mvn clean package` (BUILD SUCCESS et tests) `[CAPTURE À INSÉRER]`
- [ ] **Fig. 16** — Tables MySQL (`SELECT * FROM reports`) `[CAPTURE À INSÉRER]`
- [ ] **Fig. 17** — Vue mobile de l'interface `[CAPTURE À INSÉRER]`

## Annexe — Conversion en PDF
```powershell
# avec Pandoc + moteur LaTeX (ou wkhtmltopdf) installés
pandoc docs\rapport.md -o docs\rapport.pdf --toc -V lang=fr
```
Les diagrammes Mermaid s'affichent dans GitHub/VS Code ; pour le PDF, exportez-les en image (Mermaid Live Editor) ou imprimez la prévisualisation Markdown en PDF depuis VS Code.
