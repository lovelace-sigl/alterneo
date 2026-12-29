import { lireJson } from '../api/lireJson'
import type { Examen, PeriodeCalendrier } from './types'

export const lireMonCalendrier = () =>
  lireJson<PeriodeCalendrier[]>('/api/apprentis/moi/calendrier')

export const lireMesExamens = () => lireJson<Examen[]>('/api/apprentis/moi/examens')
