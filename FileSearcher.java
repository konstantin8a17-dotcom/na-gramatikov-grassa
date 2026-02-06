import java.awt.*;
import java.io.File;
import javax.swing.*;

public class FileSearcher extends JFrame {

    private JTextField extensioInput = new JTextField(".txt", 10);
    private DefaultListModel<String> listModel = new DefaultListModel<>();
    private JList<String> resultList = new JList<>(listModel);
    private JButton searchButton = new JButton("Търси");

    public FileSearcher() {
        setTitle("Recursive File Search");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Razshirenie:"));
        topPanel.add(extensioInput);
        topPanel.add(searchButton);
        add(topPanel, BorderLayout.NORTH);

        add(new JScrollPane(resultList), BorderLayout.CENTER);

        searchButton.addActionListener(e -> startSearch());
    }

    private void startSearch() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {

            File selectedDir = chooser.getSelectedFile();

            String ext = extensioInput.getText().trim();
            if (!ext.startsWith(".")) {
                ext = "." + ext;
            }

            String finalExt = ext.toLowerCase();
            listModel.clear();

            new Thread(() -> {
                recursiveSearch(selectedDir, finalExt);

                SwingUtilities.invokeLater(() -> {
                    if (listModel.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Nqma failove s takova razshirenie " + finalExt);
                    } else {
                        JOptionPane.showMessageDialog(this, "Turseneto prikluchi: " + listModel.size());
                    }
                });

            }).start();
        }
    }

    private void recursiveSearch(File folder, String ext) {
        File[] files = folder.listFiles();

        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) {
                    recursiveSearch(f, ext);
                } else {
                    if (f.getName().toLowerCase().endsWith(ext)) {
                        SwingUtilities.invokeLater(() ->
                                listModel.addElement(f.getAbsolutePath())
                        );
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FileSearcher().setVisible(true);
        });
    }
}
