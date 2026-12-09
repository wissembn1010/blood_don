# ISIMG Don du Sang — Service Web RESTful

Projet d'évaluation du module **SOA et Services Web** (LSIM3).
Une API REST Spring Boot pour gérer les donneurs de sang de l'ISIMG (étudiants, enseignants et personnels), enregistrer les dons faits lors des collectes, vérifier l'éligibilité de chaque donneur et retrouver vite des donneurs compatibles en cas d'urgence.

## Contenu

| Dossier | Livrable |
|---|---|
| `api/` | Projet Spring Boot complet (Maven, Java 17+) |
| `client-python/` | Client Python `requests` (interopérabilité) |
| `postman/` | Collection Postman exportée (32 requêtes, 62 assertions) |
| `docs/captures/` | Emplacement prévu pour les captures d'écran |

## Démarrage

```bash
cd api
mvn spring-boot:run          # ou : ouvrir le dossier api/ dans IntelliJ et lancer DonDuSangApplication
```

* API : http://localhost:8080/api/donneurs
* Swagger UI : http://localhost:8080/swagger-ui/index.html
* OpenAPI JSON : http://localhost:8080/v3/api-docs
* Tests automatisés : `mvn test` (15 tests d'intégration MockMvc)

### Comptes de test (HTTP Basic)

| Utilisateur | Mot de passe | Rôle | Droits |
|---|---|---|---|
| `admin` | `admin123` | ADMIN | lecture + écriture |
| `consultant` | `consult123` | CONSULTANT | lecture seule (POST/PUT/DELETE → 403) |

Au démarrage, 6 donneurs et 5 dons de démonstration sont chargés en mémoire.

## Endpoints

| Méthode | URL | Description | Codes |
|---|---|---|---|
| GET | `/api/donneurs?groupe=&statut=&eligible=` | Lister (filtres facultatifs) | 200, 400, 401 |
| GET | `/api/donneurs/{id}` | Consulter | 200, 400, 401, 404 |
| POST | `/api/donneurs` | Inscrire (id attribué par le serveur) | 201, 400, 401, 403, 409 |
| PUT | `/api/donneurs/{id}` | Modifier | 200, 400, 401, 403, 404, 409 |
| DELETE | `/api/donneurs/{id}` | Supprimer (avec ses dons) | 204, 401, 403, 404 |
| GET | `/api/donneurs/{id}/eligibilite` | Peut-il donner aujourd'hui ? | 200, 404 |
| GET | `/api/donneurs/{id}/dons` | Historique des dons | 200, 404 |
| GET | `/api/donneurs/compatibles?receveur=AB%2B` | Recherche d'urgence | 200, 400 |
| GET / POST | `/api/dons` | Lister / enregistrer un don | 200 / 201, 400, 404 |
| GET / DELETE | `/api/dons/{id}` | Consulter / annuler un don | 200 / 204, 404 |
| GET | `/api/statistiques` | Tableau de bord | 200 |

## Règles métier

* CIN : 8 chiffres, unique. Email valide et unique. Téléphone : 8 chiffres commençant par 2, 4, 5, 7 ou 9.
* Groupe sanguin : A+, A-, B+, B-, AB+, AB-, O+, O-. Sexe : M ou F. Statut : ETUDIANT, ENSEIGNANT, PERSONNEL.
* Âge du donneur : 18 à 65 ans.
* Délai minimal entre deux dons : 90 jours (homme), 120 jours (femme).
* Volume d'un don : 250 à 500 mL.
* Compatibilité des globules rouges : O- donneur universel, AB+ receveur universel.

Toutes les erreurs renvoient un JSON structuré :

```json
{
  "timestamp": "2026-12-09T10:15:30",
  "status": 400,
  "code": "VALIDATION_ECHOUEE",
  "message": "Les données envoyées ne respectent pas les règles de validation",
  "path": "/api/donneurs",
  "details": ["cin : Le CIN doit contenir exactement 8 chiffres", "email : Format d'email invalide"]
}
```

## Architecture

```
api/src/main/java/tn/isimg/dondusang/
├── DonDuSangApplication.java
├── model/        Donneur, Don, GroupeSanguin, Sexe, Statut
├── dto/          DonneurRequest/Response, DonRequest, EligibiliteResponse, StatistiquesResponse
├── repository/   Stockage en mémoire (ConcurrentHashMap + AtomicLong)
├── service/      DonneurService, DonService, StatistiqueService, RegleEligibilite
├── controller/   DonneurController, DonController, StatistiqueController
├── exception/    ApiError, exceptions métier, GlobalExceptionHandler
└── config/       OpenApiConfig, SecurityConfig, WebConfig, DataInitializer
```

## Client Python

```bash
cd client-python
pip install -r requirements.txt
python client_don_sang.py
```

## Postman

Importer `postman/ISIMG_Don_du_Sang.postman_collection.json`, puis **Run collection**.
Les variables (`baseUrl`, `username`, `password`) sont définies dans la collection.
