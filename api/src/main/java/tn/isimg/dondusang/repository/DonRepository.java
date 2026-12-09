package tn.isimg.dondusang.repository;

import org.springframework.stereotype.Repository;
import tn.isimg.dondusang.model.Don;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Stockage en mémoire des dons. */
@Repository
public class DonRepository {

    private final Map<Long, Don> dons = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public List<Don> findAll() {
        return dons.values().stream().sorted(Comparator.comparing(Don::getId)).toList();
    }

    public Optional<Don> findById(Long id) {
        return Optional.ofNullable(dons.get(id));
    }

    public List<Don> findByDonneurId(Long donneurId) {
        return dons.values().stream()
                .filter(d -> d.getDonneurId().equals(donneurId))
                .sorted(Comparator.comparing(Don::getDateDon).reversed())
                .toList();
    }

    public Don save(Don don) {
        if (don.getId() == null) {
            don.setId(sequence.incrementAndGet());
        }
        dons.put(don.getId(), don);
        return don;
    }

    public void deleteById(Long id) {
        dons.remove(id);
    }

    public void deleteByDonneurId(Long donneurId) {
        dons.values().removeIf(d -> d.getDonneurId().equals(donneurId));
    }
}
