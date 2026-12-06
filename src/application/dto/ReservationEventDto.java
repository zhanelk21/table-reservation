package application.dto;

/** Брондағы өзгеріс туралы оқиға (интерфейс домен объектілерін көрмейді). */
public record ReservationEventDto(String type, String message, int customerId) {
}
