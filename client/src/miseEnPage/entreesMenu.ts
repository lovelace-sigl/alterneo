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

export type EntreeMenu = {
  libelle: string
  chemin: string
  Icone: SvgIconComponent
}

// Rubriques du menu, reprises de l'arbre de navigation (rubrique 1.6).
// Chaque rubrique doit avoir sa route dans navigation/routes.tsx : un test le vérifie.
// TODO(U01) : n'afficher que les rubriques autorisées pour le rôle.
export const ENTREES_MENU: EntreeMenu[] = [
  { libelle: 'Mon emploi du temps', chemin: '/emploi-du-temps', Icone: CalendarMonthOutlined },
  { libelle: 'Projets', chemin: '/projets', Icone: FolderOutlined },
  { libelle: 'Réunions', chemin: '/reunions', Icone: GroupsOutlined },
  { libelle: 'Mes appréciations', chemin: '/mes-appreciations', Icone: RateReviewOutlined },
  { libelle: 'Affectations à valider', chemin: '/affectations/a-valider', Icone: AssignmentTurnedInOutlined },
  { libelle: 'Apprentis', chemin: '/apprentis', Icone: SchoolOutlined },
  { libelle: 'Tableau de bord', chemin: '/tableau-de-bord', Icone: DashboardOutlined },
  { libelle: 'Administration', chemin: '/admin/utilisateurs', Icone: AdminPanelSettingsOutlined },
  { libelle: 'Mon profil', chemin: '/profil', Icone: PersonOutlined },
]
