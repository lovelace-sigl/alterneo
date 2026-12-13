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
import tokens from '../theme/tokens.json'
import type { EntreeMenu } from './entreesMenu'

const LARGEUR_MENU = tokens.miseEnPage.largeurMenuLateral

type Props = {
  entrees: EntreeMenu[]
  children: ReactNode
}

/**
 * Cadre commun à toutes les pages (arbre de navigation : LayoutApplication).
 * Règle n° 2 de regles-responsive.md :
 * - à partir de md (900 px) : menu latéral fixe de 232 px ;
 * - sous md : barre du haut de 56 px et bouton menu de 48 px qui ouvre un tiroir.
 */
export default function LayoutApplication({ entrees, children }: Props) {
  const theme = useTheme()
  // noSsr : l'application ne tourne que dans le navigateur, on lit la largeur dès
  // le premier affichage au lieu d'afficher d'abord la version mobile.
  const ordinateur = useMediaQuery(theme.breakpoints.up('md'), { noSsr: true })
  const [tiroirOuvert, setTiroirOuvert] = useState(false)

  const menu = (
    <Box component="nav" aria-label="Menu principal">
      <List>
        {entrees.map(({ libelle, chemin, Icone }) => {
          const actif = window.location.pathname === chemin
          return (
            <ListItemButton
              key={chemin}
              component="a"
              href={chemin}
              selected={actif}
              aria-current={actif ? 'page' : undefined}
              onClick={() => setTiroirOuvert(false)}
            >
              <ListItemIcon>
                <Icone />
              </ListItemIcon>
              <ListItemText primary={libelle} />
            </ListItemButton>
          )
        })}
      </List>
    </Box>
  )

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh' }}>
      <AppBar position="fixed" sx={{ zIndex: (t) => t.zIndex.drawer + 1 }}>
        <Toolbar>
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
          <Box component="img" src="/alterneo-logo.svg" alt="Alternéo" sx={{ width: 120 }} />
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
          <Toolbar />
          {menu}
        </Drawer>
      ) : (
        <Drawer
          variant="temporary"
          open={tiroirOuvert}
          onClose={() => setTiroirOuvert(false)}
          sx={{ '& .MuiDrawer-paper': { width: LARGEUR_MENU } }}
        >
          <Toolbar />
          {menu}
        </Drawer>
      )}

      <Box component="main" sx={{ flexGrow: 1, minWidth: 0 }}>
        <Toolbar />
        <Container sx={{ py: 3 }}>{children}</Container>
      </Box>
    </Box>
  )
}
