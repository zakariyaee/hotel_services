# Hotel Services avec Docker

## Architecture

```mermaid
flowchart LR
    Browser["Navigateur"] -->|"HTTP · port 8080 par défaut"| Front["Nginx + Angular"]
    Front -->|"/api et /ws · réseau web"| API["Spring Boot · Java 21"]
    API -->|"JDBC · réseau data"| DB["MariaDB 11.4"]
    DB --- Volume[("Volume database")]
    API -.->|"SMTP facultatif"| Mail["Serveur de messagerie"]
```

Les builds multi-étapes compilent Angular avec Node et assemblent le JAR Spring Boot avec Maven. Nginx sert les fichiers Angular, prend en charge les liens directs vers les pages et relaie les requêtes REST et WebSocket sur la même origine. MariaDB et Spring Boot utilisent des ports internes. Compose attend que MariaDB et l’API soient disponibles avant de démarrer leurs dépendants.

## Démarrage local

Depuis la racine du dépôt, avec Docker Desktop démarré en mode conteneurs Linux ou Docker Engine avec Compose v2, créez le fichier `.env` avec trois valeurs aléatoires. Exécutez ce bloc PowerShell une seule fois, car les mots de passe MariaDB sont utilisés lors de la création du volume.

```powershell
if (!(Test-Path .env)) {
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    $values = foreach ($key in 'HOTEL_DB_PASSWORD', 'HOTEL_DB_ROOT_PASSWORD', 'HOTEL_JWT_SECRET') {
        $bytes = New-Object byte[] 32
        $rng.GetBytes($bytes)
        "$key=$([Convert]::ToBase64String($bytes))"
    }
    $rng.Dispose()
    $values | Set-Content -Encoding ascii .env
}
docker compose up --build -d --wait
docker compose ps
```

Ouvrez <http://localhost:8080>. Le fichier `.env.example` répertorie les paramètres disponibles. Modifiez `HOTEL_PORT` en cas de conflit. Renseignez `HOTEL_PUBLIC_URL` si les liens de réservation doivent pointer vers une autre adresse que celle utilisée par défaut. Configurez les variables SMTP dans `.env` pour envoyer les courriels de réservation.

## Tests unitaires

`docker compose up --build -d --wait` exécute les tests Maven et Angular pendant la construction des images. Un test en échec bloque la construction de son image. Docker peut réutiliser une étape de test réussie si ses fichiers d’entrée sont identiques. Un simple `docker compose up -d --wait` utilise les images déjà construites.

Pour exécuter les tests dans Docker sans démarrer l’application ni MariaDB, lancez ces commandes depuis la racine du dépôt.

```powershell
docker build --progress=plain --target test ./hotel-services-backend
docker build --progress=plain --target test ./hotel-services-frontend
```

Hors Docker, installez Java 21 et Node.js 24. Depuis la racine du dépôt, lancez les tests dans PowerShell.

```powershell
Set-Location hotel-services-backend
.\mvnw.cmd clean test
Set-Location ..\hotel-services-frontend
npm.cmd ci
npm.cmd test -- --watch=false
Set-Location ..
```

Les suites unitaires utilisent des données de test et des dépendances simulées. Elles peuvent tourner sans configuration SMTP et sans base de données.

## Exploitation locale

```sh
docker compose logs -f backend
docker compose stop
docker compose up -d --wait
```

Le volume nommé conserve les données après un arrêt ou un `docker compose down`. L’option `docker compose down -v` efface la base du projet.

Par défaut sous Docker, Spring met à jour le schéma, exécute `data.sql` puis lance `DemoDataSeeder` avec le profil `demo`. Le seeder charge les scénarios supplémentaires, dont le pass `QR-DEMO-ACTIF`. Il met à jour les enregistrements de démonstration déjà présents au démarrage. Le contrôle de disponibilité du backend attend la fin du démarrage Spring, seeder compris. Pour désactiver le chargement des données de démonstration au démarrage, définissez `HOTEL_SPRING_PROFILES=default` et `HOTEL_SQL_INIT_MODE=never` dans `.env`. Ces réglages s’appliquent lors d’un prochain `docker compose up -d --wait`.

Le développement hors Docker conserve les adresses existantes. `ng serve` utilise l’API sur le port 8090 et Spring Boot conserve sa configuration JDBC locale.
