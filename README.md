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

## Exploitation locale

```sh
docker compose logs -f backend
docker compose stop
docker compose up -d --wait
```

Le volume nommé conserve les données après un arrêt ou un `docker compose down`. L’option `docker compose down -v` efface la base du projet.

Par défaut, Spring met à jour le schéma et rejoue le fichier `data.sql` à chaque démarrage. Ce fichier fournit les données de démonstration et réinitialise les rôles et mots de passe de plusieurs comptes de démonstration. Sur une base déjà initialisée, définissez `HOTEL_SQL_INIT_MODE=never` pour interrompre ce réamorçage. Le port HTTP est lié à l’interface locale par défaut.

Le développement hors Docker conserve les adresses existantes. `ng serve` utilise l’API sur le port 8090 et Spring Boot conserve sa configuration JDBC locale.
