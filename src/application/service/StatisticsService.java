package application.service;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import domain.entity.Reservation;
import domain.entity.ReservationStatus;

/** Әкімшіге арналған есеп: күй бойынша брондар саны және үстел түрі бойынша түскен депозит. */
public class StatisticsService {
    private final ReservationService reservationService;

    public StatisticsService(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    public Map<ReservationStatus, Integer> countByStatus() {
        Map<ReservationStatus, Integer> counts = new EnumMap<>(ReservationStatus.class);
        for (ReservationStatus status : ReservationStatus.values()) {
            counts.put(status, 0);
        }
        for (Reservation reservation : reservationService.getAllReservations()) {
            counts.merge(reservation.getStatus(), 1, Integer::sum);
        }
        return counts;
    }

    /** Расталған брондардың депозиті, үстел түрі бойынша. */
    public Map<String, Double> depositsByTableType() {
        Map<String, Double> sums = new LinkedHashMap<>();
        for (Reservation reservation : reservationService.getAllReservations()) {
            if (reservation.getStatus() == ReservationStatus.CONFIRMED && reservation.getPayment() != null) {
                sums.merge(reservation.getTable().getTypeName(), reservation.getPayment().getAmount(), Double::sum);
            }
        }
        return sums;
    }

    public String buildReport() {
        StringBuilder sb = new StringBuilder("Брондар күйі бойынша:\n");
        for (Map.Entry<ReservationStatus, Integer> entry : countByStatus().entrySet()) {
            sb.append(String.format("  %-20s %d%n", entry.getKey().getLabel(), entry.getValue()));
        }
        sb.append("\nТүскен депозит (расталған брондар), үстел түрі бойынша:\n");
        Map<String, Double> deposits = depositsByTableType();
        if (deposits.isEmpty()) {
            sb.append("  әзірге жоқ\n");
        }
        double total = 0;
        for (Map.Entry<String, Double> entry : deposits.entrySet()) {
            sb.append(String.format("  %-20s %.0f тг%n", entry.getKey(), entry.getValue()));
            total += entry.getValue();
        }
        sb.append(String.format("%nБарлығы: %.0f тг%n", total));
        return sb.toString();
    }
}
