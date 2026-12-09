package tn.isimg.dondusang.service;

import org.springframework.stereotype.Service;
import tn.isimg.dondusang.dto.DonRequest;
import tn.isimg.dondusang.exception.BusinessRuleException;
import tn.isimg.dondusang.exception.ResourceNotFoundException;
import tn.isimg.dondusang.model.Don;
import tn.isimg.dondusang.model.Donneur;
import tn.isimg.dondusang.repository.DonRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Couche service : enregistrement des dons avec contrôle des règles d'éligibilité.
 */
@Service
public class DonService {

    private final DonRepository donRepository;
    private final DonneurService donneurService;

    public DonService(DonRepository donRepository, DonneurService donneurService) {
        this.donRepository = donRepository;
        this.donneurService = donneurService;
    }

    public List<Don> lister() {
        return donRepository.findAll();
    }

    public Don consulter(Long id) {
        return donRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DON_INTROUVABLE",
                        "Aucun don avec l'identifiant " + id));
    }

    public List<Don> historique(Long donneurId) {
        donneurService.trouver(donneurId);
        return donRepository.findByDonneurId(donneurId);
    }

    /**
     * Enregistre un don après vérification : donneur existant, âge autorisé à la date du don,
     * délai minimal respecté depuis le dernier don. Met à jour la date du dernier don du donneur.
     */
    public Don enregistrer(DonRequest req) {
        Donneur donneur = donneurService.trouver(req.donneurId());
        LocalDate dateDon = req.dateDon();

        if (!RegleEligibilite.ageAutorise(donneur, dateDon)) {
            throw new BusinessRuleException("AGE_NON_AUTORISE",
                    "Le donneur n'a pas l'âge requis (" + RegleEligibilite.AGE_MIN + "-" +
                            RegleEligibilite.AGE_MAX + " ans) à la date du don");
        }
        LocalDate dernier = donneur.getDateDernierDon();
        if (dernier != null) {
            LocalDate minimum = dernier.plusDays(RegleEligibilite.delaiJours(donneur.getSexe()));
            if (dateDon.isBefore(minimum)) {
                throw new BusinessRuleException("DELAI_NON_RESPECTE",
                        "Dernier don le " + dernier + " : délai minimal de " +
                                RegleEligibilite.delaiJours(donneur.getSexe()) +
                                " jours, prochain don possible à partir du " + minimum);
            }
        }

        Don don = new Don();
        don.setDonneurId(donneur.getId());
        don.setDateDon(dateDon);
        don.setVolumeMl(req.volumeMl());
        don.setLieu(req.lieu().trim());
        don.setRemarque(req.remarque());
        Don saved = donRepository.save(don);

        donneur.setDateDernierDon(dateDon);
        donneurService.enregistrer(donneur);
        return saved;
    }

    /** Annule un don (saisie erronée) et recalcule la date du dernier don du donneur. */
    public void supprimer(Long id) {
        Don don = consulter(id);
        donRepository.deleteById(id);
        Donneur donneur = donneurService.trouver(don.getDonneurId());
        LocalDate dernier = donRepository.findByDonneurId(donneur.getId()).stream()
                .map(Don::getDateDon)
                .max(Comparator.naturalOrder())
                .orElse(null);
        donneur.setDateDernierDon(dernier);
        donneurService.enregistrer(donneur);
    }
}
