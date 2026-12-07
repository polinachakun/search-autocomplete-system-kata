import java.util.*;

class AutocompleteSystem {

    private final Map<String, Integer> frequency;    // 1. Sentence -> frequency
    private final StringBuilder current;             // 2. What the user has typed so far

    private static class TrieNode {
        // links to the next characters
        Map<Character, TrieNode> children = new HashMap<>();
        // set when a sentence ends at this node; holds its text
        String sentence;
    }

    private final TrieNode root = new TrieNode();

    public AutocompleteSystem(String[] sentences, int[] times) {
        frequency = new HashMap<>();
        current = new StringBuilder();

        for (int i = 0; i < sentences.length; i++) {
            frequency.merge(sentences[i], times[i], Integer::sum);

            // build the Trie at the same time
            insert(sentences[i]);
        }
    }

    // insert a sentence into the Trie
    private void insert(String sentence) {
        TrieNode node = root;

        for (char c : sentence.toCharArray()) {
            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);
        }

        node.sentence = sentence;
    }

    private TrieNode findPrefix(String prefix) {
        TrieNode node = root;

        for (char c : prefix.toCharArray()) {
            node = node.children.get(c);

            if (node == null) {
                return null;
            }
        }

        return node;
    }

    private void dfs(TrieNode node, List<String> matches) {

        if (node.sentence != null) {
            matches.add(node.sentence);
        }

        for (TrieNode child : node.children.values()) {
            dfs(child, matches);
        }
    }

    public List<String> input(char c) {

        if (c == '#') {
            String sentence = current.toString();

            frequency.merge(sentence, 1, Integer::sum);

            // save the new sentence into the Trie
            insert(sentence);

            current.setLength(0);
            return new ArrayList<>();
        }

        current.append(c);

        // 3. Find sentences with the given prefix
        String prefix = current.toString();
        List<String> matches = new ArrayList<>();

        TrieNode node = findPrefix(prefix);

        if (node != null) {
            dfs(node, matches);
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
