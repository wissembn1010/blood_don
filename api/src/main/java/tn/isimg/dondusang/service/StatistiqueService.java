package tn.isimg.dondusang.service;

import org.springframework.stereotype.Service;
import tn.isimg.dondusang.dto.StatistiquesResponse;
import tn.isimg.dondusang.model.Don;
import tn.isimg.dondusang.model.Donneur;
import tn.isimg.dondusang.model.GroupeSanguin;
import tn.isimg.dondusang.model.Statut;
import tn.isimg.dondusang.repository.DonRepository;
import tn.isimg.dondusang.repository.DonneurRepository;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatistiqueService {

    private final DonneurRepository donneurRepository;
    private final DonRepository donRepository;

    public StatistiqueService(DonneurRepository donneurRepository, DonRepository donRepository) {
        this.donneurRepository = donneurRepository;
        this.donRepository = donRepository;
    }

    public StatistiquesResponse calculer() {
        LocalDate today = LocalDate.now();
        List<Donneur> donneurs = donneurRepository.findAll();
        List<Don> dons = donRepository.findAll();

        Map<String, Long> parGroupe = new LinkedHashMap<>();
        for (GroupeSanguin g : GroupeSanguin.values()) {
            parGroupe.put(g.getLabel(), donneurs.stream().filter(d -> d.getGroupeSanguin() == g).count());
        }
        Map<String, Long> parStatut = new LinkedHashMap<>();
        for (Statut s : Statut.values()) {
            parStatut.put(s.name(), donneurs.stream().filter(d -> d.getStatut() == s).count());
        }
        return new StatistiquesResponse(
                donneurs.size(),
                donneurs.stream().filter(d -> RegleEligibilite.estEligible(d, today)).count(),
                dons.size(),
                dons.stream().mapToLong(Don::getVolumeMl).sum(),
                parGroupe,
                parStatut);
    }
}
