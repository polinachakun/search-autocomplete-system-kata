# Search Autocomplete System

A kata based on [LeetCode 642](https://leetcode.com/problems/design-search-autocomplete-system/).
The solution evolves step by step, one commit per step.

1. HashMap, with prefix filtering and sorting in `input`.
2. Trie: walk down to the prefix node and collect sentences with DFS.
3. The top 3 is stored in every Trie node and updated on insert, so search needs no DFS or full sort.
4. Thread safety: each user has their own `Session`; shared data is guarded by a `ReadWriteLock`.


HashMap + Sorting → Trie + DFS → Trie + Cached TOP 3 → ReadWriteLock + Sessions → Cursor.