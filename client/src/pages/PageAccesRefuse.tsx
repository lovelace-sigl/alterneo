import { Button, Typography } from '@mui/material'
import { Link } from 'react-router'
import { useSession } from '../authentification/session'

// RouteProtegee envoie ici une personne qui n'a pas le bon rôle.
// Ce n'est qu'un message : la vraie protection des données reste côté API.
export default function PageAccesRefuse() {
  const { roles } = useSession()

  if (roles.length === 0) {
    return (
      <>
        <Typography variant="h1">Accès refusé</Typography>
        <Typography>
          Aucun rôle n’est associé à votre compte. Contactez un administrateur.
        </Typography>
      </>
    )
  }

  return (
    <>
      <Typography variant="h1">Accès refusé</Typography>
      <Typography sx={{ mb: 3 }}>
        Votre rôle ne vous permet pas d’ouvrir cette page.
      </Typography>
      <Button variant="contained" component={Link} to="/">
        Revenir à l’accueil
      </Button>
    </>
  )
}
