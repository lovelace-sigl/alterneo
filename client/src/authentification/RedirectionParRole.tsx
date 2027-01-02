import { Navigate } from 'react-router'
import { pageArrivee } from './roles'
import { useSession } from './session'

// Page « / » : envoie chaque personne sur l'écran de travail de son rôle.
export default function RedirectionParRole() {
  const { roles } = useSession()
  return <Navigate to={pageArrivee(roles)} replace />
}
