# Gestion des déchets : microservices avec authentification JWT

Petit projet d'école : une application de gestion des déchets découpée en 4 microservices,
plus un service d'authentification qui donne des jetons **JWT**, et une page web (dossier `frontend/`).
Chaque service est une petite application **Spring Boot** avec sa propre API REST et sa propre base **H2**
(un simple fichier dans le dossier `data/` du service, rien à installer).

| Service | Dossier | Port | Rôle |
|---|---|---|---|
| Auth | `service-auth` | 8085 | Créer un compte et se connecter pour recevoir un jeton JWT |
| Ressources | `service-ressources` | 8081 | Ajouter, modifier, supprimer et lister les poubelles et les véhicules |
| Planification | `service-planification` | 8082 | Créer des circuits (poubelles + véhicule) et leur affecter une équipe |
| Collectes | `service-collectes` | 8083 | Enregistrer et lister les collectes (poubelle, date, quantité) |
| Suivi | `service-suivi` | 8084 | Voir l'état des circuits et déclarer des incidents (ouvert / résolu) |

Dans chaque service, le code suit le même schéma :
`Entité` (la table) → `Repository` (accès à la base) → `Controller` (l'API REST).

## Comment marche l'authentification

1. L'utilisateur crée un compte, puis se connecte sur le service **Auth**. Le mot de passe est enregistré chiffré (BCrypt).
2. À la connexion, Auth renvoie un **jeton JWT** signé avec une clé secrète, valable 60 minutes.
3. Pour appeler les 4 autres services, on ajoute l'en-tête `Authorization: Bearer <jeton>`.
4. Dans chaque service, la classe `JwtFilter` vérifie le jeton avant chaque requête
   (même clé secrète `jwt.secret` dans les 5 fichiers `application.properties`).
   Sans jeton valide, la réponse est `401`.

Les services se parlent aussi en REST, en transmettant le jeton reçu :
- Planification et Collectes demandent à **Ressources** si une poubelle ou un véhicule existe.
- Suivi demande à **Planification** la liste des circuits.

## Lancer les services

Il faut **Java 17 ou plus** et **Maven**. Ouvrez un terminal par service :

```bash
cd service-auth          && mvn spring-boot:run   # port 8085
cd service-ressources    && mvn spring-boot:run   # port 8081
cd service-planification && mvn spring-boot:run   # port 8082
cd service-collectes     && mvn spring-boot:run   # port 8083
cd service-suivi         && mvn spring-boot:run   # port 8084
```

Dans IntelliJ ou Eclipse, vous pouvez aussi ouvrir chaque dossier comme projet Maven
et lancer la classe `...Application.java`.

## Utiliser la page web

Une fois les 5 services lancés, ouvrez `frontend/index.html` dans votre navigateur (double-clic sur le fichier).

1. Créez un compte ou connectez-vous : la page garde le jeton JWT et l'envoie à chaque requête.
2. Utilisez les 4 onglets, un par microservice :
   - **Ressources** : ajouter, modifier et supprimer les poubelles et les véhicules ;
   - **Planification** : créer des équipes et des circuits, affecter une équipe à un circuit ;
   - **Collectes** : enregistrer une collecte et voir la liste (avec un filtre par poubelle et le total en kg) ;
   - **Suivi** : changer l'état des circuits, déclarer et résoudre des incidents.

La page est écrite en HTML et JavaScript simples (`index.html`, `app.js`, `style.css`), sans framework.
Elle appelle les API avec `fetch()`. Pour que le navigateur l'autorise, chaque service a une classe
`CorsConfig` (CORS = autoriser une page à appeler un autre port).

Pour voir le contenu d'une base : `http://localhost:8081/h2-console`
(JDBC URL `jdbc:h2:file:./data/ressources`, utilisateur `sa`, sans mot de passe ; même principe pour les autres ports).

## Exemples de requêtes

Avec `curl` (sous Windows, utilisez Git Bash, ou Postman : onglet **Authorization**, type **Bearer Token**).

**0. Auth (8085) : obtenir un jeton**

```bash
# Créer un compte
curl -X POST localhost:8085/auth/inscription -H "Content-Type: application/json" -d '{"username":"jad","motDePasse":"1234"}'

# Se connecter : la réponse contient le jeton
curl -X POST localhost:8085/auth/connexion -H "Content-Type: application/json" -d '{"username":"jad","motDePasse":"1234"}'
# {"token":"eyJhbGciOiJIUzI1NiJ9...","type":"Bearer","expireDansMinutes":60}

# Copier le jeton dans une variable pour les requêtes suivantes
TOKEN=eyJhbGciOiJIUzI1NiJ9...
```

**1. Ressources (8081)**

```bash
# Sans jeton : refusé (401)
curl localhost:8081/poubelles

# Ajouter deux poubelles et un véhicule
curl -X POST localhost:8081/poubelles -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"adresse":"12 rue des Fleurs","type":"ORDURES","capaciteLitres":240}'
curl -X POST localhost:8081/poubelles -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"adresse":"Place du Marché","type":"VERRE","capaciteLitres":660}'
curl -X POST localhost:8081/vehicules -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"immatriculation":"12345-A-1","modele":"Renault D Wide","capaciteKg":8000}'

# Lister, modifier, supprimer
curl localhost:8081/poubelles -H "Authorization: Bearer $TOKEN"
curl -X PUT localhost:8081/poubelles/1 -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"adresse":"14 rue des Fleurs","type":"ORDURES","capaciteLitres":360}'
curl -X DELETE localhost:8081/poubelles/2 -H "Authorization: Bearer $TOKEN"
curl localhost:8081/vehicules -H "Authorization: Bearer $TOKEN"
```

**2. Planification (8082)**

```bash
# Créer une équipe
curl -X POST localhost:8082/equipes -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"nom":"Équipe A","membres":["Ali","Sara","Youssef"]}'

# Créer un circuit avec le véhicule 1 et la poubelle 1
curl -X POST localhost:8082/circuits -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"nom":"Centre-ville lundi","vehiculeId":1,"poubelleIds":[1]}'

# Affecter l'équipe 1 au circuit 1, puis lister les circuits
curl -X PUT localhost:8082/circuits/1/equipe/1 -H "Authorization: Bearer $TOKEN"
curl localhost:8082/circuits -H "Authorization: Bearer $TOKEN"
```

**3. Collectes (8083)**

```bash
# Enregistrer une collecte (sans "date", c'est la date du jour)
curl -X POST localhost:8083/collectes -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"poubelleId":1,"date":"2026-12-17","quantiteKg":35.5}'

# Lister toutes les collectes, ou celles d'une poubelle
curl localhost:8083/collectes -H "Authorization: Bearer $TOKEN"
curl "localhost:8083/collectes?poubelleId=1" -H "Authorization: Bearer $TOKEN"
```

**4. Suivi (8084)**

```bash
# Voir l'état des circuits (PLANIFIE par défaut)
curl localhost:8084/suivi/circuits -H "Authorization: Bearer $TOKEN"

# Changer l'état : PLANIFIE, EN_COURS ou TERMINE
curl -X PUT localhost:8084/suivi/circuits/1/etat -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"etat":"EN_COURS"}'

# Déclarer un incident, lister les incidents ouverts, puis le résoudre
curl -X POST localhost:8084/incidents -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"circuitId":1,"description":"Poubelle renversée rue des Fleurs"}'
curl "localhost:8084/incidents?statut=OUVERT" -H "Authorization: Bearer $TOKEN"
curl -X PUT localhost:8084/incidents/1/resoudre -H "Authorization: Bearer $TOKEN"
```

Exemple de réponse de `GET /suivi/circuits` :

```json
[{"circuitId":1,"nom":"Centre-ville lundi","equipeId":1,"etat":"EN_COURS","incidentsOuverts":1}]
```

## Erreurs

Les erreurs renvoient un code HTTP et un message clair, par exemple :
- `401` : `"Jeton manquant : ajoutez l'en-tête Authorization: Bearer <jeton>"` ou `"Jeton invalide ou expiré : reconnectez-vous"`
- `401` : `"Nom d'utilisateur ou mot de passe incorrect"` (à la connexion)
- `409` : `"Ce nom d'utilisateur est déjà pris"` (à l'inscription)
- `404` : `"Poubelle 3 introuvable"`
- `400` : `"La poubelle 99 n'existe pas"` (en créant un circuit)
- `503` : `"Le service Ressources ne répond pas (est-il lancé sur le port 8081 ?)"`

Pour repartir d'une base vide, arrêtez le service et supprimez son dossier `data/`.

> Projet pédagogique : la clé secrète est écrite dans `application.properties` pour rester simple.
> Dans une vraie application, on la mettrait dans une variable d'environnement.
# projet-gestion-dechets
