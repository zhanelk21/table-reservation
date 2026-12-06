package application.dto;

import java.time.LocalDateTime;

/** Бронь туралы интерфейске қажетті деректер (Reservation, Customer, Table, ReservationDetails біріктірілген). */
public record ReservationDto(int id, int customerId, String customerName, int tableId, int tableNumber,
                             String tableTypeName, LocalDateTime start, String startText, int guests,
                             String statusCode, String statusLabel, double deposit, String comment) {

    /** Кестеде көрсетілетін үстел белгісі, мысалы «№4 (Террасса)». */
    public String tableLabel() {
        return "№" + tableNumber + " (" + tableTypeName + ")";
    }
}
