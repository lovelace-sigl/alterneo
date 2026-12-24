import { Temporal } from 'temporal-polyfill'
import type { PeriodeCalendrier } from './types'

// Date du jour au format "AAAA-MM-JJ", dans le fuseau de l'utilisateur.
export const aujourdhui = () => Temporal.Now.plainDateISO().toString()

// FullCalendar attend une fin exclusive pour les journées entières :
// une période qui finit le 18 doit lui être donnée avec une fin au 19.
export const lendemain = (date: string) => Temporal.PlainDate.from(date).add({ days: 1 }).toString()

// "2026-12-18" devient "18 décembre".
export const jourEtMois = (date: string) =>
  Temporal.PlainDate.from(date).toLocaleString('fr-FR', { day: 'numeric', month: 'long' })

// La période qui contient la date donnée, s'il y en a une. Les dates au format
// "AAAA-MM-JJ" se comparent directement comme du texte.
export function periodeEnCours(periodes: PeriodeCalendrier[], date: string) {
  return periodes.find((p) => p.dateDebut <= date && date <= p.dateFin)
}
