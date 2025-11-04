import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

public class VaultHackingRaceGUI extends JFrame {
    private JProgressBar ascendingProgress;
    private JProgressBar descendingProgress;
    private JProgressBar binarySearchProgress;
    private JProgressBar randomProgress;
    private JProgressBar policeProgress;
    private JLabel statusLabel;
    private JButton startButton;
    private JLabel passwordLabel;

    private JTextField policeTimeField;
    private JTextField passwordLengthField;

    private Vault vault;
    private AtomicBoolean isRaceOver;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VaultHackingRaceGUI gui = new VaultHackingRaceGUI();
            gui.setVisible(true);
        });
    }

    public VaultHackingRaceGUI() {
        setTitle("Hackers and Police race");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(0, 1, 5, 5));
        setLocationRelativeTo(null);

        ascendingProgress = createProgressBar(9999);
        descendingProgress = createProgressBar(9999);
        binarySearchProgress = createProgressBar(9999);
        randomProgress = createProgressBar(9999);
        policeProgress = new JProgressBar(0, 10);
        policeProgress.setStringPainted(true);

        statusLabel = new JLabel("Click to start the race", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        startButton = new JButton("Start");

        passwordLabel = new JLabel("Password will appear here", SwingConstants.CENTER);
        passwordLabel.setForeground(Color.BLUE);

        policeTimeField = new JTextField("10", 5);
        passwordLengthField = new JTextField("4", 5);

        add(new JLabel("ascendingProgress (0 -> Max):"));
        add(ascendingProgress);

        add(new JLabel("descendingProgress (Max -> 0):"));
        add(descendingProgress);

        add(new JLabel("binarySearchProgress (Binary):"));
        add(binarySearchProgress);

        add(new JLabel("randomHacker (Random):"));
        add(randomProgress);

        add(new JLabel("policeProgress:"));
        add(policeProgress);

        JPanel policePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        policePanel.add(new JLabel("Police Time (seconds):"));
        policePanel.add(policeTimeField);
        add(policePanel);

        JPanel passPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        passPanel.add(new JLabel("Password Digits (e.g., 4 = 9999):"));
        passPanel.add(passwordLengthField);
        add(passPanel);

        add(passwordLabel);
        add(statusLabel);
        add(startButton);

        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startRace();
            }
        });
    }

    private JProgressBar createProgressBar(int max) {
        JProgressBar pb = new JProgressBar(0, max);
        pb.setStringPainted(true);
        return pb;
    }

    private void startRace() {
        startButton.setEnabled(false);
        statusLabel.setText("Hacking...");
        isRaceOver = new AtomicBoolean(false);

        int policeTime = 10;
        int passDigits = 4;

        try {
            policeTime = Integer.parseInt(policeTimeField.getText());
            if (policeTime <= 0) policeTime = 10;
        } catch (NumberFormatException e) {
            policeTime = 10;
        }

        try {
            passDigits = Integer.parseInt(passwordLengthField.getText());
            if (passDigits <= 0 || passDigits > 9) passDigits = 4;
        } catch (NumberFormatException e) {
            passDigits = 4;
        }

        int maxPassword = (int) Math.pow(10, passDigits) - 1;

        vault = new Vault(maxPassword);

        passwordLabel.setText("Actual Password: " + vault.getPassword());

        ascendingProgress.setMaximum(maxPassword);
        descendingProgress.setMaximum(maxPassword);
        binarySearchProgress.setMaximum(maxPassword);
        randomProgress.setMaximum(maxPassword);
        policeProgress.setMaximum(policeTime);

        ascendingProgress.setValue(0);
        descendingProgress.setValue(0);
        binarySearchProgress.setValue(0);
        randomProgress.setValue(0);
        policeProgress.setValue(0);

        Thread ascendingHacker = new AscendingHackerThreadGUI(vault, this, maxPassword);
        Thread descendingHacker = new DescendingHackerThreadGUI(vault, this, maxPassword);
        Thread binarySearchHacker = new BinarySearchHackerThreadGUI(vault, this, maxPassword);
        Thread randomHacker = new RandomHackerThreadGUI(vault, this, maxPassword);
        Thread police = new PoliceThreadGUI(this, policeTime);

        ascendingHacker.setPriority(Thread.MAX_PRIORITY);
        descendingHacker.setPriority(Thread.MAX_PRIORITY);
        binarySearchHacker.setPriority(Thread.MAX_PRIORITY);
        randomHacker.setPriority(Thread.MAX_PRIORITY);

        ascendingHacker.start();
        descendingHacker.start();
        binarySearchHacker.start();
        randomHacker.start();
        police.start();
    }

    public void updateProgress(String hackerName, int progress) {
        SwingUtilities.invokeLater(() -> {
            if (hackerName.equals("AscendingHacker")) {
                ascendingProgress.setValue(progress);
            } else if (hackerName.equals("DescendingHacker")) {
                descendingProgress.setValue(descendingProgress.getMaximum() - progress);
            } else if (hackerName.equals("BinarySearchHacker")) {
                binarySearchProgress.setValue(progress);
            } else if (hackerName.equals("RandomHacker")) {
                randomProgress.setValue(progress);
            } else if (hackerName.equals("PoliceThread")) {
                policeProgress.setValue(progress);
            }
        });
    }

    public void announceWinner(String message) {
        if (isRaceOver.compareAndSet(false, true)) {
            SwingUtilities.invokeLater(() -> {
                statusLabel.setText(message);
                startButton.setEnabled(true);
            });
        }
    }

    public boolean isRaceOver() {
        return isRaceOver.get();
    }
}

class Vault {
    private int password;

    public Vault(int maxPassword) {
        this.password = new Random().nextInt(maxPassword + 1);
        System.out.println("Password: " + this.password);
    }

    public int getPassword() {
        return this.password;
    }

    public boolean isCorrectPassword(int guess) {
        try {
            Thread.sleep(5);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return guess == this.password;
    }

    public int checkGuess(int guess) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        if (guess == this.password) {
            return 0;
        } else if (guess < this.password) {
            return -1;
        } else {
            return 1;
        }
    }
}

class AscendingHackerThreadGUI extends Thread {
    private Vault vault;
    private VaultHackingRaceGUI gui;
    private int attemptCount = 0;
    private int maxPassword;

    public AscendingHackerThreadGUI(Vault vault, VaultHackingRaceGUI gui, int maxPassword) {
        this.vault = vault;
        this.gui = gui;
        this.maxPassword = maxPassword;
        this.setName("AscendingHacker");
    }

    @Override
    public void run() {
        for (int guess = 0; guess <= maxPassword; guess++) {
            if (gui.isRaceOver()) {
                return;
            }

            attemptCount++;
            if (vault.isCorrectPassword(guess)) {
                gui.announceWinner(">>> " + this.getName() + " Success, the password is: " + guess + " (after " + attemptCount + "  attempts) ");
                return;
            }

            if (guess % 100 == 0) {
                gui.updateProgress(this.getName(), guess);
            }
        }
    }
}

class DescendingHackerThreadGUI extends Thread {
    private Vault vault;
    private long attemptCount = 0;
    private VaultHackingRaceGUI gui;
    private int maxPassword;

    public DescendingHackerThreadGUI(Vault vault, VaultHackingRaceGUI gui, int maxPassword) {
        this.vault = vault;
        this.gui = gui;
        this.maxPassword = maxPassword;
        this.setName("DescendingHacker");
    }

    @Override
    public void run() {
        for (int guess = maxPassword; guess >= 0; guess--) {
            if (gui.isRaceOver()) {
                return;
            }

            attemptCount++;
            if (vault.isCorrectPassword(guess)) {
                gui.announceWinner(">>> " + this.getName() + " Success, the password is: " + guess + " (after " + attemptCount + "  attempts) ");
                return;
            }

            if (guess % 100 == 0) {
                gui.updateProgress(this.getName(), guess);
            }
        }
    }
}

class PoliceThreadGUI extends Thread {
    private VaultHackingRaceGUI gui;
    private int countdownTime;

    public PoliceThreadGUI(VaultHackingRaceGUI gui, int countdownTime) {
        this.gui = gui;
        this.countdownTime = countdownTime;
        this.setName("PoliceThread");
    }

    @Override
    public void run() {
        for (int i = 0; i < countdownTime; i++) {
            if (gui.isRaceOver()) {
                return;
            }

            gui.updateProgress(this.getName(), i + 1);

            try {
                System.out.println("Police comes in " + (countdownTime - i) + " seconds...");
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        gui.announceWinner(">>> " + "Game over for you hackers!");
    }
}

class BinarySearchHackerThreadGUI extends Thread {
    private Vault vault;
    private long attemptCount = 0;
    private VaultHackingRaceGUI gui;
    private int maxPassword;

    public BinarySearchHackerThreadGUI(Vault vault, VaultHackingRaceGUI gui, int maxPassword) {
        this.vault = vault;
        this.gui = gui;
        this.maxPassword = maxPassword;
        this.setName("BinarySearchHacker");
    }

    @Override
    public void run() {
        int low = 0;
        int high = maxPassword;

        while (low <= high) {
            if (gui.isRaceOver()) {
                return;
            }

            int mid = (low + high) / 2;
            int result = vault.checkGuess(mid);

            gui.updateProgress(this.getName(), mid);

            attemptCount++;
            if (result == 0) {
                gui.announceWinner(">>> " + this.getName() + " Success, the password is: " + mid + " (after " + attemptCount + "  attempts) ");
                return;
            } else if (result == -1) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }

        }
    }
}

class RandomHackerThreadGUI extends Thread {
    private Vault vault;
    private VaultHackingRaceGUI gui;
    private int maxPassword;
    private long attemptCount = 0;
    private Random random;

    public RandomHackerThreadGUI(Vault vault, VaultHackingRaceGUI gui, int maxPassword) {
        this.vault = vault;
        this.gui = gui;
        this.maxPassword = maxPassword;
        this.random = new Random();
        this.setName("RandomHacker");
    }

    @Override
    public void run() {
        while (!gui.isRaceOver()) {
            attemptCount++;

            int guess = random.nextInt(maxPassword + 1);

            if (vault.isCorrectPassword(guess)) {
                gui.announceWinner(">>> " + this.getName() + " Success, the password is: " + guess + " (after " + attemptCount + "  attempts) ");
                return;
            }

            if (attemptCount % 100 == 0) {
                gui.updateProgress(this.getName(), guess);
            }
        }
    }
}