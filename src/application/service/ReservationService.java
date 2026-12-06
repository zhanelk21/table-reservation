package application.service;

import domain.exception.ReservationException;
import domain.exception.PaymentException;
import domain.exception.TableUnavailableException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import domain.entity.Customer;
import domain.entity.Payment;
import domain.entity.PaymentMethod;
import domain.entity.Reservation;
import domain.entity.ReservationDetails;
import domain.entity.ReservationStatus;
import domain.entity.Restaurant;
import domain.entity.Table;
import domain.observer.ReservationEvent;
import domain.observer.ReservationListener;
import domain.repository.ReservationRepository;
import domain.repository.TableRepository;

/**
 * Брондау бизнес-логикасы (SRP: тек брондар). Деректер репозиторийлер арқылы, интерфейске тәуелді (DIP).
 * ТӘУЕЛДІЛІК: confirmReservation() ішінде Payment объектісі жасалып пайдаланылады.
 * OBSERVER: әр өзгерістен кейін тіркелген бақылаушыларға оқиға жіберіледі.
 * Әдістер synchronized: интерфейс ағыны мен фондық тазалау ағыны бір үстелді қатар өзгертпейді.
 */
public class ReservationService {
    /** Төлем күтіп тұрған бронь осынша минут өткен соң автоматты түрде жойылады. */
    public static final int DEFAULT_HOLD_MINUTES = 15;

    private final Restaurant restaurant;
    private final ReservationRepository reservations;
    private final TableRepository tables;
    private final int holdMinutes;
    private final List<ReservationListener> listeners = new CopyOnWriteArrayList<>();

    public ReservationService(Restaurant restaurant, ReservationRepository reservations, TableRepository tables) {
        this(restaurant, reservations, tables, DEFAULT_HOLD_MINUTES);
    }

    public ReservationService(Restaurant restaurant, ReservationRepository reservations, TableRepository tables,
                              int holdMinutes) {
        this.restaurant = restaurant;
        this.reservations = reservations;
        this.tables = tables;
        this.holdMinutes = holdMinutes;
    }

    // ---------- Observer ----------
    public void addListener(ReservationListener listener) {
        listeners.add(listener);
    }

    public void removeListener(ReservationListener listener) {
        listeners.remove(listener);
    }

    private void fire(ReservationEvent.Type type, Reservation reservation) {
        ReservationEvent event = new ReservationEvent(type, reservation);
        for (ReservationListener listener : listeners) {
            listener.onReservationEvent(event);
        }
    }

    // ---------- Read ----------
    public synchronized List<Table> getAllTables() {
        return tables.findAll();
    }

    /** Көрсетілген уақытта бос және қонақ санына жеткілікті үстелдерді қайтарады. */
    public synchronized List<Table> findAvailableTables(LocalDateTime start, int guests) throws ReservationException {
        checkTimeAndGuests(start, guests);
        Set<Integer> busyTableIds = busyTableIds(start); // Set: қайталанбайтын бос емес үстел ID-лері
        List<Table> result = new ArrayList<>();
        for (Table table : tables.findAll()) {
            if (table.canSeat(guests) && !busyTableIds.contains(table.getId())) {
                result.add(table);
            }
        }
        return result;
    }

    public synchronized List<Reservation> getReservationsOf(Customer customer) {
        return reservations.findByCustomer(customer.getId());
    }

    public synchronized List<Reservation> getAllReservations() {
        return reservations.findAll();
    }

    public synchronized Reservation findCustomerReservation(Customer customer, int reservationId)
            throws ReservationException {
        Reservation reservation = reservations.findById(reservationId).orElse(null);
        if (reservation == null || reservation.getCustomer().getId() != customer.getId()) {
            throw new ReservationException("Сізде №" + reservationId + " брондау жоқ.");
        }
        return reservation;
    }

    // ---------- Create ----------
    public synchronized Reservation reserve(Customer customer, int tableId, LocalDateTime start, int guests,
                                            String comment) throws ReservationException {
        checkTimeAndGuests(start, guests);
        Table table = tables.findById(tableId)
                .orElseThrow(() -> new ReservationException("ID " + tableId + " үстелі табылмады."));
        if (!table.canSeat(guests)) {
            throw new ReservationException("Үстел №" + table.getNumber() + " тек " + table.getCapacity()
                    + " орынға арналған.");
        }
        if (busyTableIds(start).contains(table.getId())) {
            throw new TableUnavailableException(table.getNumber(), start.format(ReservationDetails.FORMAT));
        }
        Reservation reservation = reservations.add(new Reservation(customer, table, start, guests, comment));
        fire(ReservationEvent.Type.CREATED, reservation);
        return reservation;
    }

    // ---------- Update ----------
    /** Депозит төлеп, броньды растайды. */
    public synchronized Reservation confirmReservation(Customer customer, int reservationId, PaymentMethod method,
                                                       String account)
            throws ReservationException, PaymentException {
        Reservation reservation = findCustomerReservation(customer, reservationId);
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ReservationException("Бұл бронь растауға жатпайды (күйі: "
                    + reservation.getStatus().getLabel() + ").");
        }
        Payment payment = new Payment(reservation.getTable().getDepositAmount(), method, account); // тәуелділік
        payment.process();
        reservation.confirm(payment);
        reservations.update(reservation);
        fire(ReservationEvent.Type.CONFIRMED, reservation);
        return reservation;
    }

    /** Броньнан бас тартады. Расталған болса, депозит қайтарылады (true). */
    public synchronized boolean cancelReservation(Customer customer, int reservationId) throws ReservationException {
        Reservation reservation = findCustomerReservation(customer, reservationId);
        if (!reservation.isActive()) {
            throw new ReservationException("Бронь бұрыннан бас тартылған немесе мерзімі өткен.");
        }
        boolean refund = reservation.getStatus() == ReservationStatus.CONFIRMED;
        if (refund && reservation.getDetails().getStartTime().isBefore(LocalDateTime.now().plusHours(1))) {
            throw new ReservationException("Брондауға 1 сағаттан аз қалды, расталған броньнан бас тартуға болмайды.");
        }
        reservation.cancel();
        reservations.update(reservation);
        fire(ReservationEvent.Type.CANCELLED, reservation);
        return refund;
    }

    /** Әкімші кез келген броньнан бас тарта алады (уақыт шектеуінсіз). */
    public synchronized void cancelByAdmin(int reservationId) throws ReservationException {
        Reservation reservation = reservations.findById(reservationId)
                .orElseThrow(() -> new ReservationException("Бронь №" + reservationId + " табылмады."));
        reservation.cancel();
        reservations.update(reservation);
        fire(ReservationEvent.Type.CANCELLED, reservation);
    }

    // ---------- Delete ----------
    public synchronized void deleteReservation(int reservationId) throws ReservationException {
        Reservation reservation = reservations.findById(reservationId)
                .orElseThrow(() -> new ReservationException("Бронь №" + reservationId + " табылмады."));
        reservations.delete(reservationId);
        fire(ReservationEvent.Type.DELETED, reservation);
    }

    // ---------- Фондық ағын шақыратын әдіс ----------
    /**
     * Төлемі уақытында келмеген (PENDING) брондарды EXPIRED күйіне ауыстырады.
     * Тізімді Iterator арқылы аралап, өңделгенін тізімнен алып тастайды.
     *
     * @return жойылған брондар саны
     */
    public synchronized int expirePendingReservations() {
        List<Reservation> pending = new ArrayList<>(reservations.findByStatus(ReservationStatus.PENDING));
        LocalDateTime now = LocalDateTime.now();
        int expired = 0;
        Iterator<Reservation> iterator = pending.iterator();
        while (iterator.hasNext()) {
            Reservation reservation = iterator.next();
            if (reservation.isHoldExpired(now, holdMinutes)) {
                try {
                    reservation.expire();
                } catch (ReservationException e) {
                    continue; // күйі арада өзгерген болса, өткізіп жібереміз
                }
                reservations.update(reservation);
                fire(ReservationEvent.Type.EXPIRED, reservation);
                iterator.remove();
                expired++;
            }
        }
        return expired;
    }

    public int getHoldMinutes() {
        return holdMinutes;
    }

    // ---------- helpers ----------
    /** Көрсетілген уақытқа қиылысатын белсенді брондағы үстелдердің ID жиыны. */
    private Set<Integer> busyTableIds(LocalDateTime start) {
        Set<Integer> busy = new HashSet<>();
        for (Reservation reservation : reservations.findAll()) {
            if (reservation.isActive() && reservation.getDetails().overlapsWith(start)) {
                busy.add(reservation.getTable().getId());
            }
        }
        return busy;
    }

    private void checkTimeAndGuests(LocalDateTime start, int guests) throws ReservationException {
        if (guests <= 0) {
            throw new ReservationException("Қонақ саны 0-ден көп болуы тиіс.");
        }
        if (!start.isAfter(LocalDateTime.now())) {
            throw new ReservationException("Брондау уақыты болашақта болуы тиіс.");
        }
        if (!restaurant.isOpenFor(start)) {
            throw new ReservationException(String.format(
                    "Мейрамхана %s–%s аралығында жұмыс істейді; бронь %d сағатқа жасалады және осы уақытқа сыюы тиіс.",
                    restaurant.getOpenTime(), restaurant.getCloseTime(), ReservationDetails.DURATION_HOURS));
        }
    }
}
