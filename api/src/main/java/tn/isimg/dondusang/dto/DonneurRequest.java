package tn.isimg.dondusang.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import tn.isimg.dondusang.model.GroupeSanguin;
import tn.isimg.dondusang.model.Sexe;
import tn.isimg.dondusang.model.Statut;

import java.time.LocalDate;

/**
 * Corps des requêtes POST / PUT sur /api/donneurs.
 * L'identifiant n'y figure pas : il est attribué côté serveur.
 */
@Schema(description = "Données d'inscription ou de mise à jour d'un donneur")
public record DonneurRequest(

        @Schema(example = "Ben Salah")
        @NotBlank(message = "Le nom est obligatoire")
        @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
        String nom,

        @Schema(example = "Amira")
        @NotBlank(message = "Le prénom est obligatoire")
        @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
        String prenom,

        @Schema(example = "12345678", description = "Numéro de CIN tunisienne : 8 chiffres")
        @NotBlank(message = "Le numéro de CIN est obligatoire")
        @Pattern(regexp = "\\d{8}", message = "Le CIN doit contenir exactement 8 chiffres")
        String cin,

        @Schema(example = "amira.bensalah@isimg.tn")
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        String email,

        @Schema(example = "98123456", description = "Numéro tunisien : 8 chiffres commençant par 2, 4, 5, 7 ou 9")
        @NotBlank(message = "Le téléphone est obligatoire")
        @Pattern(regexp = "[24579]\\d{7}", message = "Le téléphone doit contenir 8 chiffres et commencer par 2, 4, 5, 7 ou 9")
        String telephone,

        @Schema(example = "O-", allowableValues = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"})
        @NotNull(message = "Le groupe sanguin est obligatoire")
        GroupeSanguin groupeSanguin,

        @Schema(example = "F")
        @NotNull(message = "Le sexe est obligatoire (M ou F)")
        Sexe sexe,

        @Schema(example = "2003-05-14")
        @NotNull(message = "La date de naissance est obligatoire")
        @Past(message = "La date de naissance doit être dans le passé")
        LocalDate dateNaissance,

        @Schema(example = "ETUDIANT")
        @NotNull(message = "Le statut est obligatoire (ETUDIANT, ENSEIGNANT ou PERSONNEL)")
        Statut statut,

        @Schema(example = "LSIM3", description = "Niveau / classe (facultatif)")
        @Size(max = 30, message = "Le niveau ne doit pas dépasser 30 caractères")
        String niveau,

        @Schema(example = "2026-06-01", description = "Date du dernier don déclaré (facultatif)")
        @PastOrPresent(message = "La date du dernier don ne peut pas être dans le futur")
        LocalDate dateDernierDon
) {
}
