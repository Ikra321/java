import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class LibraryApp extends JFrame {

    private final XmlLibraryService service = new XmlLibraryService();
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtAuthor = new JTextField(12);
    private final JTextField txtYear = new JTextField(6);
    private final JTextField txtCategory = new JTextField(12);

    public LibraryApp() {
        super("Библиотека (XML + DOM + XPath + XSD)");
        setSize(950, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columns = {"ID", "Название", "Автор", "Год", "Цена", "Категория", "Всего", "В наличии"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);

        setJMenuBar(createMenuBar());
        add(createSearchPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        loadLibraryData();
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Меню");

        JMenuItem itemShowAll = new JMenuItem("Показать все книги");
        JMenuItem itemAdd = new JMenuItem("Добавить книгу");
        JMenuItem itemSearch = new JMenuItem("Поиск по фильтрам");
        JMenuItem itemPrice = new JMenuItem("Переоценить книгу");
        JMenuItem itemIssue = new JMenuItem("Выдать книгу читателю");
        JMenuItem itemReload = new JMenuItem("Перезагрузить с проверкой XSD");

        itemShowAll.addActionListener(e -> showAllBooks());
        itemAdd.addActionListener(e -> openAddBookDialog());
        itemSearch.addActionListener(e -> searchBooks());
        itemPrice.addActionListener(e -> openRepriceDialog());
        itemIssue.addActionListener(e -> issueSelectedBook());
        itemReload.addActionListener(e -> loadLibraryData());

        menu.add(itemShowAll);
        menu.add(itemAdd);
        menu.add(itemSearch);
        menu.add(itemPrice);
        menu.add(itemIssue);
        menu.addSeparator();
        menu.add(itemReload);

        menuBar.add(menu);
        return menuBar;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Поиск (XPath)"));

        panel.add(new JLabel("Автор:"));
        panel.add(txtAuthor);
        panel.add(new JLabel("Год:"));
        panel.add(txtYear);
        panel.add(new JLabel("Категория:"));
        panel.add(txtCategory);

        JButton btnSearch = new JButton("Найти");
        JButton btnReset = new JButton("Все книги");

        btnSearch.addActionListener(e -> searchBooks());
        btnReset.addActionListener(e -> {
            txtAuthor.setText("");
            txtYear.setText("");
            txtCategory.setText("");
            showAllBooks();
        });

        panel.add(btnSearch);
        panel.add(btnReset);
        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));

        JButton btnAdd = new JButton("Добавить книгу");
        JButton btnReprice = new JButton("Изменить цену");
        JButton btnIssue = new JButton("Выдать читателю");

        btnAdd.addActionListener(e -> openAddBookDialog());
        btnReprice.addActionListener(e -> openRepriceDialog());
        btnIssue.addActionListener(e -> issueSelectedBook());

        panel.add(btnAdd);
        panel.add(btnReprice);
        panel.add(btnIssue);
        return panel;
    }

    private void loadLibraryData() {
        File xmlFile = new File("library.xml");
        File xsdFile = new File("library.xsd");
        try {
            service.loadAndValidate(xmlFile, xsdFile);
            showAllBooks();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ошибка загрузки или валидации XSD:\n" + ex.getMessage(),
                    "Ошибка XML",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showAllBooks() {
        try {
            fillTable(service.getAllBooks());
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void searchBooks() {
        try {
            List<XmlLibraryService.BookRow> rows = service.searchBooks(
                    txtAuthor.getText(),
                    txtYear.getText(),
                    txtCategory.getText()
            );
            fillTable(rows);
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void openAddBookDialog() {
        JTextField fTitle = new JTextField();
        JTextField fAuthor = new JTextField();
        JTextField fYear = new JTextField();
        JTextField fPrice = new JTextField();
        JTextField fCategory = new JTextField();
        JTextField fTotal = new JTextField("1");

        JPanel form = new JPanel(new GridLayout(6, 2, 6, 6));
        form.add(new JLabel("Название:"));
        form.add(fTitle);
        form.add(new JLabel("Автор:"));
        form.add(fAuthor);
        form.add(new JLabel("Год издания:"));
        form.add(fYear);
        form.add(new JLabel("Цена:"));
        form.add(fPrice);
        form.add(new JLabel("Категория:"));
        form.add(fCategory);
        form.add(new JLabel("Количество экземпляров:"));
        form.add(fTotal);

        int res = JOptionPane.showConfirmDialog(this, form, "Новая книга", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String title = fTitle.getText().trim();
            String author = fAuthor.getText().trim();
            String category = fCategory.getText().trim();
            if (title.isEmpty() || author.isEmpty() || category.isEmpty()) {
                throw new IllegalArgumentException("Заполните название, автора и категорию.");
            }
            int year = Integer.parseInt(fYear.getText().trim());
            double price = Double.parseDouble(fPrice.getText().trim().replace(',', '.'));
            int total = Integer.parseInt(fTotal.getText().trim());
            if (price < 0 || total < 0) {
                throw new IllegalArgumentException("Цена и количество не могут быть отрицательными.");
            }

            service.addBook(title, author, year, price, category, total);
            showAllBooks();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void openRepriceDialog() {
        String selectedId = getSelectedBookId();
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Выберите строку с книгой в таблице.");
            return;
        }

        String input = JOptionPane.showInputDialog(this, "Новая цена для книги ID=" + selectedId + ":");
        if (input == null) {
            return;
        }

        try {
            double newPrice = Double.parseDouble(input.trim().replace(',', '.'));
            if (newPrice < 0) {
                throw new IllegalArgumentException("Цена не может быть отрицательной.");
            }
            service.updatePrice(selectedId, newPrice);
            showAllBooks();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void issueSelectedBook() {
        String selectedId = getSelectedBookId();
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Выберите строку с книгой в таблице.");
            return;
        }

        try {
            service.issueBook(selectedId);
            showAllBooks();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private String getSelectedBookId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return String.valueOf(tableModel.getValueAt(row, 0));
    }

    private void fillTable(List<XmlLibraryService.BookRow> rows) {
        tableModel.setRowCount(0);
        for (XmlLibraryService.BookRow r : rows) {
            tableModel.addRow(new Object[]{
                    r.id, r.title, r.author, r.year, r.price, r.category, r.total, r.available
            });
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Ошибка",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryApp().setVisible(true));
    }
}