import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import PageConnexionImpossible from './PageConnexionImpossible'

describe('PageConnexionImpossible', () => {
  it('explique la panne et permet de réessayer', () => {
    const reessayer = vi.fn()
    render(<PageConnexionImpossible reessayer={reessayer} />)

    expect(screen.getByRole('heading', { level: 1, name: 'Connexion impossible' })).toBeInTheDocument()
    fireEvent.click(screen.getByRole('button', { name: 'Réessayer' }))

    expect(reessayer).toHaveBeenCalledOnce()
  })
})
