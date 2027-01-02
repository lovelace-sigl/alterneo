import { Outlet, type RouteObject } from 'react-router'
import RedirectionParRole from '../authentification/RedirectionParRole'
import RouteProtegee from '../authentification/RouteProtegee'
import LayoutApplication from '../miseEnPage/LayoutApplication'
import { ENTREES_MENU } from '../miseEnPage/entreesMenu'
import PageAccesRefuse from '../pages/PageAccesRefuse'
import PageIntrouvable from '../pages/PageIntrouvable'
import PageProvisoire from '../pages/PageProvisoire'

// Routes de l'arbre de navigation (rubrique 1.6). Chaque page s'affiche dans
// LayoutApplication, à l'endroit du <Outlet /> (l'emplacement où React Router
// affiche la page de l'adresse courante).
// Pour brancher ton écran, remplace la PageProvisoire de ta route par ton composant.
// RouteProtegee vérifie le rôle avec les droits écrits dans entreesMenu.ts.
export const routes: RouteObject[] = [
  {
    path: '/',
    element: (
      <RouteProtegee>
        <LayoutApplication entrees={ENTREES_MENU}>
          <Outlet />
        </LayoutApplication>
      </RouteProtegee>
    ),
    children: [
      { index: true, element: <RedirectionParRole /> },
      {
        // P01. Chargée seulement à l'ouverture de la page (lazy) : le calendrier
        // est lourd, inutile de le faire télécharger à ceux qui ne l'ouvrent pas.
        path: 'emploi-du-temps',
        lazy: async () => ({
          Component: (await import('../emploiDuTemps/PageEmploiDuTemps')).default,
        }),
      },
      { path: 'projets', element: <PageProvisoire titre="Projets" /> }, // P03
      { path: 'reunions', element: <PageProvisoire titre="Réunions" /> },
      { path: 'mes-appreciations', element: <PageProvisoire titre="Mes appréciations" /> },
      { path: 'affectations/a-valider', element: <PageProvisoire titre="Affectations à valider" /> }, // M02
      { path: 'apprentis', element: <PageProvisoire titre="Apprentis" /> },
      { path: 'tableau-de-bord', element: <PageProvisoire titre="Tableau de bord" /> }, // R07
      { path: 'admin/utilisateurs', element: <PageProvisoire titre="Administration" /> },
      { path: 'profil', element: <PageProvisoire titre="Mon profil" /> },
      { path: 'acces-refuse', element: <PageAccesRefuse /> },
      { path: '*', element: <PageIntrouvable /> },
    ],
  },
]
