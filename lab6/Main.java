import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import javax.swing.*;

public class Main extends JFrame {

    private final Locale[] locales = {
        new Locale("ru", "RU"),
        new Locale("en", "US"),
        new Locale("de", "DE")
    };
    private Locale currentLocale = locales[0];

    private final JComboBox<String> langBox = new JComboBox<>(new String[]{
        "ru_RU (Русский)", "en_US (English)", "de_DE (Deutsch)"
    });

    private final JCheckBox cbHost = new JCheckBox();
    private final JCheckBox cbMascot = new JCheckBox();
    private final JCheckBox cbJury = new JCheckBox();

    private final DefaultListModel<String> giftModel = new DefaultListModel<>();
    private final JList<String> giftList = new JList<>(giftModel);

    private final JRadioButton rbConcertYes = new JRadioButton();
    private final JRadioButton rbConcertNo = new JRadioButton("", true);

    private final JRadioButton rbClientYes = new JRadioButton();
    private final JRadioButton rbClientNo = new JRadioButton("", true);

    private final JLabel lblCongrat = new JLabel();
    private final JLabel lblGifts = new JLabel();
    private final JLabel lblConcert = new JLabel();
    private final JLabel lblClient = new JLabel();
    private final JLabel lblTotal = new JLabel();
    private final JLabel lblDateShort = new JLabel();
    private final JLabel lblDateLong = new JLabel();
    private final JButton btnSave = new JButton();

    public Main() {
        setSize(500, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(0, 1, 5, 5));

        JPanel pLang = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pLang.add(langBox);
        add(pLang);

        JPanel pCongrat = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pCongrat.add(lblCongrat);
        pCongrat.add(cbHost);
        pCongrat.add(cbMascot);
        pCongrat.add(cbJury);
        add(pCongrat);

        giftList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JPanel pGifts = new JPanel(new BorderLayout());
        pGifts.add(lblGifts, BorderLayout.NORTH);
        pGifts.add(new JScrollPane(giftList), BorderLayout.CENTER);
        add(pGifts);

        ButtonGroup bgConcert = new ButtonGroup();
        bgConcert.add(rbConcertYes);
        bgConcert.add(rbConcertNo);
        JPanel pConcert = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pConcert.add(lblConcert);
        pConcert.add(rbConcertYes);
        pConcert.add(rbConcertNo);
        add(pConcert);

        ButtonGroup bgClient = new ButtonGroup();
        bgClient.add(rbClientYes);
        bgClient.add(rbClientNo);
        JPanel pClient = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pClient.add(lblClient);
        pClient.add(rbClientYes);
        pClient.add(rbClientNo);
        add(pClient);

        add(lblTotal);
        add(lblDateShort);
        add(lblDateLong);
        add(btnSave);

        langBox.addActionListener(e -> {
            currentLocale = locales[langBox.getSelectedIndex()];
            updateTexts();
            updateGifts();
            calculate();
        });

        cbHost.addActionListener(e -> { updateGifts(); calculate(); });
        cbMascot.addActionListener(e -> { updateGifts(); calculate(); });
        cbJury.addActionListener(e -> { updateGifts(); calculate(); });

        giftList.addListSelectionListener(e -> calculate());
        rbConcertYes.addActionListener(e -> calculate());
        rbConcertNo.addActionListener(e -> calculate());
        rbClientYes.addActionListener(e -> calculate());
        rbClientNo.addActionListener(e -> calculate());

        btnSave.addActionListener(e -> saveToFile());

        updateTexts();
        updateGifts();
        calculate();
    }

    private void updateTexts() {
        String lang = currentLocale.getLanguage();
        if (lang.equals("en")) {
            setTitle("Olympiad Award Calculator");
            lblCongrat.setText("Congratulator:");
            cbHost.setText("Host (2000)");
            cbMascot.setText("Mascot (1400)");
            cbJury.setText("Jury (2500)");
            lblGifts.setText("Gifts (hold Ctrl for multiple):");
            lblConcert.setText("Concert (1500):");
            rbConcertYes.setText("Yes");
            rbConcertNo.setText("No");
            lblClient.setText("Regular client (-10%):");
            rbClientYes.setText("Yes");
            rbClientNo.setText("No");
            btnSave.setText("Save order to file");
        } else if (lang.equals("de")) {
            setTitle("Olympiasieger Auszeichnung");
            lblCongrat.setText("Gratulant:");
            cbHost.setText("Moderator (2000)");
            cbMascot.setText("Maskottchen (1400)");
            cbJury.setText("Jury (2500)");
            lblGifts.setText("Geschenke (Strg halten):");
            lblConcert.setText("Konzert (1500):");
            rbConcertYes.setText("Ja");
            rbConcertNo.setText("Nein");
            lblClient.setText("Stammkunde (-10%):");
            rbClientYes.setText("Ja");
            rbClientNo.setText("Nein");
            btnSave.setText("In Datei speichern");
        } else {
            setTitle("Награждение победителей олимпиады");
            lblCongrat.setText("Поздравитель:");
            cbHost.setText("Ведущий (2000)");
            cbMascot.setText("Талисман (1400)");
            cbJury.setText("Жюри (2500)");
            lblGifts.setText("Подарки (зажмите Ctrl для выбора нескольких):");
            lblConcert.setText("Концерт (1500):");
            rbConcertYes.setText("Да");
            rbConcertNo.setText("Нет");
            lblClient.setText("Постоянный клиент (-10%):");
            rbClientYes.setText("Да");
            rbClientNo.setText("Нет");
            btnSave.setText("Сохранить заказ в файл");
        }
    }

    private void updateGifts() {
        giftModel.clear();
        String lang = currentLocale.getLanguage();

        if (cbHost.isSelected()) {
            if (lang.equals("en")) {
                giftModel.addElement("Medal - 300");
                giftModel.addElement("Cup - 850");
            } else if (lang.equals("de")) {
                giftModel.addElement("Medaille - 300");
                giftModel.addElement("Pokal - 850");
            } else {
                giftModel.addElement("Медаль - 300");
                giftModel.addElement("Кубок - 850");
            }
        }
        if (cbMascot.isSelected()) {
            if (lang.equals("en")) {
                giftModel.addElement("Backpack - 950");
            } else if (lang.equals("de")) {
                giftModel.addElement("Rucksack - 950");
            } else {
                giftModel.addElement("Рюкзак - 950");
            }
        }
        if (cbJury.isSelected()) {
            if (lang.equals("en")) {
                giftModel.addElement("Book - 600");
                giftModel.addElement("Tablet - 4500");
                giftModel.addElement("Certificate - 1200");
            } else if (lang.equals("de")) {
                giftModel.addElement("Buch - 600");
                giftModel.addElement("Tablet - 4500");
                giftModel.addElement("Gutschein - 1200");
            } else {
                giftModel.addElement("Энциклопедия - 600");
                giftModel.addElement("Планшет - 4500");
                giftModel.addElement("Сертификат - 1200");
            }
        }
    }

    private void calculate() {
        double sum = 0;

        if (cbHost.isSelected()) sum += 2000;
        if (cbMascot.isSelected()) sum += 1400;
        if (cbJury.isSelected()) sum += 2500;

        for (String selected : giftList.getSelectedValuesList()) {
            String[] parts = selected.split(" - ");
            sum += Double.parseDouble(parts[1]);
        }

        if (rbConcertYes.isSelected()) {
            sum += 1500;
        }

        if (rbClientYes.isSelected()) {
            sum *= 0.9;
        }

        LocalDateTime now = LocalDateTime.now();
        String shortDt = now.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withLocale(currentLocale));
        String longDt = now.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.LONG).withLocale(currentLocale));

        String lang = currentLocale.getLanguage();
        if (lang.equals("en")) {
            lblTotal.setText(String.format(currentLocale, "Total cost: %.2f", sum));
            lblDateShort.setText("Short date: " + shortDt);
            lblDateLong.setText("Long date: " + longDt);
        } else if (lang.equals("de")) {
            lblTotal.setText(String.format(currentLocale, "Gesamtkosten: %.2f", sum));
            lblDateShort.setText("Kurzes Datum: " + shortDt);
            lblDateLong.setText("Langes Datum: " + longDt);
        } else {
            lblTotal.setText(String.format(currentLocale, "Итоговая стоимость: %.2f", sum));
            lblDateShort.setText("Короткая дата: " + shortDt);
            lblDateLong.setText("Длинная дата: " + longDt);
        }
    }

    private void saveToFile() {
        try (FileWriter writer = new FileWriter("order.txt")) {
            writer.write(getTitle() + "\n");
            writer.write(lblDateShort.getText() + "\n");
            writer.write(lblDateLong.getText() + "\n");
            writer.write("Подарки: " + giftList.getSelectedValuesList() + "\n");
            writer.write(lblTotal.getText() + "\n");
            JOptionPane.showMessageDialog(this, "Сохранено в order.txt");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}