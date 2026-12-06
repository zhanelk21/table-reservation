package presentation.controller;

import application.dto.MenuItemDto;
import application.service.MenuService;
import domain.exception.ReservationException;
import java.util.List;

/** Мәзір CRUD (әкімші) және оқу (клиент). */
public class MenuController {
    private final MenuService menu;

    public MenuController(MenuService menu) {
        this.menu = menu;
    }

    public List<MenuItemDto> getAll() {
        return DtoMapper.mapAll(menu.getAll(), DtoMapper::toDto);
    }

    public MenuItemDto add(String name, String category, double price) throws ReservationException {
        return DtoMapper.toDto(menu.add(name, category, price));
    }

    public void update(int id, String name, String category, double price) throws ReservationException {
        menu.update(id, name, category, price);
    }

    public void delete(int id) throws ReservationException {
        menu.delete(id);
    }
}
