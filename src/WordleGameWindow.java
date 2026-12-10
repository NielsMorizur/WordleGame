import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.BorderFactory;
import javax.swing.SwingConstants;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import java.util.concurrent.ThreadLocalRandom;
import java.util.HashMap;
import java.util.Map;

public class WordleGameWindow extends JFrame implements KeyListener{
    private JLabel[][] letters = new JLabel[6][5];
    private int letterCount;
    private Color initBorderColor = Color.decode("#565758");
    private Border initLetterBorder = BorderFactory.createStrokeBorder(new BasicStroke(3.0f), initBorderColor);
    private Color backgroundColor = Color.decode("#121213");
    private Color fontColor = Color.decode("#f8f8f8");
    private Color greenColor = Color.decode("#538d4e");
    private Color yellowColor = Color.decode("#b59f3b");
    private int wordCount;
    private String chosenWord = null;
    private Path filePath;
    private Map<Character,Integer> wordLetters;
    private String currentGuess = "";
    private boolean gameOver = false;
    private boolean win = false;

    public WordleGameWindow() {
        filePath = Path.of("words.txt");
        int lineCount = 0;
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String currentLine;
            while ((currentLine = reader.readLine()) != null) {
                lineCount++;
                if (ThreadLocalRandom.current().nextInt(lineCount) == 0) {
                    chosenWord = currentLine;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        chosenWord = chosenWord.toUpperCase();
        // System.out.println(chosenWord);

        wordLetters = new HashMap<>();
        for (int i = 0; i < 5; i++){
            wordLetters.merge(chosenWord.charAt(i), 1, Integer::sum); // Set to 1 if does not exist, otherwise add 1
        }
        
        letterCount = 0;
        wordCount = 0;
        setSize(1000,800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setBackground(backgroundColor);
        panel.setLayout(new GridLayout(6,5,8,8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 250, 170, 250));

        for (int i = 0; i < letters.length; i++){
            for (int j = 0; j < letters[0].length; j++){
                JLabel currentLabel = letters[i][j] = new JLabel("",SwingConstants.CENTER);
                // currentLetter.setBorder(new LineBorder(initBorder));
                currentLabel.setBorder(initLetterBorder);
                currentLabel.setOpaque(true);
                currentLabel.setBackground(backgroundColor);
                currentLabel.setForeground(fontColor);
                currentLabel.setHorizontalTextPosition(JLabel.CENTER);
                currentLabel.setVerticalTextPosition(JLabel.CENTER);
                currentLabel.setFont(new Font("Helvetica", Font.BOLD, 50));
                panel.add(currentLabel);
            }
        }
        add(panel);
        setContentPane(panel);
        addKeyListener(this);
    }

    public void endGame(){
        gameOver = true;
        System.out.println("Game Over");
        if (!win){
            JLabel wordReveal = new JLabel(chosenWord, SwingConstants.CENTER);
            wordReveal.setBorder(initLetterBorder);
            wordReveal.setOpaque(true);
            wordReveal.setBackground(backgroundColor);
            wordReveal.setForeground(fontColor);
            wordReveal.setHorizontalTextPosition(JLabel.CENTER);
            wordReveal.setVerticalTextPosition(JLabel.CENTER);
            wordReveal.setFont(new Font("Helvetica", Font.BOLD, 50));
            
            JPanel revealPanel = new JPanel();

            revealPanel.add(wordReveal);
            // Working on adding reveal word panel, need to use new panel and format
        }
        
    }

    public boolean checkWord(){
        wordLetters = new HashMap<>();
        for (int i = 0; i < 5; i++){
            wordLetters.merge(chosenWord.charAt(i), 1, Integer::sum); // Set to 1 if does not exist, otherwise add 1
        }

        // First pass for green letters
        for (int i = 0; i < 5; i++){
            JLabel currentLabel = letters[wordCount][i];
            char currentLetter = currentLabel.getText().charAt(0);
            
            if (currentLetter == chosenWord.charAt(i)){
                currentLabel.setBackground(greenColor);
                wordLetters.merge(currentLetter, -1, Integer::sum);
            }
        }
        // Second pass for yellow letters
        for (int i = 0; i < 5; i++) {
            JLabel currentLabel = letters[wordCount][i];
            char currentLetter = currentLabel.getText().charAt(0);
            if (wordLetters.containsKey(currentLetter) && wordLetters.get(currentLetter) > 0 && currentLabel.getBackground() != greenColor){
                currentLabel.setBackground(yellowColor);
                wordLetters.merge(currentLetter, -1, Integer::sum);
            }
        }
        return currentGuess.equals(chosenWord);
    }

    public boolean containsString(Path filePath, String target) throws IOException {
        try (Stream<String> lines = Files.lines(filePath)) {
            return lines.anyMatch(line -> line.contains(target.toLowerCase()));
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE && !gameOver) {
            if (letterCount > 0 && wordCount < 6){
                letterCount--;
                letters[wordCount][letterCount].setText("");
            }
        }

        if (e.getKeyCode() == KeyEvent.VK_ENTER && !gameOver) {
            if (letterCount == 5 && wordCount < 6){
                currentGuess = letters[wordCount][0].getText()+letters[wordCount][1].getText()+letters[wordCount][2].getText()+letters[wordCount][3].getText()+letters[wordCount][4].getText();
                try {
                    boolean found = containsString(filePath, currentGuess);
                    if (found){ // Valid guess word
                        if (!checkWord()){ // Incorrect guess
                            wordCount++;
                            letterCount = 0;
                            if (wordCount==6){
                                win = false;
                                endGame();
                            }
                        }else{ // Correct guess
                            win = true;
                            endGame(); 
                        }
                    }
                } catch (IOException err){
                    err.printStackTrace();
                }
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        
    }

    @Override
    public void keyTyped(KeyEvent e) {
        char typedKey = e.getKeyChar();
        if (Character.isLetter(typedKey) && letterCount < 5  && wordCount < 6 && !gameOver){
            String currentLetter = String.valueOf(typedKey).toUpperCase();
            letters[wordCount][letterCount].setText(currentLetter);
            letterCount++;
        }
    }

    public static void main(String[] args) throws Exception {
        WordleGameWindow window = new WordleGameWindow();
        window.setVisible(true);
    }
}

// To add: word reveal on fail
// Red highlight on invalid word
// Play again button and logic
// Change letter borders once word is input?