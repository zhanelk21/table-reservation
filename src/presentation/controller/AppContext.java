package presentation.controller;

/** Интерфейске берілетін controller-лердің жиыны (Application жинайды, UI тек controller-лерді пайдаланады). */
public record AppContext(AuthController auth, ReservationController reservations, OrderController orders,
                         MenuController menu, StatsController stats, String storageName, boolean persistent) {
}
