package campfire.ui;

import campfire.exception.AuthenticationException;
import campfire.exception.InvalidInputException;
import campfire.service.CampfireService;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * The first screen: create an account or log in.
 * It owns the LogoPanel, which is drawn with Graphics2D.
 */
public class LoginPanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    /** Composition: the logo is created here and dies with this screen. */
    private final LogoPanel logo = new LogoPanel();

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel hintLabel = new JLabel(" ", SwingConstants.CENTER);

    public LoginPanel(MainFrame frame, CampfireService service) {
        super(frame, service);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BACKGROUND);

        JPanel logoHolder = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoHolder.setBackground(BACKGROUND);
        logoHolder.add(logo);

        JLabel title = new JLabel("Campfire", SwingConstants.CENTER);
        title.setFont(titleFont(34));
        title.setForeground(EMBER);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Where Shared Interests Spark Meaningful Connections",
                SwingConstants.CENTER);
        subtitle.setFont(bodyFont(14));
        subtitle.setForeground(INK);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        logoHolder.setAlignmentX(CENTER_ALIGNMENT);
        header.add(logoHolder);
        header.add(Box.createVerticalStrut(8));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        return header;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BACKGROUND);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.anchor = GridBagConstraints.WEST;

        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(bodyFont(14));
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(bodyFont(14));

        gc.gridx = 0;
        gc.gridy = 0;
        form.add(userLabel, gc);
        gc.gridx = 1;
        form.add(usernameField, gc);

        gc.gridx = 0;
        gc.gridy = 1;
        form.add(passLabel, gc);
        gc.gridx = 1;
        form.add(passwordField, gc);

        JButton loginButton = new JButton("Log in");
        JButton registerButton = new JButton("Create account");
        loginButton.addActionListener(event -> doLogin());
        registerButton.addActionListener(event -> doRegister());
        passwordField.addActionListener(event -> doLogin());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setBackground(BACKGROUND);
        buttons.add(loginButton);
        buttons.add(registerButton);

        gc.gridx = 0;
        gc.gridy = 2;
        gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.CENTER;
        form.add(buttons, gc);
        return form;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BACKGROUND);
        footer.setPreferredSize(new Dimension(10, 40));
        hintLabel.setFont(bodyFont(13));
        hintLabel.setForeground(INK);
        footer.add(hintLabel, BorderLayout.CENTER);
        return footer;
    }

    private void doLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        try {
            service.login(username, password);
            passwordField.setText("");
            hintLabel.setText(" ");
            frame.showHome();
        } catch (AuthenticationException e) {
            showError(e);
        }
    }

    private void doRegister() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        try {
            service.register(username, password);
            service.login(username, password);
            passwordField.setText("");
            hintLabel.setText(" ");
            showInfo("Welcome to Campfire, " + username.trim()
                    + "! Join a community to see posts in your feed.");
            frame.showHome();
        } catch (InvalidInputException | AuthenticationException e) {
            showError(e);
        }
    }

    @Override
    public void refresh() {
        usernameField.setText("");
        passwordField.setText("");
        hintLabel.setText("New here? Type a username and password, then press Create account.");
        usernameField.requestFocusInWindow();
    }
}
