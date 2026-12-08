package hospital;

import hospital.structures.FifoQueue;
import hospital.structures.IdTree;
import hospital.structures.MinHeap;
import hospital.structures.UndoStack;
import hospital.structures.VisitList;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

import static hospital.Checks.equal;
import static hospital.Checks.throwsType;

final class StructureTests {
    private StructureTests() {
    }

    static void run() {
        visitList();
        stack();
        queue();
        heap();
        tree();
    }

    private static void visitList() {
        VisitList<String> list = new VisitList<>();
        equal(0, list.size());
        equal(false, list.iterator().hasNext());
        throwsType(NoSuchElementException.class, () -> list.iterator().next());
        throwsType(IndexOutOfBoundsException.class, () -> list.get(0));
        list.append("register");
        equal("register", list.get(0));
        list.append("route");
        list.append("discharge");
        equal(3, list.size());
        equal("route", list.get(1));
        equal("discharge", list.get(2));
        List<String> visited = new ArrayList<>();
        Iterator<String> iterator = list.iterator();
        iterator.forEachRemaining(visited::add);
        equal(List.of("register", "route", "discharge"), visited);
        throwsType(NoSuchElementException.class, iterator::next);
        throwsType(IndexOutOfBoundsException.class, () -> list.get(-1));
        throwsType(IndexOutOfBoundsException.class, () -> list.get(3));
        throwsType(NullPointerException.class, () -> list.append(null));
        equal(3, list.size());
    }

    private static void stack() {
        UndoStack<Integer> stack = new UndoStack<>();
        equal(true, stack.isEmpty());
        throwsType(NoSuchElementException.class, stack::pop);
        throwsType(NoSuchElementException.class, stack::peek);
        throwsType(NullPointerException.class, () -> stack.push(null));
        stack.push(10);
        stack.push(20);
        equal(2, stack.size());
        equal(20, stack.peek());
        equal(20, stack.pop());
        equal(10, stack.pop());
        equal(true, stack.isEmpty());
        stack.push(30);
        equal(30, stack.pop());
        equal(0, stack.size());
    }

    private static void queue() {
        FifoQueue<String> queue = new FifoQueue<>();
        equal(true, queue.isEmpty());
        throwsType(NoSuchElementException.class, queue::poll);
        throwsType(NoSuchElementException.class, queue::peek);
        throwsType(NullPointerException.class, () -> queue.offer(null));
        queue.offer("first");
        queue.offer("second");
        equal(2, queue.size());
        equal("first", queue.peek());
        equal("first", queue.poll());
        queue.offer("third");
        equal("second", queue.poll());
        equal("third", queue.poll());
        equal(0, queue.size());
        queue.offer("after drain");
        equal("after drain", queue.poll());
        equal(true, queue.isEmpty());
    }

    private static void heap() {
        MinHeap<Integer> heap = new MinHeap<>(Comparator.naturalOrder());
        equal(true, heap.isEmpty());
        throwsType(NoSuchElementException.class, heap::poll);
        throwsType(NoSuchElementException.class, heap::peek);
        throwsType(NullPointerException.class, () -> heap.offer(null));
        throwsType(NullPointerException.class, () -> new MinHeap<Integer>(null));
        heap.offer(7);
        equal(7, heap.peek());
        equal(7, heap.poll());
        equal(0, heap.size());

        Random values = new Random(492L);
        List<Integer> expected = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            int value = values.nextInt(41) - 20;
            expected.add(value);
            heap.offer(value);
        }
        equal(expected.size(), heap.size());
        expected.sort(Comparator.naturalOrder());
        for (int value : expected) {
            equal(value, heap.poll());
        }
        equal(true, heap.isEmpty());
        MinHeap<Integer> reversed = new MinHeap<>(Comparator.reverseOrder());
        reversed.offer(1);
        reversed.offer(2);
        equal(2, reversed.poll());
        equal(1, reversed.poll());
    }

    private static void tree() {
        IdTree<String> tree = new IdTree<>();
        equal(null, tree.find(40));
        equal(List.of(), tree.valuesInOrder());
        equal(true, tree.insert(40, "forty"));
        equal(true, tree.insert(20, "twenty"));
        equal(true, tree.insert(60, "sixty"));
        equal(true, tree.insert(30, "thirty"));
        equal(false, tree.insert(40, "duplicate root"));
        equal(false, tree.insert(30, "duplicate child"));
        equal(4, tree.size());
        equal("forty", tree.find(40));
        equal("thirty", tree.find(30));
        equal(null, tree.find(90));
        equal(List.of("twenty", "thirty", "forty", "sixty"), tree.valuesInOrder());
        throwsType(NullPointerException.class, () -> tree.insert(10, null));
        equal(4, tree.size());

        IdTree<Integer> skewed = new IdTree<>();
        for (int i = 0; i < 1500; i++) {
            skewed.insert(i, i);
        }
        equal(1499, skewed.find(1499));
        equal(1499, skewed.valuesInOrder().get(1499));
    }
}
