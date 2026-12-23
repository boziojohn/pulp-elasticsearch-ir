import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.table.DefaultTableModel;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.search.Hit;
import javax.swing.filechooser.FileNameExtensionFilter;


public class GUI extends JFrame {

    private JList<String> multipleFields;
    private JScrollPane multipleFieldsScroll;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private JScrollPane scrollPane;
    private JComboBox<String> searchType;
    private JComboBox<String> searchField;
    private JTextField searchText;
    private JTextField topK;
    private JButton searchButton;
    private JPanel searchPanel;
    private ElasticsearchClient client;
    private JComboBox<String> searchField2;
    private JTextField searchText2;
    private JComboBox<String> booleanOperator;
    private JPanel booleanPanel;
    private JTextField yearText;
    private JComboBox<String> yearOperator;
    private JPanel yearPanel;
    private List<Hit<Map>> currentResults;
    private JButton similarButton;
    private JButton importButton;
    private JButton deleteButton;
    private JButton helpButton;


    //** Class constructor **//


    public GUI() throws IOException {
        client = ElasticConnection.connect();
        setTitle("PULP - Publication Lookup Platform");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        searchPanel = new JPanel();

        searchType = new JComboBox<>(new String[]{
            "Single Field",
            "Multiple Fields",  
            "Boolean",
            "Phrase",
            "Year",
            "Combined"
        });

        searchField = new JComboBox<>(new String[]{
            "title",
            "author",
            "editor",
            "booktitle",
            "journal",
            "type",
            "doi",
            "url",
            "biburl",
            "bibsource"
        });

        multipleFields = new JList<>(new String[]{
        "title",
        "author",
        "editor",
        "booktitle",
        "journal",
        "type",
        "doi",
        "url",
        "biburl",
        "bibsource"
        });

        multipleFields.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        multipleFields.setVisibleRowCount(4);
        multipleFieldsScroll = new JScrollPane(multipleFields);

        searchField2 = new JComboBox<>(new String[]{
        "title",
        "author",
        "editor",
        "booktitle",
        "journal",
        "type",
        "doi",
        "url",
        "biburl",
        "bibsource"
        });

        searchText2 = new JTextField(15);

        booleanOperator = new JComboBox<>(new String[]{
            "AND",
            "OR",
            "NOT"
        });

        booleanPanel = new JPanel();
        booleanPanel.add(booleanOperator);
        booleanPanel.add(new JLabel("Field 2:"));
        booleanPanel.add(searchField2);
        booleanPanel.add(new JLabel("Query 2:"));
        booleanPanel.add(searchText2);
        yearText = new JTextField(5);
        yearOperator = new JComboBox<>(new String[]{
            "BEFORE",
            "AFTER",
            "EXACT"
        });
        yearPanel = new JPanel();
        yearPanel.add(new JLabel("Year:"));
        yearPanel.add(yearOperator);
        yearPanel.add(yearText);


        searchText = new JTextField(25);
        topK = new JTextField("20", 5);
        searchButton = new JButton("Search");
        similarButton = new JButton("Find similar");
        importButton = new JButton("Import Publications");
        deleteButton = new JButton("Delete Publications");
        helpButton = new JButton("Help");
        searchPanel.add(new JLabel("Search Type:"));
        searchPanel.add(searchType);
        searchPanel.add(new JLabel("Field:"));
        searchPanel.add(searchField);
        searchPanel.add(multipleFieldsScroll);
        multipleFieldsScroll.setVisible(false);
        searchPanel.add(new JLabel("Query:"));
        searchPanel.add(searchText);
        searchPanel.add(booleanPanel);
        booleanPanel.setVisible(false);
        searchPanel.add(yearPanel);
        yearPanel.setVisible(false);
        searchPanel.add(new JLabel("Top-K:"));
        searchPanel.add(topK);
        searchPanel.add(searchButton);
        searchPanel.add(similarButton);
        
        add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"Title", "Author", "Year", "Score", "Snippet"};
        tableModel = new DefaultTableModel(columns, 0);
        resultsTable = new JTable(tableModel);
        resultsTable.setDefaultEditor(Object.class, null);
        resultsTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        resultsTable.setRowHeight(30);
        scrollPane = new JScrollPane(resultsTable);
        add(scrollPane, BorderLayout.CENTER);
        JPanel managementPanel = new JPanel();
        managementPanel.add(importButton);
        managementPanel.add(deleteButton);
        managementPanel.add(helpButton);
        add(managementPanel , BorderLayout.SOUTH);
        searchButton.addActionListener(new ActionListener() {    public void actionPerformed(ActionEvent e) { performSearch();}});
        searchType.addActionListener(new ActionListener() {

        public void actionPerformed(ActionEvent e) {

            String type = (String) searchType.getSelectedItem();

            if (type.equals("Multiple Fields")) {
                searchField.setVisible(false);
                multipleFieldsScroll.setVisible(true);
            } else if (type.equals("Year")) {
                searchField.setVisible(false);
                multipleFieldsScroll.setVisible(false);
            } else {
                searchField.setVisible(true);
                multipleFieldsScroll.setVisible(false);
            }

            searchText.setVisible(!type.equals("Year"));

            if (type.equals("Boolean")) {
                booleanPanel.setVisible(true);
            } else {
                booleanPanel.setVisible(false);
            }

            if (type.equals("Year") || type.equals("Combined")) {
                yearPanel.setVisible(true);
            } else {
                yearPanel.setVisible(false);
            }


            searchPanel.revalidate();
            searchPanel.repaint();
        }
        });


        resultsTable.addMouseListener(new MouseAdapter() { 
            public void mouseClicked(MouseEvent e) {

            if (e.getClickCount() == 2) {
                showPublicationDetails();
            }
            }
        });

        similarButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                findSimilarPublications();
            }
        });


        importButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                importPublications();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e){
                deletePublications();
            }
        });

        helpButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            showHelp();
            }
        });

    }

    private void performSearch() {

        String type = (String) searchType.getSelectedItem();
        String field = (String) searchField.getSelectedItem();
        String text = searchText.getText();

            try {

                int k = Integer.parseInt(topK.getText().trim());

                if (k <= 0) {
                    JOptionPane.showMessageDialog(this, "Top-K must be positive");
                    return;
                }

                if (!type.equals("Year") && text.isBlank()) {
                    JOptionPane.showMessageDialog(this, "Enter a search query");
                    return;
                }

                List<Hit<Map>> results;

                switch (type) {

                    case "Single Field":
                        results = ElasticSearch.searchField(client, field, text, k);
                        break;

                    case "Multiple Fields":
                        List<String> fields = multipleFields.getSelectedValuesList();
                        if (fields.isEmpty()) {
                            JOptionPane.showMessageDialog(this, "Select at least one field");
                            return;
                        }

                        results = ElasticSearch.multipleFieldSearch(client, fields, text, k);
                        break;

                    case "Boolean":
                    
                    String field2 = (String) searchField2.getSelectedItem();
                    String text2 = searchText2.getText();
                    String operator = (String) booleanOperator.getSelectedItem();

                    if (text2.isBlank()) {
                        JOptionPane.showMessageDialog(this, "Enter a second search query");
                        return;
                    }
                    results = ElasticSearch.booleanSearch(client, field, text, field2, text2, operator, k);
                    break;

                    case "Phrase":
                        results = ElasticSearch.phrase(client, field, text, k);
                        break;

                    case "Year":
                    case "Combined":
                        int year;

                        try {
                            year = Integer.parseInt(yearText.getText().trim());
                        } catch (NumberFormatException e) {
                            JOptionPane.showMessageDialog(this, "Invalid year");
                            return;
                        }
                        if (year <= 0) {
                            JOptionPane.showMessageDialog(this, "Year must be positive");
                            return;
                        }
                        String yearOp = (String) yearOperator.getSelectedItem();
                        if (type.equals("Year")) {
                            results = ElasticSearch.SearchYear(client, year, yearOp, k);
                        } else {
                            results = ElasticSearch.combined(client, field, text, year, yearOp, k);
                        }
                        break;
                        

                    default:
                        return;
                }
                
                displayResults(results);

               

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid Top-K value");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Search failed: " + e.getMessage());
            }

    }



    private void displayResults(List<Hit<Map>> results) {

        currentResults = results;
        tableModel.setRowCount(0);

        for (Hit<Map> hit : results) {

            String snippet = "";

            for (List<String> fragments : hit.highlight().values()) {
                snippet += String.join(" ... ", fragments) + " ";
            }

            if (snippet.isBlank()) {
                snippet = String.valueOf(hit.source().get("title"));
            }

            snippet = snippet.replace("<em>", "").replace("</em>", "");

            tableModel.addRow(new Object[]{
                hit.source().get("title"),
                hit.source().get("author"),
                hit.source().get("year"),
                hit.score(),
                snippet
            });
        }

    }


    private void showPublicationDetails() {

        int row = resultsTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a publication");
            return;
        }

        Hit<Map> hit = currentResults.get(row);

        Map publication = hit.source();

        String details = 
            "Type: " + publication.get("type") + "\n\n" +
            "Author: " + publication.get("author") + "\n\n" +
            "Editor: " + publication.get("editor") + "\n\n" +
            "Title: " + publication.get("title") + "\n\n" +
            "Booktitle: " + publication.get("booktitle") + "\n\n" +
            "Journal: " + publication.get("journal") + "\n\n" +
            "Year: " + publication.get("year") + "\n\n" +
            "URL: " + publication.get("url") + "\n\n" +
            "DOI: " + publication.get("doi") + "\n\n" +
            "Biburl: " + publication.get("biburl") + "\n\n" +
            "Bibsource: " + publication.get("bibsource");

        JTextArea detailsArea = new JTextArea(details, 25, 70);

        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);

        JScrollPane detailsScroll = new JScrollPane(detailsArea);

        JOptionPane.showMessageDialog(
            this,
            detailsScroll,
            "Publication Details",
            JOptionPane.INFORMATION_MESSAGE
        );
    }


    private void findSimilarPublications() {

        int row = resultsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a publication");
            return;
        }

        try {
            int k = Integer.parseInt(topK.getText().trim());

            if (k <= 0) {
                JOptionPane.showMessageDialog(this, "Top-K must be positive");
                return;
            }

            Hit<Map> hit = currentResults.get(row);
            String id = hit.id();
            List<Hit<Map>> results = ElasticSearch.topKPublications(client, id, k);
            displayResults(results);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Top-K value");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Search failed: " + e.getMessage());
        }
    }


    private void importPublications() {

        JFileChooser fileChooser = new JFileChooser();

        fileChooser.setDialogTitle("Select a BibTeX file");

        FileNameExtensionFilter filter =
            new FileNameExtensionFilter("BibTeX Files (*.bib)", "bib");

        fileChooser.setFileFilter(filter);
        fileChooser.setAcceptAllFileFilterUsed(false);

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            String filename = fileChooser.getSelectedFile().getAbsolutePath();

            if (!filename.toLowerCase().endsWith(".bib")) {
                JOptionPane.showMessageDialog(this, "Select a .bib file");
                return;
            }

            try {

                Search.importPublications(filename);

                JOptionPane.showMessageDialog(this,
                    "Publications imported successfully");

            } catch (IOException e) {

                JOptionPane.showMessageDialog(this,
                    "Import failed: " + e.getMessage());
            }
        }
    }   


    private void deletePublications() {

        int[] rows = resultsTable.getSelectedRows();

        if (rows.length == 0) {
            JOptionPane.showMessageDialog(this, "Select publications");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete " + rows.length + " selected publication(s)?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        List<String> ids = new ArrayList<>();

        for (int row : rows) {
            Hit<Map> hit = currentResults.get(row);
            ids.add(hit.id());
        }

        try {

            ElasticIndex.deletePublications(client, ids);

            client.indices().refresh(r -> r.index("publications"));

            JOptionPane.showMessageDialog(this,
                "Publications deleted successfully");

            displayResults(List.of());

        } catch (IOException e) {

            JOptionPane.showMessageDialog(this,
                "Deletion failed: " + e.getMessage());
        }
    }

    public void showHelp(){

        String help =
        "PULP - Publication Lookup Platform\n\n" +

        "1. Single Field Search\n" +
        "Select one field and enter a query.\n" +
        "Example: title = Machine Learning\n\n" +

        "2. Multiple Fields Search\n" +
        "Select multiple fields using Ctrl + Click.\n" +
        "Example: title, booktitle = Computer Science\n\n" +

        "3. Boolean Search\n" +
        "AND: title = Networks AND author = Peppas\n" +
        "OR: title = Networks OR title = Security\n" +
        "NOT: title = Networks NOT title = Wireless\n\n" +

        "4. Phrase Search\n" +
        "Search for an exact sequence of words.\n" +
        "Example: title = Machine Learning\n\n" +

        "5. Year Search\n" +
        "Search by publication year.\n" +
        "Examples: BEFORE 2016, AFTER 2020, EXACT 2022\n\n" +

        "6. Combined Search\n" +
        "Combine a text query with a year restriction.\n" +
        "Example: title = Machine Learning, BEFORE 2016\n\n" +

        "7. Top-K\n" +
        "Set the maximum number of returned publications.\n\n" +

        "8. Publication Details\n" +
        "Double-click a publication to view all its fields.\n\n" +

        "9. Find Similar\n" +
        "Select a publication and click Find Similar.\n\n" +

        "10. Import Publications\n" +
        "Select a .bib file to import or update publications.\n\n" +

        "11. Delete Publications\n" +
        "Select one or more publications and click Delete.\n" +
        "Use Ctrl + Click to select multiple publications.";

        JTextArea helpArea = new JTextArea(help, 30, 65);

        helpArea.setEditable(false);
        helpArea.setLineWrap(true);
        helpArea.setWrapStyleWord(true);
        helpArea.setCaretPosition(0);

        JScrollPane helpScroll = new JScrollPane(helpArea);

        JOptionPane.showMessageDialog(
            this,
            helpScroll,
            "PULP - Help",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    

    public static void main(String[] args) throws IOException {
        GUI gui = new GUI();
        gui.setVisible(true);
    }



}
