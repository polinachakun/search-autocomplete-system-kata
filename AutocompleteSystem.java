import java.util.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

class AutocompleteSystem {

    private final Map<String, Integer> frequency;    // 1. Sentence -> frequency

    private static class TrieNode {
        // links to the next characters
        Map<Character, TrieNode> children = new HashMap<>();
        // top three sentences for this prefix
        List<String> top3 = new ArrayList<>();
    }

    private final TrieNode root = new TrieNode();

    // guards the shared data: frequency and the Trie
    private final ReadWriteLock rwLock = new ReentrantReadWriteLock();

    // session behind the single-user API from the problem statement
    private final Session defaultSession = new Session();

    public class Session {
        // 2. What the user has typed so far; each session has its own
        private final StringBuilder current = new StringBuilder();

        // synchronized protects current if one session is called from several threads
        public synchronized List<String> input(char c) {

            if (c == '#') {
                save(current.toString());
                current.setLength(0);
                return new ArrayList<>();
            }

            current.append(c);
            return search(current.toString());
        }
    }

    public AutocompleteSystem(String[] sentences, int[] times) {
        frequency = new HashMap<>();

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

            // update the top 3 for the current prefix
            updateTop3(node, sentence);
        }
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

    private void updateTop3(TrieNode node, String sentence) {

        // 1. Add the sentence if it is not in the top 3 yet
        if (!node.top3.contains(sentence)) {
            node.top3.add(sentence);
        }

        // 2. Sort at most 4 candidates
        node.top3.sort((a, b) -> {
            int byFrequency = Integer.compare(
                frequency.get(b),
                frequency.get(a)
            );

            if (byFrequency != 0) {
                return byFrequency;
            }

            return a.compareTo(b);
        });

        // 3. If there are 4 sentences, drop the last one
        if (node.top3.size() > 3) {
            node.top3.remove(3);
        }
    }

    public Session newSession() {
        return new Session();
    }

    public List<String> input(char c) {
        return defaultSession.input(c);
    }

    // write: the frequency and every top3 on the path change atomically for readers
    private void save(String sentence) {
        rwLock.writeLock().lock();
        try {
            frequency.merge(sentence, 1, Integer::sum);
            insert(sentence);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    // read: searches run in parallel and return a copy of top3
    private List<String> search(String prefix) {
        rwLock.readLock().lock();
        try {
            // 3. find the prefix node in the Trie: its top 3 is already computed
            TrieNode node = findPrefix(prefix);

            if (node == null) {
                return new ArrayList<>();
            }

            return new ArrayList<>(node.top3);
        } finally {
            rwLock.readLock().unlock();
        }
    }
}
