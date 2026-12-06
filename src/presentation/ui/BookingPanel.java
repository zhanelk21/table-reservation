package presentation.ui;

import presentation.controller.AppContext;
import domain.exception.AuthException;
import domain.exception.ReservationException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import application.dto.ReservationDto;
import application.dto.TableDto;
import application.dto.UserDto;

/** Клиент: күн мен уақытты таңдап, бос үстелдерді іздейді және брондайды. */
public class BookingPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final UserDto customer;
    private final JSpinner dateSpinner;
    private final JSpinner guestsSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 20, 1));
    private final JTextField commentField = new JTextField(24);
    private final DefaultTableModel model =
            UiUtil.readOnlyModel("ID", "Үстел №", "Түрі", "Орын", "Депозит", "Сипаттама");
    private final JTable table = new JTable(model);
    private boolean searched = false;

    public BookingPanel(AppContext ctx, UserDto customer) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        this.customer = customer;

        LocalDateTime tomorrow = LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.of(19, 0));
        dateSpinner = new JSpinner(new SpinnerDateModel(UiUtil.toDate(tomorrow), null, null, Calendar.MINUTE));
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd HH:mm"));

        JButton searchButton = new JButton("Бос үстелдерді іздеу");
        searchButton.addActionListener(e -> search(true));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.add(new JLabel("Күні мен уақыты:"));
        top.add(dateSpinner);
        top.add(new JLabel("Қонақ саны:"));
        top.add(guestsSpinner);
        top.add(searchButton);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        JButton reserveButton = new JButton("Таңдалған үстелді брондау");
        reserveButton.addActionListener(e -> reserve());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        bottom.add(new JLabel("Ескертпе:"));
        bottom.add(commentField);
        bottom.add(reserveButton);
        bottom.add(new JLabel("(брондағаннан кейін " + ctx.reservations().holdMinutes()
                + " минут ішінде депозитті төлеңіз)"));

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private LocalDateTime selectedStart() {
        return UiUtil.toLocalDateTime((Date) dateSpinner.getValue());
    }

    private int selectedGuests() {
        return (Integer) guestsSpinner.getValue();
    }

    private void search(boolean showErrors) {
        try {
            List<TableDto> free = ctx.reservations().findAvailableTables(selectedStart(), selectedGuests());
            model.setRowCount(0);
            for (TableDto t : free) {
                model.addRow(new Object[]{t.id(), t.number(), t.typeName(), t.capacity(),
                        String.format("%.0f тг", t.deposit()), t.description()});
            }
            searched = true;
            if (free.isEmpty() && showErrors) {
                UiUtil.info(this, "Бұл уақытқа бос үстел жоқ.");
            }
        } catch (ReservationException e) {
            model.setRowCount(0);
            if (showErrors) {
                UiUtil.error(this, e.getMessage());
            }
        } catch (RuntimeException e) {
            if (showErrors) {
                UiUtil.technicalError(this, e);
            }
        }
    }

    private void reserve() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiUtil.error(this, "Алдымен үстелді таңдаңыз (бос үстелдерді іздеңіз).");
            return;
        }
        int tableId = (Integer) model.getValueAt(row, 0);
        try {
            ReservationDto r = ctx.reservations().reserve(customer.id(), tableId, selectedStart(), selectedGuests(),
                    commentField.getText());
            commentField.setText("");
            UiUtil.info(this, "Бронь №" + r.id() + " жасалды.\nДепозит: "
                    + String.format("%.0f", r.deposit())
                    + " тг. «Менің брондарым» қойындысында төлеңіз.");
        } catch (ReservationException | AuthException e) {
            UiUtil.error(this, e.getMessage());
            search(false);
        } catch (RuntimeException e) {
            UiUtil.technicalError(this, e);
        }
    }

    @Override
    public void refresh() {
        if (searched) {
            search(false);
        }
    }
}
