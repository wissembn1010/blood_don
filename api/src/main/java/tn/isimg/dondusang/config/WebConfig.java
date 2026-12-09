package tn.isimg.dondusang.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import tn.isimg.dondusang.model.GroupeSanguin;

/**
 * Permet d'écrire ?groupe=O- ou ?groupe=A%2B (ou ?groupe=A_POSITIF) dans les paramètres de requête.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, GroupeSanguin.class, GroupeSanguin::fromValue);
    }
}
