package application.service;

import domain.exception.ReservationException;
import java.util.List;
import domain.entity.MenuItem;
import domain.repository.MenuRepository;

/** Мәзірді басқару (әкімші үшін CRUD). Тексеру MenuItem ішінде, сақтау MenuRepository-де. */
public class MenuService {
    private final MenuRepository menu;

    public MenuService(MenuRepository menu) {
        this.menu = menu;
    }

    public List<MenuItem> getAll() {
        return menu.findAll();
    }

    public MenuItem add(String name, String category, double price) throws ReservationException {
        try {
            return menu.add(new MenuItem(name, category, price));
        } catch (IllegalArgumentException e) {
            throw new ReservationException(e.getMessage());
        }
    }

    public void update(int id, String name, String category, double price) throws ReservationException {
        MenuItem item = menu.findById(id).orElseThrow(() -> new ReservationException("Мәзірде ID " + id + " тағамы жоқ."));
        try {
            item.setName(name);
            item.setCategory(category);
            item.setPrice(price);
        } catch (IllegalArgumentException e) {
            throw new ReservationException(e.getMessage());
        }
        menu.update(item);
    }

    public void delete(int id) throws ReservationException {
        if (!menu.delete(id)) {
            throw new ReservationException("Мәзірде ID " + id + " тағамы жоқ.");
        }
    }
}
