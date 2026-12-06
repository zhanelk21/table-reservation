package domain.repository;

import java.util.List;
import domain.entity.Order;
import domain.entity.Reservation;

public interface OrderRepository {
    Order add(Order order);

    List<Order> findByReservation(Reservation reservation);
}
