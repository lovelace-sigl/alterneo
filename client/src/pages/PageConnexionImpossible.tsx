import { Button, Container, Typography } from '@mui/material'

// Affichée par main.tsx quand Keycloak ne répond pas correctement au démarrage.
// L'application n'est pas encore lancée : ni menu, ni liens ici.
export default function PageConnexionImpossible({ reessayer }: { reessayer: () => void }) {
  return (
    <Container component="main" sx={{ py: 3 }}>
      <Typography variant="h1">Connexion impossible</Typography>
      <Typography sx={{ mb: 3 }}>
        Le service de connexion ne répond pas pour le moment.
      </Typography>
      <Button variant="contained" onClick={reessayer}>
        Réessayer
      </Button>
    </Container>
  )
}
