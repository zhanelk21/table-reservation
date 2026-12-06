package presentation.ui;

import java.awt.Component;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import application.dto.ReservationDto;

/** Интерфейске ортақ шағын көмекшілер: хабарламалар, оқуға ғана арналған кесте моделі, уақыт түрлендіру. */
final class UiUtil {
    private UiUtil() {
    }

    static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Қате", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Ақпарат", JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Растау", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    /** Техникалық (дерекқор) қатесін де қолданушыға түсінікті хабарлайды. */
    static void technicalError(Component parent, RuntimeException e) {
        error(parent, "Жүйелік қате: " + e.getMessage());
    }

    static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    static LocalDateTime toLocalDateTime(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    static Date toDate(LocalDateTime dateTime) {
        return Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    static Object[] reservationRow(ReservationDto r, boolean withCustomer) {
        Object table = r.tableLabel();
        Object deposit = String.format("%.0f тг", r.deposit());
        if (withCustomer) {
            return new Object[]{r.id(), r.customerName(), table, r.startText(), r.guests(), r.statusLabel(), deposit};
        }
        return new Object[]{r.id(), table, r.startText(), r.guests(), r.statusLabel(), deposit};
    }
}
