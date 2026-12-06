package presentation.controller;

import application.dto.MenuItemDto;
import application.dto.OrderDto;
import application.dto.PaymentMethodDto;
import application.dto.ReservationDto;
import application.dto.ReservationEventDto;
import application.dto.TableDto;
import application.dto.UserDto;
import domain.entity.Admin;
import domain.entity.MenuItem;
import domain.entity.Order;
import domain.entity.OrderItem;
import domain.entity.PaymentMethod;
import domain.entity.Reservation;
import domain.entity.Table;
import domain.entity.User;
import domain.observer.ReservationEvent;
import java.util.ArrayList;
import java.util.List;

/** Interface Adapters: Entity → DTO түрлендіру. Интерфейс (ui) домен классын ешқашан көрмейді. */
final class DtoMapper {
    private DtoMapper() {
    }

    static UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getLogin(), u.getFullName(), u.getPhone(), u.getRole(), u instanceof Admin);
    }

    static TableDto toDto(Table t) {
        return new TableDto(t.getId(), t.getNumber(), t.getTypeName(), t.getCapacity(), t.getDepositAmount(),
                t.getDescription());
    }

    static ReservationDto toDto(Reservation r) {
        Table t = r.getTable();
        return new ReservationDto(r.getId(), r.getCustomer().getId(), r.getCustomer().getFullName(), t.getId(),
                t.getNumber(), t.getTypeName(), r.getDetails().getStartTime(), r.getDetails().formatStart(),
                r.getDetails().getGuestsCount(), r.getStatus().name(), r.getStatus().getLabel(),
                t.getDepositAmount(), r.getDetails().getComment());
    }

    static MenuItemDto toDto(MenuItem m) {
        return new MenuItemDto(m.getId(), m.getName(), m.getCategory(), m.getPrice());
    }

    static OrderDto toDto(Order o) {
        List<String> lines = new ArrayList<>();
        for (OrderItem item : o.getItems()) {
            lines.add(item.toString());
        }
        return new OrderDto(o.getId(), o.getReservation().getId(), o.getReservation().getTable().getNumber(),
                lines, o.getTotal());
    }

    static PaymentMethodDto toDto(PaymentMethod m) {
        return new PaymentMethodDto(m.name(), m.getLabel(), m.getHint());
    }

    static ReservationEventDto toDto(ReservationEvent e) {
        return new ReservationEventDto(e.getType().name(), e.getMessage(), e.getReservation().getCustomer().getId());
    }

    static <E, D> List<D> mapAll(List<E> source, java.util.function.Function<E, D> mapper) {
        List<D> result = new ArrayList<>();
        for (E item : source) {
            result.add(mapper.apply(item));
        }
        return result;
    }
}
