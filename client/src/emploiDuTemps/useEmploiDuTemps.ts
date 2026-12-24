import { useEffect, useState } from 'react'
import { lireMesExamens, lireMonCalendrier } from './api'
import type { Examen, PeriodeCalendrier } from './types'

export type EtatEmploiDuTemps =
  | { statut: 'chargement' }
  | { statut: 'erreur'; erreur: unknown }
  | { statut: 'pret'; periodes: PeriodeCalendrier[]; examens: Examen[] }

// Charge le calendrier et les examens en même temps. "reessayer" relance le chargement.
export function useEmploiDuTemps() {
  const [etat, setEtat] = useState<EtatEmploiDuTemps>({ statut: 'chargement' })
  const [essai, setEssai] = useState(0)

  useEffect(() => {
    // Si la page est quittée avant la réponse, on ignore le résultat.
    let ignore = false
    Promise.all([lireMonCalendrier(), lireMesExamens()])
      .then(([periodes, examens]) => {
        if (!ignore) setEtat({ statut: 'pret', periodes, examens })
      })
      .catch((erreur: unknown) => {
        if (!ignore) setEtat({ statut: 'erreur', erreur })
      })
    return () => {
      ignore = true
    }
  }, [essai])

  function reessayer() {
    setEtat({ statut: 'chargement' })
    setEssai((n) => n + 1)
  }

  return { etat, reessayer }
}
