import type { Examen, PeriodeCalendrier } from '../emploiDuTemps/types'

// Exemples au format du contrat, utilisés par les tests et par la fausse API en local.
export const PERIODES_EXEMPLE: PeriodeCalendrier[] = [
  { id: 12, type: 'ENTREPRISE', dateDebut: '2026-12-07', dateFin: '2026-12-18' },
  { id: 13, type: 'ECOLE', dateDebut: '2027-01-04', dateFin: '2027-01-15' },
]

export const EXAMENS_EXEMPLE: Examen[] = [
  { id: 3, libelle: 'Partiels S9', dateDebut: '2026-12-14', dateFin: '2026-12-18' },
]
