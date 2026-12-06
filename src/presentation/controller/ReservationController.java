package presentation.controller;

import application.dto.PaymentMethodDto;
import application.dto.ReservationDto;
import application.dto.ReservationEventDto;
import application.dto.TableDto;
import application.service.AuthService;
import application.service.ReservationService;
import domain.entity.Customer;
import domain.entity.PaymentMethod;
import domain.exception.AuthException;
import domain.exception.PaymentException;
import domain.exception.ReservationException;
import domain.observer.ReservationListener;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Брондау бойынша controller. Интерфейс тек ID және қарапайым мәндер береді, DTO қайтарып алады.
 * Observer: ui-дың Consumer-ін домен ReservationListener-іне бейімдейді.
 */
public class ReservationController {
    private final ReservationService reservations;
    private final AuthService auth;
    private final Map<Consumer<ReservationEventDto>, ReservationListener> adapters = new ConcurrentHashMap<>();

    public ReservationController(ReservationService reservations, AuthService auth) {
        this.reservations = reservations;
        this.auth = auth;
    }

    public List<TableDto> findAvailableTables(LocalDateTime start, int guests) throws ReservationException {
        return DtoMapper.mapAll(reservations.findAvailableTables(start, guests), DtoMapper::toDto);
    }

    public ReservationDto reserve(int customerId, int tableId, LocalDateTime start, int guests, String comment)
            throws ReservationException, AuthException {
        Customer customer = auth.findCustomerById(customerId);
        return DtoMapper.toDto(reservations.reserve(customer, tableId, start, guests, comment));
    }

    public List<ReservationDto> getReservationsOf(int customerId) throws AuthException {
        Customer customer = auth.findCustomerById(customerId);
        return DtoMapper.mapAll(reservations.getReservationsOf(customer), DtoMapper::toDto);
    }

    public List<ReservationDto> getAllReservations() {
        return DtoMapper.mapAll(reservations.getAllReservations(), DtoMapper::toDto);
    }

    public List<PaymentMethodDto> paymentMethods() {
        List<PaymentMethodDto> result = new ArrayList<>();
        for (PaymentMethod method : PaymentMethod.values()) {
            result.add(DtoMapper.toDto(method));
        }
        return result;
    }

    public ReservationDto pay(int customerId, int reservationId, String methodCode, String account)
            throws ReservationException, PaymentException, AuthException {
        Customer customer = auth.findCustomerById(customerId);
        PaymentMethod method = PaymentMethod.valueOf(methodCode);
        return DtoMapper.toDto(reservations.confirmReservation(customer, reservationId, method, account));
    }

    /** @return true болса, депозит қайтарылады */
    public boolean cancel(int customerId, int reservationId) throws ReservationException, AuthException {
        return reservations.cancelReservation(auth.findCustomerById(customerId), reservationId);
    }

    public void cancelByAdmin(int reservationId) throws ReservationException {
        reservations.cancelByAdmin(reservationId);
    }

    public void delete(int reservationId) throws ReservationException {
        reservations.deleteReservation(reservationId);
    }

    public int holdMinutes() {
        return reservations.getHoldMinutes();
    }

    // ---------- Observer ----------
    public void addListener(Consumer<ReservationEventDto> listener) {
        ReservationListener adapter = event -> listener.accept(DtoMapper.toDto(event));
        adapters.put(listener, adapter);
        reservations.addListener(adapter);
    }

    public void removeListener(Consumer<ReservationEventDto> listener) {
        ReservationListener adapter = adapters.remove(listener);
        if (adapter != null) {
            reservations.removeListener(adapter);
        }
    }
}
