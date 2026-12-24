import { describe, expect, it } from 'vitest'
import { jourEtMois, lendemain, periodeEnCours } from './dates'
import type { PeriodeCalendrier } from './types'

const periodes: PeriodeCalendrier[] = [
  { id: 1, type: 'ENTREPRISE', dateDebut: '2026-12-07', dateFin: '2026-12-18' },
  { id: 2, type: 'ECOLE', dateDebut: '2027-01-04', dateFin: '2027-01-15' },
]

describe('dates', () => {
  it("donne le lendemain, y compris en changeant de mois et d'année", () => {
    expect(lendemain('2026-12-18')).toBe('2026-12-19')
    expect(lendemain('2026-12-31')).toBe('2027-01-01')
  })

  it('trouve la période en cours, premier et dernier jour compris', () => {
    expect(periodeEnCours(periodes, '2026-12-07')?.id).toBe(1)
    expect(periodeEnCours(periodes, '2026-12-18')?.id).toBe(1)
    expect(periodeEnCours(periodes, '2027-01-10')?.id).toBe(2)
  })

  it('ne trouve rien entre deux périodes', () => {
    expect(periodeEnCours(periodes, '2026-12-25')).toBeUndefined()
  })

  it('écrit la date en français', () => {
    expect(jourEtMois('2026-12-18')).toBe('18 décembre')
  })
})
