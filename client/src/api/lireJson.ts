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

// TODO(U01) : ajouter le jeton de connexion dans l'en-tête Authorization.
export async function lireJson<T>(chemin: string): Promise<T> {
  const reponse = await fetch(`${URL_API}${chemin}`, { headers: { Accept: 'application/json' } })
  if (!reponse.ok) {
    throw new ErreurApi(reponse.status)
  }
  return reponse.json() as Promise<T>
}
