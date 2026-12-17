import { Button, Typography } from '@mui/material'
import { Link } from 'react-router'

// Avec U01, un utilisateur qui n'a pas le bon rôle sera redirigé ici.
// Ce n'est qu'un message : la vraie protection des données reste côté API.
export default function PageAccesRefuse() {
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
