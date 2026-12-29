import { HttpResponse, http } from 'msw/http'
import { URL_API } from '../api/lireJson'
import { EXAMENS_EXEMPLE, PERIODES_EXEMPLE } from './donnees'

// Fausse API : elle répond comme les vraies routes d'Yvana (#150). Elle sert aux tests
// et à « npm run dev », qui marchent ainsi sans Docker.
export const handlers = [
  http.get(`${URL_API}/api/apprentis/moi/calendrier`, () => HttpResponse.json(PERIODES_EXEMPLE)),
  http.get(`${URL_API}/api/apprentis/moi/examens`, () => HttpResponse.json(EXAMENS_EXEMPLE)),
]
