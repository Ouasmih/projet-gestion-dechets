package ma.ecole.dechets.suivi;

/** Les états possibles d'un circuit. */
public enum Etat {
    PLANIFIE,   // pas encore commencé
    EN_COURS,   // le camion est en tournée
    TERMINE     // toutes les poubelles ont été vidées
}
