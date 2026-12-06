package domain.observer;

/**
 * ПАТТЕРН: Observer — бақылаушы интерфейсі.
 * ReservationService (бақыланатын) өзін тыңдайтындар кім екенін білмейді: GUI, аудит-лог және т.б.
 * Бұл фондық ағыннан (мерзімі өткен бронь) келетін өзгерістерді интерфейске жеткізудің таза жолы.
 */
public interface ReservationListener {
    void onReservationEvent(ReservationEvent event);
}
