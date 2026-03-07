import java.util.ArrayList;
import java.util.HashMap;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Random;

/**
 * Title: Markov Text Generator
 *
 * Abstract:
 * Builds a first-order Markov chain from one or more input text files.
 * Stores each word as a key and the list of words that follow it as values.
 * Generates sentences by randomly walking the chain until punctuation ends a sentence.
 *
 * Author: Emiliano Gomez
 * Date: 03/06/2026
*/


public class Markov {

    public static final String BEGINS_SENTENCE = "__$";
    public static final String PUNCTUATION_MARKS = ".!?$";
    private final Random random = new Random();

    private HashMap<String, ArrayList<String>> words;
    private String prevWord;

    public Markov() {
        words = new HashMap<>();
        words.put(BEGINS_SENTENCE, new ArrayList<>());
        prevWord = BEGINS_SENTENCE;
    }

    public HashMap<String, ArrayList<String>> getWords() {
        return words;
    }
        void addLine(String line) {
        if (line == null || line.length() == 0) {
            return;
        }

        String[] tokens = line.split("\\s+");
        for (String token : tokens) {
            if (token.length() > 0) {
                addWord(token);
            }
        }
    }

    void addWord(String word) {
        if (endsWithPunctuation(prevWord)) {
            words.get(BEGINS_SENTENCE).add(word);
        } else {
            if (!words.containsKey(prevWord)) {
                words.put(prevWord, new ArrayList<>());
            }
            words.get(prevWord).add(word);
        }

        prevWord = word;
    }
        public void addFromFile(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                addLine(line);
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + filename);
        }
    }

    public static boolean endsWithPunctuation(String word) {
        try {
            if (word == null || word.length() == 0) {
                return false;
            }

            char last = word.charAt(word.length() - 1);
            return PUNCTUATION_MARKS.indexOf(last) >= 0;

        } catch (Exception e) {
            System.out.println("Error checking punctuation for: " + word);
            return false;
        }
    }
    String randomWord(String word) {
        ArrayList<String> nextWords = words.get(word);

        if (nextWords == null || nextWords.isEmpty()) {
            return "";
        }

        int index = random.nextInt(nextWords.size());
        return nextWords.get(index);
    }

    public String getSentence() {
        ArrayList<String> starters = words.get(BEGINS_SENTENCE);

        if (starters == null || starters.isEmpty()) {
            return "";
        }

        StringBuilder sentence = new StringBuilder();
        String current = starters.get(random.nextInt(starters.size()));

        while (true) {
            if (endsWithPunctuation(current)) {
                sentence.append(current);
                break;
            }

            sentence.append(current).append(" ");
            current = randomWord(current);

            if (current.length() == 0) {
                break;
            }
        }

        return sentence.toString();
    }
        @Override
    public String toString() {
        return words.toString();
    }
}