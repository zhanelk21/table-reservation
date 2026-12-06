package infrastructure.repository.memory;

import java.util.ArrayList;
import java.util.List;
import domain.entity.Order;
import domain.entity.Reservation;
import domain.repository.OrderRepository;

public class InMemoryOrderRepository implements OrderRepository {
    private final List<Order> orders = new ArrayList<>();
    private int nextId = 1;

    @Override
    public synchronized Order add(Order order) {
        order.setId(nextId++);
        orders.add(order);
        return order;
    }

    @Override
    public synchronized List<Order> findByReservation(Reservation reservation) {
        List<Order> result = new ArrayList<>();
        for (Order order : orders) {
            if (order.getReservation().getId() == reservation.getId()) {
                result.add(order);
            }
        }
        return result;
    }
}
