package tasks;

import java.util.HashMap;
import java.util.Map;

/**
 * Counts word frequencies in a given text.
 */
public class WordCountTask {

    public static Map<String, Integer> countWords(String text) {
        Map<String, Integer> wordCount = new HashMap<>();
        if (text == null || text.isEmpty()) {
            return wordCount;
        }
        String[] words = text.toLowerCase().split("\\s+");
        for (String word : words) {
            word = word.replaceAll("[^a-zA-Z0-9]", "");
            if (!word.isEmpty()) {
                wordCount.merge(word, 1, Integer::sum);
            }
        }
        return wordCount;
    }
}
