import java.util.*;

public class TextSummarisation {

    // Method to get word frequencies
    private static Map<String, Integer> getWordFrequency(String text) {
        Map<String, Integer> freqMap = new HashMap<>();
        text = text.replaceAll("[^a-zA-Z0-9. ]", "").toLowerCase(); // clean text

        String[] words = text.split("\\s+");
        for (String word : words) {
            if (word.length() > 2 && !word.equals("the") && !word.equals("and")) {
                freqMap.put(word, freqMap.getOrDefault(word, 0) + 1);
            }
        }
        return freqMap;
    }

    // Method to summarize text
    public static String summarize(String text, int sentenceCount) {
        String[] sentences = text.split("(?<=[.!?])\\s+"); // split into sentences
        if (sentences.length <= sentenceCount) {
            return text; // already short enough
        }

        Map<String, Integer> freqMap = getWordFrequency(text);

        // Score each sentence
        Map<String, Integer> sentenceScores = new HashMap<>();
        for (String sentence : sentences) {
            int score = 0;
            for (String word : sentence.toLowerCase().split("\\s+")) {
                score += freqMap.getOrDefault(word, 0);
            }
            sentenceScores.put(sentence, score);
        }

        // Sort sentences by score
        List<Map.Entry<String, Integer>> sortedSentences = new ArrayList<>(sentenceScores.entrySet());
        sortedSentences.sort((a, b) -> b.getValue() - a.getValue());

        // Pick top N sentences (avoid duplicates, preserve order)
        LinkedHashSet<String> summarySet = new LinkedHashSet<>();
        for (int i = 0; i < Math.min(sentenceCount, sortedSentences.size()); i++) {
            summarySet.add(sortedSentences.get(i).getKey());
        }

        // Reconstruct summary in original order
        StringBuilder summary = new StringBuilder();
        for (String sentence : sentences) {
            if (summarySet.contains(sentence)) {
                summary.append(sentence).append(" ");
            }
        }

        return summary.toString().trim();
    }

    // Main method
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter the text to summarize:");
        String text = sc.useDelimiter("\\Z").next(); // Take full multi-line input

        System.out.println("\nEnter number of sentences for summary:");
        int n = sc.nextInt();
        sc.nextLine(); // clear buffer

        String result = summarize(text, n);
        System.out.println("\n--- First Summary ---");
        System.out.println(result);

        // Ask user if they want to summarize again
        System.out.println("\nDo you want to summarize the summary again? (yes/no):");
        String choice = sc.nextLine();

        if (choice.equalsIgnoreCase("yes")) {
            System.out.println("\nEnter number of sentences for second summary:");
            int n2 = sc.nextInt();
            String result2 = summarize(result, n2);
            System.out.println("\n--- Second Summary ---");
            System.out.println(result2);
        }

        sc.close();
    }
}