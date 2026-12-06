# UniFind — Plateforme universitaire d'objets perdus et trouvés

Mini-projet SOA (Java 17 · SOAP · REST · XML/XSD/XPath · MySQL) — projet individuel.

## 1. Présentation

**Problème** : à l'université, un étudiant qui perd un objet (portefeuille, clés, ordinateur…) n'a aucun endroit centralisé pour le déclarer, et celui qui le trouve ne sait pas à qui le rendre.

**Solution** : UniFind permet de déclarer des objets *perdus* (LOST) ou *trouvés* (FOUND) et compare automatiquement les annonces de types opposés grâce à un **service SOAP de correspondance** (score de 0 à 100 %).

**Objectifs pédagogiques** : XML/XSD/XPath avec JAXP (TP1) · service SOAP JAX-WS + JAXB (TP2) · API REST JAX-RS/Jersey sur Tomcat (TP3) · architecture orientée services.

## 2. Technologies

| Couche | Technologie |
|---|---|
| Langage / build | Java 17, Maven (packaging WAR) |
| REST | Jakarta RESTful Web Services 3.1, Jersey 3.1.5, JSON-B, Tomcat 10.1 |
| SOAP | Jakarta XML Web Services 4.0 (JAX-WS RI 4.0.2), JAXB, `Endpoint.publish` |
| XML | JAXP : `SchemaFactory`/`Validator`, `XPathFactory`/`XPathExpression`, DOM |
| Base de données | MySQL 8, JDBC + `PreparedStatement` (DAO) |
| Frontend | HTML5, CSS3, JavaScript vanilla, `fetch` |
| Tests | JUnit 5, Postman, SoapUI |

## 3. Architecture

```
Navigateur ──HTTP/JSON──► REST (Jersey, Tomcat :8080) ──► Service ──► DAO ──JDBC──► MySQL
                                   │
                                   └── client SOAP (proxy JAX-WS) ──SOAP/XML──► MatchingService (:8081)
                                   └── XmlToolsService (XSD + XPath, JAXP)
```
Diagramme Mermaid complet et explications : [`docs/architecture.md`](docs/architecture.md).

## 4. Structure du projet

```
UniFind/
├── pom.xml                      # WAR, dépendances Jakarta épinglées
├── database/schema.sql, seed.sql
├── scripts/                     # start-soap.ps1, init-db.ps1, export-wsdl.ps1
├── postman/                     # collection + environnement
├── docs/                        # rapport, architecture, vidéo, feedback, SOAP
└── src/
    ├── main/java/tn/unifind/
    │   ├── model/ dto/ dao/ dao/impl/ service/   # données et logique
    │   ├── rest/                                  # ressources JAX-RS
    │   ├── soap/ soap/dto/ soap/client/           # service SOAP, objets JAXB, client
    │   ├── xml/                                   # validation XSD + XPath
    │   ├── config/ exception/
    ├── main/resources/ reports.xml, reports.xsd, unifind.properties, wsdl/
    ├── main/webapp/    index.html, css/, js/, assets/, WEB-INF/web.xml
    └── test/java/      tests JUnit
```

## 5. Prérequis (Windows)

- JDK 17 ou supérieur (`java -version`) — le code est compilé avec `--release 17`
- Maven 3.9+ (`mvn -version`)
- MySQL 8 (ou Docker, voir option ci-dessous)
- Apache Tomcat **10.1** (Jakarta EE 10 — *pas* Tomcat 9)

## 6. Base de données

**Avec XAMPP (recommandé pour la démonstration)** : démarrer *MySQL* (et *Apache*) dans le panneau XAMPP, puis ouvrir `http://localhost/phpmyadmin` → onglet **Importer** → importer `database/schema.sql` puis `database/seed.sql`. La base `unifind_db` (table `reports`) apparaît dans phpMyAdmin : c'est la même base que celle utilisée par l'application (`jdbc:mariadb://localhost:3306/unifind_db`, utilisateur `root`, mot de passe vide par défaut).

```powershell
# depuis la racine du projet
.\scripts\init-db.ps1 -User root
# ou, avec cmd.exe :   mysql -u root -p < database\schema.sql   puis   mysql -u root -p < database\seed.sql
```
Cela crée `unifind_db`, la table `reports` et 15 annonces fictives (plusieurs paires qui se correspondent).
⚠ `seed.sql` vide la table avant d'insérer.

*Option Docker (MySQL uniquement)* : `docker compose up -d`.

### Configuration de la connexion
Aucun mot de passe n'est stocké dans le code. Valeurs par défaut : `jdbc:mysql://localhost:3306/unifind_db`, utilisateur `root`, mot de passe vide. Pour les changer, définissez des variables d'environnement **avant de lancer Tomcat** :

```powershell
$env:UNIFIND_DB_USER = "root"
$env:UNIFIND_DB_PASSWORD = "votre-mot-de-passe"
# facultatifs : UNIFIND_DB_URL, UNIFIND_SOAP_WSDL_URL, UNIFIND_SOAP_PUBLISH_URL
```
(Ordre de priorité : variable d'environnement > propriété JVM `-Ddb.password=…` > `unifind.properties`.)

## 7. Compilation, tests et lancement — ordre de démarrage

**1) MySQL** démarré et base initialisée (§6).

**2) Compiler et tester**
```powershell
mvn clean package          # compile, lance les tests JUnit, produit target\unifind.war
```

**3) Service SOAP** (terminal n°1, à laisser ouvert)
```powershell
.\scripts\start-soap.ps1   # équivalent : mvn compile exec:java
```
WSDL : <http://localhost:8081/ws/matching?wsdl>

**4) REST + frontend sur Tomcat 10.1** (terminal n°2, mêmes variables d'environnement si nécessaire)
```powershell
Copy-Item target\unifind.war "$env:CATALINA_HOME\webapps\"
& "$env:CATALINA_HOME\bin\catalina.bat" run
```
**5) Ouvrir** <http://localhost:8080/unifind/>

| Élément | URL |
|---|---|
| Frontend | http://localhost:8080/unifind/ |
| API REST | http://localhost:8080/unifind/api/reports |
| WSDL SOAP | http://localhost:8081/ws/matching?wsdl |

Si le service SOAP est arrêté, l'interface affiche « Service SOAP indisponible » (HTTP 503) sans planter ; le reste de l'application fonctionne.

## 8. Exemples d'appels REST

```powershell
curl.exe http://localhost:8080/unifind/api/reports
curl.exe "http://localhost:8080/unifind/api/reports?type=LOST&category=Électronique"
curl.exe http://localhost:8080/unifind/api/reports/1/matches
curl.exe -X PATCH -H "Content-Type: application/json" -d '{\"status\":\"MATCHED\"}' http://localhost:8080/unifind/api/reports/1/status
curl.exe "http://localhost:8080/unifind/api/xml/validate?source=file"
curl.exe "http://localhost:8080/unifind/api/xml/xpath?query=LOST"
```
| Méthode | Chemin | Rôle | Codes |
|---|---|---|---|
| GET | `/api/reports?type&category&location&status&q` | lister/filtrer | 200, 400 |
| GET | `/api/reports/{id}` | détail | 200, 400, 404 |
| POST | `/api/reports` | créer | 201, 400 |
| PUT | `/api/reports/{id}` | modifier | 200, 400, 404 |
| DELETE | `/api/reports/{id}` | supprimer | 204, 404 |
| PATCH | `/api/reports/{id}/status` | changer le statut | 200, 400, 404 |
| GET | `/api/reports/{id}/matches` | correspondances (via SOAP) | 200, 404, 503 |
| GET | `/api/stats`, `/api/meta`, `/api/soap/status` | tableau de bord, listes, état SOAP | 200 |
| GET | `/api/xml/validate`, `/xpath`, `/queries`, `/document`, `/schema` | outils XML | 200, 400 |

Erreurs : toujours `{"timestamp","status","error","message","fieldErrors"}` ; aucune trace de pile n'est renvoyée.

## 9. Tester avec Postman
Importer `postman/UniFind.postman_collection.json` et `postman/UniFind.postman_environment.json`, choisir l'environnement « UniFind Local », puis lancer la collection (Runner) : les requêtes s'enchaînent (création → modification → correspondances → suppression) et contiennent des tests de code HTTP.

## 10. Tester avec SoapUI
1. *File → New SOAP Project*, WSDL : `http://localhost:8081/ws/matching?wsdl` (service SOAP démarré).
2. Ouvrir `compareReports` → *Request 1*, coller un exemple de [`docs/soap-examples.md`](docs/soap-examples.md), cliquer sur ▶.
3. Essayer le cas d'erreur (deux annonces LOST) : une *SOAP Fault* est renvoyée.

## 11. XML, XSD et XPath
- `reports.xml` : annonces d'exemple ; `reports.xsd` : types, énumérations (type, statut, catégorie), longueurs, motif d'e-mail, unicité des `id`.
- **Validation** : `XmlValidator` (JAXP `SchemaFactory` → `Schema` → `Validator`) liste toutes les erreurs avec ligne/colonne.
- **XPath** : `XPathEngine` (`XPathFactory`, `XPathExpression`, paramètre `$param` via `XPathVariableResolver`, donc sans concaténation).
- Interface : menu **Outils XML** (valider le fichier ou un export XML généré depuis MySQL, requêtes prédéfinies, expression libre).

## 12. Dépannage
| Symptôme | Cause / solution |
|---|---|
| `Service SOAP indisponible` | lancer `.\scripts\start-soap.ps1`, vérifier le port 8081 et `/api/soap/status` |
| HTTP 500 « base de données » | MySQL arrêté, mauvais mot de passe : définir `UNIFIND_DB_PASSWORD` avant de lancer Tomcat |
| 404 sur `/unifind/` | WAR non déployé ou Tomcat 9 utilisé (il faut Tomcat **10.1**) |
| `NoClassDefFoundError: javax…` | Tomcat 9 : les API sont en `jakarta.*`, utiliser Tomcat 10.1 |
| Accents cassés | fichiers en UTF-8 ; la base est en `utf8mb4` ; utiliser `scripts\init-db.ps1` |
| Port 8080/8081 occupé | `netstat -ano \| findstr :8081` puis arrêter le processus |
| Erreur JSON-B / `jakarta.json` | exécuter `mvn clean package` pour récupérer les dépendances `parsson` |

## 13. État de vérification
Voir la section « Tests et résultats » de [`docs/rapport.md`](docs/rapport.md) : elle distingue ce qui a été **exécuté** et ce que vous devez **vérifier sur votre machine** (build Maven complet, MySQL, Tomcat, SOAP en réseau).
