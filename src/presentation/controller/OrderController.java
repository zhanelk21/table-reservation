package presentation.controller;

import application.dto.OrderDto;
import application.service.AuthService;
import application.service.OrderService;
import application.service.ReservationService;
import domain.entity.Customer;
import domain.entity.Reservation;
import domain.exception.AuthException;
import domain.exception.ReservationException;
import java.util.List;
import java.util.Map;

/** Тағамға тапсырыс беру және тапсырыстар тарихы. */
public class OrderController {
    private final OrderService orders;
    private final ReservationService reservations;
    private final AuthService auth;

    public OrderController(OrderService orders, ReservationService reservations, AuthService auth) {
        this.orders = orders;
        this.reservations = reservations;
        this.auth = auth;
    }

    /** @param itemQuantities тағам ID → саны */
    public OrderDto placeOrder(int customerId, int reservationId, Map<Integer, Integer> itemQuantities)
            throws ReservationException, AuthException {
        Customer customer = auth.findCustomerById(customerId);
        return DtoMapper.toDto(orders.placeOrder(customer, reservationId, itemQuantities));
    }

    public List<OrderDto> getOrders(int customerId, int reservationId) throws ReservationException, AuthException {
        Customer customer = auth.findCustomerById(customerId);
        Reservation reservation = reservations.findCustomerReservation(customer, reservationId);
        return DtoMapper.mapAll(orders.getOrdersOf(reservation), DtoMapper::toDto);
    }
}
