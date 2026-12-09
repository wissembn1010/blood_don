package tn.isimg.dondusang;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests d'intégration : CRUD, codes HTTP, erreurs, sécurité et règles métier.
 * Profil "test" : pas de données de démonstration, chaque test repart d'un contexte vierge.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class DonDuSangApiTest {

    private static final RequestPostProcessor ADMIN = httpBasic("admin", "admin123");
    private static final RequestPostProcessor CONSULTANT = httpBasic("consultant", "consult123");

    @Autowired
    private MockMvc mvc;

    private String donneurJson(String cin, String email, String groupe, String sexe, String naissance) {
        return """
                {"nom":"Ben Ali","prenom":"Salma","cin":"%s","email":"%s","telephone":"98111222",
                 "groupeSanguin":"%s","sexe":"%s","dateNaissance":"%s","statut":"ETUDIANT","niveau":"LSIM3"}
                """.formatted(cin, email, groupe, sexe, naissance);
    }

    private long creerDonneur(String cin, String email, String groupe, String sexe) throws Exception {
        MvcResult r = mvc.perform(post("/api/donneurs").with(ADMIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(donneurJson(cin, email, groupe, sexe, "2003-04-10")))
                .andExpect(status().isCreated())
                .andReturn();
        String body = r.getResponse().getContentAsString();
        return Long.parseLong(body.replaceAll(".*\"id\":(\\d+).*", "$1").trim());
    }

    // ---------------- CRUD ----------------

    @Test
    void cycleCrudComplet() throws Exception {
        mvc.perform(get("/api/donneurs").with(ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(post("/api/donneurs").with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                        .content(donneurJson("12345678", "salma@isimg.tn", "O-", "F", "2003-04-10")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/donneurs/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.groupeSanguin").value("O-"))
                .andExpect(jsonPath("$.eligible").value(true));

        mvc.perform(get("/api/donneurs").with(ADMIN))
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(get("/api/donneurs/1").with(CONSULTANT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cin").value("12345678"));

        mvc.perform(put("/api/donneurs/1").with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                        .content(donneurJson("12345678", "salma.new@isimg.tn", "O-", "F", "2003-04-10")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("salma.new@isimg.tn"));

        mvc.perform(delete("/api/donneurs/1").with(ADMIN))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/donneurs/1").with(ADMIN))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("DONNEUR_INTROUVABLE"));
    }

    // ---------------- Erreurs ----------------

    @Test
    void corpsVideEtJsonMalForme() throws Exception {
        mvc.perform(post("/api/donneurs").with(ADMIN).contentType(MediaType.APPLICATION_JSON).content(""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("JSON_INVALIDE"));

        mvc.perform(post("/api/donneurs").with(ADMIN).contentType(MediaType.APPLICATION_JSON).content("{\"nom\": \"A\","))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("JSON_INVALIDE"));
    }

    @Test
    void donneesInvalides() throws Exception {
        String invalide = """
                {"nom":"","prenom":"S","cin":"12AB","email":"pas-un-email","telephone":"123",
                 "groupeSanguin":"O-","sexe":"F","dateNaissance":"2003-04-10","statut":"ETUDIANT"}
                """;
        mvc.perform(post("/api/donneurs").with(ADMIN).contentType(MediaType.APPLICATION_JSON).content(invalide))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ECHOUEE"))
                .andExpect(jsonPath("$.details", hasSize(6)));
    }

    @Test
    void groupeSanguinInconnu() throws Exception {
        mvc.perform(post("/api/donneurs").with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                        .content(donneurJson("12345678", "a@isimg.tn", "C+", "F", "2003-04-10")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALEUR_INVALIDE"));
    }

    @Test
    void donneurMineurRefuse() throws Exception {
        String naissance = LocalDate.now().minusYears(16).toString();
        mvc.perform(post("/api/donneurs").with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                        .content(donneurJson("12345678", "a@isimg.tn", "A+", "M", naissance)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("AGE_NON_AUTORISE"));
    }

    @Test
    void cinEnDouble() throws Exception {
        creerDonneur("12345678", "a@isimg.tn", "A+", "M");
        mvc.perform(post("/api/donneurs").with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                        .content(donneurJson("12345678", "b@isimg.tn", "A+", "M", "2003-04-10")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CIN_DEJA_UTILISE"));
    }

    @Test
    void modificationEtSuppressionSurIdInexistant() throws Exception {
        mvc.perform(put("/api/donneurs/999").with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                        .content(donneurJson("12345678", "a@isimg.tn", "A+", "M", "2003-04-10")))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/donneurs/999").with(ADMIN))
                .andExpect(status().isNotFound());
    }

    @Test
    void identifiantMalForme() throws Exception {
        mvc.perform(get("/api/donneurs/abc").with(ADMIN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRE_INVALIDE"));
    }

    @Test
    void acceptXmlNonSupporte() throws Exception {
        mvc.perform(get("/api/donneurs").with(ADMIN).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        mvc.perform(get("/api/donneurs").with(ADMIN).accept(MediaType.TEXT_XML))
                .andExpect(status().isNotAcceptable());
    }

    // ---------------- Sécurité ----------------

    @Test
    void sansIdentifiantsRetourne401() throws Exception {
        mvc.perform(get("/api/donneurs"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists("WWW-Authenticate"))
                .andExpect(jsonPath("$.code").value("NON_AUTHENTIFIE"));
    }

    @Test
    void mauvaisMotDePasseRetourne401() throws Exception {
        mvc.perform(get("/api/donneurs").with(httpBasic("admin", "faux")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void consultantNePeutPasEcrire() throws Exception {
        mvc.perform(post("/api/donneurs").with(CONSULTANT).contentType(MediaType.APPLICATION_JSON)
                        .content(donneurJson("12345678", "a@isimg.tn", "A+", "M", "2003-04-10")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCES_REFUSE"));
    }

    @Test
    void swaggerAccessibleSansAuthentification() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("ISIMG Don du Sang — API REST"));
    }

    // ---------------- Règles métier ----------------

    @Test
    void delaiEntreDeuxDonsEtEligibilite() throws Exception {
        long id = creerDonneur("12345678", "a@isimg.tn", "A+", "M");
        String don = """
                {"donneurId":%d,"dateDon":"%s","volumeMl":450,"lieu":"Collecte ISIMG"}
                """;
        mvc.perform(post("/api/dons").with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                        .content(don.formatted(id, LocalDate.now().minusDays(10))))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/dons").with(ADMIN).contentType(MediaType.APPLICATION_JSON)
                        .content(don.formatted(id, LocalDate.now())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DELAI_NON_RESPECTE"));

        mvc.perform(get("/api/donneurs/" + id + "/eligibilite").with(ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(false))
                .andExpect(jsonPath("$.joursRestants").value(80));
    }

    @Test
    void rechercheDonneursCompatibles() throws Exception {
        creerDonneur("11111111", "a@isimg.tn", "O-", "F");
        creerDonneur("22222222", "b@isimg.tn", "A+", "M");
        creerDonneur("33333333", "c@isimg.tn", "B+", "M");

        mvc.perform(get("/api/donneurs/compatibles").param("receveur", "A+").with(ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].groupeSanguin").value("A+"))
                .andExpect(jsonPath("$[1].groupeSanguin").value("O-"));
    }
}
