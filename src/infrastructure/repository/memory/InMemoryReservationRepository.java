package infrastructure.repository.memory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import domain.entity.Payment;
import domain.entity.Reservation;
import domain.entity.ReservationStatus;
import domain.repository.ReservationRepository;

public class InMemoryReservationRepository implements ReservationRepository {
    private final Map<Integer, Reservation> byId = new LinkedHashMap<>();
    private int nextId = 1;
    private int nextPaymentId = 1;

    @Override
    public synchronized Reservation add(Reservation reservation) {
        reservation.setId(nextId++);
        byId.put(reservation.getId(), reservation);
        return reservation;
    }

    @Override
    public synchronized Optional<Reservation> findById(int id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public synchronized List<Reservation> findAll() {
        return new ArrayList<>(byId.values());
    }

    @Override
    public synchronized List<Reservation> findByCustomer(int customerId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation reservation : byId.values()) {
            if (reservation.getCustomer().getId() == customerId) {
                result.add(reservation);
            }
        }
        return result;
    }

    @Override
    public synchronized List<Reservation> findByStatus(ReservationStatus status) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation reservation : byId.values()) {
            if (reservation.getStatus() == status) {
                result.add(reservation);
            }
        }
        return result;
    }

    @Override
    public synchronized void update(Reservation reservation) {
        Payment payment = reservation.getPayment();
        if (payment != null && payment.getId() == 0) {
            payment.setId(nextPaymentId++);
        }
        byId.put(reservation.getId(), reservation);
    }

    @Override
    public synchronized boolean delete(int id) {
        return byId.remove(id) != null;
    }
}
