package tn.isimg.dondusang.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import tn.isimg.dondusang.dto.DonRequest;
import tn.isimg.dondusang.dto.DonneurRequest;
import tn.isimg.dondusang.model.GroupeSanguin;
import tn.isimg.dondusang.model.Sexe;
import tn.isimg.dondusang.model.Statut;
import tn.isimg.dondusang.service.DonService;
import tn.isimg.dondusang.service.DonneurService;

import java.time.LocalDate;

/**
 * Jeu de données de démonstration chargé au démarrage (stockage en mémoire).
 * Les dates sont relatives au jour courant pour que la démonstration reste valable.
 * Désactivé avec le profil "test".
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final DonneurService donneurService;
    private final DonService donService;
    private final int port;

    public DataInitializer(DonneurService donneurService, DonService donService,
                           @Value("${server.port:8080}") int port) {
        this.donneurService = donneurService;
        this.donService = donService;
        this.port = port;
    }

    @Override
    public void run(String... args) {
        LocalDate today = LocalDate.now();

        var d1 = donneurService.creer(new DonneurRequest("Ben Salah", "Amira", "11223344", "amira.bensalah@isimg.tn",
                "98123456", GroupeSanguin.O_NEGATIF, Sexe.F, LocalDate.of(2003, 5, 14),
                Statut.ETUDIANT, "LSIM3", null));
        var d2 = donneurService.creer(new DonneurRequest("Trabelsi", "Youssef", "22334455", "youssef.trabelsi@isimg.tn",
                "55234567", GroupeSanguin.A_POSITIF, Sexe.M, LocalDate.of(2002, 11, 2),
                Statut.ETUDIANT, "LSIM3", null));
        var d3 = donneurService.creer(new DonneurRequest("Gharbi", "Mohamed", "33445566", "mohamed.gharbi@isimg.tn",
                "22345678", GroupeSanguin.B_POSITIF, Sexe.M, LocalDate.of(1985, 3, 21),
                Statut.ENSEIGNANT, null, null));
        var d4 = donneurService.creer(new DonneurRequest("Jaziri", "Ines", "44556677", "ines.jaziri@isimg.tn",
                "94456789", GroupeSanguin.AB_POSITIF, Sexe.F, LocalDate.of(2004, 8, 9),
                Statut.ETUDIANT, "LISI2", null));
        var d5 = donneurService.creer(new DonneurRequest("Hammami", "Karim", "55667788", "karim.hammami@isimg.tn",
                "27567890", GroupeSanguin.O_POSITIF, Sexe.M, LocalDate.of(1990, 1, 30),
                Statut.PERSONNEL, null, null));
        donneurService.creer(new DonneurRequest("Mansouri", "Sarra", "66778899", "sarra.mansouri@isimg.tn",
                "50678901", GroupeSanguin.A_NEGATIF, Sexe.F, LocalDate.of(2003, 12, 5),
                Statut.ETUDIANT, "MRGL1", null));

        // Historique de dons : certains donneurs sont encore dans le délai de récupération
        donService.enregistrer(new DonRequest(d1.id(), today.minusDays(200), 450, "Collecte ISIMG - Hall principal", null));
        donService.enregistrer(new DonRequest(d2.id(), today.minusDays(30), 450, "Collecte ISIMG - Hall principal", "RAS"));
        donService.enregistrer(new DonRequest(d3.id(), today.minusDays(150), 450, "CRTS Gabès", null));
        donService.enregistrer(new DonRequest(d4.id(), today.minusDays(60), 400, "Collecte ISIMG - Hall principal", null));
        donService.enregistrer(new DonRequest(d5.id(), today.minusDays(95), 450, "CRTS Gabès", null));

        log.info("Données de démonstration chargées : 6 donneurs, 5 dons");
        log.info("Swagger UI : http://localhost:{}/swagger-ui/index.html", port);
    }
}
