import type { SvgIconComponent } from '@mui/icons-material'
import AdminPanelSettingsOutlined from '@mui/icons-material/AdminPanelSettingsOutlined'
import AssignmentTurnedInOutlined from '@mui/icons-material/AssignmentTurnedInOutlined'
import CalendarMonthOutlined from '@mui/icons-material/CalendarMonthOutlined'
import DashboardOutlined from '@mui/icons-material/DashboardOutlined'
import FolderOutlined from '@mui/icons-material/FolderOutlined'
import GroupsOutlined from '@mui/icons-material/GroupsOutlined'
import PersonOutlined from '@mui/icons-material/PersonOutlined'
import RateReviewOutlined from '@mui/icons-material/RateReviewOutlined'
import SchoolOutlined from '@mui/icons-material/SchoolOutlined'
import type { Role } from '../authentification/roles'

export type EntreeMenu = {
  libelle: string
  chemin: string
  Icone: SvgIconComponent
  roles?: readonly Role[] // qui a accès à la rubrique ; absent : tout le monde
}

// Rubriques du menu, reprises de l'arbre de navigation (rubrique 1.6).
// Chaque rubrique doit avoir sa route dans navigation/routes.tsx : un test le vérifie.
// Les rôles servent au menu et à RouteProtegee, qui bloque aussi l'adresse tapée à la main.
export const ENTREES_MENU: EntreeMenu[] = [
  {
    libelle: 'Mon emploi du temps',
    chemin: '/emploi-du-temps',
    Icone: CalendarMonthOutlined,
    roles: ['APPRENTI'],
  },
  {
    libelle: 'Projets',
    chemin: '/projets',
    Icone: FolderOutlined,
    // Tout le monde sauf l'école, qui ne voit jamais les projets.
    roles: ['APPRENTI', 'CHEF_PROJET', 'COLLABORATEUR', 'MAITRE_APPRENTISSAGE', 'RH', 'DIRECTION', 'ADMIN'],
  },
  {
    libelle: 'Réunions',
    chemin: '/reunions',
    Icone: GroupsOutlined,
    roles: ['APPRENTI', 'CHEF_PROJET', 'COLLABORATEUR', 'MAITRE_APPRENTISSAGE'],
  },
  {
    libelle: 'Mes appréciations',
    chemin: '/mes-appreciations',
    Icone: RateReviewOutlined,
    roles: ['APPRENTI'],
  },
  {
    libelle: 'Affectations à valider',
    chemin: '/affectations/a-valider',
    Icone: AssignmentTurnedInOutlined,
    roles: ['MAITRE_APPRENTISSAGE'],
  },
  {
    libelle: 'Apprentis',
    chemin: '/apprentis',
    Icone: SchoolOutlined,
    roles: ['MAITRE_APPRENTISSAGE', 'ECOLE', 'RH', 'ADMIN'],
  },
  {
    libelle: 'Tableau de bord',
    chemin: '/tableau-de-bord',
    Icone: DashboardOutlined,
    roles: ['RH', 'DIRECTION', 'ADMIN'],
  },
  {
    libelle: 'Administration',
    chemin: '/admin/utilisateurs',
    Icone: AdminPanelSettingsOutlined,
    roles: ['ADMIN'],
  },
  {
    libelle: 'Mon profil',
    chemin: '/profil',
    Icone: PersonOutlined,
  },
]
