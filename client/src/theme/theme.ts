/**
 * theme.ts : charte graphique Alternéo (issue #109), direction « Repère ».
 *
 * Toutes les valeurs viennent de tokens.json (source unique). Pour changer une couleur,
 * une taille ou un espacement, modifier tokens.json, jamais ce fichier ni un composant.
 *
 * Responsive : points de rupture MUI standard (xs 0, sm 600, md 900, lg 1200, xl 1536), titres et cibles
 * adaptés automatiquement. Les règles de mise en page par écran sont dans regles-responsive.md.
 *
 * Vérifié avec @mui/material 9.5.0 et TypeScript 7.0.2 (compilation sans erreur, 10/11/2026).
 * Nécessite "resolveJsonModule": true dans tsconfig.json (actif par défaut avec Vite).
 * Police : paquet @fontsource/atkinson-hyperlegible-next (licence OFL 1.1), à importer dans main.tsx.
 */
import { createTheme, alpha, type Shadows } from '@mui/material/styles';
import tokens from './tokens.json';

/* ------------------------------------------------------------------ */
/* 1. Deux couleurs métier en plus de la palette MUI standard           */
/* ------------------------------------------------------------------ */
declare module '@mui/material/styles' {
  interface Palette {
    conflit: Palette['primary'];
    enRetard: Palette['primary'];
  }
  interface PaletteOptions {
    conflit?: PaletteOptions['primary'];
    enRetard?: PaletteOptions['primary'];
  }
}
// Autorise <Chip color="conflit" />, <Alert color="enRetard" />, <Button color="conflit" />.
declare module '@mui/material/Chip' {
  interface ChipPropsColorOverrides { conflit: true; enRetard: true }
}
declare module '@mui/material/Alert' {
  interface AlertPropsColorOverrides { conflit: true; enRetard: true }
}
declare module '@mui/material/Button' {
  interface ButtonPropsColorOverrides { conflit: true; enRetard: true }
}

/* ------------------------------------------------------------------ */
/* 2. Raccourcis vers les jetons                                        */
/* ------------------------------------------------------------------ */
const c = tokens.couleurs;
export const neutres = c.neutres;
const t = tokens.typographie.echelle;
const rem = (px: number) => `${px / tokens.typographie.tailleBase}rem`;
const style = (v: { taille: number; interligne: number; graisse: number }) => ({
  fontSize: rem(v.taille),
  lineHeight: rem(v.interligne),
  fontWeight: v.graisse,
});

/* Responsive : points de rupture MUI standard, déclarés dans tokens.json.
   « sousMd » = téléphone et tablette en portrait (moins de 900 px), comme theme.breakpoints.down('md').
   « tactile » = écran tactile, quelle que soit sa largeur : cibles de 48 px. */
const bp = tokens.pointsDeRupture;
const sousMd = `@media (max-width:${bp.md - 0.05}px)`;
const tactile = '@media (pointer: coarse)';
const m = tokens.echelleSousMd;
const mp = tokens.miseEnPage;

/* Ombres : MUI attend exactement 25 valeurs (indices 0 à 24).
   4 niveaux réels répétés par plage : 1 à 3 posé, 4 à 7 barre, 8 à 16 menu, 17 à 24 dialogue. */
const o = tokens.ombres;
const shadows = Array.from({ length: 25 }, (_, i) =>
  i === 0 ? o.niveau0 : i <= 3 ? o.niveau1 : i <= 7 ? o.niveau2 : i <= 16 ? o.niveau3 : o.niveau4,
) as Shadows;

/* ------------------------------------------------------------------ */
/* 3. Le thème                                                          */
/* ------------------------------------------------------------------ */
export const theme = createTheme({
  // Version 1.2 : les valeurs du thème deviennent des variables CSS. Le calendrier
  // (FullCalendar) les lit pour reprendre la charte sans recopier les couleurs.
  cssVariables: true,
  breakpoints: { values: bp },

  palette: {
    mode: 'light',
    primary: c.primary,     // l'unique accent : action principale, lien, focus, « maintenant »
    secondary: c.secondary, // neutre ardoise, pour ne pas créer un second accent
    error: c.error,
    warning: c.warning,
    info: c.info,
    success: c.success,
    conflit: c.conflit,     // état métier, toujours avec icône et libellé
    enRetard: c.enRetard,   // état métier, toujours avec icône et libellé
    text: { primary: neutres.texte, secondary: neutres.texte2, disabled: neutres.desactive },
    background: { default: neutres.fond, paper: neutres.surface },
    divider: neutres.separateur,
    action: {
      hover: alpha(neutres.texte, 0.04),
      selected: alpha(c.primary.main, 0.08),
      disabled: neutres.desactive,
      disabledBackground: neutres.desactiveFond,
      focus: alpha(c.primary.main, 0.12),
    },
  },

  /* Grille de 8 px, valeur par défaut de MUI conservée : ses composants calculent
     leurs marges internes avec ce facteur. Demi-pas : theme.spacing(0.5) = 4 px. */
  spacing: tokens.espacement.unite,
  shape: { borderRadius: tokens.rayon.standard },
  shadows,

  typography: {
    fontFamily: tokens.typographie.police,
    fontSize: tokens.typographie.tailleBase,
    htmlFontSize: tokens.typographie.tailleBase,
    fontWeightRegular: 400,
    fontWeightMedium: 500,
    fontWeightBold: 700,
    // Titres plus compacts sous 900 px : rien à faire dans les composants.
    h1: { ...style(t.h1), [sousMd]: style(m.h1) },
    h2: { ...style(t.h2), [sousMd]: style(m.h2) },
    h3: style(t.h3),
    h4: style(t.h4),
    h5: style(t.h4),
    h6: style(t.h4),
    subtitle1: style(t.subtitle1),
    subtitle2: style(t.subtitle2),
    body1: style(t.body1),
    body2: style(t.body2),
    caption: style(t.caption),
    overline: { ...style(t.caption), fontWeight: 600, textTransform: 'none', letterSpacing: 0 },
    button: { ...style(t.button), textTransform: 'none', letterSpacing: 0 },
  },

  components: {
    MuiCssBaseline: {
      styleOverrides: {
        body: { fontFeatureSettings: '"kern"' },
        // Chiffres de même largeur partout où l'on compare des nombres.
        'table, time, .chiffres': { fontVariantNumeric: tokens.typographie.chiffres },
      },
    },

    // Focus clavier visible : contour de 2 px, décalé de 2 px, couleur d'accent (5,72:1 sur le fond).
    MuiButtonBase: {
      styleOverrides: {
        root: {
          '&.Mui-focusVisible': {
            outline: `${tokens.focus.epaisseur}px solid ${tokens.focus.couleur}`,
            outlineOffset: tokens.focus.decalage,
          },
        },
      },
    },

    MuiButton: {
      defaultProps: { disableElevation: true },
      styleOverrides: {
        // Cible d'au moins 40 px de haut (le WCAG 2.2 demande 24 px minimum).
        // 40 px à la souris, 48 px au doigt (écran tactile), toutes tailles de bouton.
        root: { minHeight: tokens.cibles.hauteurMinOrdinateur, paddingInline: 16, [tactile]: { minHeight: tokens.cibles.hauteurMinMobile } },
        sizeSmall: { minHeight: 32, [tactile]: { minHeight: tokens.cibles.hauteurMinMobile } },
        sizeLarge: { minHeight: tokens.cibles.hauteurMinMobile },
        outlined: { borderColor: neutres.bordure },
      },
    },
    MuiIconButton: {
      styleOverrides: {
        root: {
          minWidth: tokens.cibles.hauteurMinOrdinateur,
          minHeight: tokens.cibles.hauteurMinOrdinateur,
          [tactile]: { minWidth: tokens.cibles.hauteurMinMobile, minHeight: tokens.cibles.hauteurMinMobile },
        },
      },
    },
    MuiToggleButton: {
      styleOverrides: { root: { minHeight: tokens.cibles.hauteurMinOrdinateur, [tactile]: { minHeight: tokens.cibles.hauteurMinMobile } } },
    },

    // Marges de page : 16 px (xs), 24 px (sm), 32 px (md et plus) ; contenu limité à 1280 px.
    MuiContainer: {
      defaultProps: { maxWidth: false },
      styleOverrides: {
        root: {
          maxWidth: mp.largeurContenuMax,
          paddingInline: mp.marges.xs,
          [`@media (min-width:${bp.sm}px)`]: { paddingInline: mp.marges.sm },
          [`@media (min-width:${bp.md}px)`]: { paddingInline: mp.marges.md },
        },
      },
    },
    // Quand ils manquent de place (téléphone, tablette), les onglets défilent au lieu d'être écrasés.
    MuiTabs: { defaultProps: { variant: 'scrollable', allowScrollButtonsMobile: true, scrollButtons: 'auto' } },

    MuiOutlinedInput: {
      styleOverrides: {
        root: {
          backgroundColor: neutres.surface,
          '& .MuiOutlinedInput-notchedOutline': { borderColor: neutres.bordure },
          '&:hover .MuiOutlinedInput-notchedOutline': { borderColor: neutres.texte },
          '&.Mui-focused .MuiOutlinedInput-notchedOutline': { borderWidth: 2 },
          '&.Mui-disabled': { backgroundColor: neutres.desactiveFond },
        },
      },
    },
    // Libellé toujours visible au-dessus du champ.
    MuiTextField: { defaultProps: { slotProps: { inputLabel: { shrink: true } } } },
    MuiFormHelperText: { styleOverrides: { root: { marginInline: 0, fontSize: rem(t.caption.taille) } } },

    MuiPaper: {
      defaultProps: { elevation: 0 },
      styleOverrides: { outlined: { borderColor: neutres.separateur } },
    },
    MuiCard: { defaultProps: { variant: 'outlined' } },
    MuiAppBar: {
      defaultProps: { elevation: 0, color: 'inherit' },
      styleOverrides: { root: { borderBottom: `1px solid ${neutres.separateur}` } },
    },

    MuiTableCell: {
      styleOverrides: {
        root: { fontVariantNumeric: tokens.typographie.chiffres, borderColor: neutres.separateur, paddingBlock: 10 },
        head: { fontWeight: 600, color: neutres.texte2, backgroundColor: neutres.fond },
      },
    },
    MuiTableRow: {
      styleOverrides: {
        root: {
          '&.MuiTableRow-hover:hover': { backgroundColor: alpha(neutres.texte, 0.04) },
          '&.Mui-selected': { backgroundColor: alpha(c.primary.main, 0.08) },
        },
      },
    },

    MuiChip: { styleOverrides: { root: { fontWeight: 600 }, sizeSmall: { height: 24 } } },
    MuiAlert: {
      defaultProps: { variant: 'standard' },
      styleOverrides: { root: { borderLeft: '4px solid currentColor', borderRadius: tokens.rayon.standard } },
    },
    MuiTooltip: { defaultProps: { arrow: true } },

    // Notifications : fond fixé à la couleur du texte. Sans cela, MUI calcule un autre fond.
    MuiSnackbarContent: {
      styleOverrides: {
        root: { backgroundColor: neutres.texte, color: neutres.surface, borderRadius: tokens.rayon.standard },
      },
    },
  },
});

export default theme;
