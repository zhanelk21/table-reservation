package presentation.ui;

import presentation.controller.AppContext;
import domain.exception.AuthException;
import domain.exception.ReservationException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import application.dto.MenuItemDto;
import application.dto.OrderDto;
import application.dto.UserDto;

/** Мәзірден тағам таңдап, сан енгізіп, расталған броньға тапсырыс беру терезесі. */
class OrderDialog extends JDialog {
    private static final int QUANTITY_COLUMN = 4;

    private final AppContext ctx;
    private final UserDto customer;
    private final int reservationId;
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Тағам", "Санаты", "Бағасы", "Саны (өзгертіңіз)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == QUANTITY_COLUMN;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == QUANTITY_COLUMN || column == 0 ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(model);

    OrderDialog(Component parent, AppContext ctx, UserDto customer, int reservationId) {
        super(SwingUtilities.getWindowAncestor(parent), "Бронь №" + reservationId + " — тапсырыс",
                ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.customer = customer;
        this.reservationId = reservationId;
        table.setRowHeight(24);

        for (MenuItemDto item : ctx.menu().getAll()) {
            model.addRow(new Object[]{item.id(), item.name(), item.category(),
                    String.format("%.0f тг", item.price()), 0});
        }

        JButton orderButton = new JButton("Тапсырыс беру");
        orderButton.addActionListener(e -> placeOrder());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(orderButton);

        add(new JLabel("  Қажетті тағамның «Саны» бағанына 1, 2, ... жазыңыз:"), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        setSize(620, 360);
        setLocationRelativeTo(parent);
    }

    private void placeOrder() {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        Map<Integer, Integer> quantities = new LinkedHashMap<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            Object value = model.getValueAt(i, QUANTITY_COLUMN);
            int quantity = value instanceof Integer ? (Integer) value : 0;
            if (quantity > 0) {
                quantities.put((Integer) model.getValueAt(i, 0), quantity);
            }
        }
        try {
            OrderDto order = ctx.orders().placeOrder(customer.id(), reservationId, quantities);
            UiUtil.info(this, order.format());
            dispose();
        } catch (ReservationException | AuthException e) {
            UiUtil.error(this, e.getMessage());
        } catch (RuntimeException e) {
            UiUtil.technicalError(this, e);
        }
    }
}
