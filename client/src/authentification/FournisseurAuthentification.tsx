import type { ReactNode } from 'react'
import { ContexteSession, type Session } from './session'

type Props = {
  session: Session
  children: ReactNode
}

// Rend la session accessible à toute l'application, avec useSession().
export default function FournisseurAuthentification({ session, children }: Props) {
  return <ContexteSession value={session}>{children}</ContexteSession>
}
