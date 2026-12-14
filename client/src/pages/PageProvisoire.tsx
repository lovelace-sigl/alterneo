import { Typography } from '@mui/material'

type Props = {
  titre: string
}

// Page d'attente, en attendant les vrais écrans : chacun la remplace par le sien.
export default function PageProvisoire({ titre }: Props) {
  return (
    <>
      <Typography variant="h1">{titre}</Typography>
      <Typography>Cet écran arrive dans une prochaine story.</Typography>
    </>
  )
}
