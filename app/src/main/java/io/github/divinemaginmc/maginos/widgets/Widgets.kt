package io.github.divinemaginmc.maginos.widgets

/**
 * Widgets — host surface for Android app widgets.
 *
 * Phase One ships no widget host: an AppWidgetHost must be bound correctly to a
 * real launcher window and released on stop, and half-implemented widget hosting
 * leaks memory and battery. The seam is documented here instead.
 *
 * Planned contract (Phase Two):
 *  • One AppWidgetHost owned by the Home activity, allocated in onCreate and
 *    released in onDestroy.
 *  • Allocations persisted in Room; ids never reused across restarts.
 *  • A GENESIS "widget frame" material: smoked glass backing, titanium hairline,
 *    and an explicit "resize affordance" that is accessible, not gesture-only.
 *  • Reduced-motion and low-RAM behaviour: no auto-advancing widgets promotion;
 *    we host, we do not re-render.
 */
internal object WidgetsContract {
    const val CONTRACT_VERSION = 1
}
