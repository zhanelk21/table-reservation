package presentation.ui;

import presentation.controller.AppContext;
import domain.exception.ReservationException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import application.dto.ReservationDto;

/** Әкімші: барлық брондарды көреді, бас тартады немесе жояды. */
public class AllReservationsPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final DefaultTableModel model =
            UiUtil.readOnlyModel("Бронь №", "Клиент", "Үстел", "Уақыты", "Қонақ", "Күйі", "Депозит");
    private final JTable table = new JTable(model);

    public AllReservationsPanel(AppContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        JButton cancelButton = new JButton("Бас тарту");
        JButton deleteButton = new JButton("Жою");
        cancelButton.addActionListener(e -> cancel());
        deleteButton.addActionListener(e -> delete());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        buttons.add(cancelButton);
        buttons.add(deleteButton);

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

    private void cancel() {
        Integer id = selectedId();
        if (id == null || !UiUtil.confirm(this, "Бронь №" + id + " бас тартылсын ба?")) {
            return;
        }
        try {
            ctx.reservations().cancelByAdmin(id);
        } catch (ReservationException e) {
            UiUtil.error(this, e.getMessage());
        } catch (RuntimeException e) {
            UiUtil.technicalError(this, e);
        }
    }

    private void delete() {
        Integer id = selectedId();
        if (id == null || !UiUtil.confirm(this, "Бронь №" + id + " (төлемі мен тапсырыстарымен) толық жойылсын ба?")) {
            return;
        }
        try {
            ctx.reservations().delete(id);
        } catch (ReservationException e) {
            UiUtil.error(this, e.getMessage());
        } catch (RuntimeException e) {
            UiUtil.technicalError(this, e);
        }
    }

    @Override
    public void refresh() {
        try {
            model.setRowCount(0);
            for (ReservationDto r : ctx.reservations().getAllReservations()) {
                model.addRow(UiUtil.reservationRow(r, true));
            }
        } catch (RuntimeException e) {
            // уақытша қате: келесі жаңартуда қайта көреміз
        }
    }
}
