import { Typography } from '@mui/material'
import LayoutApplication from './miseEnPage/LayoutApplication'
import { ENTREES_MENU } from './miseEnPage/entreesMenu'

function App() {
  return (
    <LayoutApplication entrees={ENTREES_MENU}>
      <Typography variant="h1">Alternéo</Typography>
      <Typography>Le client React est prêt à accueillir les écrans.</Typography>
    </LayoutApplication>
  )
}

export default App
