import type { ReactNode } from 'react'
import { Navigate, matchPath, useMatches } from 'react-router'
import { ENTREES_MENU } from '../miseEnPage/entreesMenu'
import { aAcces } from './roles'
import { useSession } from './session'

// Renvoie vers « Accès refusé » si la rubrique ouverte n'est pas permise au rôle.
// Les droits sont écrits une seule fois, dans entreesMenu.ts.
export default function RouteProtegee({ children }: { children: ReactNode }) {
  const { roles } = useSession()
  // L'adresse telle que React Router l'a comprise. useLocation donnerait l'adresse brute :
  // /admin/%75tilisateurs ouvrirait la page sans être reconnue ici.
  const adresse = useMatches().at(-1)?.pathname ?? '/'

  // end: false → la rubrique /projets couvre aussi /projets/12.
  const rubrique = ENTREES_MENU.find(({ chemin }) =>
    matchPath({ path: chemin, end: false }, adresse),
  )

  // replace : le bouton « Précédent » ne ramène pas sur la page interdite.
  return aAcces(roles, rubrique?.roles) ? children : <Navigate to="/acces-refuse" replace />
}
