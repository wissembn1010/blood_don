package tn.isimg.dondusang.service;

import org.springframework.stereotype.Service;
import tn.isimg.dondusang.dto.DonneurRequest;
import tn.isimg.dondusang.dto.DonneurResponse;
import tn.isimg.dondusang.dto.EligibiliteResponse;
import tn.isimg.dondusang.exception.BusinessRuleException;
import tn.isimg.dondusang.exception.ConflictException;
import tn.isimg.dondusang.exception.ResourceNotFoundException;
import tn.isimg.dondusang.model.Donneur;
import tn.isimg.dondusang.model.GroupeSanguin;
import tn.isimg.dondusang.model.Statut;
import tn.isimg.dondusang.repository.DonRepository;
import tn.isimg.dondusang.repository.DonneurRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Couche service : logique métier des donneurs (CRUD, contrôles, éligibilité, compatibilité).
 */
@Service
public class DonneurService {

    private final DonneurRepository donneurRepository;
    private final DonRepository donRepository;

    public DonneurService(DonneurRepository donneurRepository, DonRepository donRepository) {
        this.donneurRepository = donneurRepository;
        this.donRepository = donRepository;
    }

    /** Liste filtrable par groupe sanguin, statut et éligibilité. */
    public List<DonneurResponse> lister(GroupeSanguin groupe, Statut statut, Boolean eligible) {
        LocalDate today = LocalDate.now();
        Stream<Donneur> stream = donneurRepository.findAll().stream();
        if (groupe != null) {
            stream = stream.filter(d -> d.getGroupeSanguin() == groupe);
        }
        if (statut != null) {
            stream = stream.filter(d -> d.getStatut() == statut);
        }
        if (eligible != null) {
            stream = stream.filter(d -> RegleEligibilite.estEligible(d, today) == eligible);
        }
        return stream.map(this::toResponse).toList();
    }

    public DonneurResponse consulter(Long id) {
        return toResponse(trouver(id));
    }

    public DonneurResponse creer(DonneurRequest req) {
        verifierUnicite(req, null);
        Donneur d = new Donneur();
        appliquer(req, d);
        verifierAge(d);
        d.setDateInscription(LocalDate.now());
        return toResponse(donneurRepository.save(d));
    }

    public DonneurResponse modifier(Long id, DonneurRequest req) {
        Donneur d = trouver(id);
        verifierUnicite(req, id);
        Donneur candidat = new Donneur();
        appliquer(req, candidat);
        verifierAge(candidat);
        appliquer(req, d);
        return toResponse(donneurRepository.save(d));
    }

    /** Supprime le donneur et l'historique de ses dons. */
    public void supprimer(Long id) {
        trouver(id);
        donRepository.deleteByDonneurId(id);
        donneurRepository.deleteById(id);
    }

    public EligibiliteResponse eligibilite(Long id) {
        Donneur d = trouver(id);
        LocalDate today = LocalDate.now();
        String nomComplet = d.getPrenom() + " " + d.getNom();
        int age = RegleEligibilite.age(d.getDateNaissance(), today);
        if (!RegleEligibilite.ageAutorise(d, today)) {
            return new EligibiliteResponse(id, nomComplet, false, null, -1,
                    "Âge (" + age + " ans) hors de la tranche autorisée " +
                            RegleEligibilite.AGE_MIN + "-" + RegleEligibilite.AGE_MAX + " ans");
        }
        LocalDate prochaine = RegleEligibilite.prochaineDateDon(d, today);
        long jours = ChronoUnit.DAYS.between(today, prochaine);
        if (jours <= 0) {
            return new EligibiliteResponse(id, nomComplet, true, today, 0, "Le donneur peut donner aujourd'hui");
        }
        return new EligibiliteResponse(id, nomComplet, false, prochaine, jours,
                "Délai minimal de " + RegleEligibilite.delaiJours(d.getSexe()) +
                        " jours depuis le dernier don non écoulé");
    }

    /**
     * Recherche d'urgence : donneurs éligibles dont le sang est compatible avec le receveur.
     * Les donneurs du même groupe que le receveur sont proposés en premier.
     */
    public List<DonneurResponse> compatibles(GroupeSanguin receveur) {
        LocalDate today = LocalDate.now();
        return donneurRepository.findAll().stream()
                .filter(d -> d.getGroupeSanguin().peutDonnerA(receveur))
                .filter(d -> RegleEligibilite.estEligible(d, today))
                .sorted(Comparator.comparing((Donneur d) -> d.getGroupeSanguin() != receveur)
                        .thenComparing(Donneur::getId))
                .map(this::toResponse)
                .toList();
    }

    // ---------- Méthodes utilisées par DonService ----------

    Donneur trouver(Long id) {
        return donneurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DONNEUR_INTROUVABLE",
                        "Aucun donneur avec l'identifiant " + id));
    }

    void enregistrer(Donneur d) {
        donneurRepository.save(d);
    }

    // ---------- Méthodes internes ----------

    private void verifierAge(Donneur d) {
        int age = RegleEligibilite.age(d.getDateNaissance(), LocalDate.now());
        if (age < RegleEligibilite.AGE_MIN || age > RegleEligibilite.AGE_MAX) {
            throw new BusinessRuleException("AGE_NON_AUTORISE",
                    "Le donneur doit avoir entre " + RegleEligibilite.AGE_MIN + " et " +
                            RegleEligibilite.AGE_MAX + " ans (âge calculé : " + age + " ans)");
        }
    }

    private void verifierUnicite(DonneurRequest req, Long idCourant) {
        donneurRepository.findByCin(req.cin())
                .filter(existant -> !existant.getId().equals(idCourant))
                .ifPresent(existant -> {
                    throw new ConflictException("CIN_DEJA_UTILISE",
                            "Un donneur avec le CIN " + req.cin() + " existe déjà (id " + existant.getId() + ")");
                });
        donneurRepository.findByEmail(req.email())
                .filter(existant -> !existant.getId().equals(idCourant))
                .ifPresent(existant -> {
                    throw new ConflictException("EMAIL_DEJA_UTILISE",
                            "L'email " + req.email() + " est déjà utilisé (id " + existant.getId() + ")");
                });
    }

    private void appliquer(DonneurRequest req, Donneur d) {
        d.setNom(req.nom().trim());
        d.setPrenom(req.prenom().trim());
        d.setCin(req.cin());
        d.setEmail(req.email().trim().toLowerCase());
        d.setTelephone(req.telephone());
        d.setGroupeSanguin(req.groupeSanguin());
        d.setSexe(req.sexe());
        d.setDateNaissance(req.dateNaissance());
        d.setStatut(req.statut());
        d.setNiveau(req.niveau() == null || req.niveau().isBlank() ? null : req.niveau().trim());
        d.setDateDernierDon(req.dateDernierDon());
    }

    DonneurResponse toResponse(Donneur d) {
        LocalDate today = LocalDate.now();
        return new DonneurResponse(
                d.getId(), d.getNom(), d.getPrenom(), d.getCin(), d.getEmail(), d.getTelephone(),
                d.getGroupeSanguin(), d.getSexe(), d.getDateNaissance(),
                RegleEligibilite.age(d.getDateNaissance(), today),
                d.getStatut(), d.getNiveau(), d.getDateDernierDon(), d.getDateInscription(),
                RegleEligibilite.estEligible(d, today),
                RegleEligibilite.ageAutorise(d, today) ? RegleEligibilite.prochaineDateDon(d, today) : null);
    }
}
