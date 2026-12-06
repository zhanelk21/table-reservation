package presentation.ui;

import presentation.controller.AppContext;
import domain.exception.AuthException;
import domain.exception.PaymentException;
import domain.exception.ReservationException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import application.dto.OrderDto;
import application.dto.PaymentMethodDto;
import application.dto.ReservationDto;
import application.dto.UserDto;

/** Клиент: өз брондарын көреді, депозит төлейді, бас тартады, тағамға тапсырыс береді. */
public class MyReservationsPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final UserDto customer;
    private final DefaultTableModel model =
            UiUtil.readOnlyModel("Бронь №", "Үстел", "Уақыты", "Қонақ", "Күйі", "Депозит");
    private final JTable table = new JTable(model);

    public MyReservationsPanel(AppContext ctx, UserDto customer) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        this.customer = customer;
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        JButton payButton = new JButton("Депозит төлеу");
        JButton cancelButton = new JButton("Бас тарту");
        JButton orderButton = new JButton("Тағамға тапсырыс беру");
        JButton historyButton = new JButton("Тапсырыстар тарихы");
        payButton.addActionListener(e -> pay());
        cancelButton.addActionListener(e -> cancel());
        orderButton.addActionListener(e -> order());
        historyButton.addActionListener(e -> showOrders());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        buttons.add(payButton);
        buttons.add(cancelButton);
        buttons.add(orderButton);
        buttons.add(historyButton);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private Integer selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiUtil.error(this, "Алдымен тізімнен броньды таңдаңыз.");
            return null;
        }
        return (Integer) model.getValueAt(row, 0);
    }

    private void pay() {
        Integer id = selectedId();
        if (id == null) {
            return;
        }
        JComboBox<PaymentMethodDto> method = new JComboBox<>(ctx.reservations().paymentMethods().toArray(new PaymentMethodDto[0]));
        JTextField account = new JTextField();
        JPanel panel = new JPanel(new GridLayout(2, 2, 6, 6));
        panel.add(new JLabel("Төлем тәсілі:"));
        panel.add(method);
        panel.add(new JLabel("Карта (16 сан) / Kaspi телефон (10 сан):"));
        panel.add(account);
        if (JOptionPane.showConfirmDialog(this, panel, "Депозит төлеу", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            ctx.reservations().pay(customer.id(), id, ((PaymentMethodDto) method.getSelectedItem()).code(),
                    account.getText());
            UiUtil.info(this, "Төлем өтті, бронь расталды.");
        } catch (PaymentException | ReservationException | AuthException e) {
            UiUtil.error(this, e.getMessage());
        } catch (RuntimeException e) {
            UiUtil.technicalError(this, e);
        }
    }

    private void cancel() {
        Integer id = selectedId();
        if (id == null || !UiUtil.confirm(this, "Бронь №" + id + " бас тартылсын ба?")) {
            return;
        }
        try {
            boolean refund = ctx.reservations().cancel(customer.id(), id);
            UiUtil.info(this, refund ? "Бронь бас тартылды, депозит қайтарылады." : "Бронь бас тартылды.");
        } catch (ReservationException | AuthException e) {
            UiUtil.error(this, e.getMessage());
        } catch (RuntimeException e) {
            UiUtil.technicalError(this, e);
        }
    }

    private void order() {
        Integer id = selectedId();
        if (id != null) {
            new OrderDialog(this, ctx, customer, id).setVisible(true);
        }
    }

    private void showOrders() {
        Integer id = selectedId();
        if (id == null) {
            return;
        }
        try {
            List<OrderDto> orders = ctx.orders().getOrders(customer.id(), id);
            StringBuilder sb = new StringBuilder();
            for (OrderDto order : orders) {
                sb.append(order.format()).append("\n\n");
            }
            JTextArea area = new JTextArea(sb.length() == 0 ? "Бұл броньда тапсырыс жоқ." : sb.toString(), 14, 40);
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Бронь №" + id + " тапсырыстары",
                    JOptionPane.PLAIN_MESSAGE);
        } catch (ReservationException | AuthException e) {
            UiUtil.error(this, e.getMessage());
        } catch (RuntimeException e) {
            UiUtil.technicalError(this, e);
        }
    }

    @Override
    public void refresh() {
        try {
            Integer selected = table.getSelectedRow() >= 0 ? (Integer) model.getValueAt(table.getSelectedRow(), 0) : null;
            model.setRowCount(0);
            for (ReservationDto r : ctx.reservations().getReservationsOf(customer.id())) {
                model.addRow(UiUtil.reservationRow(r, false));
            }
            if (selected != null) {
                for (int i = 0; i < model.getRowCount(); i++) {
                    if (selected.equals(model.getValueAt(i, 0))) {
                        table.setRowSelectionInterval(i, i);
                    }
                }
            }
        } catch (AuthException | RuntimeException e) {
            // уақытша қате: келесі жаңартуда қайта көреміз
        }
    }
}
