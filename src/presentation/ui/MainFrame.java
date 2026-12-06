package presentation.ui;

import presentation.controller.AppContext;
import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import application.dto.ReservationEventDto;
import application.dto.UserDto;
import java.util.function.Consumer;

/**
 * Негізгі терезе. Пайдаланушы рөліне қарай қойындыларды көрсетеді.
 * OBSERVER: ReservationController арқылы оқиғаларға тіркеліп, кез келген ағыннан келген оқиғаны
 * Swing ағынына (invokeLater) ауыстырып, барлық панельді жаңартады.
 */
public class MainFrame extends JFrame {
    private final AppContext ctx;
    private final UserDto user;
    private final Consumer<ReservationEventDto> listener = this::onReservationEvent;
    private final List<Refreshable> panels = new ArrayList<>();
    private final JLabel statusLabel = new JLabel(" ");

    public MainFrame(AppContext ctx, UserDto user) {
        super("Дастархан — " + user.roleLabel() + ": " + user.fullName());
        this.ctx = ctx;
        this.user = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 560);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        if (user.admin()) {
            addTab(tabs, "Барлық брондар", new AllReservationsPanel(ctx));
            addTab(tabs, "Мәзір (басқару)", new MenuPanel(ctx, true));
            addTab(tabs, "Статистика", new StatsPanel(ctx));
        } else {
            addTab(tabs, "Үстел брондау", new BookingPanel(ctx, user));
            addTab(tabs, "Менің брондарым", new MyReservationsPanel(ctx, user));
            addTab(tabs, "Мәзір", new MenuPanel(ctx, false));
        }

        JButton logout = new JButton("Шығу");
        logout.addActionListener(e -> logout());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(logout, BorderLayout.EAST);

        add(tabs, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        ctx.reservations().addListener(listener);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                ctx.reservations().removeListener(listener);
            }
        });
        refreshAll();
    }

    private void addTab(JTabbedPane tabs, String title, javax.swing.JComponent panel) {
        tabs.addTab(title, panel);
        panels.add((Refreshable) panel);
    }

    private void refreshAll() {
        for (Refreshable panel : panels) {
            panel.refresh();
        }
    }

    private void logout() {
        ctx.reservations().removeListener(listener);
        dispose();
        new LoginFrame(ctx).setVisible(true);
    }

    private void onReservationEvent(ReservationEventDto event) {
        // Бұл әдіс фондық ағыннан да шақырылуы мүмкін, сондықтан интерфейсті тек EDT-те өзгертеміз.
        SwingUtilities.invokeLater(() -> {
            boolean mine = user.admin() || event.customerId() == user.id();
            if (mine) {
                statusLabel.setText("Жаңалық: " + event.message());
            }
            refreshAll(); // басқа клиенттің броньдауы бос үстелдер тізіміне де әсер етеді
        });
    }
}
