package routevision.ui;

import routevision.user.User;
import routevision.user.UserDAO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URL;

public class LoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;

    private static final Color NAVY = new Color(5, 20, 48);
    private static final Color BLUE = new Color(35, 125, 255);
    private static final Color LIGHT = new Color(235, 243, 255);

    public LoginFrame() {
        setTitle("Route Vision - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1440, 850);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.setBackground(NAVY);
        root.add(createBrandPanel());
        root.add(createLoginPanel());
        setContentPane(root);
    }

    private JPanel createBrandPanel() {
        JPanel brand = new JPanel(new GridBagLayout());
        brand.setBackground(NAVY);
        brand.setBorder(new EmptyBorder(35, 25, 35, 25));

        JLabel logo = new JLabel();
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        URL logoUrl = getClass().getResource("/images/Route-vision-logo.jpg");
        if (logoUrl != null) {
            ImageIcon original = new ImageIcon(logoUrl);
            Image scaled = original.getImage().getScaledInstance(700, 350, Image.SCALE_SMOOTH);
            logo.setIcon(new ImageIcon(scaled));
        } else {
            logo.setText("ROUTE VISION");
            logo.setForeground(Color.WHITE);
            logo.setFont(new Font("Arial", Font.BOLD, 38));
        }

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.weighty = 1;
        c.anchor = GridBagConstraints.CENTER;
        brand.add(logo, c);
        return brand;
    }

    private JPanel createLoginPanel() {
        JPanel background = new JPanel() {
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, new Color(7, 28, 66), getWidth(), getHeight(), new Color(8, 54, 119)));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 76));
                g.setColor(new Color(80, 145, 235, 38));
                FontMetrics fm = g.getFontMetrics();
                String watermark = "ROUTE VISION";
                int x = Math.max(20, (getWidth() - fm.stringWidth(watermark)) / 2);
                g.drawString(watermark, x, 145);
                g.setColor(new Color(35, 125, 255, 28));
                g.setStroke(new BasicStroke(3f));
                g.drawArc(getWidth() - 250, getHeight() - 260, 360, 300, 20, 220);
                g.dispose();
            }
        };
        background.setLayout(new GridBagLayout());

        JPanel card = new JPanel();
        card.setBackground(new Color(7, 31, 70));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 145, 255), 2),
                new EmptyBorder(35, 42, 30, 42)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(560, 610));

        JLabel userIcon = new JLabel("◉");
        userIcon.setFont(new Font("Arial", Font.PLAIN, 54));
        userIcon.setForeground(Color.WHITE);
        userIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel heading = new JLabel("Welcome Back!");
        heading.setFont(new Font("Arial", Font.BOLD, 34));
        heading.setForeground(LIGHT);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Login to your account");
        subtitle.setFont(new Font("Arial", Font.ITALIC, 19));
        subtitle.setForeground(new Color(205, 222, 248));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        emailField = new JTextField();
        styleField(emailField, "Username / Email");
        passwordField = new JPasswordField();
        styleField(passwordField, "Password");

        JButton login = new JButton("LOGIN");
        login.setFont(new Font("Arial", Font.BOLD, 23));
        login.setForeground(Color.WHITE);
        login.setBackground(BLUE);
        login.setFocusPainted(false);
        login.setBorder(new EmptyBorder(15, 20, 15, 20));
        login.setAlignmentX(Component.CENTER_ALIGNMENT);
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        login.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        login.addActionListener(e -> login());

        JLabel or = new JLabel("OR");
        or.setFont(new Font("Arial", Font.BOLD, 15));
        or.setForeground(new Color(190, 208, 235));
        or.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 0));
        registerRow.setOpaque(false);
        JLabel prompt = new JLabel("Don't have an account?");
        prompt.setForeground(LIGHT);
        prompt.setFont(new Font("Arial", Font.PLAIN, 15));
        JButton register = new JButton("Register Here  >");
        register.setFont(new Font("Arial", Font.BOLD, 15));
        register.setForeground(new Color(65, 170, 255));
        register.setContentAreaFilled(false);
        register.setBorderPainted(false);
        register.setFocusPainted(false);
        register.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        register.addActionListener(e -> register());
        registerRow.add(prompt);
        registerRow.add(register);

        card.add(userIcon);
        card.add(Box.createVerticalStrut(8));
        card.add(heading);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(28));
        card.add(emailField);
        card.add(Box.createVerticalStrut(18));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(24));
        card.add(login);
        card.add(Box.createVerticalStrut(22));
        card.add(or);
        card.add(Box.createVerticalStrut(16));
        card.add(registerRow);

        background.add(card);
        return background;
    }

    private void styleField(JTextField field, String placeholder) {
        field.setFont(new Font("Arial", Font.PLAIN, 18));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBackground(new Color(8, 39, 83));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(48, 145, 255), 2),
                new EmptyBorder(13, 16, 13, 16)));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        field.setPreferredSize(new Dimension(450, 58));
        field.setToolTipText(placeholder);
    }

    private void login() {
        try {
            User user = new UserDAO().login(emailField.getText().trim(), new String(passwordField.getPassword()));
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Incorrect email or password.");
            } else {
                dispose();
                new DashboardFrame(user).setVisible(true);
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void register() {
        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();
        Object[] fields = {"Name:", name, "Phone:", phone, "Email:", email, "Password:", password};
        int result = JOptionPane.showConfirmDialog(this, fields, "Create account", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                new UserDAO().register(name.getText().trim(), phone.getText().trim(), email.getText().trim(), new String(password.getPassword()));
                JOptionPane.showMessageDialog(this, "Registration successful. Please login.");
            } catch (Exception ex) {
                showError(ex);
            }
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Application error", JOptionPane.ERROR_MESSAGE);
    }
}
