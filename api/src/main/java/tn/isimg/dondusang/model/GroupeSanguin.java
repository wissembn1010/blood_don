package tn.isimg.dondusang.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

/**
 * Groupes sanguins (système ABO + Rhésus).
 * Sérialisé en JSON sous sa forme usuelle : "A+", "O-", "AB+", ...
 */
public enum GroupeSanguin {
    A_POSITIF("A+"), A_NEGATIF("A-"),
    B_POSITIF("B+"), B_NEGATIF("B-"),
    AB_POSITIF("AB+"), AB_NEGATIF("AB-"),
    O_POSITIF("O+"), O_NEGATIF("O-");

    private final String label;

    GroupeSanguin(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    /**
     * Accepte "A+", "a+", "A_POSITIF" ou "A " (le '+' d'une URL non encodée devient un espace).
     */
    @JsonCreator
    public static GroupeSanguin fromValue(String value) {
        if (value == null) {
            return null;
        }
        String v = value.replace(' ', '+').trim().toUpperCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(g -> g.label.equals(v) || g.name().equals(v))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Groupe sanguin inconnu : '" + value + "'. Valeurs autorisées : A+, A-, B+, B-, AB+, AB-, O+, O-"));
    }

    /**
     * Compatibilité des globules rouges : un donneur de ce groupe peut-il donner au receveur ?
     */
    public boolean peutDonnerA(GroupeSanguin receveur) {
        return receveursCompatibles().contains(receveur);
    }

    public Set<GroupeSanguin> receveursCompatibles() {
        return switch (this) {
            case O_NEGATIF -> EnumSet.allOf(GroupeSanguin.class);
            case O_POSITIF -> EnumSet.of(O_POSITIF, A_POSITIF, B_POSITIF, AB_POSITIF);
            case A_NEGATIF -> EnumSet.of(A_NEGATIF, A_POSITIF, AB_NEGATIF, AB_POSITIF);
            case A_POSITIF -> EnumSet.of(A_POSITIF, AB_POSITIF);
            case B_NEGATIF -> EnumSet.of(B_NEGATIF, B_POSITIF, AB_NEGATIF, AB_POSITIF);
            case B_POSITIF -> EnumSet.of(B_POSITIF, AB_POSITIF);
            case AB_NEGATIF -> EnumSet.of(AB_NEGATIF, AB_POSITIF);
            case AB_POSITIF -> EnumSet.of(AB_POSITIF);
        };
    }

    @Override
    public String toString() {
        return label;
    }
}
