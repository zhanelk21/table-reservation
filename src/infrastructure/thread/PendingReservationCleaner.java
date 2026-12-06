package infrastructure.thread;

import application.service.ReservationService;

/**
 * Жеке ағында (Thread + Runnable) жұмыс істейтін фондық тапсырма.
 * Белгілі аралықпен депозиті төленбеген брондарды тауып, мерзімі өткендерін жояды,
 * сонда үстел басқа клиенттерге қайта бос болады. Нәтиже Observer арқылы интерфейске жетеді.
 */
public class PendingReservationCleaner implements Runnable {
    private final ReservationService service;
    private final long intervalMillis;
    private volatile boolean running = true;

    public PendingReservationCleaner(ReservationService service, long intervalMillis) {
        this.service = service;
        this.intervalMillis = intervalMillis;
    }

    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                service.expirePendingReservations();
            } catch (RuntimeException e) { // дерекқор уақытша қолжетімсіз болса, ағын тоқтамайды
                System.err.println("Фондық тазалау қатесі: " + e.getMessage());
            }
            try {
                Thread.sleep(intervalMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public void stop() {
        running = false;
    }

    /** Ағынды daemon етіп іске қосады: терезе жабылғанда бағдарлама тоқтауына кедергі келтірмейді. */
    public Thread start() {
        Thread thread = new Thread(this, "pending-reservation-cleaner");
        thread.setDaemon(true);
        thread.start();
        return thread;
    }
}
