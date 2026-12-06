package app;

import domain.exception.RestaurantException;
import domain.exception.StorageException;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import domain.entity.Restaurant;
import infrastructure.audit.ConsoleAuditListener;
import infrastructure.repository.RepositorySet;
import infrastructure.datasource.Database;
import application.service.AuthService;
import application.service.MenuService;
import application.service.OrderService;
import application.service.ReservationService;
import application.service.StatisticsService;
import infrastructure.thread.PendingReservationCleaner;
import presentation.controller.AppContext;
import presentation.controller.AuthController;
import presentation.controller.MenuController;
import presentation.controller.OrderController;
import presentation.controller.ReservationController;
import presentation.controller.StatsController;
import presentation.ui.LoginFrame;

/**
 * Қосымшаның құрамдас бөліктерін байланыстырады (composition root): дерекқор → репозиторийлер →
 * сервистер → фондық ағын → controller-лер → интерфейс. Main-де бизнес-логика жоқ, тек осы класты іске қосады.
 */
public class Application {
    private static final long CLEANER_INTERVAL_MILLIS = 30_000;

    public void run() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // әдепкі көрініс қалады
        }

        RepositorySet repositories;
        String storageName;
        boolean persistent;
        try {
            Database database = Database.getInstance();
            database.initSchema();
            repositories = RepositorySet.jdbc(database);
            storageName = "PostgreSQL (" + database.getUrl() + ")";
            persistent = true;
        } catch (StorageException e) {
            System.err.println("ЕСКЕРТУ: " + e.getMessage());
            System.err.println("Деректер қорсыз, жедел жадта жұмыс істейміз — қайта іске қосқанда деректер жоғалады!");
            repositories = RepositorySet.inMemory();
            storageName = "ЖЕДЕЛ ЖАД — дерекқорға қосыла алмады, деректер сақталмайды";
            persistent = false;
        }

        try {
            DataSeeder.seed(repositories);
        } catch (RestaurantException | StorageException e) {
            System.err.println("Бастапқы деректерді дайындау қатесі: " + e.getMessage());
            return;
        }

        Restaurant restaurant = DataSeeder.createRestaurant();
        AuthService auth = new AuthService(repositories.users());
        ReservationService reservationService =
                new ReservationService(restaurant, repositories.reservations(), repositories.tables());
        OrderService orderService =
                new OrderService(reservationService, repositories.orders(), repositories.menu());
        MenuService menuService = new MenuService(repositories.menu());
        StatisticsService statisticsService = new StatisticsService(reservationService);

        reservationService.addListener(new ConsoleAuditListener()); // Observer
        new PendingReservationCleaner(reservationService, CLEANER_INTERVAL_MILLIS).start(); // фондық ағын

        // Presentation қабаты: controller-лер сервистерді DTO арқылы интерфейске жеткізеді
        AppContext context = new AppContext(
                new AuthController(auth),
                new ReservationController(reservationService, auth),
                new OrderController(orderService, reservationService, auth),
                new MenuController(menuService),
                new StatsController(statisticsService),
                storageName, persistent);
        SwingUtilities.invokeLater(() -> new LoginFrame(context).setVisible(true));
    }
}
