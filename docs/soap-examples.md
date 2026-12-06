# Exemples SOAP (SoapUI)

Namespace du service : `http://unifind.tn/matching` — endpoint `http://localhost:8081/ws/matching`.
Les enveloppes ci-dessous suivent le contrat défini par l'interface `MatchingService` (style document/literal « wrapped »).
**La forme exacte est celle du WSDL généré** : importez `http://localhost:8081/ws/matching?wsdl` dans SoapUI, qui génère automatiquement une requête type, puis comparez avec ces exemples.

## Requête `compareReports` (succès)
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:mat="http://unifind.tn/matching">
  <soapenv:Header/>
  <soapenv:Body>
    <mat:compareReports>
      <lost>
        <reportId>1</reportId>
        <type>LOST</type>
        <title>Portefeuille noir</title>
        <category>Accessoires</category>
        <location>Bibliothèque universitaire</location>
        <incidentDate>2026-11-28</incidentDate>
        <description>Portefeuille en cuir noir contenant des cartes.</description>
      </lost>
      <found>
        <reportId>2</reportId>
        <type>FOUND</type>
        <title>Portefeuille noir trouvé</title>
        <category>Accessoires</category>
        <location>Près de la bibliothèque universitaire</location>
        <incidentDate>2026-11-29</incidentDate>
        <description>Portefeuille noir en cuir trouvé près de la bibliothèque.</description>
      </found>
    </mat:compareReports>
  </soapenv:Body>
</soapenv:Envelope>
```
## Réponse attendue (forme)
```xml
<S:Envelope xmlns:S="http://schemas.xmlsoap.org/soap/envelope/">
  <S:Body>
    <ns2:compareReportsResponse xmlns:ns2="http://unifind.tn/matching">
      <matchResult>
        <similarityScore>…</similarityScore>   <!-- 0..100, calculé par l'algorithme -->
        <matchLevel>HIGH</matchLevel>
        <categoryPoints>40</categoryPoints> <locationPoints>25</locationPoints>
        <datePoints>…</datePoints> <descriptionPoints>…</descriptionPoints>
        <reasons><reason>Même catégorie (Accessoires).</reason> …</reasons>
        <recommendation>Forte probabilité de correspondance : …</recommendation>
      </matchResult>
    </ns2:compareReportsResponse>
  </S:Body>
</S:Envelope>
```
Les valeurs numériques exactes sont à relever dans votre exécution SoapUI (elles ne sont pas recopiées ici pour ne pas inventer de résultat).

## Cas d'erreur : deux annonces LOST
Mettre `<type>LOST</type>` dans `<found>`. Réponse attendue : une `soap:Fault` dont le détail contient `InvalidMatchRequest` avec `code = INVALID_REQUEST`.

## Opération `ping`
Corps : `<mat:ping/>` → réponse « UniFind MatchingService OK ».

## Générer un client avec `wsimport` (alternative)
Le projet crée le proxy à l'exécution avec `Service.create(wsdlUrl, qname).getPort(...)`. Pour générer des classes à partir du WSDL (service démarré) :
```powershell
wsimport -keep -p tn.unifind.soap.generated -d target\generated http://localhost:8081/ws/matching?wsdl
```
`wsimport` n'est plus fourni avec le JDK ≥ 11 : utilisez le plugin Maven `com.sun.xml.ws:jaxws-maven-plugin` (goal `wsimport`, `wsdlUrls`) ou les outils JAX-WS RI.
