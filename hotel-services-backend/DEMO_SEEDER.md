# Jeu de données de démonstration

Le seeder est activé avec le profil Spring `demo`.

## Activation

Dans IntelliJ, ajoute `demo` dans `SPRING_PROFILES_ACTIVE`, puis démarre le backend.

En ligne de commande, depuis `hotel-services-backend` :

```powershell
$env:SPRING_PROFILES_ACTIVE = "demo"
.\mvnw.cmd spring-boot:run
```

Le seeder complète le `data.sql` existant. Il est idempotent grâce aux e-mails, références et codes QR de démonstration.

## Comptes de test

Le mot de passe des comptes employés, superviseurs et réception est `staff123`.
Le mot de passe des comptes clients est `client123`.

| Compte | Rôle | Cas |
|---|---|---|
| `admin@hotel.com` | ADMIN | Gestion globale |
| `claire.reception@hotel.com` | RECEPTIONNISTE | Réception et demandes client |
| `karim.personnel@hotel.com` | PERSONNEL | Supervision restauration |
| `sarah.personnel@hotel.com` | PERSONNEL | Supervision housekeeping |
| `ilyas.concierge@hotel.com` | PERSONNEL | Supervision conciergerie |
| `omar.maintenance@hotel.com` | PERSONNEL | Supervision technique |
| `client.demo@hotel.com` | CLIENT | Séjour actif et demandes de démonstration |
| `client.sans-sejour@hotel.com` | CLIENT | Refus de création sans réservation |
  | `client.archive@hotel.com` | CLIENT | Compte désactivé avec historique |

## Codes QR de test

| Code | Résultat attendu |
|---|---|
| `QR-DEMO-ACTIF` | Connexion client réussie |
| `QR-DEMO-FUTUR` | Séjour pas encore commencé |
| `QR-DEMO-EXPIRE` | Séjour terminé |
| `QR-DEMO-REVOQUE` | Code révoqué |

## Références des demandes

Les demandes se retrouvent facilement par leur référence dans les écrans de réception et de supervision.

`DEMO-EN-ATTENTE-AUTO`, `DEMO-PRISE-EN-CHARGE`, `DEMO-EN-COURS`, `DEMO-TERMINEE`, `DEMO-REJETEE`, `DEMO-ANNULEE`, `DEMO-RETARD`, `DEMO-RETARD-CRITIQUE`, `DEMO-SUPERVISEUR`, `DEMO-SANS-EMPLOYE` et `DEMO-ANNULATION-5-MIN`.
