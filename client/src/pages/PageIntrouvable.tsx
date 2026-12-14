import { Button, Typography } from '@mui/material'
import { Link } from 'react-router'

// Message volontairement vague : pour un projet confidentiel, répondre
// "accès refusé" confirmerait qu'il existe.
export default function PageIntrouvable() {
  return (
    <>
      <Typography variant="h1">Page introuvable</Typography>
      <Typography sx={{ mb: 3 }}>
        Cette page n’existe pas, ou vous n’y avez pas accès.
      </Typography>
      <Button variant="contained" component={Link} to="/">
        Revenir à l’accueil
      </Button>
    </>
  )
}
