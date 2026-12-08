package com.hotelservicesbackend.config;

import com.hotelservicesbackend.entity.Agent;
import com.hotelservicesbackend.entity.Affectation;
import com.hotelservicesbackend.entity.Chambre;
import com.hotelservicesbackend.entity.Client;
import com.hotelservicesbackend.entity.ClientAccessToken;
import com.hotelservicesbackend.entity.Competence;
import com.hotelservicesbackend.entity.Demande;
import com.hotelservicesbackend.entity.Departement;
import com.hotelservicesbackend.entity.Employe;
import com.hotelservicesbackend.entity.EmployeCompetence;
import com.hotelservicesbackend.entity.HistoriqueDemande;
import com.hotelservicesbackend.entity.Notification;
import com.hotelservicesbackend.entity.Personnel;
import com.hotelservicesbackend.entity.Receptionniste;
import com.hotelservicesbackend.entity.Reservation;
import com.hotelservicesbackend.entity.ServiceCompetence;
import com.hotelservicesbackend.entity.Utilisateur;
import com.hotelservicesbackend.entity.enums.PrioriteDemande;
import com.hotelservicesbackend.entity.enums.Role;
import com.hotelservicesbackend.entity.enums.StatutChambre;
import com.hotelservicesbackend.entity.enums.StatutDemande;
import com.hotelservicesbackend.entity.enums.StatutNotification;
import com.hotelservicesbackend.entity.enums.StatutReservation;
import com.hotelservicesbackend.repository.AgentRepository;
import com.hotelservicesbackend.repository.AffectationRepository;
import com.hotelservicesbackend.repository.ChambreRepository;
import com.hotelservicesbackend.repository.ClientAccessTokenRepository;
import com.hotelservicesbackend.repository.ClientRepository;
import com.hotelservicesbackend.repository.CompetenceRepository;
import com.hotelservicesbackend.repository.DemandeRepository;
import com.hotelservicesbackend.repository.DepartementRepository;
import com.hotelservicesbackend.repository.EmployeCompetenceRepository;
import com.hotelservicesbackend.repository.EmployeRepository;
import com.hotelservicesbackend.repository.HistoriqueDemandeRepository;
import com.hotelservicesbackend.repository.NotificationRepository;
import com.hotelservicesbackend.repository.PersonnelRepository;
import com.hotelservicesbackend.repository.ReceptionnisteRepository;
import com.hotelservicesbackend.repository.ReservationRepository;
import com.hotelservicesbackend.repository.ServiceCompetenceRepository;
import com.hotelservicesbackend.repository.ServiceRepository;
import com.hotelservicesbackend.repository.UtilisateurRepository;
import com.hotelservicesbackend.util.HotelTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
@Profile("demo")
public class DemoDataSeeder implements CommandLineRunner {

    private static final String DEMO_PASSWORD = "$2a$10$OP1PWFykuvQk5/f6Ypo8c.wRXELr0KoQNboHfFRwn9V1kd9xIEOUK";
    private static final String CLIENT_PASSWORD = "$2a$10$3ENNNUmfoOgRb86KQ/Ekc.fae2juemCTFbJblp9K/T9rfUtyFph2y";

    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final EmployeRepository employeRepository;
    private final AgentRepository agentRepository;
    private final PersonnelRepository personnelRepository;
    private final ReceptionnisteRepository receptionnisteRepository;
    private final DepartementRepository departementRepository;
    private final ServiceRepository serviceRepository;
    private final CompetenceRepository competenceRepository;
    private final EmployeCompetenceRepository employeCompetenceRepository;
    private final ServiceCompetenceRepository serviceCompetenceRepository;
    private final ChambreRepository chambreRepository;
    private final ReservationRepository reservationRepository;
    private final ClientAccessTokenRepository clientAccessTokenRepository;
    private final DemandeRepository demandeRepository;
    private final AffectationRepository affectationRepository;
    private final HistoriqueDemandeRepository historiqueDemandeRepository;
    private final NotificationRepository notificationRepository;

    public DemoDataSeeder(
            UtilisateurRepository utilisateurRepository,
            ClientRepository clientRepository,
            EmployeRepository employeRepository,
            AgentRepository agentRepository,
            PersonnelRepository personnelRepository,
            ReceptionnisteRepository receptionnisteRepository,
            DepartementRepository departementRepository,
            ServiceRepository serviceRepository,
            CompetenceRepository competenceRepository,
            EmployeCompetenceRepository employeCompetenceRepository,
            ServiceCompetenceRepository serviceCompetenceRepository,
            ChambreRepository chambreRepository,
            ReservationRepository reservationRepository,
            ClientAccessTokenRepository clientAccessTokenRepository,
            DemandeRepository demandeRepository,
            AffectationRepository affectationRepository,
            HistoriqueDemandeRepository historiqueDemandeRepository,
            NotificationRepository notificationRepository
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.clientRepository = clientRepository;
        this.employeRepository = employeRepository;
        this.agentRepository = agentRepository;
        this.personnelRepository = personnelRepository;
        this.receptionnisteRepository = receptionnisteRepository;
        this.departementRepository = departementRepository;
        this.serviceRepository = serviceRepository;
        this.competenceRepository = competenceRepository;
        this.employeCompetenceRepository = employeCompetenceRepository;
        this.serviceCompetenceRepository = serviceCompetenceRepository;
        this.chambreRepository = chambreRepository;
        this.reservationRepository = reservationRepository;
        this.clientAccessTokenRepository = clientAccessTokenRepository;
        this.demandeRepository = demandeRepository;
        this.affectationRepository = affectationRepository;
        this.historiqueDemandeRepository = historiqueDemandeRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Departement restauration = department("Restauration & Room Service");
        Departement housekeeping = department("Housekeeping & Gouvernance");
        Departement conciergerie = department("Conciergerie & Accueil");
        Departement maintenance = department("Maintenance & Technique");

        Agent lucas = agent("lucas.agent@hotel.com", "Moreau", "Lucas", "Agent Room Service", restauration, true);
        Agent yasmine = agent("yasmine.agent@hotel.com", "Benali", "Yasmine", "Femme de Chambre", housekeeping, true);
        Personnel karim = personnel("karim.personnel@hotel.com", "Mansouri", "Karim", "Superviseur Restauration", restauration);
        Personnel sarah = personnel("sarah.personnel@hotel.com", "Lambert", "Sarah", "Gouvernante Générale", housekeeping);

        Personnel ilyas = personnel("ilyas.concierge@hotel.com", "Alaoui", "Ilyas", "Superviseur Conciergerie", conciergerie);
        Agent mehdi = agent("mehdi.concierge@hotel.com", "Berrada", "Mehdi", "Agent Conciergerie", conciergerie, true);
        Agent sofia = agent("sofia.room@hotel.com", "Rossi", "Sofia", "Agent Room Service", restauration, true);
        Agent nora = agent("nora.housekeeping@hotel.com", "Martin", "Nora", "Agent Housekeeping", housekeeping, true);

        Personnel omar = personnel("omar.maintenance@hotel.com", "El Idrissi", "Omar", "Superviseur Technique", maintenance);
        Agent amina = agent("amina.maintenance@hotel.com", "Kabbaj", "Amina", "Technicienne Maintenance", maintenance, true);
        Agent nabil = agent("nabil.maintenance@hotel.com", "Fassi", "Nabil", "Technicien Maintenance", maintenance, false);

        Receptionniste claire = receptionist("claire.reception@hotel.com", "Dupont", "Claire", "Chef de Réception", conciergerie);
        receptionist("nadia.reception@hotel.com", "Haddad", "Nadia", "Réceptionniste de nuit", conciergerie);

        Client activeClient = client("client.demo@hotel.com", "Demo", "Camille", true, true);
        Client archivedClient = client("client.archive@hotel.com", "Archive", "Nadia", false, true);
        Client noReservationClient = client("client.sans-sejour@hotel.com", "Test", "SansSejour", true, true);
        Client futureClient = client("client.futur@hotel.com", "Test", "Futur", true, true);
        Client pastClient = client("client.passe@hotel.com", "Test", "Passe", true, true);

        com.hotelservicesbackend.entity.Service roomService = service("Room Service Gourmet", restauration, false, 10, 35);
        com.hotelservicesbackend.entity.Service breakfast = service("Petit-Déjeuner Continental", restauration, false, 5, 20);
        com.hotelservicesbackend.entity.Service cleaning = service("Ménage & Renouvellement Linge", housekeeping, false, 15, 30);
        com.hotelservicesbackend.entity.Service laundry = service("Blanchisserie Express", housekeeping, true, 3, 180);
        com.hotelservicesbackend.entity.Service shuttle = service("Navette Aéroport & Chauffeur", conciergerie, true, 60, 45);
        com.hotelservicesbackend.entity.Service wakeUp = service("Réveil Téléphonique & Café", conciergerie, false, 10, 10);
        com.hotelservicesbackend.entity.Service technical = service("Assistance Technique Chambre", maintenance, true, 20, 25);
        com.hotelservicesbackend.entity.Service spa = service("Spa & Bien-être", conciergerie, false, 30, 50);

        Competence roomSkill = competence("Service en chambre", "Préparation et livraison des prestations en chambre.");
        Competence cleaningSkill = competence("Nettoyage hôtelier", "Nettoyage et remise en état des chambres.");
        Competence laundrySkill = competence("Blanchisserie", "Traitement du linge et repassage.");
        Competence drivingSkill = competence("Conduite professionnelle", "Transport des clients en sécurité.");
        Competence electricalSkill = competence("Électricité", "Diagnostic et intervention électrique.");
        Competence airConditioningSkill = competence("Climatisation", "Diagnostic des systèmes de climatisation.");
        Competence guestRelationSkill = competence("Relation client", "Accueil et communication avec les clients.");

        linkServiceCompetence(roomService, roomSkill, "INTERMEDIAIRE", true);
        linkServiceCompetence(breakfast, roomSkill, "DEBUTANT", true);
        linkServiceCompetence(cleaning, cleaningSkill, "INTERMEDIAIRE", true);
        linkServiceCompetence(laundry, laundrySkill, "EXPERT", true);
        linkServiceCompetence(shuttle, drivingSkill, "INTERMEDIAIRE", true);
        linkServiceCompetence(spa, guestRelationSkill, "INTERMEDIAIRE", true);
        linkServiceCompetence(technical, electricalSkill, "INTERMEDIAIRE", true);
        linkServiceCompetence(technical, airConditioningSkill, "INTERMEDIAIRE", true);

        linkEmployeeCompetence(lucas, roomSkill, "EXPERT", "Certificat Room Service", null);
        linkEmployeeCompetence(sofia, roomSkill, "INTERMEDIAIRE", "Formation Room Service", LocalDate.now().plusYears(1));
        linkEmployeeCompetence(yasmine, cleaningSkill, "EXPERT", "Certification Gouvernance", null);
        linkEmployeeCompetence(nora, cleaningSkill, "INTERMEDIAIRE", "Formation Housekeeping", LocalDate.now().plusMonths(6));
        linkEmployeeCompetence(karim, laundrySkill, "EXPERT", "Supervision Blanchisserie", null);
        linkEmployeeCompetence(mehdi, drivingSkill, "EXPERT", "Permis transport hôtelier", null);
        linkEmployeeCompetence(ilyas, guestRelationSkill, "EXPERT", "Accueil premium", null);
        linkEmployeeCompetence(omar, electricalSkill, "EXPERT", "Habilitation électrique", null);
        linkEmployeeCompetence(amina, electricalSkill, "INTERMEDIAIRE", "Habilitation électrique", LocalDate.now().plusYears(1));
        linkEmployeeCompetence(amina, airConditioningSkill, "INTERMEDIAIRE", "Formation climatisation", LocalDate.now().plusYears(1));
        linkEmployeeCompetence(nabil, electricalSkill, "DEBUTANT", "Formation à renouveler", LocalDate.now().minusDays(10));

        Chambre room401 = room("401", "Suite Démo Active", 4, 2, StatutChambre.OCCUPEE);
        Chambre room402 = room("402", "Suite Démo Future", 4, 2, StatutChambre.DISPONIBLE);
        Chambre room403 = room("403", "Chambre Démo Historique", 4, 2, StatutChambre.DISPONIBLE);
        Chambre room404 = room("404", "Chambre Démo Archivage", 4, 2, StatutChambre.OCCUPEE);

        Reservation activeStay = reservation(activeClient, room401, "DEMO-SEJOUR-ACTIF", LocalDate.now().minusDays(2), LocalDate.now().plusDays(7), StatutReservation.EN_COURS);
        Reservation archivedStay = reservation(archivedClient, room404, "DEMO-CLIENT-ARCHIVE", LocalDate.now().minusDays(5), LocalDate.now().plusDays(2), StatutReservation.EN_COURS);
        Reservation futureStay = reservation(futureClient, room402, "DEMO-SEJOUR-FUTUR", LocalDate.now().plusDays(10), LocalDate.now().plusDays(15), StatutReservation.CONFIRMEE);
        Reservation pastStay = reservation(pastClient, room403, "DEMO-SEJOUR-PASSE", LocalDate.now().minusDays(20), LocalDate.now().minusDays(15), StatutReservation.TERMINEE);

        token("QR-DEMO-ACTIF", activeStay, LocalDateTime.now().plusDays(7), false);
        token("QR-DEMO-ARCHIVE", archivedStay, LocalDateTime.now().plusDays(2), false);
        token("QR-DEMO-FUTUR", futureStay, LocalDateTime.now().plusDays(15), false);
        token("QR-DEMO-EXPIRE", pastStay, LocalDateTime.now().minusDays(14), false);
        token("QR-DEMO-REVOQUE", activeStay, LocalDateTime.now().plusDays(7), true);

        Demande pending = demand("DEMO-EN-ATTENTE-AUTO", activeClient, roomService, claire, null,
                StatutDemande.EN_ATTENTE, PrioriteDemande.NORMALE, 35, LocalDateTime.now().minusMinutes(2), "Demande disponible pour une prise en charge manuelle.");
        demand("DEMO-PRISE-EN-CHARGE", activeClient, breakfast, claire, lucas,
                StatutDemande.PRISE_EN_CHARGE, PrioriteDemande.HAUTE, 20, LocalDateTime.now().minusMinutes(10), "Demande affectée à un agent.");
        demand("DEMO-EN-COURS", activeClient, cleaning, claire, yasmine,
                StatutDemande.EN_COURS, PrioriteDemande.NORMALE, 30, LocalDateTime.now().minusMinutes(45), "Intervention en cours.");
        demand("DEMO-TERMINEE", activeClient, roomService, claire, lucas,
                StatutDemande.TERMINEE, PrioriteDemande.NORMALE, 35, LocalDateTime.now().minusDays(1), "Demande terminée avec succès.");
        demand("DEMO-REJETEE", activeClient, laundry, claire, null,
                StatutDemande.REJETEE, PrioriteDemande.HAUTE, 180, LocalDateTime.now().minusHours(3), "Service indisponible sur ce créneau.");
        demand("DEMO-ANNULEE", activeClient, wakeUp, claire, null,
                StatutDemande.ANNULEE, PrioriteDemande.BASSE, 10, LocalDateTime.now().minusHours(2), "Annulée par le client.");
        demand("DEMO-RETARD", activeClient, breakfast, claire, lucas,
                StatutDemande.EN_COURS, PrioriteDemande.HAUTE, 20, LocalDateTime.now().minusMinutes(70), "Retard simple à vérifier.");
        demand("DEMO-RETARD-CRITIQUE", activeClient, technical, claire, amina,
                StatutDemande.EN_COURS, PrioriteDemande.URGENTE, 15, LocalDateTime.now().minusMinutes(120), "Retard critique à notifier au client.");
        demand("DEMO-SUPERVISEUR", activeClient, shuttle, claire, null,
                StatutDemande.EN_ATTENTE, PrioriteDemande.HAUTE, 45, LocalDateTime.now().minusMinutes(4), "Demande nécessitant la validation d'un superviseur.");
        demand("DEMO-SANS-EMPLOYE", activeClient, technical, claire, null,
                StatutDemande.EN_ATTENTE, PrioriteDemande.URGENTE, 25, LocalDateTime.now().minusMinutes(3), "Aucun agent disponible à traiter.");
        demand("DEMO-ANNULATION-5-MIN", activeClient, spa, claire, null,
                StatutDemande.EN_ATTENTE, PrioriteDemande.NORMALE, 30, LocalDateTime.now(), "Fenêtre d'annulation visible dans cinq minutes.", 5);

        addNotification("DEMO-NOTIF-CLIENT", activeClient, pending, "Nouvelle demande enregistrée", "Votre demande est en attente d'affectation.", false);
        addNotification("DEMO-NOTIF-RETARD", activeClient, findDemand("DEMO-RETARD"), "Demande en retard", "Le délai prévu pour votre demande est dépassé.", false);
        addNotification("DEMO-NOTIF-CRITIQUE", activeClient, findDemand("DEMO-RETARD-CRITIQUE"), "Retard critique", "La réception a été alertée et suit votre demande.", false);
        addNotification("DEMO-NOTIF-RECEPTION", claire, findDemand("DEMO-SANS-EMPLOYE"), "Aucun employé disponible", "La demande urgente reste en attente d'affectation.", false);
        addNotification("DEMO-NOTIF-LUE", activeClient, findDemand("DEMO-TERMINEE"), "Demande terminée", "Votre prestation est terminée.", true);

        System.out.println("Jeu de données DEMO chargé. QR actif : QR-DEMO-ACTIF");
    }

    private Departement department(String name) {
        return departementRepository.findByNom(name)
                .orElseThrow(() -> new IllegalStateException("Département manquant dans data.sql : " + name));
    }

    private Agent agent(String email, String nom, String prenom, String poste, Departement department, boolean available) {
        Agent agent = agentRepository.findById(utilisateurId(email)).orElseGet(Agent::new);
        fillUser(agent, email, nom, prenom, Role.EMPLOYE, DEMO_PASSWORD);
        agent.setPoste(poste);
        agent.setDepartement(department);
        agent.setHeureDebut(LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT));
        agent.setHeureFin(LocalDateTime.of(LocalDate.now(), LocalTime.MAX));
        agent.setDisponible(available);
        return agentRepository.save(agent);
    }

    private Personnel personnel(String email, String nom, String prenom, String poste, Departement department) {
        Personnel personnel = personnelRepository.findById(utilisateurId(email)).orElseGet(Personnel::new);
        fillUser(personnel, email, nom, prenom, Role.PERSONNEL, DEMO_PASSWORD);
        personnel.setPoste(poste);
        personnel.setDepartement(department);
        personnel.setHeureDebut(LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT));
        personnel.setHeureFin(LocalDateTime.of(LocalDate.now(), LocalTime.MAX));
        personnel.setAccess(true);
        personnel.setNiveauAcces("SUPERVISEUR_DEPARTEMENT");
        return personnelRepository.save(personnel);
    }

    private Receptionniste receptionist(String email, String nom, String prenom, String poste, Departement department) {
        Receptionniste receptionist = receptionnisteRepository.findById(utilisateurId(email)).orElseGet(Receptionniste::new);
        fillUser(receptionist, email, nom, prenom, Role.RECEPTIONNISTE, DEMO_PASSWORD);
        receptionist.setPoste(poste);
        receptionist.setDepartement(department);
        receptionist.setHeureDebut(LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT));
        receptionist.setHeureFin(LocalDateTime.of(LocalDate.now(), LocalTime.MAX));
        receptionist.setPosteReception(poste);
        receptionist.setExtensionTelephonique("10" + Math.abs(email.hashCode() % 100));
        return receptionnisteRepository.save(receptionist);
    }

    private Client client(String email, String nom, String prenom, boolean active, boolean notifications) {
        Client client = clientRepository.findByEmail(email).orElseGet(Client::new);
        fillUser(client, email, nom, prenom, Role.CLIENT, CLIENT_PASSWORD);
        client.setActif(active);
        client.setReservationStatut(active);
        client.setLanguePreferee("FR");
        client.setPreferenceNotification(notifications);
        return clientRepository.save(client);
    }

    private void fillUser(Utilisateur user, String email, String nom, String prenom, Role role, String password) {
        user.setEmail(email);
        user.setNom(nom);
        user.setPrenom(prenom);
        user.setMotDePasse(password);
        user.setTel("+212600000000");
        user.setRole(role);
        user.setActif(true);
    }

    private Long utilisateurId(String email) {
        return utilisateurRepository.findByEmail(email).map(Utilisateur::getIdUtilisateur).orElse(-1L);
    }

    private com.hotelservicesbackend.entity.Service service(String name, Departement department, boolean supervision, int cancellationMinutes, int estimatedMinutes) {
        com.hotelservicesbackend.entity.Service service = serviceRepository.findAll().stream()
                .filter(item -> name.equals(item.getNom()))
                .findFirst()
                .orElseGet(com.hotelservicesbackend.entity.Service::new);
        service.setNom(name);
        service.setDescription("Prestation de démonstration " + name + ".");
        service.setCategorie(name);
        service.setDureeEstimee(estimatedMinutes);
        service.setDelaiAnnulationMinutes(cancellationMinutes);
        service.setDisponibilite(true);
        service.setNecessiteSupervision(supervision);
        service.setDepartement(department);
        return serviceRepository.save(service);
    }

    private Competence competence(String name, String description) {
        Competence competence = competenceRepository.findByNomIgnoreCase(name).orElseGet(Competence::new);
        competence.setNom(name);
        competence.setDescription(description);
        return competenceRepository.save(competence);
    }

    private void linkEmployeeCompetence(Employe employee, Competence competence, String level, String certification, LocalDate expiration) {
        EmployeCompetence link = employeCompetenceRepository
                .findByEmploye_IdUtilisateurAndCompetence_IdCompetence(employee.getIdUtilisateur(), competence.getIdCompetence())
                .orElseGet(EmployeCompetence::new);
        link.setEmploye(employee);
        link.setCompetence(competence);
        link.setNiveau(level);
        link.setCertification(certification);
        link.setDateExpiration(expiration);
        employeCompetenceRepository.save(link);
    }

    private void linkServiceCompetence(com.hotelservicesbackend.entity.Service service, Competence competence, String minimum, boolean required) {
        ServiceCompetence link = serviceCompetenceRepository
                .findByService_IdServiceAndCompetence_IdCompetence(service.getIdService(), competence.getIdCompetence())
                .orElseGet(ServiceCompetence::new);
        link.setService(service);
        link.setCompetence(competence);
        link.setNiveauMinimum(minimum);
        link.setObligatoire(required);
        serviceCompetenceRepository.save(link);
    }

    private Chambre room(String number, String type, int floor, int capacity, StatutChambre status) {
        Chambre room = chambreRepository.findByNumChambre(number).orElseGet(Chambre::new);
        room.setNumChambre(number);
        room.setTypeChambre(type);
        room.setEtage(floor);
        room.setCapacite(capacity);
        room.setStatut(status);
        return chambreRepository.save(room);
    }

    private Reservation reservation(Client client, Chambre room, String seedKey, LocalDate start, LocalDate end, StatutReservation status) {
        Reservation reservation = reservationRepository.findByClient_IdUtilisateur(client.getIdUtilisateur()).stream()
                .filter(item -> seedKey.equals(item.getTypeReservation()))
                .findFirst()
                .orElseGet(Reservation::new);
        reservation.setClient(client);
        reservation.setChambre(room);
        reservation.setTypeReservation(seedKey);
        reservation.setDateDebut(start);
        reservation.setDateFin(end);
        reservation.setStatut(status);
        return reservationRepository.save(reservation);
    }

    private void token(String value, Reservation reservation, LocalDateTime expiration, boolean revoked) {
        ClientAccessToken token = clientAccessTokenRepository.findByTokenHash(value).orElseGet(ClientAccessToken::new);
        token.setTokenHash(value);
        token.setReservation(reservation);
        token.setDateCreation(LocalDateTime.now());
        token.setDateExpiration(expiration);
        token.setRevoked(revoked);
        clientAccessTokenRepository.save(token);
    }

    private Demande demand(String reference, Client client, com.hotelservicesbackend.entity.Service service,
                           Receptionniste receptionist, Employe assigned, StatutDemande status,
                           PrioriteDemande priority, int estimatedMinutes, LocalDateTime created, String comment) {
        return demand(reference, client, service, receptionist, assigned, status, priority, estimatedMinutes, created, comment, service.getDelaiAnnulationMinutes());
    }

    private Demande demand(String reference, Client client, com.hotelservicesbackend.entity.Service service,
                           Receptionniste receptionist, Employe assigned, StatutDemande status,
                           PrioriteDemande priority, int estimatedMinutes, LocalDateTime created,
                           String comment, int cancellationMinutes) {
        Demande demand = demandeRepository.findByReferenceDemande(reference).orElseGet(Demande::new);
        demand.setReferenceDemande(reference);
        demand.setClient(client);
        demand.setService(service);
        demand.setReceptionniste(receptionist);
        demand.setEmployeAssigne(assigned);
        demand.setStatut(status);
        demand.setPriorite(priority);
        demand.setTempsTraitementEstime(estimatedMinutes);
        demand.setDateCreation(created);
        demand.setDateModification(created);
        demand.setCommentairesClient(comment);
        demand.setLimiteAnnulation(created.plusMinutes(cancellationMinutes).atZone(HotelTime.ZONE_ID).toInstant());
        if (status == StatutDemande.EN_COURS) {
            demand.setDatePriseEnCharge(created.plusMinutes(2));
            demand.setDateDebutTraitement(created.plusMinutes(5));
        }
        if (status == StatutDemande.TERMINEE) {
            demand.setDatePriseEnCharge(created.plusMinutes(2));
            demand.setDateDebutTraitement(created.plusMinutes(5));
            demand.setDateResolution(created.plusMinutes(estimatedMinutes));
            demand.setDateCloture(created.plusMinutes(estimatedMinutes + 5));
            demand.setTempsTraitementReel(estimatedMinutes);
        }
        if (status == StatutDemande.REJETEE) demand.setMotifRejet(comment);
        if (status == StatutDemande.ANNULEE) demand.setMotifAnnulation(comment);

        Demande saved = demandeRepository.save(demand);
        if (assigned != null && affectationRepository.findByDemande_IdDemande(saved.getIdDemande()).isEmpty()) {
            Affectation affectation = new Affectation();
            affectation.setDemande(saved);
            affectation.setEmploye(assigned);
            if (assigned instanceof Agent agent) affectation.setAgent(agent);
            affectation.setReceptionniste(receptionist);
            affectation.setAssigneur(receptionist);
            affectationRepository.save(affectation);
        }
        if (historiqueDemandeRepository.findByDemande_IdDemandeOrderByDateChangementAsc(saved.getIdDemande()).isEmpty()) {
            HistoriqueDemande history = new HistoriqueDemande();
            history.setDemande(saved);
            history.setNouveauStatut(status);
            history.setDateChangement(created);
            history.setAuteur("SEEDER_DEMO");
            history.setCommentaire(comment);
            historiqueDemandeRepository.save(history);
        }
        return saved;
    }

    private Demande findDemand(String reference) {
        return demandeRepository.findByReferenceDemande(reference).orElseThrow();
    }

    private void addNotification(String key, Utilisateur user, Demande demand, String title, String message, boolean read) {
        if (notificationRepository.findAll().stream().anyMatch(item -> key.equals(item.getCleAlerte()))) return;
        Notification notification = new Notification();
        notification.setCleAlerte(key);
        notification.setUtilisateur(user);
        notification.setDemande(demand);
        notification.setTitre(title);
        notification.setMessage(message);
        notification.setDateCreation(LocalDateTime.now());
        notification.setDateEnvoi(LocalDateTime.now());
        notification.setDateLecture(read ? LocalDateTime.now() : null);
        notification.setStatutEnvoi(read ? StatutNotification.LUE : StatutNotification.ENVOYEE);
        notificationRepository.save(notification);
    }
}
