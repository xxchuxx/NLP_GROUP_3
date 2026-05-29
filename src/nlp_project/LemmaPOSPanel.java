package nlp_project;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import edu.stanford.nlp.pipeline.*;
import edu.stanford.nlp.ling.*;
import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.util.CoreMap;

public class LemmaPOSPanel extends JPanel {

    private JTextArea inputArea;
    private JTable resultTable;
    private DefaultTableModel tableModel;

    public LemmaPOSPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        JLabel heading = new JLabel("Lemmatization & POS Tagging");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(heading, BorderLayout.NORTH);

        inputArea = new JTextArea(4, 40);
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputArea.setText(getDefaultCorpus());
        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setBorder(BorderFactory.createTitledBorder("Input Text"));

        JButton analyzeBtn = new JButton("Analyze");
        analyzeBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        analyzeBtn.setBackground(new Color(16, 185, 129));
        analyzeBtn.setForeground(Color.WHITE);
        analyzeBtn.setFocusPainted(false);
        analyzeBtn.setBorderPainted(false);
        analyzeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        analyzeBtn.addActionListener(e -> analyze());

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(inputScroll, BorderLayout.CENTER);
        topPanel.add(analyzeBtn, BorderLayout.SOUTH);

        String[] columns = {"#", "Original Word", "Lemma", "POS Tag", "POS Meaning"};
        tableModel = new DefaultTableModel(columns, 0);
        resultTable = new JTable(tableModel);
        resultTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        resultTable.setRowHeight(24);
        resultTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JScrollPane tableScroll = new JScrollPane(resultTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Results"));

        add(topPanel, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
    }

    private void analyze() {
    String text = inputArea.getText().trim();
    if (text.isEmpty()) return;

    Properties props = new Properties();
    props.setProperty("annotators", "tokenize, ssplit, pos, lemma");
    StanfordCoreNLP pipeline = new StanfordCoreNLP(props);

    Annotation annotation = new Annotation(text);
    pipeline.annotate(annotation);

    tableModel.setRowCount(0);
    int count = 1;
    List<CoreMap> sentences = annotation.get(CoreAnnotations.SentencesAnnotation.class);
    for (CoreMap sentence : sentences) {
        List<CoreLabel> tokens = sentence.get(CoreAnnotations.TokensAnnotation.class);
        for (CoreLabel token : tokens) {
            String word = token.get(CoreAnnotations.TextAnnotation.class);
            String pos = token.get(CoreAnnotations.PartOfSpeechAnnotation.class);
            String lemma = token.get(CoreAnnotations.LemmaAnnotation.class);
            if (word.matches("[a-zA-Z]+")) {
                tableModel.addRow(new Object[]{
                    count++,
                    word,
                    lemma,
                    pos,
                    getPOSMeaning(pos)
                });
            }
        }
    }
}

    private String getPOSMeaning(String tag) {
        Map<String, String> map = new HashMap<>();
        map.put("NN", "Noun");
        map.put("NNS", "Noun (plural)");
        map.put("NNP", "Proper Noun");
        map.put("NNPS", "Proper Noun (plural)");
        map.put("VB", "Verb");
        map.put("VBD", "Verb (past tense)");
        map.put("VBG", "Verb (gerund)");
        map.put("VBN", "Verb (past participle)");
        map.put("VBP", "Verb (non-3rd person)");
        map.put("VBZ", "Verb (3rd person)");
        map.put("JJ", "Adjective");
        map.put("JJR", "Adjective (comparative)");
        map.put("JJS", "Adjective (superlative)");
        map.put("RB", "Adverb");
        map.put("PRP", "Pronoun");
        map.put("DT", "Determiner");
        map.put("IN", "Preposition");
        map.put("CC", "Conjunction");
        map.put("CD", "Cardinal Number");
        map.put("MD", "Modal");
        return map.getOrDefault(tag, tag);
    }

    private String getDefaultCorpus() {
        return "The latest Marvel film delivered a breathtaking cinematic experience that left audiences speechless. " +
               "The visual effects were stunning, and the storyline kept viewers engaged from beginning to end. " +
               "However, some critics argued that the pacing felt rushed during the final act. " +
               "The lead actor's performance was exceptional, bringing depth and emotion to an already compelling character. " +
               "In the world of gaming, the newly released action RPG exceeded all expectations. " +
               "Players praised the immersive open-world environment and the highly responsive combat mechanics. " +
               "The soundtrack of the game perfectly complemented the dark and mysterious atmosphere of the story. " +
               "Despite minor bugs reported at launch, the developer quickly released patches that resolved most of the issues.";
    }
}