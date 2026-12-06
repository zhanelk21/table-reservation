package presentation.ui;

import presentation.controller.AppContext;
import domain.exception.ReservationException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import application.dto.MenuItemDto;

/** Мәзір тізімі. editable = true болса (әкімші), тағам қосу / өзгерту / жою (CRUD) батырмалары көрінеді. */
public class MenuPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final DefaultTableModel model = UiUtil.readOnlyModel("ID", "Атауы", "Санаты", "Бағасы (тг)");
    private final JTable table = new JTable(model);
    private final JTextField nameField = new JTextField(14);
    private final JTextField categoryField = new JTextField(10);
    private final JTextField priceField = new JTextField(6);

    public MenuPanel(AppContext ctx, boolean editable) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

        if (editable) {
            table.getSelectionModel().addListSelectionListener(e -> {
                int row = table.getSelectedRow();
                if (!e.getValueIsAdjusting() && row >= 0) {
                    nameField.setText(String.valueOf(model.getValueAt(row, 1)));
                    categoryField.setText(String.valueOf(model.getValueAt(row, 2)));
                    priceField.setText(String.valueOf(model.getValueAt(row, 3)));
                }
            });
            JButton addButton = new JButton("Қосу");
            JButton updateButton = new JButton("Өзгерту");
            JButton deleteButton = new JButton("Жою");
            addButton.addActionListener(e -> add());
            updateButton.addActionListener(e -> update());
            deleteButton.addActionListener(e -> delete());

            JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
            form.add(new JLabel("Атауы:"));
            form.add(nameField);
            form.add(new JLabel("Санаты:"));
            form.add(categoryField);
            form.add(new JLabel("Бағасы:"));
            form.add(priceField);
            form.add(addButton);
            form.add(updateButton);
            form.add(deleteButton);
            add(form, BorderLayout.SOUTH);
        }
    }

    private double parsePrice() throws ReservationException {
        try {
            return Double.parseDouble(priceField.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ReservationException("Баға сан болуы тиіс (мысалы, 2500).");
        }
    }

    private Integer selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiUtil.error(this, "Алдымен тізімнен тағамды таңдаңыз.");
            return null;
        }
        return (Integer) model.getValueAt(row, 0);
    }

    private void add() {
        try {
            ctx.menu().add(nameField.getText(), categoryField.getText(), parsePrice());
            refresh();
        } catch (ReservationException e) {
            UiUtil.error(this, e.getMessage());
        } catch (RuntimeException e) {
            UiUtil.technicalError(this, e);
        }
    }

    private void update() {
        Integer id = selectedId();
        if (id == null) {
            return;
        }
        try {
            ctx.menu().update(id, nameField.getText(), categoryField.getText(), parsePrice());
            refresh();
        } catch (ReservationException e) {
            UiUtil.error(this, e.getMessage());
        } catch (RuntimeException e) {
            UiUtil.technicalError(this, e);
        }
    }

    private void delete() {
        Integer id = selectedId();
        if (id == null || !UiUtil.confirm(this, "Тағам №" + id + " мәзірден жойылсын ба?")) {
            return;
        }
        try {
            ctx.menu().delete(id);
            refresh();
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
            for (MenuItemDto item : ctx.menu().getAll()) {
                model.addRow(new Object[]{item.id(), item.name(), item.category(),
                        String.format("%.0f", item.price())});
            }
        } catch (RuntimeException e) {
            // уақытша қате: келесі жаңартуда қайта көреміз
        }
    }
}
