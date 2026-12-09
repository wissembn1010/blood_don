package tn.isimg.dondusang.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Personnalisation de la documentation OpenAPI : titre, version, description et schéma de sécurité Basic.
 * Documentation JSON : /v3/api-docs — Interface : /swagger-ui/index.html
 */
@Configuration
public class OpenApiConfig {

    public static final String BASIC_AUTH = "basicAuth";

    @Bean
    public OpenAPI donDuSangOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ISIMG Don du Sang — API REST")
                        .version("1.0.0")
                        .description("""
                                Service Web RESTful de gestion des donneurs de sang de l'Institut Supérieur \
                                d'Informatique et de Multimédia de Gabès (ISIMG).

                                Il permet d'inscrire les étudiants, enseignants et personnels volontaires, \
                                d'enregistrer leurs dons lors des collectes organisées à l'institut, de vérifier \
                                leur éligibilité et de retrouver rapidement des donneurs compatibles en cas d'urgence.

                                **Authentification** : HTTP Basic. Utilisez le bouton *Authorize*.
                                - `admin` / `admin123` : lecture et écriture (rôle ADMIN)
                                - `consultant` / `consult123` : lecture seule (rôle CONSULTANT)
                                """)
                        .contact(new Contact().name("Projet SOA — LSIM3, ISIMG"))
                        .license(new License().name("Usage pédagogique")))
                .components(new Components().addSecuritySchemes(BASIC_AUTH,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")
                                .description("Identifiants de test : admin/admin123 ou consultant/consult123")))
                .addSecurityItem(new SecurityRequirement().addList(BASIC_AUTH));
    }
}
