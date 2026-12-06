package app;

import domain.exception.RestaurantException;
import domain.factory.TableFactory;
import java.time.LocalTime;
import domain.entity.Admin;
import domain.entity.MenuItem;
import domain.entity.Restaurant;
import domain.entity.TableType;
import infrastructure.repository.RepositorySet;

/** Бастапқы деректерді дайындайды. Әр бөлім тек сәйкес кесте бос болғанда ғана толтырылады. */
public class DataSeeder {

    public static Restaurant createRestaurant() {
        return new Restaurant("Дастархан", "Алматы қ., Абай даңғылы 10", LocalTime.of(10, 0), LocalTime.of(23, 0));
    }

    public static void seed(RepositorySet repos) throws RestaurantException {
        if (repos.users().findByLogin("admin").isEmpty()) {
            repos.users().add(new Admin("admin", "admin123", "Жүйе әкімшісі", "87001112233"));
        }
        if (repos.tables().findAll().isEmpty()) {
            repos.tables().add(TableFactory.create(TableType.STANDARD, 1, 2, false));
            repos.tables().add(TableFactory.create(TableType.STANDARD, 2, 4, false));
            repos.tables().add(TableFactory.create(TableType.STANDARD, 3, 6, false));
            repos.tables().add(TableFactory.create(TableType.TERRACE, 4, 4, false));
            repos.tables().add(TableFactory.create(TableType.TERRACE, 5, 6, false));
            repos.tables().add(TableFactory.create(TableType.VIP, 6, 8, true));
            repos.tables().add(TableFactory.create(TableType.VIP, 7, 10, false));
        }
        if (repos.menu().findAll().isEmpty()) {
            repos.menu().add(new MenuItem("Бешбармақ", "Ыстық тағам", 4500));
            repos.menu().add(new MenuItem("Лағман", "Ыстық тағам", 2800));
            repos.menu().add(new MenuItem("Манты", "Ыстық тағам", 3200));
            repos.menu().add(new MenuItem("Цезарь салаты", "Салат", 2500));
            repos.menu().add(new MenuItem("Шай (шәйнек)", "Сусын", 1000));
            repos.menu().add(new MenuItem("Лимонад", "Сусын", 1500));
            repos.menu().add(new MenuItem("Чизкейк", "Десерт", 2200));
        }
    }
}
