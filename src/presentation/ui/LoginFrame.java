package presentation.ui;

import presentation.controller.AppContext;
import domain.exception.AuthException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import application.dto.UserDto;

/** Кіру және тіркелу терезесі. */
public class LoginFrame extends JFrame {
    private final AppContext ctx;
    private final JTextField loginField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public LoginFrame(AppContext ctx) {
        super("Үстел брондау жүйесі — Кіру");
        this.ctx = ctx;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Логин:"));
        form.add(loginField);
        form.add(new JLabel("Құпиясөз:"));
        form.add(passwordField);

        JButton loginButton = new JButton("Кіру");
        JButton registerButton = new JButton("Тіркелу");
        loginButton.addActionListener(e -> doLogin());
        registerButton.addActionListener(e -> doRegister());
        passwordField.addActionListener(e -> doLogin());
        JPanel buttons = new JPanel();
        buttons.add(loginButton);
        buttons.add(registerButton);

        JLabel title = new JLabel("Дастархан — үстел брондау", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(18f));

        JLabel storage = new JLabel("Деректер: " + ctx.storageName(), SwingConstants.CENTER);
        storage.setFont(storage.getFont().deriveFont(10f));
        if (!ctx.persistent()) {
            storage.setForeground(Color.RED.darker());
        }

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        content.add(title, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.add(buttons, BorderLayout.NORTH);
        south.add(storage, BorderLayout.SOUTH);
        content.add(south, BorderLayout.SOUTH);
        setContentPane(content);
        pack();
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        try {
            UserDto user = ctx.auth().login(loginField.getText(), new String(passwordField.getPassword()));
            new MainFrame(ctx, user).setVisible(true);
            dispose();
        } catch (AuthException e) {
            UiUtil.error(this, e.getMessage());
        } catch (RuntimeException e) {
            UiUtil.technicalError(this, e);
        }
    }

    private void doRegister() {
        JTextField login = new JTextField();
        JPasswordField password = new JPasswordField();
        JTextField fullName = new JTextField();
        JTextField phone = new JTextField();
        JPanel panel = new JPanel(new GridLayout(4, 2, 6, 6));
        panel.add(new JLabel("Логин (кемінде 3 таңба):"));
        panel.add(login);
        panel.add(new JLabel("Құпиясөз (кемінде 4):"));
        panel.add(password);
        panel.add(new JLabel("Аты-жөні:"));
        panel.add(fullName);
        panel.add(new JLabel("Телефон (10-11 сан):"));
        panel.add(phone);
        int result = JOptionPane.showConfirmDialog(this, panel, "Тіркелу", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            ctx.auth().register(login.getText(), new String(password.getPassword()), fullName.getText(),
                    phone.getText());
            loginField.setText(login.getText().trim().toLowerCase());
            passwordField.setText("");
            UiUtil.info(this, "Тіркелу сәтті өтті. Енді кіре аласыз.");
        } catch (AuthException e) {
            UiUtil.error(this, e.getMessage());
        } catch (RuntimeException e) {
            UiUtil.technicalError(this, e);
        }
    }
}
