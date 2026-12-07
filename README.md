# Search Autocomplete System

A kata based on [LeetCode 642](https://leetcode.com/problems/design-search-autocomplete-system/).
The solution evolves step by step, one commit per step.

1. HashMap, with prefix filtering and sorting in `input`.
2. Trie: walk down to the prefix node and collect sentences with DFS.
