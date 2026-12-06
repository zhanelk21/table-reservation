package infrastructure.audit;

import domain.observer.ReservationEvent;
import domain.observer.ReservationListener;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Екінші бақылаушы: барлық оқиғаны консольге жазады (GUI-дан тәуелсіз жұмыс істейтінін көрсетеді). */
public class ConsoleAuditListener implements ReservationListener {
    @Override
    public void onReservationEvent(ReservationEvent event) {
        System.out.println("[AUDIT " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "] "
                + event.getMessage());
    }
}
