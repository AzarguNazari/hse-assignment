import type { ThemeConfig } from 'antd';

export const designTokens = {
  accent: '#c62828',
  accentHover: '#d94841',
  accentActive: '#9e1b1b',
  accentSoft: '#fdecea',
  accentSoftStrong: '#f7d4d0',

  ink: '#2b2320',
  inkSecondary: '#6d6058',
  inkMuted: '#9c8d82',

  background: '#faf5ec',
  surface: '#ffffff',
  surfaceAlt: '#fdf9f1',
  rowHover: '#fff6f1',

  border: '#ecdfd0',
  borderStrong: '#dcc9b6',

  mint: '#157a5b',
  mintSoft: '#e5f5ee',
  gold: '#9a5a06',
  goldSoft: '#fdf0dc',
  gray: '#6b625c',
  graySoft: '#f2ece6',
  red: '#b3261e',
  redSoft: '#fbe9e7',

  fontFamily: "Roboto, 'Helvetica Neue', Helvetica, Arial, 'Segoe UI', sans-serif",
  radius: 4,
  radiusLarge: 6,
  shadow: '0 1px 2px rgba(80, 45, 20, 0.05)',
  shadowRaised: '0 1px 3px rgba(80, 45, 20, 0.07)',
  shadowOverlay: '0 12px 32px rgba(80, 45, 20, 0.14)',
} as const;

function cssVariableName(key: string): string {
  return `--${key.replace(/[A-Z]/g, (char) => `-${char.toLowerCase()}`)}`;
}

export function applyDesignTokens() {
  const root = document.documentElement;
  Object.entries(designTokens).forEach(([key, value]) => {
    root.style.setProperty(cssVariableName(key), typeof value === 'number' ? `${value}px` : value);
  });
}

export const antdTheme: ThemeConfig = {
  token: {
    colorPrimary: designTokens.accent,
    colorLink: designTokens.accent,
    colorSuccess: designTokens.mint,
    colorWarning: designTokens.gold,
    colorError: designTokens.red,

    colorText: designTokens.ink,
    colorTextSecondary: designTokens.inkSecondary,
    colorTextTertiary: designTokens.inkMuted,
    colorTextPlaceholder: designTokens.inkMuted,
    colorBorder: designTokens.border,
    colorBorderSecondary: designTokens.border,
    colorSplit: designTokens.border,
    colorBgLayout: designTokens.background,
    colorBgContainer: designTokens.surface,
    colorBgElevated: designTokens.surface,
    colorFillAlter: designTokens.surfaceAlt,
    colorFillSecondary: designTokens.graySoft,

    borderRadius: designTokens.radius,
    borderRadiusLG: designTokens.radiusLarge,
    controlHeight: 34,
    fontSize: 13,
    fontSizeLG: 14,
    fontFamily: designTokens.fontFamily,
    boxShadow: designTokens.shadowRaised,
    boxShadowSecondary: designTokens.shadowOverlay,
  },
  components: {
    Layout: {
      headerBg: designTokens.surface,
      headerHeight: 56,
      headerPadding: '0 24px',
    },
    Button: {
      fontWeight: 500,
      primaryShadow: 'none',
      defaultShadow: 'none',
      dangerShadow: 'none',
      defaultBorderColor: designTokens.borderStrong,
      defaultHoverBg: designTokens.surfaceAlt,
      defaultHoverBorderColor: designTokens.accent,
      defaultHoverColor: designTokens.accentActive,
      textHoverBg: designTokens.accentSoft,
      textTextHoverColor: designTokens.accentActive,
      textTextActiveColor: designTokens.accentActive,
    },
    Table: {
      headerBg: designTokens.surfaceAlt,
      headerColor: designTokens.inkMuted,
      headerSortActiveBg: designTokens.graySoft,
      headerSortHoverBg: designTokens.surfaceAlt,
      bodySortBg: designTokens.surfaceAlt,
      rowHoverBg: designTokens.rowHover,
      borderColor: designTokens.border,
      headerSplitColor: 'transparent',
      cellPaddingBlock: 10,
      cellPaddingInline: 16,
      headerBorderRadius: 0,
    },
    Tree: {
      titleHeight: 32,
      indentSize: 16,
      nodeHoverBg: designTokens.surfaceAlt,
      nodeHoverColor: designTokens.ink,
      nodeSelectedBg: designTokens.accentSoft,
      nodeSelectedColor: designTokens.accentActive,
    },
    Tag: {
      defaultBg: designTokens.graySoft,
      defaultColor: designTokens.gray,
    },
    Input: {
      hoverBorderColor: designTokens.accentHover,
      activeShadow: '0 0 0 2px rgba(198, 40, 40, 0.14)',
    },
    Pagination: {
      itemActiveBg: designTokens.accentSoft,
      itemActiveColor: designTokens.accentActive,
      itemActiveColorHover: designTokens.accentActive,
    },
  },
};
