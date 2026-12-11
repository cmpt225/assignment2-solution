# Group Project: CourseReg — Reference Solution

> **Confidential: for instructors and markers only.** Do not distribute to students before the deadline.

The same code is in the `solution/` folder, ready to compile with the given files. It passes all 43 automated tests (75 / 75) and all 31 sample checks, its demo output matches `data/demo_expected.txt` line for line, and it compiles with Java 8 or later. Only the five files that students write are shown here; the given files are identical in `starter/` and `solution/`.

## Summary

| Method | Idea | Time |
|:--|:--|:--:|
| `AVLTree.size` / `isEmpty` / `height` | The `size` field / `size == 0` / the root's stored height (−1 when empty) | O(1) |
| `AVLTree.get` / `containsKey` | Walk one path down from the root, going left or right by `compareTo` | O(log n) |
| `AVLTree.put` (private helper) | Usual recursive BST insert (`size++` only for a new leaf; same key: replace the value), then `rebalance` each node on the way back up | O(log n) |
| `AVLTree.rebalance` | `updateHeight`; balance factor > 1: rotate the left child left first if its balance is < 0, then rotate right; < −1: the mirror image | O(1) |
| `AVLTree.rotateRight` / `rotateLeft` | Move three links, update the old root's height and then the new root's, return the new root | O(1) |
| `AVLTree.minKey` / `maxKey` | Throw if empty; walk all the way left / right | O(log n) |
| `AVLTree.inOrder` / `preOrder` | Left, node, right / node, left, right | O(n) |
| `AVLTree.range` | Like in-order, but go left only if `low < node.key` and right only if `node.key < high` | O(log n + m) |
| `MinHeap.add` | Reject `null`, grow if full, put the item at `heap[size]`, `size++`, sift it up | O(log n) amortized |
| `MinHeap.peek` | Throw if empty, return `heap[0]` | O(1) |
| `MinHeap.removeMin` | Throw if empty; save `heap[0]`, move the last item to the root, clear its slot, `size--`, sift down | O(log n) |
| `MinHeap.toSortedList` | Copy every item into a second heap, then `removeMin` from it until it is empty | O(n log n) |
| `MinHeap.siftUp` / `siftDown` | Swap with the parent while smaller / swap with the smaller child while that child is smaller | O(log n) |
| `MinHeap.grow` | New array twice as long, copy the items | O(n), rarely |
| `HashTable.indexFor` | `(key.hashCode() & 0x7fffffff) % buckets.length` | O(1) |
| `HashTable.get` / `containsKey` | Search the key's chain with `equals` | O(1) average |
| `HashTable.put` | Reject `null`; replace the value if the key is in its chain, otherwise add a node at the front, `size++`, and resize if `size > 0.75 * capacity` | O(1) average |
| `HashTable.remove` | Find the node and its predecessor in the chain; unlink it (the bucket itself if it is first), `size--` | O(1) average |
| `HashTable.values` | Every node of every chain | O(n + capacity) |
| `HashTable.resize` | Twice as many buckets; relink every node at its new `indexFor` | O(n) |
| `WaitlistEntry.compareTo` | More credits first (`Integer.compare` reversed), then the smaller request number | O(1) |
| `Registrar.addStudent` / `addCourse` | Check the number and for a duplicate (IAE), then `put` | O(1) / O(log c) |
| `Registrar.findStudent` / `findCourse` / counts | `students.get` / `catalog.get` / `size()` | O(1) / O(log c) |
| `Registrar.enroll` | Look up both (IAE); already enrolled or waitlisted (ISE); a free seat → `enrolled`, else the heap and the `waitlisted` table | O(log c + log w) |
| `Registrar.drop` | Look up both (IAE); remove from `enrolled` (ISE if absent); if anyone waits, `removeMin`, remove from `waitlisted`, add to `enrolled` | O(log c + log w) |
| `Registrar.listCourses` | `catalog.valuesInOrder()` / `catalog.valuesInRange(from, to)` | O(c) / O(log c + m) |
| `Registrar.roster` / `waitlist` | The course's `enrolled.values()` / `waitlist.toSortedList()` | O(e + capacity) / O(w log w) |

In the table, c is the number of courses, w the number of students on the course's waitlist, e the number enrolled and m the number of results.

## Part 1: `AVLTree.java`

```java
/*
 * Group members (name, student number):
 *   Reference solution
 */

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Part 1: an ordered map stored in an AVL tree.
 *
 * An AVL tree is a binary search tree that stays balanced: at every node, the
 * heights of the left and right subtrees differ by at most 1. Its height is
 * therefore O(log n), so put, get and containsKey run in O(log n) time, even
 * when the keys arrive in sorted order.
 *
 * Every node stores the height of its own subtree (a leaf has height 0, and an
 * empty subtree counts as -1). After put adds a node, each node on the path
 * back up to the root updates its height and, if it has become unbalanced, is
 * fixed with one or two rotations.
 *
 * Keys must not be null; you may assume values are never null.
 */
public class AVLTree<K extends Comparable<K>, V> {

    private AVLNode<K, V> root;   // the root node (null when the tree is empty)
    private int size;             // number of keys in the tree

    /** Creates an empty tree. */
    public AVLTree() {
        root = null;
        size = 0;
    }

    /** Returns the number of keys in the tree. O(1). */
    public int size() {
        return size;
    }

    /** Returns true if the tree has no keys. O(1). */
    public boolean isEmpty() {
        return size == 0;
    }

    /** Returns the height of the tree: -1 if it is empty, 0 if it has one node. O(1). */
    public int height() {
        return height(root);
    }

    /** Returns the value stored with key, or null if key is not in the tree. O(log n). */
    public V get(K key) {
        AVLNode<K, V> node = find(key);
        return (node == null) ? null : node.value;
    }

    /** Returns true if key is in the tree. O(log n). */
    public boolean containsKey(K key) {
        return find(key) != null;
    }

    /**
     * Adds key with the given value, or replaces the value if key is already
     * in the tree. Rebalances the tree as needed. O(log n).
     *
     * @throws IllegalArgumentException if key is null
     */
    public void put(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("key must not be null");
        }
        root = put(root, key, value);
    }

    /**
     * Returns the smallest key in the tree. O(log n).
     *
     * @throws NoSuchElementException if the tree is empty
     */
    public K minKey() {
        if (root == null) {
            throw new NoSuchElementException("minKey() on an empty tree");
        }
        AVLNode<K, V> node = root;
        while (node.left != null) {
            node = node.left;            // the smallest key is as far left as we can go
        }
        return node.key;
    }

    /**
     * Returns the largest key in the tree. O(log n).
     *
     * @throws NoSuchElementException if the tree is empty
     */
    public K maxKey() {
        if (root == null) {
            throw new NoSuchElementException("maxKey() on an empty tree");
        }
        AVLNode<K, V> node = root;
        while (node.right != null) {
            node = node.right;           // the largest key is as far right as we can go
        }
        return node.key;
    }

    /** Returns every value, in increasing order of their keys (an in-order traversal). O(n). */
    public List<V> valuesInOrder() {
        List<V> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    /** Returns every key in pre-order: each node before its left subtree, then its right subtree. O(n). */
    public List<K> keysPreOrder() {
        List<K> result = new ArrayList<>();
        preOrder(root, result);
        return result;
    }

    /**
     * Returns the values of all keys k with low <= k <= high, in increasing
     * order of their keys. Returns an empty list if low > high. Visits only the
     * subtrees that can contain such keys: O(log n + m) for m results.
     */
    public List<V> valuesInRange(K low, K high) {
        List<V> result = new ArrayList<>();
        range(root, low, high, result);
        return result;
    }

    // ============================ Private helpers ============================

    /** Returns the node that holds key, or null if there is none. */
    private AVLNode<K, V> find(K key) {
        AVLNode<K, V> node = root;
        while (node != null) {
            int cmp = key.compareTo(node.key);
            if (cmp < 0) {
                node = node.left;
            } else if (cmp > 0) {
                node = node.right;
            } else {
                return node;
            }
        }
        return null;
    }

    /**
     * Adds key and value to the subtree rooted at node (or replaces the value
     * if key is already there) and returns the root of the subtree afterwards,
     * which is a different node if a rotation happened. Adds 1 to size only
     * when a new node is created.
     */
    private AVLNode<K, V> put(AVLNode<K, V> node, K key, V value) {
        if (node == null) {
            size++;
            return new AVLNode<>(key, value);      // the new leaf
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = put(node.left, key, value);
        } else if (cmp > 0) {
            node.right = put(node.right, key, value);
        } else {
            node.value = value;                    // key already present: no new node, nothing to rebalance
            return node;
        }
        return rebalance(node);
    }

    /**
     * Updates node's height and, if node is unbalanced (balance factor 2 or -2),
     * fixes it with one or two rotations. Returns the new root of this subtree.
     */
    private AVLNode<K, V> rebalance(AVLNode<K, V> node) {
        updateHeight(node);
        int balance = balanceFactor(node);
        if (balance > 1) {                             // left side too tall
            if (balanceFactor(node.left) < 0) {        // Left-Right case: turn it into Left-Left first
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);                  // Left-Left case
        }
        if (balance < -1) {                            // right side too tall
            if (balanceFactor(node.right) > 0) {       // Right-Left case: turn it into Right-Right first
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);                   // Right-Right case
        }
        return node;                                   // already balanced
    }

    /**
     * Rotates right around node and returns the new root of this subtree:
     *
     *          node               child
     *         /    \             /     \
     *      child    C    ==>    A      node
     *      /   \                       /   \
     *     A     B                     B     C
     *
     * Updates the heights of node and child (node first: it is now lower down).
     */
    private AVLNode<K, V> rotateRight(AVLNode<K, V> node) {
        AVLNode<K, V> child = node.left;
        node.left = child.right;     // B moves across to node
        child.right = node;
        updateHeight(node);          // node is now lower down, so update it first
        updateHeight(child);
        return child;
    }

    /**
     * Rotates left around node and returns the new root of this subtree:
     *
     *       node                    child
     *      /    \                  /     \
     *     A    child     ==>    node      C
     *          /   \            /   \
     *         B     C          A     B
     *
     * Updates the heights of node and child (node first: it is now lower down).
     */
    private AVLNode<K, V> rotateLeft(AVLNode<K, V> node) {
        AVLNode<K, V> child = node.right;
        node.right = child.left;     // B moves across to node
        child.left = node;
        updateHeight(node);          // node is now lower down, so update it first
        updateHeight(child);
        return child;
    }

    /** Adds the values of the subtree rooted at node to result, in key order. */
    private void inOrder(AVLNode<K, V> node, List<V> result) {
        if (node == null) {
            return;
        }
        inOrder(node.left, result);
        result.add(node.value);
        inOrder(node.right, result);
    }

    /** Adds the keys of the subtree rooted at node to result, in pre-order. */
    private void preOrder(AVLNode<K, V> node, List<K> result) {
        if (node == null) {
            return;
        }
        result.add(node.key);
        preOrder(node.left, result);
        preOrder(node.right, result);
    }

    /**
     * Adds to result, in key order, the values in node's subtree whose keys are
     * in [low, high]. Skips the left subtree when node.key <= low, and the right
     * subtree when node.key >= high, because no key in range can be there.
     */
    private void range(AVLNode<K, V> node, K low, K high, List<V> result) {
        if (node == null) {
            return;
        }
        int cmpLow = low.compareTo(node.key);     // < 0 means low < node.key
        int cmpHigh = high.compareTo(node.key);   // > 0 means high > node.key
        if (cmpLow < 0) {
            range(node.left, low, high, result);  // the left subtree may still hold keys >= low
        }
        if (cmpLow <= 0 && cmpHigh >= 0) {
            result.add(node.value);               // low <= node.key <= high
        }
        if (cmpHigh > 0) {
            range(node.right, low, high, result); // the right subtree may still hold keys <= high
        }
    }

    // ===================== Given helpers: do not change =====================

    /** Returns the height of the subtree rooted at node: -1 for an empty subtree. */
    private int height(AVLNode<K, V> node) {
        return (node == null) ? -1 : node.height;
    }

    /** Recomputes node.height from the heights of its children, which must already be correct. */
    private void updateHeight(AVLNode<K, V> node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    /** Returns height(left) - height(right): positive when the left side is taller. */
    private int balanceFactor(AVLNode<K, V> node) {
        return height(node.left) - height(node.right);
    }

    /**
     * Returns a drawing of the tree turned on its side, for debugging and for
     * the app's "tree" command. The root is at the left edge; each node's right
     * subtree is drawn above it and its left subtree below it.
     */
    public String toTreeString() {
        if (root == null) {
            return "(empty tree)\n";
        }
        StringBuilder sb = new StringBuilder();
        draw(root, 0, sb);
        return sb.toString();
    }

    private void draw(AVLNode<K, V> node, int depth, StringBuilder sb) {
        if (node == null) {
            return;
        }
        draw(node.right, depth + 1, sb);
        for (int i = 0; i < depth; i++) {
            sb.append("      ");
        }
        sb.append(node.key).append('\n');
        draw(node.left, depth + 1, sb);
    }
}
```

## Part 2: `MinHeap.java`

```java
/*
 * Group members (name, student number):
 *   Reference solution
 */

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Part 2: a priority queue stored in a binary min-heap.
 *
 * The heap is a complete binary tree kept in an array, level by level. The
 * root is heap[0], and the node at index i has its children at 2i + 1 and
 * 2i + 2 and its parent at (i - 1) / 2. Every node is <= its children
 * (compared with compareTo), so the smallest item is always at the root.
 *
 *              1                 index:  0   1   2   3   4   5
 *            /   \               heap:  [1] [3] [2] [7] [4] [9]
 *           3     2
 *          / \   /
 *         7   4 9
 *
 * The array doubles in size whenever it is full.
 */
public class MinHeap<T extends Comparable<T>> {

    private static final int INITIAL_CAPACITY = 8;

    private T[] heap;   // heap[0 .. size-1] hold the items; heap[0] is the smallest
    private int size;   // number of items in the heap

    /** Creates an empty heap. */
    @SuppressWarnings("unchecked")
    public MinHeap() {
        heap = (T[]) new Comparable<?>[INITIAL_CAPACITY];
        size = 0;
    }

    /** Returns the number of items in the heap. O(1). */
    public int size() {
        return size;
    }

    /** Returns true if the heap has no items. O(1). */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Adds item to the heap. O(log n), plus O(n) on the rare calls that grow the array.
     *
     * @throws IllegalArgumentException if item is null
     */
    public void add(T item) {
        if (item == null) {
            throw new IllegalArgumentException("item must not be null");
        }
        if (size == heap.length) {
            grow();
        }
        heap[size] = item;          // the first free slot keeps the tree complete
        size++;
        siftUp(size - 1);
    }

    /**
     * Returns the smallest item without removing it. O(1).
     *
     * @throws NoSuchElementException if the heap is empty
     */
    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("peek() on an empty heap");
        }
        return heap[0];
    }

    /**
     * Removes and returns the smallest item. O(log n).
     *
     * @throws NoSuchElementException if the heap is empty
     */
    public T removeMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("removeMin() on an empty heap");
        }
        T smallest = heap[0];
        size--;
        heap[0] = heap[size];       // move the last item to the root...
        heap[size] = null;          // ...and clear its old slot
        if (size > 0) {
            siftDown(0);            // ...then let it sink to its place
        }
        return smallest;
    }

    /**
     * Returns all items in increasing order, without changing this heap.
     * Copies the items into a second heap and removes them one by one. O(n log n).
     */
    public List<T> toSortedList() {
        MinHeap<T> copy = new MinHeap<>();
        for (int i = 0; i < size; i++) {
            copy.add(heap[i]);
        }
        List<T> result = new ArrayList<>();
        while (!copy.isEmpty()) {
            result.add(copy.removeMin());
        }
        return result;
    }

    // ============================ Private helpers ============================

    /** Moves the item at index up, swapping it with its parent while it is smaller than the parent. */
    private void siftUp(int index) {
        while (index > 0 && heap[index].compareTo(heap[parent(index)]) < 0) {
            swap(index, parent(index));
            index = parent(index);
        }
    }

    /** Moves the item at index down, swapping it with its smaller child while that child is smaller. */
    private void siftDown(int index) {
        while (left(index) < size) {                 // while the node has at least one child
            int child = left(index);
            if (right(index) < size && heap[right(index)].compareTo(heap[child]) < 0) {
                child = right(index);                // the right child is the smaller one
            }
            if (heap[index].compareTo(heap[child]) <= 0) {
                return;                              // in order: the item has found its place
            }
            swap(index, child);
            index = child;
        }
    }

    /** Replaces the array with one twice as long that holds the same items. */
    @SuppressWarnings("unchecked")
    private void grow() {
        T[] bigger = (T[]) new Comparable<?>[heap.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = heap[i];
        }
        heap = bigger;
    }

    // ===================== Given helpers: do not change =====================

    private static int parent(int index) {
        return (index - 1) / 2;
    }

    private static int left(int index) {
        return 2 * index + 1;
    }

    private static int right(int index) {
        return 2 * index + 2;
    }

    private void swap(int i, int j) {
        T temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }
}
```

## Part 3: `HashTable.java`

```java
/*
 * Group members (name, student number):
 *   Reference solution
 */

import java.util.ArrayList;
import java.util.List;

/**
 * Part 3: a map stored in a hash table with separate chaining.
 *
 * The table is an array of buckets. Each bucket holds a singly linked list
 * ("chain") of the HashNodes whose keys hash to that bucket:
 *
 *     buckets[0]  -> null
 *     buckets[1]  -> ["ann" | 7] -> ["kim" | 2] -> null     two keys collide here
 *     buckets[2]  -> ["bo" | 4] -> null
 *     ...
 *
 * A key's bucket is (key.hashCode() & 0x7fffffff) % buckets.length. When the
 * load factor (size / capacity) goes above 0.75, the table doubles its number
 * of buckets and moves every node to its bucket in the new array.
 *
 * Keys are compared with equals. Keys must not be null; you may assume values
 * are never null.
 */
public class HashTable<K, V> {

    private static final int INITIAL_CAPACITY = 16;
    private static final double MAX_LOAD_FACTOR = 0.75;

    private HashNode<K, V>[] buckets;   // buckets[i] is the first node of chain i (null if empty)
    private int size;                   // number of keys in the table

    /** Creates an empty table with 16 buckets. */
    @SuppressWarnings("unchecked")
    public HashTable() {
        buckets = (HashNode<K, V>[]) new HashNode<?, ?>[INITIAL_CAPACITY];
        size = 0;
    }

    /** Returns the number of keys in the table. O(1). */
    public int size() {
        return size;
    }

    /** Returns true if the table has no keys. O(1). */
    public boolean isEmpty() {
        return size == 0;
    }

    /** Returns the value stored with key, or null if key is not in the table. O(1) on average. */
    public V get(K key) {
        for (HashNode<K, V> node = buckets[indexFor(key)]; node != null; node = node.next) {
            if (node.key.equals(key)) {
                return node.value;
            }
        }
        return null;
    }

    /** Returns true if key is in the table. O(1) on average. */
    public boolean containsKey(K key) {
        for (HashNode<K, V> node = buckets[indexFor(key)]; node != null; node = node.next) {
            if (node.key.equals(key)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds key with the given value, or replaces the value if key is already
     * in the table. After adding a new key, doubles the number of buckets if
     * size > 0.75 * capacity. O(1) on average.
     *
     * @throws IllegalArgumentException if key is null
     */
    public void put(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("key must not be null");
        }
        int index = indexFor(key);
        for (HashNode<K, V> node = buckets[index]; node != null; node = node.next) {
            if (node.key.equals(key)) {
                node.value = value;                       // existing key: replace the value
                return;
            }
        }
        buckets[index] = new HashNode<>(key, value, buckets[index]);   // new key: add at the front of the chain
        size++;
        if (size > MAX_LOAD_FACTOR * buckets.length) {
            resize();
        }
    }

    /** Removes key and returns its value, or returns null if key is not in the table. O(1) on average. */
    public V remove(K key) {
        int index = indexFor(key);
        HashNode<K, V> previous = null;
        for (HashNode<K, V> node = buckets[index]; node != null; node = node.next) {
            if (node.key.equals(key)) {
                if (previous == null) {
                    buckets[index] = node.next;           // it was the first node of the chain
                } else {
                    previous.next = node.next;            // unlink it from the middle or the end
                }
                size--;
                return node.value;
            }
            previous = node;
        }
        return null;
    }

    /** Returns every value in the table, in no particular order. O(n + capacity). */
    public List<V> values() {
        List<V> result = new ArrayList<>();
        for (HashNode<K, V> first : buckets) {
            for (HashNode<K, V> node = first; node != null; node = node.next) {
                result.add(node.value);
            }
        }
        return result;
    }

    // ============================ Private helpers ============================

    /**
     * Returns the bucket for key: a number from 0 to buckets.length - 1.
     * hashCode() can be negative, so the & 0x7fffffff clears the sign bit first.
     */
    private int indexFor(K key) {
        return (key.hashCode() & 0x7fffffff) % buckets.length;
    }

    /** Doubles the number of buckets and moves every node to its bucket in the new array. */
    @SuppressWarnings("unchecked")
    private void resize() {
        HashNode<K, V>[] old = buckets;
        buckets = (HashNode<K, V>[]) new HashNode<?, ?>[old.length * 2];
        for (HashNode<K, V> first : old) {
            HashNode<K, V> node = first;
            while (node != null) {
                HashNode<K, V> next = node.next;    // remember the rest of the old chain
                int index = indexFor(node.key);     // the bucket in the NEW array
                node.next = buckets[index];
                buckets[index] = node;
                node = next;
            }
        }
    }

    // ===================== Given methods: do not change =====================

    /** Returns the number of buckets. */
    public int capacity() {
        return buckets.length;
    }

    /** Returns size / capacity: the average length of a chain. */
    public double loadFactor() {
        return (double) size / buckets.length;
    }
}
```

## Part 4: `WaitlistEntry.java`

```java
/*
 * Group members (name, student number):
 *   Reference solution
 */

/**
 * Part 4: one student waiting for a seat in one course.
 *
 * The waitlist is a MinHeap, and a MinHeap removes the SMALLEST item first,
 * so compareTo must make the entry with the HIGHEST priority the smallest:
 *
 *   1. the student with more credits comes first;
 *   2. if both students have the same credits, the earlier request
 *      (the smaller request number) comes first.
 */
public class WaitlistEntry implements Comparable<WaitlistEntry> {

    private final Student student;
    private final int requestNumber;   // 1 for the first waitlist request, 2 for the next, and so on

    public WaitlistEntry(Student student, int requestNumber) {
        this.student = student;
        this.requestNumber = requestNumber;
    }

    public Student getStudent() {
        return student;
    }

    public int getRequestNumber() {
        return requestNumber;
    }

    /**
     * Returns a negative number if this entry comes before other on the waitlist,
     * a positive number if it comes after, and 0 if neither comes first.
     */
    @Override
    public int compareTo(WaitlistEntry other) {
        if (student.getCredits() != other.student.getCredits()) {
            return Integer.compare(other.student.getCredits(), student.getCredits());   // more credits first
        }
        return Integer.compare(requestNumber, other.requestNumber);                      // then the earlier request
    }

    /** For example "301000003 Sofia Rossi (90 credits, request 2)". */
    @Override
    public String toString() {
        return student + " (" + student.getCredits() + " credits, request " + requestNumber + ")";
    }
}
```

## Part 4: `Registrar.java`

```java
/*
 * Group members (name, student number):
 *   Reference solution
 */

import java.util.List;

/**
 * Part 4: the registrar's office. It keeps every student and every course,
 * and handles enrolling, dropping and the waitlists.
 *
 *   students   every student, by student id      HashTable: exact lookups in O(1)
 *   catalog    every course, by course code      AVLTree: lookups in O(log n),
 *                                                plus listings in code order
 *
 * Each Course keeps its own enrolled table, waitlist heap and waitlisted table.
 * When a method throws an exception, it must not change anything.
 */
public class Registrar {

    private final HashTable<String, Student> students = new HashTable<>();
    private final AVLTree<String, Course> catalog = new AVLTree<>();
    private int nextRequestNumber = 1;   // the request number for the next student put on a waitlist

    /**
     * Registers a new student.
     *
     * @throws IllegalArgumentException if credits < 0 or a student with this id already exists
     */
    public void addStudent(String id, String name, int credits) {
        if (credits < 0) {
            throw new IllegalArgumentException("credits must not be negative, but was " + credits);
        }
        if (students.containsKey(id)) {
            throw new IllegalArgumentException("a student with id " + id + " already exists");
        }
        students.put(id, new Student(id, name, credits));
    }

    /**
     * Adds a new course to the catalog.
     *
     * @throws IllegalArgumentException if capacity < 1 or a course with this code already exists
     */
    public void addCourse(String code, String title, int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1, but was " + capacity);
        }
        if (catalog.containsKey(code)) {
            throw new IllegalArgumentException("course " + code + " already exists");
        }
        catalog.put(code, new Course(code, title, capacity));
    }

    /** Returns the student with this id, or null if there is none. */
    public Student findStudent(String id) {
        return students.get(id);
    }

    /** Returns the course with this code, or null if there is none. */
    public Course findCourse(String code) {
        return catalog.get(code);
    }

    /** Returns the number of registered students. */
    public int studentCount() {
        return students.size();
    }

    /** Returns the number of courses in the catalog. */
    public int courseCount() {
        return catalog.size();
    }

    /**
     * Enrolls the student in the course if it has a free seat (returns true);
     * otherwise puts the student on the course's waitlist (returns false).
     * A student put on the waitlist gets the next request number (1, 2, 3, ...)
     * and goes into both the course's waitlist heap and its waitlisted table.
     *
     * @throws IllegalArgumentException if there is no such student or no such course
     * @throws IllegalStateException if the student is already enrolled in the course or already on its waitlist
     */
    public boolean enroll(String studentId, String courseCode) {
        Student student = requireStudent(studentId);
        Course course = requireCourse(courseCode);
        if (course.getEnrolled().containsKey(studentId)) {
            throw new IllegalStateException(studentId + " is already enrolled in " + courseCode);
        }
        if (course.getWaitlisted().containsKey(studentId)) {
            throw new IllegalStateException(studentId + " is already on the waitlist for " + courseCode);
        }
        if (!course.isFull()) {
            course.getEnrolled().put(studentId, student);
            return true;
        }
        course.getWaitlist().add(new WaitlistEntry(student, nextRequestNumber));
        nextRequestNumber++;
        course.getWaitlisted().put(studentId, student);   // keep the table in step with the heap
        return false;
    }

    /**
     * Removes the student from the course. If the waitlist is not empty, the
     * waitlisted student with the highest priority takes the free seat (leaving
     * both the waitlist heap and the waitlisted table) and is returned;
     * otherwise returns null.
     *
     * @throws IllegalArgumentException if there is no such student or no such course
     * @throws IllegalStateException if the student is not enrolled in the course
     *         (a student who is only on the waitlist cannot drop it)
     */
    public Student drop(String studentId, String courseCode) {
        requireStudent(studentId);
        Course course = requireCourse(courseCode);
        if (course.getEnrolled().remove(studentId) == null) {
            throw new IllegalStateException(studentId + " is not enrolled in " + courseCode);
        }
        if (course.getWaitlist().isEmpty()) {
            return null;                                  // the seat simply stays free
        }
        Student next = course.getWaitlist().removeMin().getStudent();
        course.getWaitlisted().remove(next.getId());
        course.getEnrolled().put(next.getId(), next);
        return next;
    }

    /** Returns every course, in order of course code. */
    public List<Course> listCourses() {
        return catalog.valuesInOrder();
    }

    /** Returns the courses with fromCode <= code <= toCode, in order of course code. */
    public List<Course> listCourses(String fromCode, String toCode) {
        return catalog.valuesInRange(fromCode, toCode);
    }

    /**
     * Returns the students enrolled in the course, in no particular order.
     *
     * @throws IllegalArgumentException if there is no such course
     */
    public List<Student> roster(String courseCode) {
        return requireCourse(courseCode).getEnrolled().values();
    }

    /**
     * Returns the course's waitlist in priority order (the next student to get
     * a seat first), without changing it.
     *
     * @throws IllegalArgumentException if there is no such course
     */
    public List<WaitlistEntry> waitlist(String courseCode) {
        return requireCourse(courseCode).getWaitlist().toSortedList();
    }

    // ============================ Private helpers ============================

    /** Returns the student with this id, or throws IllegalArgumentException if there is none. */
    private Student requireStudent(String id) {
        Student student = students.get(id);
        if (student == null) {
            throw new IllegalArgumentException("no student with id " + id);
        }
        return student;
    }

    /** Returns the course with this code, or throws IllegalArgumentException if there is none. */
    private Course requireCourse(String code) {
        Course course = catalog.get(code);
        if (course == null) {
            throw new IllegalArgumentException("no course " + code);
        }
        return course;
    }

    // ===================== Given methods: do not change =====================

    /** Describes the sizes and shapes of the data structures, for the app's "stats" command. */
    public String stats() {
        String text = "Students: " + students.size() + ", in a hash table with " + students.capacity()
                + " buckets (load factor " + students.loadFactor() + ")\n";
        int n = catalog.size();
        if (n == 0) {
            return text + "Courses:  0\n";
        }
        int shortest = 31 - Integer.numberOfLeadingZeros(n);   // floor(log2 n): the height of the shortest tree with n nodes
        return text + "Courses:  " + n + ", in an AVL tree of height " + catalog.height()
                + " (" + catalog.minKey() + " to " + catalog.maxKey() + ")\n"
                + "          The shortest possible tree with " + n + " nodes has height " + shortest
                + "; a plain BST could have height " + (n - 1) + ".\n";
    }

    /** Returns a drawing of the catalog's AVL tree, for the app's "tree" command. */
    public String catalogTree() {
        return catalog.toTreeString();
    }
}
```
