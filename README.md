# Hotel Services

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

## 1. Démarrage avec Docker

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

Au démarrage, Spring crée ou met à jour les tables, exécute `data.sql`, puis lance `DemoDataSeeder` avec le profil `demo`. Le seeder ajoute des scénarios, dont le pass `QR-DEMO-ACTIF`. Le contrôle de disponibilité du backend attend la fin de ce chargement. Pour désactiver les deux initialisations dans Docker, définissez `HOTEL_SPRING_PROFILES=default` et `HOTEL_SQL_INIT_MODE=never` dans `.env`.

Pour consulter les journaux et arrêter ou redémarrer les services, utilisez les commandes suivantes.

```powershell
docker compose logs -f backend
docker compose stop
docker compose up -d --wait
```

Le volume MariaDB conserve les données après `docker compose stop` ou `docker compose down`. L’option `docker compose down -v` efface le volume et les données qu’il contient.

## 2. Démarrage local sans Docker

Installez **Java 21**, **Node.js 24** et **MariaDB 11.4**. Le backend écoute sur le port **8090**, Angular sur le port **4200** et les exemples utilisent le port MariaDB **3306**. Utilisez une base locale dédiée à la démo ou au développement.

### Créer la base MariaDB

Démarrez MariaDB. Dans le client SQL connecté à votre serveur local avec un compte administrateur, exécutez les instructions suivantes. Remplacez `MOT_DE_PASSE_LOCAL` par le mot de passe choisi pour ce projet. Si le compte dédié existe déjà, utilisez son mot de passe actuel.

```sql
CREATE DATABASE IF NOT EXISTS hotel_services_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'hotel_app'@'localhost' IDENTIFIED BY 'MOT_DE_PASSE_LOCAL';
GRANT ALL PRIVILEGES ON hotel_services_db.* TO 'hotel_app'@'localhost';
```

### Terminal 1 — Lancer le backend et charger les données SQL

Depuis la racine du dépôt, ouvrez PowerShell et renseignez le même mot de passe que dans MariaDB. Pour un lancement natif, renseignez les variables d’environnement dans ce terminal. Le `.env` de Compose sert au démarrage Docker.

```powershell
Set-Location hotel-services-backend
$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://localhost:3306/hotel_services_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:SPRING_DATASOURCE_USERNAME = 'hotel_app'
$env:SPRING_DATASOURCE_PASSWORD = 'MOT_DE_PASSE_LOCAL'
$env:SPRING_SQL_INIT_MODE = 'always'
.\mvnw.cmd spring-boot:run
```

Spring initialise d’abord le schéma avec Hibernate, puis exécute [data.sql](hotel-services-backend/src/main/resources/data.sql). Le fichier contient les comptes, chambres, services, réservations, pass et demandes de démonstration. Il peut rétablir certaines valeurs de démo lors d’un redémarrage. Pour charger aussi les scénarios du seeder Java, définissez `$env:SPRING_PROFILES_ACTIVE = 'demo'` avant le lancement du backend.

### Importer `data.sql` manuellement

Cette méthode est utile lorsque vous voulez contrôler le moment de l’import. Lancez d’abord le backend avec `$env:SPRING_SQL_INIT_MODE = 'never'` et `$env:SPRING_PROFILES_ACTIVE = 'default'` pour que Hibernate crée les tables. Dans un autre terminal, placez-vous dans `hotel-services-backend` et ouvrez le client MariaDB.

```powershell
mariadb --host=localhost --user=hotel_app --password --default-character-set=utf8mb4 hotel_services_db
```

À l’invite MariaDB, importez le script et vérifiez les demandes ajoutées.

```sql
SOURCE src/main/resources/data.sql;
SELECT reference_demande, statut
FROM demande
WHERE reference_demande LIKE 'SQL-DEMO-%'
ORDER BY date_creation DESC;
EXIT;
```

### Terminal 2 — Lancer Angular

Depuis un deuxième PowerShell ouvert à la racine du dépôt :

```powershell
Set-Location hotel-services-frontend
npm.cmd ci
npm.cmd start
```

Ouvrez <http://localhost:4200>. Angular utilise l’API Spring Boot sur <http://localhost:8090>. Pour vérifier le chargement, connectez-vous avec un des comptes fournis dans `data.sql`.

| Espace | Compte de démo | Mot de passe |
| --- | --- | --- |
| Admin | `admin@hotel.com` | `admin123` |
| Réception | `claire.reception@hotel.com` | `staff123` |
| Personnel | `karim.personnel@hotel.com` | `staff123` |
| Employé | `lucas.agent@hotel.com` | `staff123` |
| Client | `zakaria@hotel.com` | `client123` |

Vous pouvez aussi ouvrir l’espace Client avec le pass SQL `RES-2026-001`. Les demandes préfixées `SQL-DEMO-` couvrent l’attente, l’affectation, la clôture, le rejet et l’annulation. Le jeu SQL inclut déjà des demandes en cours.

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
