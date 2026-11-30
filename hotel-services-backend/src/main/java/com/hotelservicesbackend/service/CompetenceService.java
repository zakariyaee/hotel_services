package com.hotelservicesbackend.service;

import com.hotelservicesbackend.dto.competence.*;
import com.hotelservicesbackend.entity.Competence;
import com.hotelservicesbackend.entity.Employe;
import com.hotelservicesbackend.entity.EmployeCompetence;
import com.hotelservicesbackend.entity.Service;
import com.hotelservicesbackend.entity.ServiceCompetence;
import com.hotelservicesbackend.repository.CompetenceRepository;
import com.hotelservicesbackend.repository.EmployeCompetenceRepository;
import com.hotelservicesbackend.repository.EmployeRepository;
import com.hotelservicesbackend.repository.ServiceCompetenceRepository;
import com.hotelservicesbackend.repository.ServiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@org.springframework.stereotype.Service
@Transactional
public class CompetenceService {

    private final CompetenceRepository competenceRepository;
    private final EmployeCompetenceRepository employeCompetenceRepository;
    private final EmployeRepository employeRepository;
    private final ServiceCompetenceRepository serviceCompetenceRepository;
    private final ServiceRepository serviceRepository;

    public CompetenceService(CompetenceRepository competenceRepository,
                             EmployeCompetenceRepository employeCompetenceRepository,
                             EmployeRepository employeRepository,
                             ServiceCompetenceRepository serviceCompetenceRepository,
                             ServiceRepository serviceRepository) {
        this.competenceRepository = competenceRepository;
        this.employeCompetenceRepository = employeCompetenceRepository;
        this.employeRepository = employeRepository;
        this.serviceCompetenceRepository = serviceCompetenceRepository;
        this.serviceRepository = serviceRepository;
    }

    @Transactional(readOnly = true)
    public List<CompetenceResponse> findAll() {
        return competenceRepository.findAll().stream().map(this::toResponse).toList();
    }

    public CompetenceResponse create(CompetenceRequest request) {
        String nom = request.nom().trim();
        competenceRepository.findByNomIgnoreCase(nom).ifPresent(existing -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette compétence existe déjà.");
        });
        Competence competence = new Competence();
        competence.setNom(nom);
        competence.setDescription(blankToNull(request.description()));
        return toResponse(competenceRepository.save(competence));
    }

    public CompetenceResponse update(Long id, CompetenceRequest request) {
        Competence competence = getCompetence(id);
        competenceRepository.findByNomIgnoreCase(request.nom().trim())
                .filter(existing -> !existing.getIdCompetence().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette compétence existe déjà.");
                });
        competence.setNom(request.nom().trim());
        competence.setDescription(blankToNull(request.description()));
        return toResponse(competenceRepository.save(competence));
    }

    public void delete(Long id) {
        Competence competence = getCompetence(id);
        if (employeCompetenceRepository.existsByCompetence_IdCompetence(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de supprimer une compétence déjà attribuée à un employé.");
        }
        competenceRepository.delete(competence);
    }

    @Transactional(readOnly = true)
    public List<EmployeCompetenceResponse> findForEmployee(Long employeeId) {
        getEmployee(employeeId);
        return employeCompetenceRepository.findByEmploye_IdUtilisateur(employeeId)
                .stream().map(this::toEmployeeResponse).toList();
    }

    public EmployeCompetenceResponse assignToEmployee(Long employeeId, EmployeCompetenceRequest request) {
        Employe employee = getEmployee(employeeId);
        Competence competence = getCompetence(request.idCompetence());
        EmployeCompetence link = employeCompetenceRepository
                .findByEmploye_IdUtilisateurAndCompetence_IdCompetence(employeeId, request.idCompetence())
                .orElseGet(EmployeCompetence::new);
        link.setEmploye(employee);
        link.setCompetence(competence);
        link.setNiveau(request.niveau().trim());
        link.setCertification(blankToNull(request.certification()));
        link.setDateExpiration(request.dateExpiration());
        return toEmployeeResponse(employeCompetenceRepository.save(link));
    }

    public void removeFromEmployee(Long employeeId, Long competenceId) {
        getEmployee(employeeId);
        EmployeCompetence link = employeCompetenceRepository
                .findByEmploye_IdUtilisateurAndCompetence_IdCompetence(employeeId, competenceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compétence non attribuée à cet employé."));
        employeCompetenceRepository.delete(link);
    }

    @Transactional(readOnly = true)
    public List<ServiceCompetenceResponse> findRequiredForService(Long serviceId) {
        getService(serviceId);
        return serviceCompetenceRepository.findByService_IdService(serviceId)
                .stream().map(this::toServiceResponse).toList();
    }

    public ServiceCompetenceResponse requireForService(Long serviceId, ServiceCompetenceRequest request) {
        Service service = getService(serviceId);
        Competence competence = getCompetence(request.idCompetence());
        ServiceCompetence link = serviceCompetenceRepository
                .findByService_IdServiceAndCompetence_IdCompetence(serviceId, request.idCompetence())
                .orElseGet(ServiceCompetence::new);
        link.setService(service);
        link.setCompetence(competence);
        link.setNiveauMinimum(request.niveauMinimum() == null || request.niveauMinimum().isBlank()
                ? "DEBUTANT" : request.niveauMinimum().trim().toUpperCase());
        link.setObligatoire(request.obligatoire() == null || request.obligatoire());
        return toServiceResponse(serviceCompetenceRepository.save(link));
    }

    public void removeFromService(Long serviceId, Long competenceId) {
        getService(serviceId);
        ServiceCompetence link = serviceCompetenceRepository
                .findByService_IdServiceAndCompetence_IdCompetence(serviceId, competenceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compétence non requise par ce service."));
        serviceCompetenceRepository.delete(link);
    }

    private Competence getCompetence(Long id) {
        return competenceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compétence introuvable."));
    }

    private Employe getEmployee(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employé introuvable."));
    }

    private Service getService(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service introuvable."));
    }

    private CompetenceResponse toResponse(Competence competence) {
        return new CompetenceResponse(competence.getIdCompetence(), competence.getNom(), competence.getDescription());
    }

    private EmployeCompetenceResponse toEmployeeResponse(EmployeCompetence link) {
        return new EmployeCompetenceResponse(
                link.getIdEmployeCompetence(),
                link.getCompetence().getIdCompetence(),
                link.getCompetence().getNom(),
                link.getNiveau(),
                link.getCertification(),
                link.getDateExpiration()
        );
    }

    private ServiceCompetenceResponse toServiceResponse(ServiceCompetence link) {
        return new ServiceCompetenceResponse(
                link.getIdServiceCompetence(),
                link.getCompetence().getIdCompetence(),
                link.getCompetence().getNom(),
                link.getNiveauMinimum(),
                link.isObligatoire()
        );
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
