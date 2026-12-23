// =====================================================================
//  Page web de la gestion des déchets (HTML + JavaScript, sans framework)
//  Elle appelle les API REST des 5 microservices avec fetch().
// =====================================================================

// Adresses des microservices
const API = {
    auth: "http://localhost:8085",
    ressources: "http://localhost:8081",
    planification: "http://localhost:8082",
    collectes: "http://localhost:8083",
    suivi: "http://localhost:8084",
};

// Le jeton JWT est gardé dans le navigateur (localStorage) pour rester connecté
let jeton = localStorage.getItem("jeton");

// Listes gardées en mémoire pour remplir les menus déroulants
let poubelles = [];
let vehicules = [];
let equipes = [];
let circuits = [];

// ---------------------------------------------------------------------
//  Petits outils
// ---------------------------------------------------------------------

// Raccourci pour trouver un élément de la page par son id
function el(id) {
    return document.getElementById(id);
}

// Affiche un message en haut de la page (vert = succès, rouge = erreur)
function afficherMessage(texte, erreur = false) {
    const zone = el("message");
    zone.textContent = texte;
    zone.className = erreur ? "erreur" : "succes";
    zone.hidden = false;
    clearTimeout(afficherMessage.minuteur);
    afficherMessage.minuteur = setTimeout(() => (zone.hidden = true), 4000);
}

// Appelle une API REST et renvoie la réponse JSON (ou null si pas de contenu).
// Le jeton est ajouté automatiquement dans l'en-tête Authorization.
async function appeler(url, methode = "GET", corps = null) {
    const options = { method: methode, headers: {} };
    if (jeton) {
        options.headers["Authorization"] = "Bearer " + jeton;
    }
    if (corps !== null) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(corps);
    }

    let reponse;
    try {
        reponse = await fetch(url, options);
    } catch (e) {
        throw new Error("Service injoignable : " + url + " (est-il lancé ?)");
    }

    if (!reponse.ok) {
        // On essaie de lire le message d'erreur envoyé par le service
        let message = "Erreur " + reponse.status;
        try {
            const json = await reponse.json();
            if (json.message) message = json.message;
        } catch (e) {
            // pas de JSON : on garde "Erreur xxx"
        }
        // Jeton expiré ou invalide : retour à l'écran de connexion
        if (reponse.status === 401 && jeton) {
            deconnecter();
        }
        throw new Error(message);
    }

    if (reponse.status === 204) return null;   // 204 = pas de contenu (après un DELETE)
    return reponse.json();
}

// Exécute une action et affiche l'erreur s'il y en a une
async function essayer(action) {
    try {
        await action();
    } catch (e) {
        afficherMessage(e.message, true);
    }
}

// Crée une ligne de tableau. Chaque cellule est un texte ou un élément (bouton, menu...)
function ligne(...cellules) {
    const tr = document.createElement("tr");
    for (const cellule of cellules) {
        const td = document.createElement("td");
        if (cellule instanceof Node) {
            td.append(cellule);
        } else {
            td.textContent = cellule ?? "";   // textContent : le texte n'est jamais lu comme du HTML
        }
        tr.append(td);
    }
    return tr;
}

// Crée un bouton qui appelle "action" quand on clique dessus
function bouton(texte, action, classe = "") {
    const b = document.createElement("button");
    b.textContent = texte;
    b.className = classe;
    b.addEventListener("click", () => essayer(action));
    return b;
}

// Remplit un menu déroulant <select> avec une liste d'objets
function remplirMenu(menu, elements, texte, premierChoix = null) {
    const ancien = menu.value;
    menu.innerHTML = "";
    if (premierChoix !== null) {
        menu.append(new Option(premierChoix, ""));
    }
    for (const e of elements) {
        menu.append(new Option(texte(e), e.id));
    }
    // On garde le choix précédent s'il existe encore dans la liste
    if ([...menu.options].some((option) => option.value === ancien)) {
        menu.value = ancien;
    }
}

// Trouve un objet dans une liste par son id
function trouver(liste, id) {
    return liste.find((e) => e.id === id);
}

// ---------------------------------------------------------------------
//  Connexion (service Auth)
// ---------------------------------------------------------------------

function identifiants() {
    return { username: el("login-username").value, motDePasse: el("login-motdepasse").value };
}

async function connecter() {
    const id = identifiants();
    const reponse = await appeler(API.auth + "/auth/connexion", "POST", id);
    jeton = reponse.token;
    localStorage.setItem("jeton", jeton);
    localStorage.setItem("nomUtilisateur", id.username);
    afficherApplication();
}

async function inscrire() {
    if (!el("form-connexion").reportValidity()) return;   // champs vides : le navigateur prévient
    await appeler(API.auth + "/auth/inscription", "POST", identifiants());
    await connecter();   // on connecte directement le nouvel utilisateur
    afficherMessage("Compte créé, vous êtes connecté");
}

function deconnecter() {
    jeton = null;
    localStorage.removeItem("jeton");
    localStorage.removeItem("nomUtilisateur");
    el("ecran-application").hidden = true;
    el("zone-utilisateur").hidden = true;
    el("ecran-connexion").hidden = false;
}

function afficherApplication() {
    el("ecran-connexion").hidden = true;
    el("ecran-application").hidden = false;
    el("zone-utilisateur").hidden = false;
    el("nom-utilisateur").textContent = localStorage.getItem("nomUtilisateur");
    ouvrirOnglet("ressources");
}

// ---------------------------------------------------------------------
//  Onglets : chaque onglet correspond à un microservice
// ---------------------------------------------------------------------

function ouvrirOnglet(nom) {
    document.querySelectorAll(".onglet").forEach((s) => (s.hidden = s.id !== "onglet-" + nom));
    document.querySelectorAll("nav button").forEach((b) => b.classList.toggle("actif", b.dataset.onglet === nom));

    // On recharge les données utiles à l'onglet ouvert
    if (nom === "ressources") essayer(chargerRessources);
    if (nom === "planification") essayer(chargerPlanification);
    if (nom === "collectes") essayer(chargerCollectes);
    if (nom === "suivi") essayer(chargerSuivi);
}

// ---------------------------------------------------------------------
//  Onglet Ressources : poubelles et véhicules (port 8081)
// ---------------------------------------------------------------------

async function chargerRessources() {
    poubelles = await appeler(API.ressources + "/poubelles");
    vehicules = await appeler(API.ressources + "/vehicules");

    const tablePoubelles = el("liste-poubelles");
    tablePoubelles.innerHTML = "";
    for (const p of poubelles) {
        const actions = document.createElement("span");
        actions.append(
            bouton("Modifier", () => modifierPoubelle(p), "secondaire"),
            bouton("Supprimer", () => supprimer(API.ressources + "/poubelles/" + p.id, "Poubelle supprimée"), "danger")
        );
        tablePoubelles.append(ligne(p.id, p.adresse, p.type, p.capaciteLitres, actions));
    }

    const tableVehicules = el("liste-vehicules");
    tableVehicules.innerHTML = "";
    for (const v of vehicules) {
        const actions = document.createElement("span");
        actions.append(
            bouton("Modifier", () => modifierVehicule(v), "secondaire"),
            bouton("Supprimer", () => supprimer(API.ressources + "/vehicules/" + v.id, "Véhicule supprimé"), "danger")
        );
        tableVehicules.append(ligne(v.id, v.immatriculation, v.modele, v.capaciteKg, actions));
    }
}

// Le même formulaire sert à ajouter (POST) et à modifier (PUT)
async function enregistrerPoubelle() {
    const id = el("poubelle-id").value;
    const poubelle = {
        adresse: el("poubelle-adresse").value,
        type: el("poubelle-type").value,
        capaciteLitres: Number(el("poubelle-capacite").value),
    };
    if (id) {
        await appeler(API.ressources + "/poubelles/" + id, "PUT", poubelle);
        afficherMessage("Poubelle modifiée");
    } else {
        await appeler(API.ressources + "/poubelles", "POST", poubelle);
        afficherMessage("Poubelle ajoutée");
    }
    viderFormulairePoubelle();
    await chargerRessources();
}

// Remplit le formulaire avec la poubelle choisie, pour la modifier
function modifierPoubelle(p) {
    el("poubelle-id").value = p.id;
    el("poubelle-adresse").value = p.adresse;
    el("poubelle-type").value = p.type;
    el("poubelle-capacite").value = p.capaciteLitres;
    el("poubelle-bouton").textContent = "Enregistrer";
    el("poubelle-annuler").hidden = false;
}

function viderFormulairePoubelle() {
    el("form-poubelle").reset();
    el("poubelle-id").value = "";
    el("poubelle-bouton").textContent = "Ajouter";
    el("poubelle-annuler").hidden = true;
}

async function enregistrerVehicule() {
    const id = el("vehicule-id").value;
    const vehicule = {
        immatriculation: el("vehicule-immatriculation").value,
        modele: el("vehicule-modele").value,
        capaciteKg: Number(el("vehicule-capacite").value),
    };
    if (id) {
        await appeler(API.ressources + "/vehicules/" + id, "PUT", vehicule);
        afficherMessage("Véhicule modifié");
    } else {
        await appeler(API.ressources + "/vehicules", "POST", vehicule);
        afficherMessage("Véhicule ajouté");
    }
    viderFormulaireVehicule();
    await chargerRessources();
}

function modifierVehicule(v) {
    el("vehicule-id").value = v.id;
    el("vehicule-immatriculation").value = v.immatriculation;
    el("vehicule-modele").value = v.modele ?? "";
    el("vehicule-capacite").value = v.capaciteKg;
    el("vehicule-bouton").textContent = "Enregistrer";
    el("vehicule-annuler").hidden = false;
}

function viderFormulaireVehicule() {
    el("form-vehicule").reset();
    el("vehicule-id").value = "";
    el("vehicule-bouton").textContent = "Ajouter";
    el("vehicule-annuler").hidden = true;
}

async function supprimer(url, message) {
    if (!confirm("Confirmer la suppression ?")) return;
    await appeler(url, "DELETE");
    afficherMessage(message);
    await chargerRessources();
}

// ---------------------------------------------------------------------
//  Onglet Planification : équipes et circuits (port 8082)
// ---------------------------------------------------------------------

async function chargerPlanification() {
    // On a besoin des poubelles et véhicules (service Ressources) pour créer un circuit
    poubelles = await appeler(API.ressources + "/poubelles");
    vehicules = await appeler(API.ressources + "/vehicules");
    equipes = await appeler(API.planification + "/equipes");
    circuits = await appeler(API.planification + "/circuits");

    // Tableau des équipes
    const tableEquipes = el("liste-equipes");
    tableEquipes.innerHTML = "";
    for (const e of equipes) {
        tableEquipes.append(ligne(e.id, e.nom, e.membres.join(", ")));
    }

    // Formulaire de circuit : menu des véhicules + une case à cocher par poubelle
    remplirMenu(el("circuit-vehicule"), vehicules, (v) => v.immatriculation, "-- Véhicule --");
    const cases = el("circuit-poubelles");
    cases.innerHTML = "";
    for (const p of poubelles) {
        const label = document.createElement("label");
        const caseACocher = document.createElement("input");
        caseACocher.type = "checkbox";
        caseACocher.value = p.id;
        label.append(caseACocher, " " + p.adresse);
        cases.append(label);
    }

    // Tableau des circuits, avec un menu pour affecter une équipe
    const tableCircuits = el("liste-circuits");
    tableCircuits.innerHTML = "";
    for (const c of circuits) {
        const vehicule = trouver(vehicules, c.vehiculeId);
        const equipe = trouver(equipes, c.equipeId);
        const adresses = c.poubelleIds.map((id) => trouver(poubelles, id)?.adresse ?? "poubelle " + id);

        const affectation = document.createElement("span");
        const menuEquipe = document.createElement("select");
        remplirMenu(menuEquipe, equipes, (e) => e.nom);
        affectation.append(menuEquipe, bouton("Affecter", () => affecterEquipe(c.id, menuEquipe.value)));

        tableCircuits.append(ligne(
            c.id,
            c.nom,
            vehicule ? vehicule.immatriculation : "véhicule " + c.vehiculeId,
            adresses.join(", "),
            equipe ? equipe.nom : "Aucune",
            affectation
        ));
    }
}

async function creerEquipe() {
    const membres = el("equipe-membres").value
        .split(",")
        .map((m) => m.trim())
        .filter((m) => m !== "");
    await appeler(API.planification + "/equipes", "POST", { nom: el("equipe-nom").value, membres: membres });
    el("form-equipe").reset();
    afficherMessage("Équipe créée");
    await chargerPlanification();
}

async function creerCircuit() {
    // Les ids des poubelles cochées
    const poubelleIds = [...el("circuit-poubelles").querySelectorAll("input:checked")].map((c) => Number(c.value));
    const circuit = {
        nom: el("circuit-nom").value,
        vehiculeId: Number(el("circuit-vehicule").value) || null,
        poubelleIds: poubelleIds,
    };
    await appeler(API.planification + "/circuits", "POST", circuit);
    el("form-circuit").reset();
    afficherMessage("Circuit créé");
    await chargerPlanification();
}

async function affecterEquipe(circuitId, equipeId) {
    if (!equipeId) throw new Error("Créez d'abord une équipe");
    await appeler(API.planification + "/circuits/" + circuitId + "/equipe/" + equipeId, "PUT");
    afficherMessage("Équipe affectée");
    await chargerPlanification();
}

// ---------------------------------------------------------------------
//  Onglet Collectes (port 8083)
// ---------------------------------------------------------------------

async function chargerCollectes() {
    poubelles = await appeler(API.ressources + "/poubelles");
    remplirMenu(el("collecte-poubelle"), poubelles, (p) => p.adresse, "-- Poubelle --");
    remplirMenu(el("filtre-poubelle"), poubelles, (p) => p.adresse, "Toutes");

    // Filtre facultatif : ?poubelleId=...
    const filtre = el("filtre-poubelle").value;
    const url = API.collectes + "/collectes" + (filtre ? "?poubelleId=" + filtre : "");
    const collectes = await appeler(url);

    const table = el("liste-collectes");
    table.innerHTML = "";
    let total = 0;
    for (const c of collectes) {
        const poubelle = trouver(poubelles, c.poubelleId);
        table.append(ligne(c.id, poubelle ? poubelle.adresse : "poubelle " + c.poubelleId, c.date, c.quantiteKg));
        total += c.quantiteKg;
    }
    el("total-collectes").textContent = Math.round(total * 10) / 10;   // arrondi à 0,1 kg
}

async function enregistrerCollecte() {
    const collecte = {
        poubelleId: Number(el("collecte-poubelle").value) || null,
        date: el("collecte-date").value || null,   // vide = date du jour (choisie par le service)
        quantiteKg: Number(el("collecte-quantite").value),
    };
    await appeler(API.collectes + "/collectes", "POST", collecte);
    el("form-collecte").reset();
    afficherMessage("Collecte enregistrée");
    await chargerCollectes();
}

// ---------------------------------------------------------------------
//  Onglet Suivi : état des circuits et incidents (port 8084)
// ---------------------------------------------------------------------

async function chargerSuivi() {
    equipes = await appeler(API.planification + "/equipes");
    const etats = await appeler(API.suivi + "/suivi/circuits");

    // Tableau des états, avec un menu pour changer l'état
    const tableEtats = el("liste-etats");
    tableEtats.innerHTML = "";
    for (const e of etats) {
        const equipe = trouver(equipes, e.equipeId);

        const changement = document.createElement("span");
        const menuEtat = document.createElement("select");
        for (const etat of ["PLANIFIE", "EN_COURS", "TERMINE"]) {
            menuEtat.append(new Option(etat, etat));
        }
        menuEtat.value = e.etat;
        changement.append(menuEtat, bouton("Changer", () => changerEtat(e.circuitId, menuEtat.value)));

        tableEtats.append(ligne(e.circuitId, e.nom, equipe ? equipe.nom : "Aucune", changement, e.incidentsOuverts));
    }

    // Menu des circuits pour déclarer un incident
    remplirMenu(el("incident-circuit"), etats.map((e) => ({ id: e.circuitId, nom: e.nom })), (c) => c.nom, "-- Circuit --");

    // Liste des incidents (filtre facultatif : ?statut=OUVERT ou RESOLU)
    const statut = el("filtre-statut").value;
    const incidents = await appeler(API.suivi + "/incidents" + (statut ? "?statut=" + statut : ""));
    const tableIncidents = el("liste-incidents");
    tableIncidents.innerHTML = "";
    for (const i of incidents) {
        const circuit = etats.find((e) => e.circuitId === i.circuitId);
        const statutTexte = document.createElement("span");
        statutTexte.textContent = i.statut;
        statutTexte.className = i.statut === "OUVERT" ? "ouvert" : "resolu";
        const action = i.statut === "OUVERT" ? bouton("Résoudre", () => resoudreIncident(i.id)) : "";
        const date = new Date(i.dateDeclaration).toLocaleString("fr-FR");
        tableIncidents.append(ligne(i.id, circuit ? circuit.nom : "circuit " + i.circuitId, i.description, statutTexte, date, action));
    }
}

async function changerEtat(circuitId, etat) {
    await appeler(API.suivi + "/suivi/circuits/" + circuitId + "/etat", "PUT", { etat: etat });
    afficherMessage("État mis à jour");
    await chargerSuivi();
}

async function declarerIncident() {
    const incident = {
        circuitId: Number(el("incident-circuit").value) || null,
        description: el("incident-description").value,
    };
    await appeler(API.suivi + "/incidents", "POST", incident);
    el("form-incident").reset();
    afficherMessage("Incident déclaré");
    await chargerSuivi();
}

async function resoudreIncident(id) {
    await appeler(API.suivi + "/incidents/" + id + "/resoudre", "PUT");
    afficherMessage("Incident résolu");
    await chargerSuivi();
}

// ---------------------------------------------------------------------
//  Branchement des formulaires et boutons
// ---------------------------------------------------------------------

// Pour chaque formulaire : on empêche le rechargement de la page et on appelle la fonction
function surEnvoi(idFormulaire, action) {
    el(idFormulaire).addEventListener("submit", (evenement) => {
        evenement.preventDefault();
        essayer(action);
    });
}

surEnvoi("form-connexion", connecter);
surEnvoi("form-poubelle", enregistrerPoubelle);
surEnvoi("form-vehicule", enregistrerVehicule);
surEnvoi("form-equipe", creerEquipe);
surEnvoi("form-circuit", creerCircuit);
surEnvoi("form-collecte", enregistrerCollecte);
surEnvoi("form-incident", declarerIncident);

el("btn-inscription").addEventListener("click", () => essayer(inscrire));
el("btn-deconnexion").addEventListener("click", deconnecter);
el("poubelle-annuler").addEventListener("click", viderFormulairePoubelle);
el("vehicule-annuler").addEventListener("click", viderFormulaireVehicule);
el("filtre-poubelle").addEventListener("change", () => essayer(chargerCollectes));
el("filtre-statut").addEventListener("change", () => essayer(chargerSuivi));
document.querySelectorAll("nav button").forEach((b) => b.addEventListener("click", () => ouvrirOnglet(b.dataset.onglet)));

// Au chargement de la page : si un jeton est déjà enregistré, on va directement à l'application
if (jeton) {
    afficherApplication();
}
