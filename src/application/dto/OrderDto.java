package application.dto;

import java.util.List;

/** Тапсырыс: тақырып, жолдар және жалпы сома. */
public record OrderDto(int id, int reservationId, int tableNumber, List<String> lines, double total) {

    /** Қолданушыға көрсетуге дайын мәтін. */
    public String format() {
        StringBuilder sb = new StringBuilder(String.format("Тапсырыс №%d (Бронь №%d, үстел №%d)%n",
                id, reservationId, tableNumber));
        for (String line : lines) {
            sb.append(line).append(System.lineSeparator());
        }
        sb.append(String.format("   Барлығы: %.0f тг", total));
        return sb.toString();
    }
}
