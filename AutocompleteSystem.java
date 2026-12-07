import java.util.*;

class AutocompleteSystem {

    private final Map<String, Integer> frequency;    // 1. Sentence -> frequency
    private final StringBuilder current;             // 2. What the user has typed so far

    public AutocompleteSystem(String[] sentences, int[] times) {
        frequency = new HashMap<>();
        current = new StringBuilder();

        for (int i = 0; i < sentences.length; i++) {
            frequency.merge(sentences[i], times[i], Integer::sum);
        }
    }

    public List<String> input(char c) {

        if (c == '#') {
            String sentence = current.toString();

            frequency.merge(sentence, 1, Integer::sum);

            current.setLength(0);
            return new ArrayList<>();
        }

        current.append(c);

        // 3. Find sentences with the given prefix
        String prefix = current.toString();
        List<String> matches = new ArrayList<>();

        for (String sentence : frequency.keySet()) {
            if (sentence.startsWith(prefix)) {
                matches.add(sentence);
            }
        }

        // 4. Sort: frequency DESC, ASCII order ASC
        matches.sort((a, b) -> {
            int byFrequency = Integer.compare(
                frequency.get(b),
                frequency.get(a)
            );

            if (byFrequency != 0) {
                return byFrequency;
            }

            return a.compareTo(b);
        });

        // 5. Return at most three sentences
        return new ArrayList<>(
            matches.subList(0, Math.min(3, matches.size()))
        );
    }
}
