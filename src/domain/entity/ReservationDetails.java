package domain.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Брондың егжей-тегжейі: уақыты, қонақ саны, ескертпе.
 * КОМПОЗИЦИЯ: бұл объект тек Reservation ішінде жасалады және Reservation-нан тыс өмір сүрмейді.
 */
public class ReservationDetails {
    public static final int DURATION_HOURS = 2;
    public static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final LocalDateTime startTime;
    private final int guestsCount;
    private final String comment;

    // package-private: сырттан жасауға болмайды, тек Reservation жасайды
    ReservationDetails(LocalDateTime startTime, int guestsCount, String comment) {
        this.startTime = startTime;
        this.guestsCount = guestsCount;
        this.comment = (comment == null || comment.trim().isEmpty()) ? "—" : comment.trim();
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return startTime.plusHours(DURATION_HOURS);
    }

    public int getGuestsCount() {
        return guestsCount;
    }

    public String getComment() {
        return comment;
    }

    /** Осы бронь басқа бір уақыт аралығымен қиылыса ма? */
    public boolean overlapsWith(LocalDateTime otherStart) {
        LocalDateTime otherEnd = otherStart.plusHours(DURATION_HOURS);
        return startTime.isBefore(otherEnd) && otherStart.isBefore(getEndTime());
    }

    public String formatStart() {
        return startTime.format(FORMAT);
    }
}
