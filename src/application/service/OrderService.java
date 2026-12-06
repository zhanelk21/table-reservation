package application.service;

import domain.exception.ReservationException;
import java.util.List;
import java.util.Map;
import domain.entity.Customer;
import domain.entity.MenuItem;
import domain.entity.Order;
import domain.entity.Reservation;
import domain.entity.ReservationStatus;
import domain.repository.MenuRepository;
import domain.repository.OrderRepository;

/** Расталған брондар бойынша тағамға тапсырыс беру логикасы. */
public class OrderService {
    private final ReservationService reservationService;
    private final OrderRepository orders;
    private final MenuRepository menu;

    public OrderService(ReservationService reservationService, OrderRepository orders, MenuRepository menu) {
        this.reservationService = reservationService;
        this.orders = orders;
        this.menu = menu;
    }

    /** @param itemQuantities тағам ID → саны */
    public Order placeOrder(Customer customer, int reservationId, Map<Integer, Integer> itemQuantities)
            throws ReservationException {
        Reservation reservation = reservationService.findCustomerReservation(customer, reservationId);
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ReservationException("Тапсырыс беру үшін бронь расталған болуы тиіс (қазіргі күйі: "
                    + reservation.getStatus().getLabel() + ").");
        }
        if (itemQuantities.isEmpty()) {
            throw new ReservationException("Тапсырыс бос болмауы тиіс.");
        }
        Order order = new Order(reservation);
        for (Map.Entry<Integer, Integer> entry : itemQuantities.entrySet()) {
            MenuItem item = menu.findById(entry.getKey()).orElse(null);
            if (item == null) {
                throw new ReservationException("Мәзірде ID " + entry.getKey() + " тағамы жоқ.");
            }
            order.addItem(item, entry.getValue());
        }
        return orders.add(order);
    }

    public List<Order> getOrdersOf(Reservation reservation) {
        return orders.findByReservation(reservation);
    }
}
