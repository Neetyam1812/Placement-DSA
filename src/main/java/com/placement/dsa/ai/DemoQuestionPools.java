package com.placement.dsa.ai;

import com.placement.dsa.entity.DifficultyLevel;
import java.util.ArrayList;
import java.util.List;

/**
 * High-quality, curriculum-aligned academic question pools for Placement DSA.
 * Provides rich, non-repeating question banks for MCQs, Short Answers, and
 * Coding/Analytical questions across major CS subjects and topics.
 */
public class DemoQuestionPools {

    public record McqCandidate(String question, List<String> options, String answer, String explanation) {}
    public record ShortCandidate(String question, String answer, String explanation) {}
    public record CodingCandidate(String question, String answer, String explanation) {}

    // ==========================================
    // 1. MCQ POOLS
    // ==========================================
    public static List<McqCandidate> getMcqPool(String topic, String subject, DifficultyLevel diffLevel) {
        String t = topic != null ? topic.toLowerCase() : "";
        List<McqCandidate> pool = new ArrayList<>();

        if (t.contains("tree") || t.contains("bst") || t.contains("binary search")) {
            if (diffLevel == DifficultyLevel.EASY) {
                pool.add(new McqCandidate(
                        "In a Binary Tree, what is the maximum number of children any single node can possess?",
                        List.of("A. 1", "B. 2", "C. 3", "D. Unlimited"),
                        "Option B",
                        "By definition, each node in a binary tree has at most two children (left child and right child)."));
                pool.add(new McqCandidate(
                        "Which tree traversal on a Binary Search Tree processes keys in strictly non-decreasing sorted order?",
                        List.of("A. Pre-order (Root-Left-Right)", "B. In-order (Left-Root-Right)", "C. Post-order (Left-Right-Root)", "D. Level-order (BFS)"),
                        "Option B",
                        "In-order traversal visits left subtree, root, then right subtree, producing strictly non-decreasing sorted order for BSTs."));
                pool.add(new McqCandidate(
                        "In a Binary Search Tree, where are all keys with values strictly smaller than the root node located?",
                        List.of("A. In the left subtree", "B. In the right subtree", "C. Only in leaf nodes", "D. In an external hash table"),
                        "Option A",
                        "The fundamental BST invariant requires all keys in the left subtree to be strictly less than the node's key."));
                pool.add(new McqCandidate(
                        "What is a leaf node in a Binary Search Tree?",
                        List.of("A. A node having neither left nor right child", "B. The topmost root node", "C. A node having exactly two children", "D. The maximum value node"),
                        "Option A",
                        "A leaf (terminal node) is any node in a tree that has zero child nodes."));
                pool.add(new McqCandidate(
                        "What is the best-case time complexity of searching for an existing key in a balanced BST?",
                        List.of("A. O(1)", "B. O(log n)", "C. O(n)", "D. O(n log n)"),
                        "Option A",
                        "The best case occurs when the search target resides directly at the root node, yielding O(1) time."));
            } else if (diffLevel == DifficultyLevel.HARD) {
                pool.add(new McqCandidate(
                        "When reconstructing a unique binary tree, which pair of traversals is sufficient provided all node keys are distinct?",
                        List.of("A. In-order and Pre-order", "B. Pre-order and Post-order", "C. Level-order and Post-order", "D. Pre-order and Reverse Pre-order"),
                        "Option A",
                        "In-order traversal unambiguously delineates left and right subtrees once the root is identified via Pre-order traversal."));
                pool.add(new McqCandidate(
                        "In a Red-Black Tree with n internal nodes, what is the theoretical maximum height of the tree?",
                        List.of("A. 2 * log2(n + 1)", "B. log2(n)", "C. 1.44 * log2(n)", "D. 3 * log2(n)"),
                        "Option A",
                        "A Red-Black tree of n internal nodes has height h <= 2 * log2(n + 1), guaranteeing logarithmic worst-case bounds."));
                pool.add(new McqCandidate(
                        "In Morris In-order Traversal of a BST, how are threaded links established to achieve O(1) auxiliary space?",
                        List.of("A. Linking the rightmost node of the left subtree to the current node", "B. Allocating hardware parent pointers", "C. Utilizing an explicit auxiliary call stack", "D. Inverting child pointers during descent"),
                        "Option A",
                        "Morris traversal establishes temporary threaded links from the predecessor's right child to the current node, avoiding stack allocation."));
                pool.add(new McqCandidate(
                        "What is the amortized cost per operation in a Splay Tree over an arbitrary sequence of m operations?",
                        List.of("A. O(log n)", "B. O(1)", "C. O(n)", "D. O(n log n)"),
                        "Option A",
                        "By utilizing the potential method of amortized analysis, splay operations achieve an amortized O(log n) upper bound."));
                pool.add(new McqCandidate(
                        "In an AVL tree of height h (where a 1-node tree has height 1), what recurrence relation governs the minimum number of nodes N(h)?",
                        List.of("A. N(h) = N(h-1) + N(h-2) + 1", "B. N(h) = 2 * N(h-1)", "C. N(h) = N(h-1) + 2", "D. N(h) = 2^h - 1"),
                        "Option A",
                        "The minimum node count for an AVL tree follows Fibonacci-like growth: N(h) = N(h-1) + N(h-2) + 1."));
            } else {
                // MEDIUM
                pool.add(new McqCandidate(
                        "In a balanced Binary Search Tree with n nodes, what is the worst-case time complexity of search, insertion, and deletion?",
                        List.of("A. O(1)", "B. O(log n)", "C. O(n)", "D. O(n log n)"),
                        "Option B",
                        "Self-balancing BSTs guarantee tree height h = O(log n), ensuring logarithmic runtime across standard operations."));
                pool.add(new McqCandidate(
                        "When deleting a node with two children in a BST, which node can safely replace it to preserve ordering invariants?",
                        List.of("A. In-order Predecessor or In-order Successor", "B. Root node of the entire tree", "C. Any leaf node in the left subtree", "D. Leftmost node of the rightmost branch"),
                        "Option A",
                        "Replacing the deleted node with its in-order predecessor or in-order successor maintains strict binary search ordering."));
                pool.add(new McqCandidate(
                        "In an AVL Tree, what are the permissible values for the balance factor (height(left) - height(right)) at every node?",
                        List.of("A. {-1, 0, 1}", "B. {0, 1, 2}", "C. {-2, 0, 2}", "D. Only 0"),
                        "Option A",
                        "An AVL tree strictly requires that the heights of the two child subtrees of any node differ by at most one: {-1, 0, +1}."));
                pool.add(new McqCandidate(
                        "Which rotation restores balance in an AVL tree after an insertion causing a Left-Right (LR) imbalance?",
                        List.of("A. Left rotation on left child, then Right rotation on root", "B. Right rotation on root only", "C. Single Left rotation on root", "D. Double Right rotation"),
                        "Option A",
                        "An LR imbalance requires a double rotation: first a Left rotation on the left child, followed by a Right rotation on the unbalance root."));
                pool.add(new McqCandidate(
                        "What is the minimum height of a Binary Search Tree containing n distinct keys?",
                        List.of("A. ceil(log2(n + 1)) - 1", "B. floor(n / 2)", "C. sqrt(n)", "D. n - 1"),
                        "Option A",
                        "A completely full or balanced binary tree minimizes height to floor(log2(n)) or ceil(log2(n + 1)) - 1."));
                pool.add(new McqCandidate(
                        "How many structurally unique Binary Search Trees can be formed using 3 distinct keys?",
                        List.of("A. 3", "B. 5", "C. 6", "D. 9"),
                        "Option B",
                        "The count of unique BSTs for n keys is given by the n-th Catalan number: C(3) = (1/4) * (6 choose 3) = 20 / 4 = 5."));
                pool.add(new McqCandidate(
                        "What is the worst-case time complexity of searching for a key in a completely skewed (degenerate) BST of n nodes?",
                        List.of("A. O(1)", "B. O(log n)", "C. O(n)", "D. O(n^2)"),
                        "Option C",
                        "When keys are inserted in strictly ascending or descending order without rebalancing, a BST degenerates into a linear linked list of height n."));
            }
        } else if (t.contains("dynamic") || t.contains("dp")) {
            if (diffLevel == DifficultyLevel.EASY) {
                pool.add(new McqCandidate(
                        "What is the primary role of a 'base case' in a recursive solution before applying Dynamic Programming?",
                        List.of("A. To terminate recursion and prevent stack overflow", "B. To increase recursion depth", "C. To double memory consumption", "D. To sort array inputs"),
                        "Option A",
                        "The base case defines the smallest trivial solvable subproblem, halting recursive descent."));
                pool.add(new McqCandidate(
                        "What is the time complexity of computing the n-th Fibonacci number using simple iteration or memoization?",
                        List.of("A. O(n)", "B. O(2^n)", "C. O(n^2)", "D. O(log n)"),
                        "Option A",
                        "Iterative dynamic programming computes each state once from 2 to n in O(n) total operations."));
                pool.add(new McqCandidate(
                        "In Dynamic Programming, what does 'Memoization' specifically refer to?",
                        List.of("A. Top-Down caching of recursive function evaluations", "B. Bottom-Up iterative table initialization", "C. Converting recursion to graph traversal", "D. Discarding intermediate states"),
                        "Option A",
                        "Memoization stores previously calculated subproblem results in a lookup table during recursive descent."));
                pool.add(new McqCandidate(
                        "What is the auxiliary space complexity to compute the n-th Fibonacci number when tracking only the last two values?",
                        List.of("A. O(1)", "B. O(n)", "C. O(n^2)", "D. O(log n)"),
                        "Option A",
                        "Tracking only fib(n-1) and fib(n-2) requires two integer variables, yielding O(1) auxiliary memory."));
            } else if (diffLevel == DifficultyLevel.HARD) {
                pool.add(new McqCandidate(
                        "What is the optimal auxiliary space complexity for the 1D space-optimized version of 0/1 Knapsack with capacity W?",
                        List.of("A. O(W)", "B. O(n * W)", "C. O(n)", "D. O(1)"),
                        "Option A",
                        "Because each row depends only on the immediately preceding row, iterating capacity in reverse order requires only a single 1D array of size W+1."));
                pool.add(new McqCandidate(
                        "Why must the capacity loop run in reverse (W down to weight[i]) in the 1D space-optimized 0/1 Knapsack algorithm?",
                        List.of("A. To prevent reusing the current item multiple times in the same step", "B. To sort weights ascendingly", "C. To avoid index out of bounds exceptions", "D. To minimize cache misses"),
                        "Option A",
                        "Reverse iteration ensures that dp[w - weight[i]] reflects the state from the previous item rather than the current item."));
                pool.add(new McqCandidate(
                        "What is the asymptotic time complexity of the Matrix Chain Multiplication dynamic programming algorithm for n matrices?",
                        List.of("A. O(n^3)", "B. O(n^2)", "C. O(2^n)", "D. O(n log n)"),
                        "Option A",
                        "Evaluating optimal split points k for all O(n^2) subchains of length 2 to n takes O(n^3) total time."));
                pool.add(new McqCandidate(
                        "In the Edit Distance (Levenshtein) DP formulation, which cell transition corresponds to a substitution when characters differ?",
                        List.of("A. 1 + dp[i-1][j-1]", "B. 1 + dp[i-1][j]", "C. 1 + dp[i][j-1]", "D. dp[i-2][j-2]"),
                        "Option A",
                        "Substituting word1[i-1] with word2[j-1] consumes both characters, transitioning from dp[i-1][j-1] with cost 1."));
            } else {
                // MEDIUM
                pool.add(new McqCandidate(
                        "What are the two fundamental properties a problem must possess to be effectively solved using Dynamic Programming?",
                        List.of("A. Optimal Substructure and Overlapping Subproblems", "B. Greedy Choice and Disjoint Subproblems", "C. Divide and Conquer with Disjoint Sets", "D. Mutual Exclusion and Hold and Wait"),
                        "Option A",
                        "Dynamic Programming requires optimal substructure (optimal solution composed of optimal subproblem solutions) and overlapping subproblems."));
                pool.add(new McqCandidate(
                        "What is the time complexity of the standard 0/1 Knapsack dynamic programming algorithm for n items and capacity W?",
                        List.of("A. O(n * W)", "B. O(2^n)", "C. O(n + W)", "D. O(n^2)"),
                        "Option A",
                        "Filling an (n + 1) x (W + 1) table takes constant time per state cell, resulting in O(n * W) pseudo-polynomial time."));
                pool.add(new McqCandidate(
                        "In the Longest Common Subsequence (LCS) problem for two strings of lengths m and n, what is the size of the standard DP table?",
                        List.of("A. (m + 1) x (n + 1)", "B. m x n", "C. (m + n)", "D. max(m, n)"),
                        "Option A",
                        "Including base cases for empty prefix strings requires an (m + 1) x (n + 1) dynamic programming table."));
                pool.add(new McqCandidate(
                        "What is the optimal time complexity to find the Longest Increasing Subsequence (LIS) of an array of length n using binary search?",
                        List.of("A. O(n log n)", "B. O(n^2)", "C. O(n)", "D. O(2^n)"),
                        "Option A",
                        "Patience sorting using binary search on the tails array reduces the standard O(n^2) DP to O(n log n) time."));
                pool.add(new McqCandidate(
                        "In Kadane's algorithm for Maximum Subarray Sum, what is the asymptotic runtime?",
                        List.of("A. O(n)", "B. O(n log n)", "C. O(n^2)", "D. O(1)"),
                        "Option A",
                        "Kadane's algorithm computes the maximum subarray ending at each index in a single pass of O(n) time."));
                pool.add(new McqCandidate(
                        "How many unique paths exist from top-left to bottom-right in an m x n grid when moving only right and down?",
                        List.of("A. C(m+n-2, m-1)", "B. m * n", "C. 2^(m+n)", "D. m! * n!"),
                        "Option A",
                        "A path requires exactly (m-1) down moves and (n-1) right moves, yielding the binomial coefficient C((m-1)+(n-1), m-1)."));
            }
        } else if (t.contains("graph") || t.contains("bfs") || t.contains("dfs")) {
            if (diffLevel == DifficultyLevel.EASY) {
                pool.add(new McqCandidate(
                        "Which data structure is primarily utilized to implement Breadth-First Search (BFS) on a graph?",
                        List.of("A. Queue (FIFO)", "B. Stack (LIFO)", "C. Binary Heap", "D. Hash Set"),
                        "Option A",
                        "Breadth-First Search traverses level by level, requiring a First-In-First-Out (FIFO) queue."));
                pool.add(new McqCandidate(
                        "Which data structure is primarily utilized for Depth-First Search (DFS) traversal?",
                        List.of("A. Stack / Call Stack (LIFO)", "B. Queue (FIFO)", "C. Deque", "D. Priority Queue"),
                        "Option A",
                        "Depth-First Search explores branches deeply before backtracking, naturally modeling a Last-In-First-Out (LIFO) stack."));
                pool.add(new McqCandidate(
                        "In a graph with V vertices and E edges, what is the space complexity of an Adjacency Matrix representation?",
                        List.of("A. O(V^2)", "B. O(V + E)", "C. O(E^2)", "D. O(V * E)"),
                        "Option A",
                        "An adjacency matrix allocates a 2D boolean or integer array of dimensions V x V, taking O(V^2) space."));
                pool.add(new McqCandidate(
                        "What is an isolated vertex in an undirected graph?",
                        List.of("A. A vertex with degree 0", "B. A vertex connected to all other vertices", "C. A leaf node with degree 1", "D. A source node"),
                        "Option A",
                        "An isolated vertex has no incident edges, which corresponds to a vertex degree of 0."));
            } else if (diffLevel == DifficultyLevel.HARD) {
                pool.add(new McqCandidate(
                        "What is the time complexity of the Bellman-Ford algorithm for detecting negative-weight cycles in a directed graph?",
                        List.of("A. O(V * E)", "B. O((V + E) log V)", "C. O(V^3)", "D. O(E log V)"),
                        "Option A",
                        "Relaxing all E edges for (V - 1) iterations takes O(V * E) time; an additional pass detects negative cycles."));
                pool.add(new McqCandidate(
                        "In Disjoint Set Union (DSU) with Path Compression and Union by Rank, what is the amortized time complexity per operation?",
                        List.of("A. O(alpha(V)) where alpha is inverse Ackermann", "B. O(log V)", "C. O(1) strict worst-case", "D. O(V)"),
                        "Option A",
                        "Path compression combined with union by rank guarantees nearly constant O(alpha(V)) amortized runtime."));
                pool.add(new McqCandidate(
                        "Which algorithm computes Strongly Connected Components (SCC) in O(V + E) time using two DFS passes?",
                        List.of("A. Kosaraju's Algorithm", "B. Dijkstra's Algorithm", "C. Kruskal's Algorithm", "D. Floyd-Warshall"),
                        "Option A",
                        "Kosaraju's algorithm computes finishing times on G and then performs DFS on the transposed graph G^T in O(V + E) time."));
                pool.add(new McqCandidate(
                        "What is the time complexity of Tarjan's Bridge-Finding algorithm in an undirected graph?",
                        List.of("A. O(V + E)", "B. O(V * E)", "C. O(V^2)", "D. O(E log V)"),
                        "Option A",
                        "Tarjan's algorithm computes discovery times and low-link values in a single DFS pass taking O(V + E) time."));
            } else {
                // MEDIUM
                pool.add(new McqCandidate(
                        "What is the time complexity of Breadth-First Search (BFS) on a graph with V vertices and E edges represented using an Adjacency List?",
                        List.of("A. O(V + E)", "B. O(V * E)", "C. O(V^2)", "D. O(E log V)"),
                        "Option A",
                        "Every vertex is enqueued once and every incident edge is explored once in an adjacency list representation."));
                pool.add(new McqCandidate(
                        "Topological Sorting can only be performed on which category of graphs?",
                        List.of("A. Directed Acyclic Graphs (DAG)", "B. Undirected Graphs with cycles", "C. Bipartite Graphs with cycles", "D. Complete Graphs"),
                        "Option A",
                        "A topological ordering requires that every directed edge u -> v has u preceding v, which is impossible if a directed cycle exists."));
                pool.add(new McqCandidate(
                        "What is the time complexity of Dijkstra's Single-Source Shortest Path algorithm implemented with a Min-Heap / PriorityQueue?",
                        List.of("A. O((V + E) log V)", "B. O(V^2)", "C. O(V * E)", "D. O(E^2)"),
                        "Option A",
                        "Each vertex extraction costs O(log V) and each edge relaxation update costs O(log V), yielding O((V + E) log V)."));
                pool.add(new McqCandidate(
                        "Which algorithm is best suited for finding all-pairs shortest paths in a directed weighted graph without negative cycles?",
                        List.of("A. Floyd-Warshall Algorithm", "B. Prim's Algorithm", "C. Kahn's Algorithm", "D. Kosaraju's Algorithm"),
                        "Option A",
                        "Floyd-Warshall dynamic programming computes all-pairs shortest paths in O(V^3) time using an intermediate vertex k."));
                pool.add(new McqCandidate(
                        "What condition confirms that an undirected graph is Bipartite?",
                        List.of("A. It contains no odd-length cycles", "B. It has no cycles at all", "C. All vertices have even degree", "D. It is a tree"),
                        "Option A",
                        "A graph is 2-colorable (bipartite) if and only if it contains no odd-length cycles."));
                pool.add(new McqCandidate(
                        "In a directed graph, which DFS traversal edge property specifically detects a directed cycle?",
                        List.of("A. Back-edge to an active recursion stack ancestor", "B. Cross-edge between disjoint subtrees", "C. Forward-edge to a descendant", "D. Tree-edge to an unvisited vertex"),
                        "Option A",
                        "A back-edge pointing to an ancestor currently on the active DFS call stack confirms a directed cycle."));
            }
        } else if (t.contains("os") || t.contains("operating system") || t.contains("deadlock") || t.contains("process") || t.contains("scheduling")) {
            if (t.contains("scheduling") || t.contains("process")) {
                pool.add(new McqCandidate(
                        "In Process Scheduling, which CPU scheduling algorithm is mathematically proven to minimize average waiting time for stationary processes?",
                        List.of("A. Shortest Job First (SJF / SRTF)", "B. First-Come, First-Served (FCFS)", "C. Round Robin (RR)", "D. Priority Scheduling"),
                        "Option A",
                        "Shortest Job First (SJF) schedules the process with the shortest remaining burst time first, minimizing average waiting time."));
                pool.add(new McqCandidate(
                        "In Process Scheduling, which preemptive algorithm allocates a fixed time quantum per process to prevent starvation?",
                        List.of("A. Round Robin (RR)", "B. Shortest Job First (SJF)", "C. First-Come, First-Served (FCFS)", "D. Multi-Level Feedback Queue"),
                        "Option A",
                        "Round Robin assigns a fixed cyclic time slice (quantum) to each active process."));
            }
            if (diffLevel == DifficultyLevel.EASY) {
                pool.add(new McqCandidate(
                        "Which CPU scheduling algorithm allocates the processor to the process that arrives first in Process Scheduling?",
                        List.of("A. First-Come, First-Served (FCFS)", "B. Shortest Job First (SJF)", "C. Round Robin (RR)", "D. Priority Scheduling"),
                        "Option A",
                        "FCFS is a non-preemptive queue scheduling discipline servicing processes in strict arrival sequence."));
                pool.add(new McqCandidate(
                        "Which memory management technique divides physical memory into fixed-sized blocks?",
                        List.of("A. Paging (Frames)", "B. Segmentation", "C. Compaction", "D. Dynamic Partitioning"),
                        "Option A",
                        "Paging divides physical memory into fixed-size frames and logical memory into pages of identical size."));
                pool.add(new McqCandidate(
                        "What is the primary role of the Operating System kernel?",
                        List.of("A. Core component managing hardware, memory, and processes", "B. A text editor application", "C. Compiling source code", "D. Formatting web pages"),
                        "Option A",
                        "The kernel is the foundational core of the OS responsible for resource allocation, hardware abstraction, and scheduling."));
            } else if (diffLevel == DifficultyLevel.HARD) {
                pool.add(new McqCandidate(
                        "What is Belady's Anomaly in operating system virtual memory management?",
                        List.of("A. Allocating more page frames results in an increased number of page faults under FIFO", "B. LRU exhibits thrashing on small caches", "C. Address translation latency exceeds RAM access", "D. Page table overflow on 64-bit systems"),
                        "Option A",
                        "Belady's Anomaly is the phenomenon where increasing physical page frames increases page faults under FIFO replacement."));
                pool.add(new McqCandidate(
                        "How does a Translation Lookaside Buffer (TLB) impact Effective Memory Access Time (EMAT) with hit ratio h, TLB time t, and RAM time m?",
                        List.of("A. EMAT = h * (t + m) + (1 - h) * (t + 2m)", "B. EMAT = (t + m) / h", "C. EMAT = h * t + m", "D. EMAT = 2 * (t + m)"),
                        "Option A",
                        "A TLB hit accesses TLB + RAM (t + m); a miss requires accessing the page table in RAM first, then memory (t + 2m)."));
            } else {
                // MEDIUM
                pool.add(new McqCandidate(
                        "What are the four necessary Coffman conditions for a Deadlock to occur in an operating system?",
                        List.of("A. Mutual Exclusion, Hold and Wait, No Preemption, Circular Wait", "B. Race Condition, Starvation, Paging, Context Switch", "C. Isolation, Atomicity, Durability, Consistency", "D. Throughput, Turnaround, Waiting, Response"),
                        "Option A",
                        "All four conditions must hold simultaneously for a system deadlock to arise."));
                pool.add(new McqCandidate(
                        "In Process Scheduling, which CPU scheduling algorithm is mathematically proven to minimize average waiting time for stationary processes?",
                        List.of("A. Shortest Job First (SJF / SRTF)", "B. First-Come, First-Served (FCFS)", "C. Round Robin (RR)", "D. Priority Scheduling"),
                        "Option A",
                        "SJF schedules the shortest remaining burst time first, yielding the minimum average waiting time."));
                pool.add(new McqCandidate(
                        "What is a Race Condition in concurrent multithreaded programming?",
                        List.of("A. Concurrent access to shared state where the outcome depends on execution timing", "B. A thread running out of stack memory", "C. Two processes deadlocked on disk I/O", "D. CPU utilization reaching 100%"),
                        "Option A",
                        "A race condition occurs when multiple threads mutate shared resources without adequate synchronization."));
            }
        } else if (t.contains("dbms") || t.contains("database") || t.contains("sql") || t.contains("normal")) {
            if (t.contains("normal")) {
                pool.add(new McqCandidate(
                        "In relational database Normalization, which normal form requires eliminating transitive functional dependencies (X -> Y and Y -> Z where Z is non-prime)?",
                        List.of("A. Third Normal Form (3NF)", "B. First Normal Form (1NF)", "C. Second Normal Form (2NF)", "D. Boyce-Codd Normal Form (BCNF)"),
                        "Option A",
                        "3NF requires that every non-prime attribute is directly dependent on candidate keys with no transitive dependencies."));
                pool.add(new McqCandidate(
                        "In database Normalization, which normal form eliminates partial dependency on a composite primary key?",
                        List.of("A. Second Normal Form (2NF)", "B. First Normal Form (1NF)", "C. Third Normal Form (3NF)", "D. BCNF"),
                        "Option A",
                        "2NF requires that all non-prime attributes are fully functionally dependent on the entire primary key."));
            }
            if (diffLevel == DifficultyLevel.EASY) {
                pool.add(new McqCandidate(
                        "What do the letters in ACID stand for in relational database transaction management?",
                        List.of("A. Atomicity, Consistency, Isolation, Durability", "B. Accuracy, Control, Integrity, Data", "C. Access, Concurrency, Isolation, Distribution", "D. Allocation, Cache, Index, Disk"),
                        "Option A",
                        "ACID guarantees reliable processing of database transactions."));
                pool.add(new McqCandidate(
                        "In relational databases, what is a Primary Key?",
                        List.of("A. A column or attribute set uniquely identifying each row in a table", "B. An index that allows duplicate values", "C. A foreign key in another table", "D. A column with NULL values"),
                        "Option A",
                        "A primary key uniquely identifies every tuple in a relation and cannot contain NULL values."));
            } else if (diffLevel == DifficultyLevel.HARD) {
                pool.add(new McqCandidate(
                        "Under the Two-Phase Locking (2PL) protocol, what guarantees conflict serializability of concurrent transactions?",
                        List.of("A. No lock may be acquired after any lock has been released (Growing then Shrinking phase)", "B. Locks are held exclusively on all rows", "C. Reads never require shared locks", "D. All transactions execute sequentially"),
                        "Option A",
                        "2PL guarantees that transactions reach a lock point before shrinking, preventing non-serializable interleavings."));
            } else {
                // MEDIUM
                pool.add(new McqCandidate(
                        "Why are B+ Trees preferred over B-Trees for disk-based database indexing?",
                        List.of("A. Leaf nodes store all records and are linked sequentially for fast range scans", "B. They consume zero disk space", "C. Lookups are O(1) instead of logarithmic", "D. They store no duplicate keys"),
                        "Option A",
                        "B+ trees keep internal nodes compact (storing only routing keys) and link leaf nodes for sequential range traversals."));
                pool.add(new McqCandidate(
                        "Which normal form requires eliminating transitive functional dependencies (X -> Y and Y -> Z where Z is non-prime)?",
                        List.of("A. Third Normal Form (3NF)", "B. First Normal Form (1NF)", "C. Second Normal Form (2NF)", "D. Boyce-Codd Normal Form (BCNF)"),
                        "Option A",
                        "3NF requires that every non-prime attribute is directly dependent on candidate keys with no transitive dependencies."));
            }
        } else {
            // General Algorithms / Fallback
            if (diffLevel == DifficultyLevel.EASY) {
                pool.add(new McqCandidate(
                        String.format("What is the time complexity to access an element by index in a contiguous array for %s?", topic),
                        List.of("A. O(1)", "B. O(n)", "C. O(log n)", "D. O(n^2)"),
                        "Option A",
                        "Arrays provide direct pointer arithmetic calculation, yielding O(1) random access."));
                pool.add(new McqCandidate(
                        String.format("Which sorting algorithm has an optimal best-case time complexity of O(n) on an already sorted array in %s?", topic),
                        List.of("A. Insertion Sort / Bubble Sort with early termination flag", "B. Merge Sort", "C. Quick Sort", "D. Selection Sort"),
                        "Option A",
                        "Insertion sort verifies sorted order in a single pass of O(n) comparisons."));
            } else if (diffLevel == DifficultyLevel.HARD) {
                pool.add(new McqCandidate(
                        String.format("What is the theoretical comparison-based lower bound for sorting n elements in the worst case for %s?", topic),
                        List.of("A. Omega(n log n)", "B. Omega(n)", "C. Omega(n^2)", "D. Omega(log n)"),
                        "Option A",
                        "A decision tree with n! leaves requires height h >= log2(n!) = Omega(n log n)."));
            } else {
                pool.add(new McqCandidate(
                        String.format("What is the worst-case time complexity of QuickSort and how is it practically mitigated in %s?", topic),
                        List.of("A. O(n^2); mitigated by randomized pivot selection or median-of-three", "B. O(n log n); guaranteed unconditionally", "C. O(n^3); using dual pivots", "D. O(log n); using extra space"),
                        "Option A",
                        "Degenerate partition splits yield O(n^2); randomized or median-of-three pivots avoid this with high probability."));
                pool.add(new McqCandidate(
                        String.format("What auxiliary space complexity is required by standard Merge Sort on an array of length n in %s?", topic),
                        List.of("A. O(n)", "B. O(1)", "C. O(log n)", "D. O(n log n)"),
                        "Option A",
                        "Merging two sorted subarrays requires allocating a temporary auxiliary buffer of size O(n)."));
            }
        }

        return pool;
    }

    // ==========================================
    // 2. SHORT ANSWER POOLS
    // ==========================================
    public static List<ShortCandidate> getShortPool(String topic, String subject, DifficultyLevel diffLevel) {
        String t = topic != null ? topic.toLowerCase() : "";
        List<ShortCandidate> pool = new ArrayList<>();

        if (t.contains("tree") || t.contains("bst") || t.contains("binary search")) {
            if (diffLevel == DifficultyLevel.EASY) {
                pool.add(new ShortCandidate(
                        "Define a Binary Search Tree (BST) and state the ordering rule for left and right children relative to any node.",
                        "A Binary Search Tree is a hierarchical nodal data structure where:\n1. All nodes in the left subtree have keys strictly less than the node's key.\n2. All nodes in the right subtree have keys strictly greater than the node's key.\n3. Both left and right subtrees must recursively satisfy the BST property.",
                        "Award full marks for stating the strict ordering invariant across left and right subtrees."));
                pool.add(new ShortCandidate(
                        "Explain what an In-order Predecessor and In-order Successor mean in a Binary Search Tree with a simple example.",
                        "1. In-order Predecessor: The node with the largest key smaller than the target node (maximum node in the left subtree).\n2. In-order Successor: The node with the smallest key greater than the target node (minimum node in the right subtree).\nExample: In a BST with root 10, left 5, right 15, the predecessor of 10 is 5, and its successor is 15.",
                        "Check for correct definition of predecessor as max-in-left and successor as min-in-right."));
                pool.add(new ShortCandidate(
                        "Why does an In-order Traversal of a Binary Search Tree produce elements in sorted ascending order?",
                        "In-order traversal visits nodes in the sequence: Left Subtree -> Root -> Right Subtree.\nBecause the BST invariant dictates that Left < Root < Right, recursively visiting all nodes smaller than the root, then the root itself, then all nodes greater than the root guarantees a monotonically increasing output.",
                        "Award marks for identifying the Left-Root-Right sequence aligning with the BST ordering invariant."));
            } else if (diffLevel == DifficultyLevel.HARD) {
                pool.add(new ShortCandidate(
                        "Explain how an AVL or Red-Black Tree maintains self-balancing guarantees. Detail the rotation types used to restore invariants.",
                        "Self-balancing trees enforce balance factors (AVL: |height(L) - height(R)| <= 1; Red-Black: black height invariants and no consecutive red nodes).\nWhen an insertion violates balance:\n1. LL or RR imbalance: Single Left or Right rotation.\n2. LR or RL imbalance: Double rotation (Left-Right or Right-Left rotation).\nRotations run in O(1) time and maintain O(log n) tree height.",
                        "Award marks for balance criteria, rotation types (single and double), and O(log n) height preservation."));
                pool.add(new ShortCandidate(
                        "Explain the Morris In-Order Traversal algorithm and analyze how it achieves O(n) time with strictly O(1) auxiliary space.",
                        "Morris Traversal utilizes threading pointers:\n1. For each current node, if left child exists, find its in-order predecessor.\n2. If predecessor's right pointer is null, establish a temporary thread to current and move left.\n3. If predecessor's right points to current, remove the thread, print current, and move right.\nBecause each edge is traversed at most twice, time complexity is O(n) and auxiliary space is O(1) with no recursion stack.",
                        "Award marks for predecessor temporary link establishment, removal upon return, and O(1) space proof."));
                pool.add(new ShortCandidate(
                        "Discuss why a comparison-based binary search tree cannot achieve faster than Omega(log n) worst-case search complexity.",
                        "A comparison-based search performs binary decisions (<, >, =), which can be modeled as a decision tree.\nFor n keys, the decision tree must have at least n + 1 external leaves. The minimum height of any binary tree with L leaves is ceil(log2(L)). Therefore, the minimum number of comparisons in the worst case is Omega(log n).",
                        "Award marks for decision tree formulation and logarithmic leaf height lower bound proof."));
            } else {
                // MEDIUM
                pool.add(new ShortCandidate(
                        "Explain the fundamental properties of a Binary Search Tree. Contrast In-order traversal vs Pre-order traversal with their primary use cases.",
                        "1. BST Invariant: For every node X, all values in left subtree < X.val, and all values in right subtree > X.val.\n2. In-order Traversal (Left-Root-Right) yields strictly sorted sequence; used for range queries and sorted output.\n3. Pre-order Traversal (Root-Left-Right) is used for tree serialization, cloning, and prefix expression evaluation.",
                        "Full marks for stating BST invariant and contrasting In-order (sorted output) with Pre-order (tree copying/serialization)."));
                pool.add(new ShortCandidate(
                        "Describe the node deletion algorithm in a BST when deleting a node having two children. Explain why the in-order successor is chosen.",
                        "When deleting a node with two children:\n1. Find its In-order Successor (minimum element in its right subtree) or In-order Predecessor.\n2. Copy the successor's value into the target node.\n3. Recursively delete the successor node from the right subtree (which has at most one child).\nThis preserves the binary search property across both subtrees.",
                        "Award marks for identifying successor search in right subtree, value substitution, and single-child recursive deletion."));
                pool.add(new ShortCandidate(
                        "Explain how to validate whether a given arbitrary binary tree is a valid Binary Search Tree. Why is a simple local check (left < root < right) insufficient?",
                        "A local check fails because a descendant deep in the left subtree might exceed the root's value.\nThe correct algorithm enforces bounded intervals (min, max):\n1. Initialize root with (-infinity, +infinity).\n2. Left child must satisfy (min, root.val).\n3. Right child must satisfy (root.val, max).\n4. Recursively verify all nodes in O(n) time and O(h) space.",
                        "Award marks for explaining why local check is insufficient and demonstrating global min/max range propagation."));
                pool.add(new ShortCandidate(
                        "Describe the algorithm to find the Lowest Common Ancestor (LCA) of two nodes p and q in a Binary Search Tree in O(h) time.",
                        "In a BST, starting from root:\n1. If both p.val and q.val are strictly less than root.val, LCA lies in left subtree -> recurse left.\n2. If both p.val and q.val are strictly greater than root.val, LCA lies in right subtree -> recurse right.\n3. If p and q split (one is less, one is greater, or root equals p or q), the current root is the LCA.\nTime complexity is O(h) where h is tree height.",
                        "Award marks for BST split condition identification and O(h) runtime analysis."));
            }
        } else if (t.contains("dynamic") || t.contains("dp")) {
            if (diffLevel == DifficultyLevel.EASY) {
                pool.add(new ShortCandidate(
                        "Explain what Memoization means in Dynamic Programming using a simple example like Fibonacci numbers.",
                        "Memoization is a top-down optimization where recursive function results are cached in a lookup table (e.g., array or hash map) so that each subproblem is calculated only once.\nFor fib(n), storing fib(n-1) and fib(n-2) prevents redundant branch re-evaluations, reducing time complexity from O(2^n) to O(n).",
                        "Award marks for top-down caching definition and linear time reduction explanation."));
                pool.add(new ShortCandidate(
                        "What is the difference between Top-Down (Memoization) and Bottom-Up (Tabulation) approaches in Dynamic Programming?",
                        "1. Top-Down (Memoization): Starts with the original problem, recursively breaks it down, and caches results on return. Uses recursion call stack.\n2. Bottom-Up (Tabulation): Starts with base cases, iteratively fills a table up to the desired target. Eliminates recursion call stack overhead.",
                        "Award marks for clear contrast between recursive cache vs iterative table construction."));
            } else if (diffLevel == DifficultyLevel.HARD) {
                pool.add(new ShortCandidate(
                        "How can state space be optimized in Dynamic Programming from a 2D table of size O(N * W) to a 1D array of size O(W)? Illustrate with 0/1 Knapsack.",
                        "State optimization is possible because state dp[i][w] depends only on the previous row dp[i-1].\nBy iterating capacity 'w' in reverse order (W down to wt[i-1]), we prevent using the updated value of the current item within the same iteration:\nFormula: dp[w] = max(dp[w], val[i-1] + dp[w - wt[i-1]]);\nThis achieves O(W) space complexity.",
                        "Must explain why reverse iteration is mandatory to avoid reusing current item in 0/1 problem."));
                pool.add(new ShortCandidate(
                        "Explain the concept of Bitmask Dynamic Programming and its typical state representation with an example like the Traveling Salesperson Problem (TSP).",
                        "Bitmask DP represents sets of visited elements as binary bits within an integer mask (e.g., bit i is 1 if city i is visited).\nIn TSP, the state is dp[mask][u], representing the minimum cost to visit all cities in 'mask' ending at city u.\nTransitions evaluate all unvisited cities v (where (mask & (1 << v)) == 0), taking O(2^n * n^2) time instead of O(n!).",
                        "Award marks for integer mask subset representation and TSP state transition formulation."));
            } else {
                // MEDIUM
                pool.add(new ShortCandidate(
                        "Explain the concepts of Overlapping Subproblems and Optimal Substructure. Why are both mandatory for Dynamic Programming?",
                        "1. Optimal Substructure: The optimal solution to the overall problem can be constructed from optimal solutions to its smaller subproblems.\n2. Overlapping Subproblems: The same subproblems are encountered repeatedly during recursion.\nWithout overlapping subproblems, divide-and-conquer suffices. Without optimal substructure, caching sub-solutions does not guarantee a globally optimal answer.",
                        "Check for clear differentiation of both core properties and why both are required."));
                pool.add(new ShortCandidate(
                        "Explain the state transition formula and base cases for the Longest Common Subsequence (LCS) problem of strings X and Y.",
                        "Let dp[i][j] be the length of LCS of X[0..i-1] and Y[0..j-1]:\nBase Cases: dp[0][j] = 0, dp[i][0] = 0 (empty prefix string has 0 LCS).\nState Transition:\n- If X[i-1] == Y[j-1]: dp[i][j] = 1 + dp[i-1][j-1]\n- Else: dp[i][j] = max(dp[i-1][j], dp[i][j-1])\nTime complexity is O(m * n) and space is O(m * n) or O(min(m, n)) optimized.",
                        "Award marks for base cases, matching character match recurrence (+1), and mismatch max recurrence."));
                pool.add(new ShortCandidate(
                        "Describe Kadane's algorithm for Maximum Subarray Sum. Explain how it maintains linear O(n) runtime and O(1) auxiliary space.",
                        "Kadane's algorithm tracks two variables:\n1. currentMax = max(nums[i], currentMax + nums[i]): deciding whether to start a new subarray or extend the existing one.\n2. globalMax = max(globalMax, currentMax): tracking the peak subarray sum observed.\nBecause it examines each element once with constant updates, it runs in O(n) time and O(1) auxiliary space.",
                        "Award marks for currentMax vs globalMax logic and linear runtime justification."));
            }
        } else if (t.contains("graph") || t.contains("bfs") || t.contains("dfs")) {
            if (diffLevel == DifficultyLevel.EASY) {
                pool.add(new ShortCandidate(
                        "Distinguish between an Adjacency Matrix and an Adjacency List for representing graphs in terms of memory and performance.",
                        "1. Adjacency Matrix: 2D array of size V x V. Space complexity O(V^2). Best for dense graphs; edge lookup in O(1).\n2. Adjacency List: Array of lists of size V. Space complexity O(V + E). Best for sparse graphs; iterates over neighbors in O(degree(V)).",
                        "Check for clear contrast in memory footprint and appropriate graph density use cases."));
                pool.add(new ShortCandidate(
                        "Explain how Breadth-First Search (BFS) works to find the shortest path in an unweighted graph.",
                        "BFS expands outwards level by level using a FIFO queue. Because all edges have uniform unit weight, the first time a target vertex v is dequeued, the path traversed from source s is guaranteed to contain the minimum possible number of edges.",
                        "Award marks for level-order FIFO queue expansion and shortest edge-count guarantee."));
            } else if (diffLevel == DifficultyLevel.HARD) {
                pool.add(new ShortCandidate(
                        "Why does Dijkstra's algorithm fail on graphs containing negative edge weights? How does the Bellman-Ford algorithm resolve this?",
                        "Dijkstra uses a greedy strategy, assuming that once a node's minimum distance is finalized, no subsequent path can reduce it. Negative edges violate this monotonic non-decreasing invariant.\nBellman-Ford relaxes all E edges (V-1) times, propagating shortest path adjustments regardless of sign and detecting negative cycles on the V-th pass.",
                        "Award marks for explaining Dijkstra's greedy finality violation and Bellman-Ford's (V-1) relaxation passes."));
            } else {
                // MEDIUM
                pool.add(new ShortCandidate(
                        "Explain cycle detection in a Directed Graph using Depth-First Search (DFS). Why is a standard visited array insufficient?",
                        "In directed graphs, an edge to an already-visited node is not necessarily a cycle (it could be a cross-edge).\nCycle detection requires tracking the active recursion call stack:\n- visited[u] = true: node has been explored.\n- inStack[u] = true: node is currently an active ancestor in the DFS path.\nA directed cycle exists if and only if DFS encounters an edge pointing to a node where inStack[v] is true (a back-edge).",
                        "Full marks for identifying cross-edge vs back-edge ambiguity and recursion stack tracking."));
                pool.add(new ShortCandidate(
                        "Describe Kahn's algorithm for Topological Sorting using an in-degree array and a FIFO queue.",
                        "1. Compute in-degree for every vertex V.\n2. Enqueue all vertices with in-degree = 0.\n3. While queue is not empty: dequeue vertex u, append to topological order, and decrement in-degree of all neighbors v.\n4. If neighbor's in-degree becomes 0, enqueue it.\n5. If processed vertex count != V, a directed cycle exists.",
                        "Award marks for in-degree initialization, 0 in-degree queue processing, and cycle detection condition."));
            }
        } else {
            // General Fallback
            pool.add(new ShortCandidate(
                    String.format("Explain the difference between an Array and a Singly Linked List in terms of memory layout and insertion at the beginning for %s.", topic),
                    "1. Array: Contiguous memory allocation. Insertion at beginning requires shifting all n elements (O(n) time).\n2. Linked List: Non-contiguous nodes with pointers. Insertion at beginning merely updates head pointer (O(1) time).",
                    "Award marks for contiguous vs non-contiguous layout and O(n) vs O(1) insertion at head."));
            pool.add(new ShortCandidate(
                    String.format("Discuss the core algorithmic concepts, time/space complexity trade-offs, and critical boundary conditions associated with %s in %s.", topic, subject),
                    String.format("1. Core Concept: %s establishes structured operations with predictable computational bounds.\n2. Complexity: Time complexity optimized from naive brute force to optimal bounds; auxiliary space managed systematically.\n3. Boundary Conditions: Empty inputs, single element edge cases, overflow limits, and invariant verification.", topic),
                    String.format("Ensure answer articulates algorithmic mechanisms, complexity trade-offs, and boundary handling for %s.", topic)));
        }

        return pool;
    }

    // ==========================================
    // 3. CODING / ANALYTICAL QUESTION POOLS
    // ==========================================
    public static List<CodingCandidate> getCodingPool(String topic, String subject, DifficultyLevel diffLevel) {
        String t = topic != null ? topic.toLowerCase() : "";
        List<CodingCandidate> pool = new ArrayList<>();

        if (t.contains("tree") || t.contains("bst") || t.contains("binary search")) {
            if (diffLevel == DifficultyLevel.EASY) {
                pool.add(new CodingCandidate(
                        "Write a function to calculate the Maximum Depth (Height) of a Binary Tree.\n\nInput: root of a binary tree.\nRequirements:\n1. Empty tree returns depth 0.\n2. Time Complexity must be strictly O(n).\n3. Space Complexity must be O(h) where h is tree height.",
                        """
                        // Java Solution - Maximum Depth of Binary Tree (Easy)
                        public class Solution {
                            public int maxDepth(TreeNode root) {
                                if (root == null) return 0;
                                return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
                            }
                        }
                        // Time Complexity: O(n) - visits each node once
                        // Space Complexity: O(h) - recursion call stack height
                        """,
                        "Classic Easy tree recursion: base case returns 0 for null, inductive step adds 1 to the maximum depth of left and right child subtrees."));
                pool.add(new CodingCandidate(
                        "Write a function to search for a target value in a Binary Search Tree and return the sub-tree rooted at that node.\n\nRequirements:\n1. O(h) runtime.\n2. Return null if target is not present.",
                        """
                        // Java Solution - Search in BST (Easy)
                        public TreeNode searchBST(TreeNode root, int val) {
                            if (root == null || root.val == val) return root;
                            if (val < root.val) return searchBST(root.left, val);
                            return searchBST(root.right, val);
                        }
                        // Time: O(h), Space: O(h) recursion or O(1) iterative
                        """,
                        "Standard BST search navigating left when target < root, and right when target > root."));
                pool.add(new CodingCandidate(
                        "Write a function to Invert (Mirror) a Binary Tree in-place.\n\nRequirements:\n1. Swap left and right children recursively.\n2. Time: O(n), Space: O(h).",
                        """
                        // Java Solution - Invert Binary Tree (Easy)
                        public TreeNode invertTree(TreeNode root) {
                            if (root == null) return null;
                            TreeNode temp = root.left;
                            root.left = invertTree(root.right);
                            root.right = invertTree(temp);
                            return root;
                        }
                        """,
                        "Post-order or pre-order swap of child pointers across all subtrees."));
            } else if (diffLevel == DifficultyLevel.HARD) {
                pool.add(new CodingCandidate(
                        "Write a function to find the Maximum Path Sum in a Binary Tree where the path may start and end at any node.\n\nRequirements:\n1. Handle negative node values.\n2. Time Complexity must be strictly O(n).\n3. Auxiliary Space must be O(h) recursion stack.",
                        """
                        // Java Solution - Binary Tree Maximum Path Sum (Hard)
                        public class Solution {
                            private int maxSum = Integer.MIN_VALUE;
                            public int maxPathSum(TreeNode root) {
                                maxGain(root);
                                return maxSum;
                            }
                            private int maxGain(TreeNode node) {
                                if (node == null) return 0;
                                int leftGain = Math.max(maxGain(node.left), 0);
                                int rightGain = Math.max(maxGain(node.right), 0);
                                int priceNewPath = node.val + leftGain + rightGain;
                                maxSum = Math.max(maxSum, priceNewPath);
                                return node.val + Math.max(leftGain, rightGain);
                            }
                        }
                        """,
                        "Post-order traversal computing max single-branch gain while updating global diameter path sum at every node."));
                pool.add(new CodingCandidate(
                        "Given the root of a BST where two nodes were swapped by mistake, write a function to recover the original BST in O(1) auxiliary space without altering structural topology.",
                        """
                        // Java Solution - Recover BST (Hard / Morris)
                        public class Solution {
                            private TreeNode first = null, second = null, prev = null;
                            public void recoverTree(TreeNode root) {
                                inorder(root);
                                int temp = first.val;
                                first.val = second.val;
                                second.val = temp;
                            }
                            private void inorder(TreeNode root) {
                                if (root == null) return;
                                inorder(root.left);
                                if (prev != null && root.val < prev.val) {
                                    if (first == null) first = prev;
                                    second = root;
                                }
                                prev = root;
                                inorder(root.right);
                            }
                        }
                        """,
                        "In-order traversal detecting the two inverted adjacent or distant nodes, followed by value swap."));
            } else {
                // MEDIUM
                pool.add(new CodingCandidate(
                        "Write a complete, well-documented function to validate whether a given Binary Tree is a valid Binary Search Tree (BST).\n\nRequirements:\n1. Check node values satisfy strict BST range (min, max).\n2. Time Complexity must be strictly O(n).\n3. Auxiliary Space must be O(h) where h is tree height.\n4. Handle integer boundary edge cases.",
                        """
                        // Java Solution - Validate BST (Medium)
                        public class Solution {
                            public boolean isValidBST(TreeNode root) {
                                return validate(root, Long.MIN_VALUE, Long.MAX_VALUE);
                            }

                            private boolean validate(TreeNode node, long min, long max) {
                                if (node == null) return true;
                                if (node.val <= min || node.val >= max) return false;
                                return validate(node.left, min, node.val) && validate(node.right, node.val, max);
                            }
                        }
                        // Time Complexity: O(n) - visits each node once
                        // Space Complexity: O(h) - recursion call stack
                        """,
                        "Model code checks upper and lower bounds using long to avoid integer overflow, achieving O(n) time and O(h) space."));
                pool.add(new CodingCandidate(
                        "Write an algorithm to find the Lowest Common Ancestor (LCA) of two given nodes p and q in a Binary Search Tree.\n\nRequirements:\n1. Time Complexity: O(h).\n2. Space Complexity: O(1) iterative or O(h) recursive.",
                        """
                        // Java Solution - LCA in BST (Medium)
                        public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
                            TreeNode curr = root;
                            while (curr != null) {
                                if (p.val < curr.val && q.val < curr.val) curr = curr.left;
                                else if (p.val > curr.val && q.val > curr.val) curr = curr.right;
                                else return curr;
                            }
                            return null;
                        }
                        """,
                        "Iterative BST split identification: when p and q diverge across curr, curr is the lowest common ancestor."));
                pool.add(new CodingCandidate(
                        "Write a function to delete a node with a given key from a Binary Search Tree.\n\nRequirements:\n1. Handle 0, 1, and 2 children scenarios.\n2. Preserves BST invariant.\n3. Time Complexity: O(h).",
                        """
                        // Java Solution - Delete Node in BST (Medium)
                        public TreeNode deleteNode(TreeNode root, int key) {
                            if (root == null) return null;
                            if (key < root.val) root.left = deleteNode(root.left, key);
                            else if (key > root.val) root.right = deleteNode(root.right, key);
                            else {
                                if (root.left == null) return root.right;
                                if (root.right == null) return root.left;
                                TreeNode successor = root.right;
                                while (successor.left != null) successor = successor.left;
                                root.val = successor.val;
                                root.right = deleteNode(root.right, successor.val);
                            }
                            return root;
                        }
                        """,
                        "Standard BST deletion: replacing node with its in-order successor and recursively pruning successor."));
            }
        } else if (t.contains("dynamic") || t.contains("dp")) {
            if (diffLevel == DifficultyLevel.EASY) {
                pool.add(new CodingCandidate(
                        "Write a function to compute the n-th Fibonacci number or Climbing Stairs in O(n) time and O(1) auxiliary space.\n\nInput: integer n >= 0.\nRequirements:\n1. Base cases: F(0) = 0, F(1) = 1.\n2. Iterative computation avoiding O(n) memory.",
                        """
                        // Java Solution - Fibonacci Number (Easy)
                        public class Solution {
                            public int fib(int n) {
                                if (n <= 1) return n;
                                int prev2 = 0, prev1 = 1;
                                for (int i = 2; i <= n; i++) {
                                    int curr = prev1 + prev2;
                                    prev2 = prev1;
                                    prev1 = curr;
                                }
                                return prev1;
                            }
                        }
                        // Time Complexity: O(n)
                        // Space Complexity: O(1)
                        """,
                        "Optimal iterative formulation maintaining two state variables, achieving O(n) time and O(1) auxiliary space."));
            } else if (diffLevel == DifficultyLevel.HARD) {
                pool.add(new CodingCandidate(
                        "Implement an optimal space-optimized algorithm to solve the 0/1 Knapsack Problem with 1D array.\n\nInput: weights[] = {2, 3, 4, 5}, values[] = {3, 4, 5, 6}, Capacity W = 5.\n\nRequirements:\n1. Space optimized to O(W) using a 1D array.\n2. State the time complexity O(N * W).",
                        """
                        // Java 1D Space-Optimized Knapsack (Hard)
                        public int knapSack(int W, int[] wt, int[] val, int n) {
                            int[] dp = new int[W + 1];
                            for (int i = 0; i < n; i++) {
                                for (int w = W; w >= wt[i]; w--) {
                                    dp[w] = Math.max(dp[w], val[i] + dp[w - wt[i]]);
                                }
                            }
                            return dp[W];
                        }
                        """,
                        "Reverse iteration from W down to wt[i] prevents multiple item reuse in 1D array state space."));
            } else {
                // MEDIUM
                pool.add(new CodingCandidate(
                        "Implement a dynamic programming algorithm to find the Longest Common Subsequence (LCS) of two strings text1 and text2.\n\nRequirements:\n1. Time Complexity: O(m * n).\n2. Return the length of the LCS.",
                        """
                        // Java Solution - Longest Common Subsequence (Medium)
                        public int longestCommonSubsequence(String text1, String text2) {
                            int m = text1.length(), n = text2.length();
                            int[][] dp = new int[m + 1][n + 1];
                            for (int i = 1; i <= m; i++) {
                                for (int j = 1; j <= n; j++) {
                                    if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                                        dp[i][j] = 1 + dp[i - 1][j - 1];
                                    } else {
                                        dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                                    }
                                }
                            }
                            return dp[m][n];
                        }
                        """,
                        "Standard 2D table DP comparing characters and maximizing mismatched transitions."));
            }
        } else if (t.contains("graph") || t.contains("bfs") || t.contains("dfs")) {
            if (diffLevel == DifficultyLevel.EASY) {
                pool.add(new CodingCandidate(
                        "Write a function to perform Breadth-First Search (BFS) traversal of a graph starting from node 0.\n\nInput: V vertices, Adjacency List adj.\nRequirements:\n1. Use a Queue and boolean visited array.\n2. Time Complexity O(V + E).\n3. Return traversal order list.",
                        """
                        // Java Solution - BFS Traversal (Easy)
                        public List<Integer> bfsOfGraph(int V, List<List<Integer>> adj) {
                            List<Integer> order = new ArrayList<>();
                            boolean[] visited = new boolean[V];
                            Queue<Integer> queue = new LinkedList<>();
                            queue.offer(0);
                            visited[0] = true;
                            while (!queue.isEmpty()) {
                                int node = queue.poll();
                                order.add(node);
                                for (int neighbor : adj.get(node)) {
                                    if (!visited[neighbor]) {
                                        visited[neighbor] = true;
                                        queue.offer(neighbor);
                                    }
                                }
                            }
                            return order;
                        }
                        """,
                        "Standard FIFO queue BFS traversal ensuring every vertex and incident edge is explored once in O(V + E) time."));
            } else {
                // MEDIUM / HARD
                pool.add(new CodingCandidate(
                        "Write a function to detect whether a directed graph contains a cycle using Depth First Search (DFS).\n\nInput: V vertices and Adjacency List.\nRequirements:\n1. Track visited nodes and recursion stack nodes.\n2. Time Complexity must be O(V + E).\n3. Space Complexity must be O(V).",
                        """
                        // Java Cycle Detection in Directed Graph (Medium)
                        public boolean isCyclic(int V, List<List<Integer>> adj) {
                            boolean[] visited = new boolean[V];
                            boolean[] recStack = new boolean[V];
                            for (int i = 0; i < V; i++) {
                                if (!visited[i] && dfsCycle(i, adj, visited, recStack)) {
                                    return true;
                                }
                            }
                            return false;
                        }

                        private boolean dfsCycle(int node, List<List<Integer>> adj, boolean[] visited, boolean[] recStack) {
                            visited[node] = true;
                            recStack[node] = true;
                            for (int neighbor : adj.get(node)) {
                                if (!visited[neighbor] && dfsCycle(neighbor, adj, visited, recStack)) return true;
                                else if (recStack[neighbor]) return true;
                            }
                            recStack[node] = false;
                            return false;
                        }
                        """,
                        "Back-edge detection via recursion stack array ensures correct identification of directed cycles in O(V + E) time."));
            }
        } else {
            // General Fallback
            pool.add(new CodingCandidate(
                    String.format("Write a function to Reverse an Array in-place for %s.\n\nInput: int[] arr\nRequirements:\n1. In-place modification.\n2. Time Complexity: O(n).\n3. Auxiliary Space: O(1).", topic),
                    """
                    // Java Solution - Reverse Array (Easy)
                    public void reverseArray(int[] arr) {
                        if (arr == null) return;
                        int left = 0, right = arr.length - 1;
                        while (left < right) {
                            int temp = arr[left];
                            arr[left] = arr[right];
                            arr[right] = temp;
                            left++;
                            right--;
                        }
                    }
                    // Time Complexity: O(n)
                    // Space Complexity: O(1)
                    """,
                    "Two-pointer in-place swap converging towards array midpoint."));
        }

        return pool;
    }
}
