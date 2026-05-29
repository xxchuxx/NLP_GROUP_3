package nlp_project;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Properties;
import edu.stanford.nlp.pipeline.*;
import edu.stanford.nlp.sentiment.SentimentCoreAnnotations;
import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.util.CoreMap;
import edu.stanford.nlp.pipeline.*;
import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.util.CoreMap;
import edu.stanford.nlp.sentiment.SentimentCoreAnnotations;

public class SentimentPanel extends JPanel {

    private JTextArea inputArea;
    private JTextArea outputArea;
    private JLabel overallLabel;

    public SentimentPanel() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Sentiment Analysis");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        inputArea = new JTextArea(6, 40);
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setText(getDefaultCorpus());

        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setBorder(
                BorderFactory.createTitledBorder("Input Text"));

        JButton analyzeButton = new JButton("Analyze Sentiment");
        analyzeButton.addActionListener(e -> analyze());

        overallLabel = new JLabel("Overall Sentiment: -");
        overallLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(inputScroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(analyzeButton);
        buttonPanel.add(overallLabel);

        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputScroll.setBorder(
                BorderFactory.createTitledBorder("Sentence Results"));

        add(topPanel, BorderLayout.NORTH);
        add(outputScroll, BorderLayout.CENTER);
    }

    private void analyze() {

        String text = inputArea.getText().trim();

        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter text first.");
            return;
        }

        outputArea.setText("Loading Stanford CoreNLP...\n");
        overallLabel.setText("Analyzing...");

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {

            StringBuilder result = new StringBuilder();

            int positive = 0;
            int negative = 0;
            int neutral = 0;

            @Override
            protected Void doInBackground() throws Exception {

                Properties props = new Properties();
                props.setProperty(
                        "annotators",
                        "tokenize,ssplit,parse,sentiment");

                StanfordCoreNLP pipeline =
                        new StanfordCoreNLP(props);

                Annotation annotation =
                        new Annotation(text);

                pipeline.annotate(annotation);

                List<CoreMap> sentences =
                        annotation.get(
                                CoreAnnotations.SentencesAnnotation.class);

                int count = 1;

                for (CoreMap sentence : sentences) {

                    String sentiment = sentence.get(SentimentCoreAnnotations.SentimentClass.class);

                    int score = convertToScore(sentiment);

                    result.append("Sentence ")
                          .append(count++)
                          .append("\n");

                    result.append(sentence.toString())
                          .append("\n");

                    result.append("Sentiment: ")
                          .append(sentiment)
                          .append(" ")
                          .append(getBar(score))
                          .append("\n");

                    result.append("Score: ")
                          .append(score)
                          .append("/4\n\n");

                    if (score >= 3) {
                        positive++;
                    } else if (score <= 1) {
                        negative++;
                    } else {
                        neutral++;
                    }
                }

                return null;
            }

            @Override
            protected void done() {

                try {

                    get();

                    outputArea.setText(result.toString());

                    String overall;

                    if (positive > negative &&
                        positive > neutral) {

                        overall = "POSITIVE";
                        overallLabel.setForeground(
                                new Color(0, 150, 0));

                    } else if (negative > positive &&
                               negative > neutral) {

                        overall = "NEGATIVE";
                        overallLabel.setForeground(
                                Color.RED);

                    } else {

                        overall = "NEUTRAL";
                        overallLabel.setForeground(
                                Color.GRAY);
                    }

                    overallLabel.setText(
                            "Overall: "
                            + overall
                            + " | Pos="
                            + positive
                            + " Neg="
                            + negative
                            + " Neu="
                            + neutral);

                } catch (Exception ex) {

                    ex.printStackTrace();

                    outputArea.setText(
                            "ERROR:\n\n"
                            + ex.getMessage());

                    JOptionPane.showMessageDialog(
                            null,
                            ex.toString(),
                            "Stanford NLP Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
    }

    private int convertToScore(String sentiment) {

        if (sentiment == null)
            return 2;

        switch (sentiment) {

            case "Very positive":
                return 4;

            case "Positive":
                return 3;

            case "Negative":
                return 1;

            case "Very negative":
                return 0;

            default:
                return 2;
        }
    }

    private String getBar(int score) {

        String[] bars = {
                "[■□□□□]",
                "[■■□□□]",
                "[■■■□□]",
                "[■■■■□]",
                "[■■■■■]"
        };

        return bars[score];
    }

    private String getDefaultCorpus() {

        return "The latest Marvel film delivered a breathtaking cinematic experience. "
                + "However, some critics argued that the pacing felt rushed. "
                + "Players praised the immersive open-world environment. "
                + "Despite minor bugs reported at launch, the developer quickly released patches. "
                + "The lyrics were deeply personal and resonated with a wide audience.";
    }
}