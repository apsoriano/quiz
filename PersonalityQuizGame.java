import java.awt.*;
import java.awt.event.*;
import javax.swing.*;


abstract class Screen extends JPanel {
    protected CardLayout layout;
    protected JPanel container;

    public Screen(CardLayout layout, JPanel container) {
        this.layout = layout;
        this.container = container;
        setBackground(Color.BLACK);
    }

    protected JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.WHITE);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        button.setPreferredSize(new Dimension(120, 40)); 

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.LIGHT_GRAY);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
            }
        });

        return button;
    }

    public abstract void display();
}


class User {
    private String name;
    private int age;
    private String email;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}


class SignInScreen extends Screen {
    public SignInScreen(CardLayout layout, JPanel container) {
        super(layout, container);
    }

    @Override
    public void display() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel title = new JLabel("PERSONALITY QUIZ GAME");
        title.setForeground(Color.LIGHT_GRAY);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JButton signInBtn = createStyledButton("Sign In");
        signInBtn.addActionListener(e -> layout.show(container, "Info"));

        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.gridy = 0;
        add(title, gbc);
        gbc.gridy = 1;
        add(signInBtn, gbc);
    }
}


class InfoScreen extends Screen {
    private final User user;

    public InfoScreen(CardLayout layout, JPanel container, User user) {
        super(layout, container);
        this.user = user;
    }

    @Override
    public void display() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLbl = new JLabel("Name:");
        JLabel ageLbl = new JLabel("Age:");
        JLabel emailLbl = new JLabel("Email:");

        nameLbl.setForeground(Color.WHITE);
        ageLbl.setForeground(Color.WHITE);
        emailLbl.setForeground(Color.WHITE);

        JTextField nameField = new JTextField(15);
        JTextField ageField = new JTextField(15);
        JTextField emailField = new JTextField(15);

        JButton okBtn = createStyledButton("Ok");
        okBtn.addActionListener(e -> {
            try {
                user.setName(nameField.getText());
                user.setAge(Integer.parseInt(ageField.getText()));
                user.setEmail(emailField.getText());
                layout.show(container, "Welcome");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid age!");
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; add(nameLbl, gbc);
        gbc.gridx = 1; add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; add(ageLbl, gbc);
        gbc.gridx = 1; add(ageField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(emailLbl, gbc);
        gbc.gridx = 1; add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(okBtn, gbc);
    }
}


class WelcomeScreen extends Screen {
    private final User user;

    public WelcomeScreen(CardLayout layout, JPanel container, User user) {
        super(layout, container);
        this.user = user;
    }

    @Override
    public void display() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel welcomeLbl = new JLabel();
        welcomeLbl.setForeground(Color.WHITE);
        welcomeLbl.setFont(new Font("Arial", Font.BOLD, 18));

        JButton startBtn = createStyledButton("Start Quiz!");
        startBtn.addActionListener(e -> layout.show(container, "Quiz"));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                welcomeLbl.setText("Welcome, " + user.getName() + "!");
            }
        });

        gbc.gridy = 0;
        add(welcomeLbl, gbc);
        gbc.gridy = 1;
        add(new JLabel("Are you ready to start?") {{ setForeground(Color.LIGHT_GRAY); }}, gbc);
        gbc.gridy = 2;
        add(startBtn, gbc);
    }
}


class QuizScreen extends Screen {
    private int current = 0;
    private int score = 0;
    private final String[][] questions = {
        {"You prefer:", "A. Morning", "B. Night", "C. Both", "D. Neither"},
        {"You are more:", "A. Logical", "B. Emotional", "C. Balanced", "D. Intuitive"},
        {"You like to:", "A. Plan ahead", "B. Be spontaneous", "C. Mix both", "D. None"}
    };

    public QuizScreen(CardLayout layout, JPanel container) {
        super(layout, container);
    }

    @Override
    public void display() {
        showQuestion();
    }

    private void showQuestion() {
        removeAll();
        setLayout(new GridLayout(6, 1));
        setBackground(Color.BLACK);

        if (current < questions.length) {
            JLabel qLabel = new JLabel((current + 1) + ". " + questions[current][0], SwingConstants.CENTER);
            qLabel.setForeground(Color.WHITE);
            qLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            add(qLabel);

            ButtonGroup group = new ButtonGroup();
            for (int i = 1; i <= 4; i++) {
                JRadioButton option = new JRadioButton(questions[current][i]);
                option.setBackground(Color.BLACK);
                option.setForeground(Color.LIGHT_GRAY);
                group.add(option);
                add(option);

                int index = i;
                option.addActionListener(e -> {
                    if (questions[current][index].startsWith("A")) score += 2;
                    else if (questions[current][index].startsWith("B")) score += 1;
                    current++;
                    showQuestion();
                });
            }
        } else {
            layout.show(container, "Result");
        }

        revalidate();
        repaint();
    }

    public int getScore() { return score; }
    public void reset() { current = 0; score = 0; }
}


class ResultScreen extends Screen {
    private final QuizScreen quiz;
    private final User user;

    public ResultScreen(CardLayout layout, JPanel container, QuizScreen quiz, User user) {
        super(layout, container);
        this.quiz = quiz;
        this.user = user;
    }

    @Override
    public void display() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel titleLbl = new JLabel("You are..");
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel dashedLbl = new JLabel("--------------------");
        dashedLbl.setForeground(Color.LIGHT_GRAY);
        dashedLbl.setFont(new Font("Arial", Font.PLAIN, 16));

        JLabel resultLbl = new JLabel();
        resultLbl.setForeground(Color.WHITE);
        resultLbl.setFont(new Font("Arial", Font.BOLD, 18));

        JButton retryBtn = createStyledButton("Retry");
        JButton shareBtn = createStyledButton("Share");

        retryBtn.addActionListener(e -> {
            quiz.reset();
            layout.show(container, "SignIn");
        });

        shareBtn.addActionListener(e ->
            JOptionPane.showMessageDialog(this, "Shared successfully!")
        );

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                String personality = getPersonality(quiz.getScore());
                resultLbl.setText("You are a " + personality);
            }
        });

        gbc.gridy = 0; add(titleLbl, gbc);
        gbc.gridy = 1; add(dashedLbl, gbc);
        gbc.gridy = 2; add(resultLbl, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttonPanel.setBackground(Color.BLACK);
        buttonPanel.add(retryBtn);
        buttonPanel.add(shareBtn);

        gbc.gridy = 3;
        add(buttonPanel, gbc);
    }

    private String getPersonality(int score) {
        if (score >= 5) return "Creative Thinker";
        else if (score >= 3) return "Logical Planner";
        else return "Calm Observer";
    }
}


public class PersonalityQuizGame extends JFrame {
    public PersonalityQuizGame() {
        setTitle("Personality Quiz Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 400);
        setLocationRelativeTo(null);

        CardLayout layout = new CardLayout();
        JPanel container = new JPanel(layout);
        User user = new User();

        SignInScreen signIn = new SignInScreen(layout, container);
        InfoScreen info = new InfoScreen(layout, container, user);
        WelcomeScreen welcome = new WelcomeScreen(layout, container, user);
        QuizScreen quiz = new QuizScreen(layout, container);
        ResultScreen result = new ResultScreen(layout, container, quiz, user);

        container.add(signIn, "SignIn");
        container.add(info, "Info");
        container.add(welcome, "Welcome");
        container.add(quiz, "Quiz");
        container.add(result, "Result");

        signIn.display();
        info.display();
        welcome.display();
        quiz.display();
        result.display();

        add(container);
        layout.show(container, "SignIn");

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PersonalityQuizGame::new);
    }
}
