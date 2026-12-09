package tn.isimg.dondusang.repository;

import org.springframework.stereotype.Repository;
import tn.isimg.dondusang.model.Donneur;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Stockage en mémoire des donneurs (autorisé par le cahier des charges : aucune base de données).
 * ConcurrentHashMap + AtomicLong garantissent un accès sûr depuis plusieurs requêtes simultanées.
 */
@Repository
public class DonneurRepository {

    private final Map<Long, Donneur> donneurs = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public List<Donneur> findAll() {
        return donneurs.values().stream()
                .sorted(Comparator.comparing(Donneur::getId))
                .toList();
    }

    public Optional<Donneur> findById(Long id) {
        return Optional.ofNullable(donneurs.get(id));
    }

    /** Attribue l'identifiant côté serveur lors de la création. */
    public Donneur save(Donneur donneur) {
        if (donneur.getId() == null) {
            donneur.setId(sequence.incrementAndGet());
        }
        donneurs.put(donneur.getId(), donneur);
        return donneur;
    }

    public boolean existsById(Long id) {
        return donneurs.containsKey(id);
    }

    public void deleteById(Long id) {
        donneurs.remove(id);
    }

    public Optional<Donneur> findByCin(String cin) {
        return donneurs.values().stream().filter(d -> d.getCin().equals(cin)).findFirst();
    }

    public Optional<Donneur> findByEmail(String email) {
        return donneurs.values().stream().filter(d -> d.getEmail().equalsIgnoreCase(email)).findFirst();
    }
}
