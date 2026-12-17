/**
 * jsdom (le faux navigateur des tests) ne connaît pas window.matchMedia.
 * Cette fonction le simule pour une largeur d'écran donnée, afin de tester
 * la mise en page sur ordinateur et sur mobile.
 */
export function simulerLargeur(largeur: number) {
  window.matchMedia = (requete: string) => {
    const min = /min-width:\s*([\d.]+)px/.exec(requete)
    const max = /max-width:\s*([\d.]+)px/.exec(requete)
    const correspond =
      (!min || largeur >= Number(min[1])) && (!max || largeur <= Number(max[1]))
    return {
      matches: correspond,
      media: requete,
      onchange: null,
      addListener: () => {},
      removeListener: () => {},
      addEventListener: () => {},
      removeEventListener: () => {},
      dispatchEvent: () => false,
    }
  }
}
