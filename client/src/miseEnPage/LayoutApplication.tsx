import { useState, type ReactNode } from 'react'
import {
  AppBar,
  Box,
  Container,
  Drawer,
  IconButton,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Toolbar,
  useMediaQuery,
  useTheme,
} from '@mui/material'
import MenuOutlined from '@mui/icons-material/MenuOutlined'
import { NavLink } from 'react-router'
import { aAcces } from '../authentification/roles'
import { useSession } from '../authentification/session'
import tokens from '../theme/tokens.json'
import type { EntreeMenu } from './entreesMenu'
import MenuCompte from './MenuCompte'

const LARGEUR_MENU = tokens.miseEnPage.largeurMenuLateral

// Logo complet : 110 px de large au minimum (règle du kit de la charte)
const LARGEUR_LOGO = 120

// La Toolbar de MUI fait 56 px, puis 64 px dès 600 px, et 48 px en paysage.
// La règle n° 2 exige 56 px sous 900 px : on fixe donc 56 px jusqu'à md, puis 64 px.
// Appliquée à la barre et à ses cales, pour que le contenu ne passe pas dessous.
const HAUTEUR_BARRE = { xs: tokens.miseEnPage.hauteurBarreMobile, md: 64 }

type Props = {
  entrees: EntreeMenu[]
  children: ReactNode
}

/**
 * Cadre commun à toutes les pages (arbre de navigation : LayoutApplication).
 * Règle n° 2 de regles-responsive.md :
 * - à partir de md (900 px) : menu latéral fixe de 232 px ;
 * - sous md : barre du haut de 56 px et bouton menu qui ouvre un tiroir
 *   (40 px à la souris, 48 px sur écran tactile, réglé par le thème).
 */
export default function LayoutApplication({ entrees, children }: Props) {
  const { roles } = useSession()
  const entreesPermises = entrees.filter((entree) => aAcces(roles, entree.roles))
  const theme = useTheme()
  // noSsr : l'application ne tourne que dans le navigateur, on lit la largeur dès
  // le premier affichage au lieu d'afficher d'abord la version mobile.
  const ordinateur = useMediaQuery(theme.breakpoints.up('md'), { noSsr: true })
  const [tiroirOuvert, setTiroirOuvert] = useState(false)

  const menu = (
    <Box component="nav" aria-label="Menu principal">
      <List>
        {entreesPermises.map(({ libelle, chemin, Icone }) => (
          // NavLink met la classe "active" sur la rubrique ouverte (le sx ci-dessous
          // la surligne) et aria-current="page" pour les lecteurs d'écran.
          // Le onClick referme le tiroir sur mobile, car la page ne se recharge plus.
          <ListItemButton
            key={chemin}
            component={NavLink}
            to={chemin}
            onClick={() => setTiroirOuvert(false)}
            sx={{ '&.active': { bgcolor: 'action.selected' } }}
          >
            <ListItemIcon>
              <Icone />
            </ListItemIcon>
            <ListItemText primary={libelle} />
          </ListItemButton>
        ))}
      </List>
    </Box>
  )

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh' }}>
      <AppBar position="fixed" sx={{ zIndex: (t) => t.zIndex.drawer + 1 }}>
        <Toolbar sx={{ minHeight: HAUTEUR_BARRE }}>
          {!ordinateur && (
            <IconButton
              edge="start"
              aria-label="Ouvrir le menu"
              aria-expanded={tiroirOuvert}
              onClick={() => setTiroirOuvert(true)}
              sx={{ mr: 1 }}
            >
              <MenuOutlined />
            </IconButton>
          )}
          <Box component="img" src="/alterneo-logo.svg" alt="Alternéo" sx={{ width: LARGEUR_LOGO }} />
          {/* ml: 'auto' pousse le compte tout à droite de la barre. */}
          <Box sx={{ ml: 'auto' }}>
            <MenuCompte />
          </Box>
        </Toolbar>
      </AppBar>

      {ordinateur ? (
        <Drawer
          variant="permanent"
          sx={{
            width: LARGEUR_MENU,
            flexShrink: 0,
            '& .MuiDrawer-paper': { width: LARGEUR_MENU, boxSizing: 'border-box' },
          }}
        >
          <Toolbar sx={{ minHeight: HAUTEUR_BARRE }} />
          {menu}
        </Drawer>
      ) : (
        <Drawer
          variant="temporary"
          open={tiroirOuvert}
          onClose={() => setTiroirOuvert(false)}
          sx={{ '& .MuiDrawer-paper': { width: LARGEUR_MENU } }}
        >
          <Toolbar sx={{ minHeight: HAUTEUR_BARRE }} />
          {menu}
        </Drawer>
      )}

      <Box component="main" sx={{ flexGrow: 1, minWidth: 0 }}>
        <Toolbar sx={{ minHeight: HAUTEUR_BARRE }} />
        <Container sx={{ py: 3 }}>{children}</Container>
      </Box>
    </Box>
  )
}
