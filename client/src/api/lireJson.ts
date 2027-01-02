// Adresse de la passerelle. En local, la passerelle tourne sur le port 8080.
export const URL_API = import.meta.env.VITE_API_URL ?? 'http://localhost:8080'

// Erreur renvoyée quand l'API répond autre chose qu'un succès (401, 404, 500...).
// On garde le code HTTP pour que l'écran puisse adapter son message.
export class ErreurApi extends Error {
  readonly statut: number

  constructor(statut: number) {
    super(`L'API a répondu ${statut}`)
    this.statut = statut
  }
}

// Donne le jeton de la personne connectée. main.tsx le branche au démarrage, pour que
// ce fichier n'ait pas besoin de connaître Keycloak.
let lireJeton: () => Promise<string | null> = async () => null

export function brancherJeton(lecteur: () => Promise<string | null>) {
  lireJeton = lecteur
}

export async function lireJson<T>(chemin: string): Promise<T> {
  const entetes = new Headers({ Accept: 'application/json' })
  const jeton = await lireJeton()
  if (jeton) {
    entetes.set('Authorization', `Bearer ${jeton}`)
  }

  const reponse = await fetch(`${URL_API}${chemin}`, { headers: entetes })
  if (!reponse.ok) {
    throw new ErreurApi(reponse.status)
  }
  return reponse.json() as Promise<T>
}
