package presentation.ui;

import presentation.controller.AppContext;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Әкімші: брондар мен депозит бойынша қысқаша есеп. */
public class StatsPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final JTextArea area = new JTextArea();

    public StatsPanel(AppContext ctx) {
        super(new BorderLayout(8, 8));
        this.ctx = ctx;
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        JButton refreshButton = new JButton("Жаңарту");
        refreshButton.addActionListener(e -> refresh());
        add(new JScrollPane(area), BorderLayout.CENTER);
        add(refreshButton, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        try {
            area.setText(ctx.stats().report());
        } catch (RuntimeException e) {
            area.setText("Есепті жүктеу мүмкін болмады: " + e.getMessage());
        }
    }
}
