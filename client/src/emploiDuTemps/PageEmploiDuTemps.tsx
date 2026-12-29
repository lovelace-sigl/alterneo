import EventCalendarToolbar from '@fullcalendar/mui/classic/EventCalendarToolbar'
import EventCalendarViews from '@fullcalendar/mui/classic/EventCalendarViews'
import '@fullcalendar/mui/classic/theme.css'
import { useCalendarController } from '@fullcalendar/react'
import dayGridPlugin from '@fullcalendar/react/daygrid'
import listPlugin from '@fullcalendar/react/list'
import frLocale from '@fullcalendar/react/locales/fr'
import '@fullcalendar/react/skeleton.css'
import { Alert, Box, Button, Chip, Skeleton, Stack, Typography, useMediaQuery, useTheme } from '@mui/material'
import { useMemo } from 'react'
import { ErreurApi } from '../api/lireJson'
import { aujourdhui, jourEtMois, lendemain, periodeEnCours } from './dates'
import type { Examen, PeriodeCalendrier } from './types'
import { useEmploiDuTemps } from './useEmploiDuTemps'

const LIBELLES = { ENTREPRISE: 'En entreprise', ECOLE: "À l'école" } as const

// Seulement les vues utiles : la grille de jours et la liste. Nos données sont des
// journées entières, une grille horaire resterait vide.
const PLUGINS = [dayGridPlugin, listPlugin]
// La première vue de chaque liste est celle affichée à l'ouverture. Sur mobile,
// la vue Jour, comme sur la maquette 1.6.a : une grille de 7 jours y serait illisible.
const VUES_ORDINATEUR = ['dayGridWeek', 'dayGridMonth', 'listWeek']
const VUES_MOBILE = ['listDay', 'listWeek', 'dayGridMonth']

// P01 « Mon emploi du temps » (maquette 1.6.a). Sprint 1 : périodes école /
// entreprise et examens. Les réunions et les jalons viendront avec leurs services.
export default function PageEmploiDuTemps() {
  const { etat, reessayer } = useEmploiDuTemps()

  return (
    <Stack spacing={2}>
      <Typography variant="h1">Mon emploi du temps</Typography>

      {etat.statut === 'chargement' && <Chargement />}

      {etat.statut === 'erreur' && <MessageErreur erreur={etat.erreur} reessayer={reessayer} />}

      {etat.statut === 'pret' && etat.periodes.length === 0 && etat.examens.length === 0 && (
        <Alert severity="info">
          Votre calendrier d'alternance n'a pas encore été saisi par la RH.
        </Alert>
      )}

      {etat.statut === 'pret' && (etat.periodes.length > 0 || etat.examens.length > 0) && (
        <>
          <PeriodeActuelle periodes={etat.periodes} />
          <Calendrier periodes={etat.periodes} examens={etat.examens} />
        </>
      )}
    </Stack>
  )
}

function Chargement() {
  return (
    <Stack spacing={1} aria-label="Chargement de votre emploi du temps">
      <Skeleton variant="rounded" height={32} width={240} />
      <Skeleton variant="rounded" height={400} />
    </Stack>
  )
}

function MessageErreur({ erreur, reessayer }: { erreur: unknown; reessayer: () => void }) {
  // Sans fiche apprenti, réessayer ne changera rien : on dit plutôt qui contacter.
  if (erreur instanceof ErreurApi && erreur.statut === 404) {
    return (
      <Alert severity="warning">
        Aucune fiche apprenti n'est associée à votre compte. Contactez la RH.
      </Alert>
    )
  }
  return (
    <Alert
      severity="error"
      action={
        <Button color="inherit" onClick={reessayer}>
          Réessayer
        </Button>
      }
    >
      Impossible de charger votre emploi du temps pour le moment.
    </Alert>
  )
}

// La réponse à « suis-je en entreprise ou à l'école en ce moment ? », en premier.
function PeriodeActuelle({ periodes }: { periodes: PeriodeCalendrier[] }) {
  const periode = periodeEnCours(periodes, aujourdhui())
  if (!periode) return null
  return (
    <Chip
      color={periode.type === 'ENTREPRISE' ? 'primary' : 'secondary'}
      label={`En ce moment : ${LIBELLES[periode.type].toLowerCase()}, jusqu'au ${jourEtMois(periode.dateFin)}`}
      // Le texte passe à la ligne sur petit écran au lieu d'être coupé.
      sx={{ alignSelf: 'flex-start', height: 'auto', py: 0.5, '& .MuiChip-label': { whiteSpace: 'normal' } }}
    />
  )
}

function Calendrier({ periodes, examens }: { periodes: PeriodeCalendrier[]; examens: Examen[] }) {
  const theme = useTheme()
  const ordinateur = useMediaQuery(theme.breakpoints.up('md'), { noSsr: true })
  const controller = useCalendarController()
  const vues = ordinateur ? VUES_ORDINATEUR : VUES_MOBILE

  // Calculé une seule fois par jeu de données : sans useMemo, FullCalendar
  // recevrait une nouvelle liste (et recalculerait tout) à chaque affichage.
  const evenements = useMemo(() => {
    const { primary, secondary, warning } = theme.palette
    return [
      ...periodes.map((p) => {
        const couleur = p.type === 'ENTREPRISE' ? primary : secondary
        return {
          id: `periode-${p.id}`,
          title: LIBELLES[p.type],
          start: p.dateDebut,
          end: lendemain(p.dateFin),
          allDay: true,
          color: couleur.main,
          contrastColor: couleur.contrastText,
        }
      }),
      ...examens.map((e) => ({
        id: `examen-${e.id}`,
        title: e.libelle,
        start: e.dateDebut,
        end: lendemain(e.dateFin),
        allDay: true,
        color: warning.main,
        contrastColor: warning.contrastText,
      })),
    ]
  }, [periodes, examens, theme])

  return (
    // key : en passant d'ordinateur à mobile, le calendrier repart sur la bonne vue.
    <Stack key={ordinateur ? 'ordinateur' : 'mobile'} spacing={2.5}>
      {/* Les boutons passent à la ligne sur petit écran au lieu de déborder (320 px). */}
      <EventCalendarToolbar
        controller={controller}
        availableViews={vues}
        sx={{ '&, & .MuiBox-root': { flexWrap: 'wrap', flexShrink: 1, minWidth: 0 }, rowGap: 1 }}
      />
      <Box sx={{ bgcolor: 'background.paper', border: 1, borderColor: 'divider', borderRadius: 1 }}>
        <EventCalendarViews
          controller={controller}
          plugins={PLUGINS}
          initialView={vues[0]}
          locale={frLocale}
          // Noms des boutons de vue : en français, les deux listes s'appelleraient « Planning ».
          buttons={{
            dayGridWeek: { text: 'Semaine' },
            dayGridMonth: { text: 'Mois' },
            listDay: { text: 'Jour' },
            listWeek: { text: ordinateur ? 'Liste' : 'Semaine' },
          }}
          events={evenements}
          height="auto"
          // Texte à 13 px minimum (règle de la charte) : FullCalendar l'affiche en 12 px.
          eventContent={({ event }) => (
            <Box component="span" sx={{ fontSize: 13, px: 0.5 }}>
              {event.title}
            </Box>
          )}
        />
      </Box>
    </Stack>
  )
}
