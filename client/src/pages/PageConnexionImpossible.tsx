import { Button, Container, Typography } from '@mui/material'

// Affichée par main.tsx quand le démarrage échoue, le plus souvent à cause de Keycloak.
// L'application n'est pas encore lancée : ni menu, ni liens ici.
export default function PageConnexionImpossible({ reessayer }: { reessayer: () => void }) {
  return (
    <Container component="main" sx={{ py: 3 }}>
      <Typography variant="h1">Connexion impossible</Typography>
      <Typography sx={{ mb: 3 }}>La connexion n’a pas pu aboutir.</Typography>
      <Button variant="contained" onClick={reessayer}>
        Réessayer
      </Button>
    </Container>
  )
}
