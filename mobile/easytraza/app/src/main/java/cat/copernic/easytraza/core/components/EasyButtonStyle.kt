package cat.copernic.easytraza.core.components

/**
 * Estils visuals disponibles per al component [EasyButton].
 *
 * Cada estil defineix una combinació de colors i comportament visual
 * coherent amb la identitat d'EasyTraza.
 *
 * - **Primary** — Botó principal, destacat amb el color corporatiu.
 * - **Secondary** — Botó secundari amb fons blanc i text marró.
 * - **Danger** — Botó d'accions destructives o crítiques.
 * - **Ghost** — Botó transparent, ideal per accions menys prioritàries.
 */
enum class EasyButtonStyle {
    Primary,
    Secondary,
    Danger,
    Ghost
}
