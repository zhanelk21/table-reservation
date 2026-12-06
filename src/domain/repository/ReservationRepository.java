package domain.repository;

import java.util.List;
import java.util.Optional;
import domain.entity.Reservation;
import domain.entity.ReservationStatus;

/** Брондар бойынша толық CRUD. update() күйді және төлемді сақтайды. */
public interface ReservationRepository {
    Reservation add(Reservation reservation);

    Optional<Reservation> findById(int id);

    List<Reservation> findAll();

    List<Reservation> findByCustomer(int customerId);

    List<Reservation> findByStatus(ReservationStatus status);

    void update(Reservation reservation);

    boolean delete(int id);
}
