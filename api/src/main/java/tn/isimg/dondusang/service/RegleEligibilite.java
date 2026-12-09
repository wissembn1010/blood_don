package tn.isimg.dondusang.service;

import tn.isimg.dondusang.model.Donneur;
import tn.isimg.dondusang.model.Sexe;

import java.time.LocalDate;
import java.time.Period;

/**
 * Règles métier du don de sang total appliquées par le service.
 * <ul>
 *   <li>Âge autorisé : 18 à 65 ans.</li>
 *   <li>Délai minimal entre deux dons : 90 jours pour un homme, 120 jours pour une femme.</li>
 * </ul>
 * Ces valeurs sont des constantes pédagogiques, faciles à ajuster selon les consignes du centre de transfusion.
 */
public final class RegleEligibilite {

    public static final int AGE_MIN = 18;
    public static final int AGE_MAX = 65;
    public static final int DELAI_HOMME_JOURS = 90;
    public static final int DELAI_FEMME_JOURS = 120;

    private RegleEligibilite() {
    }

    public static int age(LocalDate dateNaissance, LocalDate aujourdHui) {
        return Period.between(dateNaissance, aujourdHui).getYears();
    }

    public static int delaiJours(Sexe sexe) {
        return sexe == Sexe.F ? DELAI_FEMME_JOURS : DELAI_HOMME_JOURS;
    }

    /** Première date possible pour le prochain don (aujourd'hui si aucun don antérieur). */
    public static LocalDate prochaineDateDon(Donneur d, LocalDate aujourdHui) {
        if (d.getDateDernierDon() == null) {
            return aujourdHui;
        }
        LocalDate date = d.getDateDernierDon().plusDays(delaiJours(d.getSexe()));
        return date.isBefore(aujourdHui) ? aujourdHui : date;
    }

    public static boolean ageAutorise(Donneur d, LocalDate jour) {
        int age = age(d.getDateNaissance(), jour);
        return age >= AGE_MIN && age <= AGE_MAX;
    }

    public static boolean estEligible(Donneur d, LocalDate aujourdHui) {
        return ageAutorise(d, aujourdHui) && !prochaineDateDon(d, aujourdHui).isAfter(aujourdHui);
    }
}
