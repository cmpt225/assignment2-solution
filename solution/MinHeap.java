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
