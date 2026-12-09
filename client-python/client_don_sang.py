"""
Client Python — ISIMG Don du Sang
=================================
Consomme le service Web RESTful Spring Boot (Java) avec la bibliothèque `requests`
pour démontrer l'interopérabilité entre deux langages.

Utilisation :
    pip install requests
    python client_don_sang.py              # démonstration complète
    python client_don_sang.py --url http://localhost:8080 --user admin --password admin123
"""

import argparse
import json
import random
import sys
from datetime import date

import requests
from requests.auth import HTTPBasicAuth

BASE_URL = "http://localhost:8080"
ENDPOINT = "/api/donneurs"
TIMEOUT = 5  # secondes


class ApiErreur(Exception):
    """Erreur renvoyée par l'API (code HTTP >= 400), avec le corps JSON structuré."""

    def __init__(self, status, corps):
        self.status = status
        self.corps = corps if isinstance(corps, dict) else {}
        message = self.corps.get("message", str(corps))
        super().__init__(f"HTTP {status} — {self.corps.get('code', 'ERREUR')} : {message}")


class ClientDonSang:
    """Encapsule les appels HTTP vers l'API, avec l'authentification Basic."""

    def __init__(self, base_url=BASE_URL, utilisateur="admin", mot_de_passe="admin123"):
        self.base_url = base_url.rstrip("/")
        self.session = requests.Session()
        self.session.auth = HTTPBasicAuth(utilisateur, mot_de_passe)
        self.session.headers.update({"Accept": "application/json"})

    # ------------------------------------------------------------------ outils
    def _appel(self, methode, chemin, **kwargs):
        url = self.base_url + chemin
        reponse = self.session.request(methode, url, timeout=TIMEOUT, **kwargs)
        print(f"  → {methode:6} {chemin:<40} HTTP {reponse.status_code} {reponse.reason}")
        if reponse.status_code >= 400:
            try:
                corps = reponse.json()
            except ValueError:
                corps = reponse.text
            raise ApiErreur(reponse.status_code, corps)
        if reponse.status_code == 204 or not reponse.content:
            return None
        return reponse.json()

    # ------------------------------------------------------------------ CRUD
    def lister_donneurs(self, groupe=None, eligible=None):
        """GET /api/donneurs — `requests` encode automatiquement le '+' de 'A+' en %2B."""
        params = {}
        if groupe:
            params["groupe"] = groupe
        if eligible is not None:
            params["eligible"] = str(eligible).lower()
        return self._appel("GET", ENDPOINT, params=params)

    def consulter_donneur(self, donneur_id):
        """GET /api/donneurs/{id}"""
        return self._appel("GET", f"{ENDPOINT}/{donneur_id}")

    def creer_donneur(self, donneur):
        """POST /api/donneurs — l'identifiant est attribué par le serveur."""
        return self._appel("POST", ENDPOINT, json=donneur)

    def modifier_donneur(self, donneur_id, donneur):
        """PUT /api/donneurs/{id}"""
        return self._appel("PUT", f"{ENDPOINT}/{donneur_id}", json=donneur)

    def supprimer_donneur(self, donneur_id):
        """DELETE /api/donneurs/{id} — 204 No Content attendu."""
        return self._appel("DELETE", f"{ENDPOINT}/{donneur_id}")

    # ------------------------------------------------------------------ métier
    def eligibilite(self, donneur_id):
        return self._appel("GET", f"{ENDPOINT}/{donneur_id}/eligibilite")

    def donneurs_compatibles(self, groupe_receveur):
        return self._appel("GET", f"{ENDPOINT}/compatibles", params={"receveur": groupe_receveur})

    def enregistrer_don(self, donneur_id, volume_ml=450, lieu="Collecte ISIMG - Hall principal"):
        don = {"donneurId": donneur_id, "dateDon": date.today().isoformat(),
               "volumeMl": volume_ml, "lieu": lieu}
        return self._appel("POST", "/api/dons", json=don)

    def statistiques(self):
        return self._appel("GET", "/api/statistiques")


# ---------------------------------------------------------------------- affichage
def afficher_donneur(d):
    etat = "✔ éligible" if d.get("eligible") else f"✘ prochain don le {d.get('prochaineDateDon', '—')}"
    print(f"    #{d['id']:<3} {d['prenom']} {d['nom']:<12} {d['groupeSanguin']:<4} "
          f"{d['statut']:<10} {d.get('niveau') or '':<6} {etat}")


def titre(texte):
    print("\n" + "=" * 70 + f"\n {texte}\n" + "=" * 70)


def nouveau_donneur():
    """Génère un donneur de test avec un CIN et un email uniques."""
    cin = f"{random.randint(10_000_000, 99_999_999)}"
    return {
        "nom": "Khelifi",
        "prenom": "Nour",
        "cin": cin,
        "email": f"nour.khelifi.{cin}@isimg.tn",
        "telephone": "29876543",
        "groupeSanguin": "O+",
        "sexe": "F",
        "dateNaissance": "2004-02-18",
        "statut": "ETUDIANT",
        "niveau": "LSIM3",
    }


# ---------------------------------------------------------------------- démonstration
def demonstration(base_url, utilisateur, mot_de_passe):
    client = ClientDonSang(base_url, utilisateur, mot_de_passe)

    titre("1. Lister les donneurs (GET)")
    donneurs = client.lister_donneurs()
    print(f"  {len(donneurs)} donneur(s) inscrit(s) :")
    for d in donneurs:
        afficher_donneur(d)

    titre("2. Inscrire un nouveau donneur (POST)")
    cree = client.creer_donneur(nouveau_donneur())
    donneur_id = cree["id"]
    print(f"  Identifiant attribué par le serveur : {donneur_id}")
    afficher_donneur(cree)

    titre("3. Consulter le donneur créé (GET /{id})")
    d = client.consulter_donneur(donneur_id)
    print("  " + json.dumps(d, ensure_ascii=False, indent=2).replace("\n", "\n  "))

    titre("4. Modifier le donneur (PUT /{id})")
    modif = nouveau_donneur()
    modif.update({"cin": d["cin"], "email": d["email"], "telephone": "51222333", "niveau": "MRGL1"})
    d = client.modifier_donneur(donneur_id, modif)
    print(f"  Nouveau téléphone : {d['telephone']} — nouveau niveau : {d['niveau']}")

    titre("5. Règles métier : don, éligibilité, compatibilité")
    don = client.enregistrer_don(donneur_id)
    print(f"  Don #{don['id']} enregistré : {don['volumeMl']} mL le {don['dateDon']}")
    elig = client.eligibilite(donneur_id)
    print(f"  Éligibilité : {elig['eligible']} — {elig['motif']} "
          f"(prochain don le {elig['prochaineDateDon']}, dans {elig['joursRestants']} jours)")
    try:
        client.enregistrer_don(donneur_id)
    except ApiErreur as e:
        print(f"  Second don refusé comme prévu : {e}")
    compatibles = client.donneurs_compatibles("A+")
    print(f"  Donneurs éligibles compatibles avec un receveur A+ : {len(compatibles)}")
    for c in compatibles:
        afficher_donneur(c)

    titre("6. Supprimer le donneur (DELETE /{id})")
    client.supprimer_donneur(donneur_id)
    print("  Donneur supprimé (204 No Content).")

    titre("7. Gestion des erreurs")
    # 404 : ressource inexistante
    try:
        client.consulter_donneur(donneur_id)
    except ApiErreur as e:
        print(f"  [404 attendu] {e}")
    # 400 : données invalides (règles de validation)
    invalide = nouveau_donneur()
    invalide.update({"cin": "12AB", "email": "pas-un-email", "groupeSanguin": "O+"})
    try:
        client.creer_donneur(invalide)
    except ApiErreur as e:
        print(f"  [400 attendu] {e}")
        for detail in e.corps.get("details", []):
            print(f"      - {detail}")
    # 401 : mauvais identifiants
    intrus = ClientDonSang(base_url, utilisateur, "mauvais-mot-de-passe")
    try:
        intrus.lister_donneurs()
    except ApiErreur as e:
        print(f"  [401 attendu] {e}")
    # 403 : rôle insuffisant
    consultant = ClientDonSang(base_url, "consultant", "consult123")
    try:
        consultant.creer_donneur(nouveau_donneur())
    except ApiErreur as e:
        print(f"  [403 attendu] {e}")

    titre("8. Statistiques")
    stats = client.statistiques()
    print(f"  Donneurs : {stats['totalDonneurs']} (dont {stats['donneursEligibles']} éligibles) — "
          f"Dons : {stats['totalDons']} — Volume collecté : {stats['volumeTotalMl'] / 1000:.2f} L")
    print("  Par groupe : " + ", ".join(f"{g}={n}" for g, n in stats["donneursParGroupe"].items()))

    print("\nDémonstration terminée : un service Java consommé depuis Python. ✔")


def main():
    parser = argparse.ArgumentParser(description="Client Python de l'API ISIMG Don du Sang")
    parser.add_argument("--url", default=BASE_URL)
    parser.add_argument("--user", default="admin")
    parser.add_argument("--password", default="admin123")
    args = parser.parse_args()

    try:
        demonstration(args.url, args.user, args.password)
    except requests.exceptions.ConnectionError:
        print(f"\n✘ Impossible de joindre {args.url}. Le serveur Spring Boot est-il démarré "
              f"(mvn spring-boot:run) ?")
        sys.exit(1)
    except ApiErreur as e:
        print(f"\n✘ Erreur inattendue de l'API : {e}")
        sys.exit(2)


if __name__ == "__main__":
    # Windows : forcer l'UTF-8 pour afficher les accents et symboles dans la console
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    main()
