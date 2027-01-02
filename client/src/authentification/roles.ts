// Les rôles du realm Keycloak. L'ordre compte : c'est celui du tableau d'arrivée
// du dossier (rubrique 1.6), utilisé quand une personne cumule plusieurs rôles.
export const ROLES = [
  'APPRENTI',
  'CHEF_PROJET',
  'COLLABORATEUR',
  'MAITRE_APPRENTISSAGE',
  'ECOLE',
  'RH',
  'DIRECTION',
  'ADMIN',
] as const

export type Role = (typeof ROLES)[number]

export const LIBELLES_ROLES: Record<Role, string> = {
  APPRENTI: 'Apprenti',
  CHEF_PROJET: 'Chef de projet',
  COLLABORATEUR: 'Collaborateur',
  MAITRE_APPRENTISSAGE: "Maître d'apprentissage",
  ECOLE: 'École',
  RH: 'Ressources humaines',
  DIRECTION: 'Direction',
  ADMIN: 'Administrateur',
}

const PAGES_ARRIVEE: Record<Role, string> = {
  APPRENTI: '/emploi-du-temps',
  CHEF_PROJET: '/projets',
  COLLABORATEUR: '/projets',
  MAITRE_APPRENTISSAGE: '/apprentis',
  ECOLE: '/apprentis',
  RH: '/tableau-de-bord',
  DIRECTION: '/tableau-de-bord',
  ADMIN: '/admin/utilisateurs',
}

// Garde seulement nos rôles : Keycloak ajoute les siens dans le jeton (offline_access...).
export function rolesConnus(rolesDuJeton: string[] = []): Role[] {
  return ROLES.filter((role) => rolesDuJeton.includes(role))
}

// Page affichée juste après la connexion.
export function pageArrivee(roles: Role[]): string {
  return roles.length > 0 ? PAGES_ARRIVEE[roles[0]] : '/acces-refuse'
}

// Sans liste de rôles autorisés, la page est ouverte à toute personne connectée.
// Ce contrôle sert à l'affichage : la vraie protection des données est côté API.
export function aAcces(roles: Role[], autorises?: readonly Role[]): boolean {
  return !autorises || roles.some((role) => autorises.includes(role))
}
