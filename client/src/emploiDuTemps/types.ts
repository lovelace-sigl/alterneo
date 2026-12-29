// Formats du contrat d'API de P01 (commentaire de l'issue #24).
// Les dates restent des chaînes "AAAA-MM-JJ" : les convertir en Date les
// décalerait d'un jour selon le fuseau horaire.
export type TypePeriode = 'ECOLE' | 'ENTREPRISE'

export interface PeriodeCalendrier {
  id: number
  type: TypePeriode
  dateDebut: string
  dateFin: string // incluse
}

export interface Examen {
  id: number
  libelle: string
  dateDebut: string
  dateFin: string // incluse
}
