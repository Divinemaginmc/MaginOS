# GENESIS — Magin OS Design System

> **One home. Every Magin.**
> Codename **GENESIS** · Phase One

GENESIS is the visual language of Magin OS. It is a night-lit, material-first
system: smoked optical glass, precision titanium, translucent crystal, pearl
white and restrained aurora reflections. It is deliberately **not** a Material
dashboard and **not** a reskinned third-party launcher. Every surface in the
product should look as if it were machined from the same billet.

---

## 1. Principles

1. **Night first.** The product is a night sky, not a billboard. Light is earned:
   it arrives on edges, in reflections, and at moments of interaction.
2. **Material truth.** Glass refracts, titanium catches light on one edge, crystal
   has depth. We express material through gradients, hairlines and layered
   translucency — never through flat boxes with heavy shadows.
3. **Type leads.** Large humanist numerals for the clock, tracked mono captions for
   system labels. Typography does the ornamentation work.
4. **One brand object.** The **Genesis Core** is the only logo-like object. It
   appears small and quiet, never repeated as decoration.
5. **Honest states.** Missing apps look missing. Future products look future.
   Nothing is ever faked to make the screen look busier.

---

## 2. Color

| Token | Hex | Use |
|---|---|---|
| `Background` | `#07090E` | Deep space behind everything |
| `Surface` | `#11151D` | Smoked optic glass base |
| `SurfaceRaised` | `#1B222D` | Floating glass, sheets, dock |
| `TextPrimary` | `#F4F7FC` | Clock, titles, app labels |
| `TextSecondary` | `#B8C7DB` | Dates, captions, metadata |
| `AuroraBlue` | `#7DAAFF` | Primary accent, selection, links |
| `CrystalMint` | `#72E5D0` | Presence, "installed", live seconds, focus |
| `AtmosphericViolet` | `#A18BFF` | Rare counterpoint, work-profile marks |
| `Pearl` | `#F7F5F0` | Brightest typographic moments (sparingly) |
| `Ink` | `#05070B` | Content on pearl/light surfaces |
| `Hairline` | `#1FFFFFFF` | 1dp machined bevel |
| `HairlineSoft` | `#0DFFFFFF` | Dividers inside glass |

**Aurora gradient** (use at most once per screen):
`AuroraBlue → AtmosphericViolet → CrystalMint`.

**Rules**

- Never place Aurora Blue directly on Crystal Mint for text.
- Text on glass is always `TextPrimary` at ≥ 0.85 opacity, or `TextSecondary`.
- Error states use a desaturated rose (`#FF9A9A`), never pure red.
- Color is a material, not decoration: an element is tinted because it *is*
  present, selected, or live.

---

## 3. Materials

Implemented once in `designsystem/Materials.kt`.

### Smoked glass (`glassPanel`)
- Vertical gradient `SurfaceRaised (0.78–0.92) → Surface (0.86)`.
- Top bevel: `Hairline → transparent` over ~140px.
- Corner radii: **28dp** (large sheets), **20dp** (cards), **14dp** (utility).
- Elevation is expressed with a tight ambient shadow in `Ink`, never a grey glow.

### Titanium (`titaniumRim`)
- 1dp border, brightest at the top edge, fading at the sides, faint at the bottom.
- Used on the Settings close button, chips and the Genesis Core ring.

### Crystal
- Reserved for the Core and Magin icons (rendered artwork).
- In UI chrome, crystal is represented by the `CrystalMint` glow and a 1.2dp
  sweep-gradient ring — never by simulated 3D in code.

### Pearl
- Flat, matte, precious. Only the primary action chip and a single typographic
  moment per screen.

---

## 4. The Genesis Core

A single dimensional brand object: **three interconnected luminous ribbons**
(icy blue, crystal mint, violet) passing through a brushed titanium ring.
It represents the Magin products woven into one home.

| Use | Size | Halo |
|---|---|---|
| Splash / app icon | 108dp canvas | Static radial |
| Settings footer | 54dp | Soft, looping |
| Header lockup | 22–26dp | None (crisp) |
| Empty states | 96dp | Soft |

**Rules**

- Never draw the Core as a vector of circles in UI. It is always the rendered
  artwork asset (`genesis_core.webp`) so it reads as a real object.
- Halo animation is slow (5.2s), linear, and **disabled entirely** under
  reduced motion.
- Never place the Core on a light surface.

---

## 5. Typography

| Role | Face | Weight | Size / tracking |
|---|---|---|---|
| Clock | Manrope | Regular | 68sp, −2.5sp (46sp compact) |
| AM/PM, seconds | JetBrains Mono | Medium | 11sp, +1sp |
| Date | Manrope | Medium | 14sp, +0.2sp |
| Page title | Manrope | SemiBold | 20sp, −0.2sp |
| Body | Manrope | Regular | 14sp / 20sp |
| Body strong | Manrope | Medium | 14sp |
| App label | Manrope | Medium | 11sp, +0.1sp |
| Section label | JetBrains Mono | Medium | 10sp, +1.6sp, uppercase |
| Micro label | JetBrains Mono | Medium | 9sp, +1.2sp, uppercase |

Both faces are licensed under the SIL Open Font License and are bundled in
`res/font` (no runtime font downloads, which keeps Home instant and offline).

**Rules**

- Section labels are always uppercase with tracking. Never use them for sentences.
- The clock is the only element allowed above 32sp.
- Do not use more than three type sizes in one card.

---

## 6. Layout & density

- Page gutter: **22dp**.
- Home favorites grid: 3–5 columns (default 4), 18dp vertical rhythm.
- Dock: a single smoked-glass capsule, 30dp radius, up to 5 apps + drawer glyph.
- Drawer rows: 44dp icons, 14dp gap, 2dp list spacing.
- Sheets: 88–90% height, 18dp inner padding, header with kicker + title + CLOSE.
- Touch targets: ≥ 44dp; icon tiles ≥ 48dp in the dock.

---

## 7. Motion

Motion is **material**, not choreography.

| Interaction | Motion | Duration |
|---|---|---|
| Drawer open | slide up ½ + fade | 280ms (Compose default spring) |
| Sheet | Compose modal sheet | system |
| Core halo | alpha breath | 5.2s loop, linear |
| Toast | fade + ⅓ slide | default |
| Long-press | none (haptic only) | — |

**Reduced motion** (`LauncherPrefs.reducedMotion`):
halo becomes static, the Core loses its blur pass, and alpha breathing stops.
This is honored in the Core, Home and Settings. System animator scale is also
respected by Compose by default.

---

## 8. Iconography

- **Magin apps**: bespoke dimensional artwork in one family (smoked glass tile,
  titanium rim, single crystal subject). Rendered as optimized WebP; the launcher
  icon and the tile share one source render.
- **Other apps**: the **real** Android icon, never replaced by a generic shape.
  Icons are decoded at display size on an IO dispatcher; a monogram fallback is
  shown only when Android returns no drawable.
- **Chromeless glyphs** (search, settings, drawer): drawn with `Canvas` on the
  GENESIS hairline language — no stock Material icons in the brand surfaces.

---

## 9. Accessibility

- Minimum contrast targets WCAG AA for body text on glass.
- All interactive elements have content descriptions or visible labels.
- A `semantics { heading() }` marker is applied to the clock.
- Layouts use `sp` for text and scale with large fonts; the dock and sheets
  ellipsize rather than clip.
- Reduced motion is a first-class setting, not an easter egg.
- Orientation and configuration changes are handled without activity restart.

---

## 10. Do / Don't

| Do | Don't |
|---|---|
| Let the wallpaper show through glass | Cover the wallpaper with opaque cards |
| Use one aurora gradient per surface | Gradient every border |
| Keep labels uppercase and tracked | Track body copy |
| Show a real app's real icon | Substitute emoji or a coloured circle for an installed app |
| Say "Not installed" | Fabricate an installed state or a fake badge |

---

## 10b. Home composition reference

![GENESIS Home composition](../docs/assets/genesis-home-preview.webp)

This is an **illustrative composition render** assembled from the product's own
wallpaper, artwork, palette, type and measurements — not a screenshot from a
device. It exists to review layout and material balance. The device build applies
real app icons, real app names and live data in the same positions.

Reading the composition top to bottom: Genesis lockup and tagline, optional
"Setup" chip while Magin OS is not yet Home; large clock with locale date; real
recents rail; 4-column favorites with 54dp icons and 11sp labels; ecosystem rail
with presence dots; smoked-glass search pill; dock capsule with integrated
drawer glyph.

---

## 11. Asset inventory (Phase One)

| Asset | Purpose | Format |
|---|---|---|
| `genesis_core.webp` | Brand object | 640² WebP |
| `wallpaper_genesis.webp` | Original wallpaper | 1080×2340 WebP |
| `icon_maginx.webp` | Magin X | 288² WebP |
| `icon_maginx_agent.webp` | maginx-Agent | 288² WebP |
| `icon_magincut.webp` | MaginCut | 288² WebP |
| `icon_maginplay.webp` | MaginPlay | 288² WebP |
| `icon_maginmemory.webp` | MaginMemory | 288² WebP |
| `icon_maginx_linux.webp` | MaginXLinux | 288² WebP |
| `icon_absolution.webp` | Absolution | 288² WebP |
| `icon_magin_ground.webp` | Magin Ground | 288² WebP |
| `ic_launcher_foreground.webp` | Adaptive icon foreground | 432² WebP |
| `ic_launcher_monochrome.webp` | Android 13 themed icon | 432² WebP |

All artwork is original, generated for this project, and committed without
third-party imagery. `icon_opencity_magin` and `icon_magin_links` currently
ship as interim vector marks pending their dimensional renders (tracked in
`docs/ROADMAP.md`).
