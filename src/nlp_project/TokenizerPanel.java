package nlp_project;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import edu.stanford.nlp.pipeline.*;
import edu.stanford.nlp.ling.*;
import edu.stanford.nlp.pipeline.CoreDocument;
import edu.stanford.nlp.pipeline.CoreSentence;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import edu.stanford.nlp.pipeline.*;
import edu.stanford.nlp.ling.*;
import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.util.CoreMap;
import java.util.List;

public class TokenizerPanel extends JPanel {

    private JTextArea inputArea, wordOutput, sentenceOutput;

    public TokenizerPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        JLabel heading = new JLabel("Word & Sentence Tokenization");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(heading, BorderLayout.NORTH);

        inputArea = new JTextArea(5, 40);
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputArea.setText(getDefaultCorpus());
        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setBorder(BorderFactory.createTitledBorder("Input Text"));

        JButton analyzeBtn = new JButton("Tokenize");
        analyzeBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        analyzeBtn.setBackground(new Color(59, 130, 246));
        analyzeBtn.setForeground(Color.WHITE);
        analyzeBtn.setFocusPainted(false);
        analyzeBtn.setBorderPainted(false);
        analyzeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        analyzeBtn.addActionListener(e -> tokenize());

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(inputScroll, BorderLayout.CENTER);
        topPanel.add(analyzeBtn, BorderLayout.SOUTH);

        wordOutput = new JTextArea();
        wordOutput.setEditable(false);
        wordOutput.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane wordScroll = new JScrollPane(wordOutput);
        wordScroll.setBorder(BorderFactory.createTitledBorder("Word Tokens"));

        sentenceOutput = new JTextArea();
        sentenceOutput.setEditable(false);
        sentenceOutput.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane sentScroll = new JScrollPane(sentenceOutput);
        sentScroll.setBorder(BorderFactory.createTitledBorder("Sentence Tokens"));

        JSplitPane outputSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, wordScroll, sentScroll);
        outputSplit.setDividerLocation(400);
        outputSplit.setBackground(Color.WHITE);

        add(topPanel, BorderLayout.NORTH);
        add(outputSplit, BorderLayout.CENTER);
    }

    private void tokenize() {
          String text = inputArea.getText().trim();
    if (text.isEmpty()) return;

    Properties props = new Properties();
    props.setProperty("annotators", "tokenize, ssplit");
    StanfordCoreNLP pipeline = new StanfordCoreNLP(props);
    
    Annotation annotation = new Annotation(text);
    pipeline.annotate(annotation);

    StringBuilder words = new StringBuilder();
    int wCount = 1;
    List<CoreLabel> tokens = annotation.get(CoreAnnotations.TokensAnnotation.class);
    for (CoreLabel token : tokens) {
        words.append(wCount++).append(". ").append(token.word()).append("\n");
    }
    wordOutput.setText(words.toString());

    StringBuilder sents = new StringBuilder();
    int sCount = 1;
    List<CoreMap> sentences = annotation.get(CoreAnnotations.SentencesAnnotation.class);
    for (CoreMap sentence : sentences) {
        sents.append(sCount++).append(". ").append(sentence.toString()).append("\n\n");
    }
    sentenceOutput.setText(sents.toString());
    }

    private String getDefaultCorpus() {
        return "The latest Marvel film delivered a breathtaking cinematic experience that left audiences speechless. " +
               "The visual effects were stunning, and the storyline kept viewers engaged from beginning to end. " +
               "However, some critics argued that the pacing felt rushed during the final act. " +
               "The lead actor's performance was exceptional, bringing depth and emotion to an already compelling character. " +
               "In the world of gaming, the newly released action RPG exceeded all expectations. " +
               "Players praised the immersive open-world environment and the highly responsive combat mechanics. " +
               "The soundtrack of the game perfectly complemented the dark and mysterious atmosphere of the story. " +
               "Despite minor bugs reported at launch, the developer quickly released patches that resolved most of the issues. " +
               "Music lovers were equally thrilled by the latest album drop from a popular indie artist. " +
               "The lyrics were deeply personal and resonated with a wide audience. " +
               "Many fans described the album as a masterpiece of modern alternative music. " +
               "Overall, the entertainment industry continues to push creative boundaries and deliver memorable experiences for audiences worldwide.";
    }
}