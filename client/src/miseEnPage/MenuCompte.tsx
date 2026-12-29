import { useState } from 'react'
import LogoutOutlined from '@mui/icons-material/LogoutOutlined'
import {
  Avatar,
  Box,
  Button,
  ListItemIcon,
  Menu,
  MenuItem,
  Typography,
  useMediaQuery,
  useTheme,
} from '@mui/material'
import { LIBELLES_ROLES } from '../authentification/roles'
import { useSession } from '../authentification/session'

// À droite de la barre du haut : la personne connectée, et la déconnexion (maquette 1.6.b).
export default function MenuCompte() {
  const { nom, roles, deconnecter } = useSession()
  const libelleRoles = roles.map((role) => LIBELLES_ROLES[role]).join(', ')
  const theme = useTheme()
  const ordinateur = useMediaQuery(theme.breakpoints.up('md'), { noSsr: true })
  // Le menu s'ouvre sous l'élément gardé ici. null : le menu est fermé.
  const [ancre, setAncre] = useState<HTMLElement | null>(null)

  return (
    <>
      <Button
        color="inherit"
        aria-label={`Mon compte : ${nom}, ${libelleRoles || 'aucun rôle'}`}
        aria-haspopup="menu"
        aria-expanded={ancre !== null}
        onClick={(evenement) => setAncre(evenement.currentTarget)}
        sx={{ gap: 1, textAlign: 'left' }}
      >
        <Avatar sx={{ bgcolor: 'primary.light', color: 'primary.dark', typography: 'subtitle2' }}>
          {initiales(nom)}
        </Avatar>
        {ordinateur && (
          <Box>
            <Typography variant="subtitle2" component="div">
              {nom}
            </Typography>
            <Typography variant="caption" component="div" color="textSecondary">
              {libelleRoles}
            </Typography>
          </Box>
        )}
      </Button>

      <Menu anchorEl={ancre} open={ancre !== null} onClose={() => setAncre(null)}>
        <MenuItem onClick={deconnecter}>
          <ListItemIcon>
            <LogoutOutlined />
          </ListItemIcon>
          Se déconnecter
        </MenuItem>
      </Menu>
    </>
  )
}

// « Léa Morel » → « LM » : première lettre du premier et du dernier mot.
function initiales(nom: string) {
  const mots = nom.trim().split(/\s+/)
  const lettres = mots.length > 1 ? [mots[0], mots[mots.length - 1]] : mots
  return lettres.map((mot) => mot.charAt(0).toUpperCase()).join('')
}
