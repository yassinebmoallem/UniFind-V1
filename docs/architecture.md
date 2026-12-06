# Architecture d'UniFind

## Diagramme global

```mermaid
flowchart LR
  B[Navigateur<br/>HTML / CSS / JS] -- "HTTP + JSON (fetch)" --> R

  subgraph T["Tomcat 10.1 : unifind.war (port 8080)"]
    R["Ressources REST<br/>(JAX-RS / Jersey)"] --> S["Couche Service<br/>ReportService, MatchService"]
    S --> D["DAO<br/>ReportDaoImpl (JDBC)"]
    S --> C["Client SOAP<br/>(proxy JAX-WS)"]
    R --> X["XmlToolsService<br/>XmlValidator + XPathEngine (JAXP)"]
    X --> F[("reports.xml<br/>reports.xsd")]
    X -. "export DOM" .-> D
  end

  D -- "JDBC / PreparedStatement" --> M[("MySQL 8<br/>unifind_db")]
  C -- "SOAP/XML sur HTTP<br/>objets JAXB" --> W

  subgraph P["Processus Java séparé (port 8081)"]
    W["MatchingService (JAX-WS)<br/>Endpoint.publish"] --> E["MatchingEngine<br/>score pondéré"]
  end
  W -. "contrat WSDL" .-> C
```

## Flux « recherche de correspondances »

```mermaid
sequenceDiagram
  participant UI as Navigateur
  participant REST as ReportResource
  participant MS as MatchService
  participant DAO as ReportDao
  participant CL as MatchingClient (proxy)
  participant SOAP as MatchingService (SOAP :8081)
  UI->>REST: GET /api/reports/5/matches
  REST->>MS: findMatches(5)
  MS->>DAO: annonce 5 + annonces de type opposé
  DAO-->>MS: données MySQL
  loop pour chaque candidat
    MS->>CL: compare(lost, found)
    CL->>SOAP: SOAP compareReports (JAXB)
    SOAP-->>CL: MatchResult (score, niveau, raisons)
  end
  MS-->>REST: candidats triés par score décroissant
  REST-->>UI: JSON
```

## Concepts de l'architecture orientée services (SOA)

- **SOA** : l'application est composée de services indépendants qui communiquent par des messages et des contrats. Ici : un service de correspondance (SOAP) et une API de gestion (REST).
- **Contrat de service** : description formelle de ce que le service offre. Pour SOAP, c'est le **WSDL** (opérations, messages, types XML, adresse). Pour REST, le contrat est implicite : URL, méthodes HTTP, formats JSON, codes de retour (documentés par la collection Postman).
- **SOAP** : protocole d'enveloppe XML (Envelope, Header, Body, Fault) ; typage fort, contrat WSDL, gestion d'erreurs standard (Fault). **REST** : style architectural s'appuyant sur HTTP (ressources identifiées par URL, verbes, statuts), léger, JSON.
- **Rôles client/serveur** : le navigateur est client du REST ; l'API REST est à son tour **client** du service SOAP, qui est le **serveur** de correspondance. Un même composant peut tenir les deux rôles.
- **Proxy et squelette (skeleton)** : côté client, le *proxy* (stub) ressemble à une interface Java locale (`MatchingService`) mais sérialise l'appel en message SOAP ; côté serveur, le *squelette* reçoit le message, le désérialise (JAXB) et appelle l'implémentation `MatchingServiceImpl`. JAX-WS génère ces éléments à l'exécution.
- **Interopérabilité** : XML + HTTP sont indépendants du langage ; le même WSDL pourrait être consommé par un client .NET, Python, SoapUI…
- **Application distribuée** : composants s'exécutant dans des processus (ici deux JVM) et échangeant par le réseau ; il faut gérer l'indisponibilité (erreur 503 si SOAP est arrêté), la latence (délais d'attente) et la sérialisation des données.

## Lien avec RMI et CORBA

| | RMI | CORBA | SOAP / JAX-WS | REST |
|---|---|---|---|---|
| Contrat | interface Java `Remote` | IDL | WSDL | URL + docs |
| Proxy / squelette | stub / skeleton | stub / skeleton (ORB) | proxy JAX-WS / endpoint | client HTTP |
| Format | sérialisation Java (JRMP) | CDR/IIOP | XML sur HTTP | JSON sur HTTP |
| Langages | Java | multiples | multiples | multiples |
| Pare-feu | difficile | difficile | facile (HTTP) | facile (HTTP) |

Même idée de fond : appeler un traitement distant comme une méthode locale. Les services web ajoutent l'ouverture (standards XML/HTTP) au prix d'un message plus verbeux.

## Composant XML (TP1)

`XmlToolsService` charge `reports.xml` (ou génère un document XML à partir de MySQL avec le DOM), puis :
1. `XmlValidator` : `SchemaFactory` → `Schema` (reports.xsd) → `Validator` + `ErrorHandler` (toutes les erreurs avec ligne/colonne) ;
2. `XPathEngine` : `XPathFactory` → `XPathExpression` ; requêtes prédéfinies (LOST, FOUND, bibliothèque, OPEN, par catégorie, par lieu, `count`) et expression libre. XXE désactivé (DOCTYPE interdit).

## Décisions techniques
- **JDBC + DAO** plutôt que JPA/Hibernate : un seul tableau, projet de 3 jours, SQL lisible et défendable à l'oral.
- **Deux processus** : le SOAP est un vrai service distant (port 8081), pas un appel de méthode déguisé.
- **Proxy créé à l'exécution** (`Service.create(wsdl)` + interface `MatchingService`) plutôt que généré par `wsimport` : même mécanisme (proxy basé sur le WSDL), sans étape de génération supplémentaire dans le build Maven.
- **Moteur de calcul pur** (`MatchingEngine`) : testable sans réseau.
- **Pas d'authentification** : hors périmètre demandé.
