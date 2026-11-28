import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class XmlLibraryService {

    public static class BookRow {
        public final String id;
        public final String title;
        public final String author;
        public final String year;
        public final String price;
        public final String category;
        public final String total;
        public final String available;

        public BookRow(String id, String title, String author, String year,
                       String price, String category, String total, String available) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.year = year;
            this.price = price;
            this.category = category;
            this.total = total;
            this.available = available;
        }
    }

    private Document doc;
    private File xmlFile;

    public void loadAndValidate(File xmlFile, File xsdFile) throws Exception {
        this.xmlFile = xmlFile;

        SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Schema schema = schemaFactory.newSchema(xsdFile);

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setSchema(schema);

        DocumentBuilder builder = factory.newDocumentBuilder();
        this.doc = builder.parse(xmlFile);
        this.doc.getDocumentElement().normalize();
    }

    public List<BookRow> getAllBooks() throws Exception {
        return queryBooks("/library/book");
    }

    public List<BookRow> searchBooks(String author, String year, String category) throws Exception {
        List<String> conditions = new ArrayList<>();

        if (author != null && !author.trim().isEmpty()) {
            String escaped = escapeXPath(author.trim());
            conditions.add("contains(translate(author, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), "
                    + "translate('" + escaped + "', 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'))");
        }
        if (year != null && !year.trim().isEmpty()) {
            String escaped = escapeXPath(year.trim());
            conditions.add("normalize-space(year) = '" + escaped + "'");
        }
        if (category != null && !category.trim().isEmpty()) {
            String escaped = escapeXPath(category.trim());
            conditions.add("contains(translate(category, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), "
                    + "translate('" + escaped + "', 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'))");
        }

        String expr = "/library/book";
        if (!conditions.isEmpty()) {
            expr += "[" + String.join(" and ", conditions) + "]";
        }
        return queryBooks(expr);
    }

    public void addBook(String title, String author, int year, double price, String category, int total) throws Exception {
        int nextId = findNextId();

        Element bookEl = doc.createElement("book");
        bookEl.setAttribute("id", String.valueOf(nextId));
        bookEl.setAttribute("total", String.valueOf(total));
        bookEl.setAttribute("available", String.valueOf(total));

        appendChildText(bookEl, "title", title);
        appendChildText(bookEl, "author", author);
        appendChildText(bookEl, "year", String.valueOf(year));
        appendChildText(bookEl, "price", String.format(java.util.Locale.US, "%.2f", price));
        appendChildText(bookEl, "category", category);

        doc.getDocumentElement().appendChild(bookEl);
        saveToFile();
    }

    public void updatePrice(String id, double newPrice) throws Exception {
        Element bookEl = findBookById(id);
        if (bookEl == null) {
            throw new IllegalArgumentException("Книга с id=" + id + " не найдена.");
        }
        Element priceEl = getFirstChildElement(bookEl, "price");
        priceEl.setTextContent(String.format(java.util.Locale.US, "%.2f", newPrice));
        saveToFile();
    }

    public void issueBook(String id) throws Exception {
        Element bookEl = findBookById(id);
        if (bookEl == null) {
            throw new IllegalArgumentException("Книга с id=" + id + " не найдена.");
        }
        int available = Integer.parseInt(bookEl.getAttribute("available"));
        if (available <= 0) {
            throw new IllegalStateException("Нет свободных экземпляров в наличии.");
        }
        bookEl.setAttribute("available", String.valueOf(available - 1));
        saveToFile();
    }

    private List<BookRow> queryBooks(String xpathExpression) throws Exception {
        XPath xpath = XPathFactory.newInstance().newXPath();
        NodeList nodes = (NodeList) xpath.evaluate(xpathExpression, doc, XPathConstants.NODESET);

        List<BookRow> result = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element el = (Element) node;
                result.add(new BookRow(
                        el.getAttribute("id"),
                        getChildText(el, "title"),
                        getChildText(el, "author"),
                        getChildText(el, "year"),
                        getChildText(el, "price"),
                        getChildText(el, "category"),
                        el.getAttribute("total"),
                        el.getAttribute("available")
                ));
            }
        }
        return result;
    }

    private Element findBookById(String id) throws Exception {
        XPath xpath = XPathFactory.newInstance().newXPath();
        String expr = "/library/book[@id='" + escapeXPath(id) + "']";
        return (Element) xpath.evaluate(expr, doc, XPathConstants.NODE);
    }

    private int findNextId() {
        NodeList books = doc.getElementsByTagName("book");
        int maxId = 0;
        for (int i = 0; i < books.getLength(); i++) {
            Element el = (Element) books.item(i);
            try {
                int current = Integer.parseInt(el.getAttribute("id"));
                if (current > maxId) {
                    maxId = current;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return maxId + 1;
    }

    private void appendChildText(Element parent, String tagName, String text) {
        Element child = doc.createElement(tagName);
        child.setTextContent(text);
        parent.appendChild(child);
    }

    private String getChildText(Element parent, String tagName) {
        Element child = getFirstChildElement(parent, tagName);
        return child != null ? child.getTextContent().trim() : "";
    }

    private Element getFirstChildElement(Element parent, String tagName) {
        NodeList list = parent.getElementsByTagName(tagName);
        return list.getLength() > 0 ? (Element) list.item(0) : null;
    }

    private void saveToFile() throws Exception {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(xmlFile);
        transformer.transform(source, result);
    }

    private String escapeXPath(String value) {
        return value.replace("'", "");
    }
}