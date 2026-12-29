import { ThemeProvider } from '@mui/material'
import { fireEvent, render, screen } from '@testing-library/react'
import { HttpResponse, http } from 'msw/http'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { URL_API } from '../api/lireJson'
import { serveur } from '../mocks/serveur'
import { simulerLargeur } from '../test/simulerLargeur'
import theme from '../theme/theme'
import PageEmploiDuTemps from './PageEmploiDuTemps'

const CALENDRIER = `${URL_API}/api/apprentis/moi/calendrier`
const EXAMENS = `${URL_API}/api/apprentis/moi/examens`

function afficher() {
  render(
    <ThemeProvider theme={theme}>
      <PageEmploiDuTemps />
    </ThemeProvider>,
  )
}

describe('PageEmploiDuTemps', () => {
  beforeEach(() => {
    // On fixe la date au 15/12/2026, pendant la période en entreprise des données d'exemple.
    // Seule la date est simulée : les appels réseau et les minuteurs restent réels.
    vi.useFakeTimers({ toFake: ['Date'] })
    vi.setSystemTime(new Date(2026, 11, 15, 10, 0))
    simulerLargeur(1440)
  })

  afterEach(() => {
    vi.useRealTimers()
  })

  it('affiche la période en cours, les périodes et les examens', async () => {
    afficher()

    expect(screen.getByLabelText('Chargement de votre emploi du temps')).toBeInTheDocument()
    expect(
      await screen.findByText("En ce moment : en entreprise, jusqu'au 18 décembre"),
    ).toBeInTheDocument()
    expect(screen.getAllByText('En entreprise').length).toBeGreaterThan(0)
    expect(screen.getAllByText('Partiels S9').length).toBeGreaterThan(0)
  })

  it("explique que le calendrier n'est pas encore saisi quand tout est vide", async () => {
    serveur.use(
      http.get(CALENDRIER, () => HttpResponse.json([])),
      http.get(EXAMENS, () => HttpResponse.json([])),
    )
    afficher()

    expect(
      await screen.findByText("Votre calendrier d'alternance n'a pas encore été saisi par la RH."),
    ).toBeInTheDocument()
  })

  it("dit de contacter la RH quand le compte n'a pas de fiche apprenti (404)", async () => {
    serveur.use(http.get(CALENDRIER, () => new HttpResponse(null, { status: 404 })))
    afficher()

    expect(
      await screen.findByText("Aucune fiche apprenti n'est associée à votre compte. Contactez la RH."),
    ).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Réessayer' })).not.toBeInTheDocument()
  })

  it('propose de réessayer après une erreur, puis affiche les données', async () => {
    // La première réponse est une panne, les suivantes reviennent à la normale.
    serveur.use(http.get(CALENDRIER, () => new HttpResponse(null, { status: 500 }), { once: true }))
    afficher()

    fireEvent.click(await screen.findByRole('button', { name: 'Réessayer' }))

    expect(
      await screen.findByText("En ce moment : en entreprise, jusqu'au 18 décembre"),
    ).toBeInTheDocument()
  })
})
