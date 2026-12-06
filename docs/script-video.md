# Script vidéo — UniFind (≈ 4 min 30)

**Préparation** : MySQL démarré, base initialisée avec `seed.sql`, service SOAP lancé, Tomcat lancé, navigateur sur `http://localhost:8080/unifind/`, onglet WSDL et Postman ouverts. Enregistrer en 1080p.

| Plan | Durée | Image à l'écran | Texte à dire |
|---|---|---|---|
| 1 | 0:00-0:25 | Page d'accueil (tableau de bord) | « Bonjour, je présente UniFind, une plateforme d'objets perdus et trouvés pour l'université. Le problème : quand on perd un objet sur le campus, il n'existe pas de lieu centralisé pour le déclarer ni pour le retrouver. » |
| 2 | 0:25-1:05 | Diagramme Mermaid (`docs/architecture.md`) | « Solution : une application orientée services. Le navigateur appelle une API REST sur Tomcat. Elle utilise MySQL via une couche DAO. Pour comparer les annonces, elle appelle un service SOAP distinct sur le port 8081, avec un client JAX-WS. Les échanges SOAP utilisent des objets JAXB. » |
| 3 | 1:05-1:45 | Outils XML : validation fichier puis export base | « Premier volet, XML : `reports.xml` est validé contre `reports.xsd` avec JAXP. Voici la validation réussie. Je peux aussi valider un XML généré depuis MySQL. » Lancer une requête XPath « LOST » et « par catégorie ». |
| 4 | 1:45-2:15 | Navigateur : `?wsdl` puis SoapUI (compareReports) | « Deuxième volet, SOAP : le WSDL est généré par JAX-WS depuis l'interface `MatchingService`. Dans SoapUI, j'envoie deux annonces et je reçois un `MatchResult` : score, niveau, raisons. Si j'envoie deux annonces LOST, j'obtiens une SOAP Fault. » |
| 5 | 2:15-2:45 | Postman : collection | « Troisième volet, REST : CRUD complet avec les bons codes HTTP, filtres, et le endpoint `/matches` qui appelle le SOAP. » Montrer 201, 404, 400. |
| 6 | 2:45-3:15 | Parcourir : filtres, détails | « L'interface : parcours, recherche, filtres, détails, modification, suppression avec confirmation. Les statistiques du tableau de bord viennent de la base. » |
| 7 | 3:15-4:15 | **Démo en direct** : déclarer un objet perdu (« Écouteurs noirs », Électronique, Bibliothèque), signaler un objet trouvé similaire, puis page Correspondances | « Je déclare un objet perdu, puis un objet trouvé. Dans Correspondances, le pourcentage vient de la réponse SOAP : catégorie, lieu, date, description, avec les raisons. Je confirme la correspondance : les deux annonces passent au statut Correspondance. » Optionnel : arrêter le SOAP et montrer le message d'erreur propre. |
| 8 | 4:15-4:30 | Tableau de bord final | « En résumé : XML/XSD/XPath, SOAP, REST et MySQL intégrés dans une application cohérente. Merci. » |

## Scénario de démonstration (à répéter avant)
1. Valider `reports.xml` → succès. 2. XPath `BY_CATEGORY` « Électronique ». 3. Ouvrir `?wsdl`. 4. Correspondances sur l'annonce n° 1 (portefeuille) : résultat issu de SOAP. 5. Créer deux annonces, comparer, confirmer. 6. Arrêter le SOAP, relancer la recherche : erreur 503 gérée.
