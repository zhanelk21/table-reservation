package domain.entity;

import java.time.LocalDateTime;
import java.time.LocalTime;

/** Мейрамхана туралы мәлімет және жұмыс уақыты. Үстелдер мен мәзір дерекқорда сақталады. */
public class Restaurant {
    private final String name;
    private final String address;
    private final LocalTime openTime;
    private final LocalTime closeTime;

    public Restaurant(String name, String address, LocalTime openTime, LocalTime closeTime) {
        this.name = name;
        this.address = address;
        this.openTime = openTime;
        this.closeTime = closeTime;
    }

    /** Бронь (ұзақтығы ReservationDetails.DURATION_HOURS) жұмыс уақытына сыя ма? */
    public boolean isOpenFor(LocalDateTime start) {
        LocalDateTime end = start.plusHours(ReservationDetails.DURATION_HOURS);
        boolean sameDay = start.toLocalDate().equals(end.toLocalDate());
        return sameDay && !start.toLocalTime().isBefore(openTime) && !end.toLocalTime().isAfter(closeTime);
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public LocalTime getOpenTime() {
        return openTime;
    }

    public LocalTime getCloseTime() {
        return closeTime;
    }
}
