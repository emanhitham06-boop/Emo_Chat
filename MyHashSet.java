import java.util.Iterator;

public class MyHashSet<E> implements MySet<E> {
    private MyHashMap<E, Object> map;
    private static final Object PRESENT = new Object();

    public MyHashSet() {
        map = new MyHashMap<>();
    }

    @Override
    public boolean add(E element) {
        if (contains(element)) return false;
        map.put(element, PRESENT);
        return true;
    }

    @Override
    public boolean contains(E element) {
        return map.containsKey(element);
    }

    @Override
    public boolean remove(E element) {
        if (!contains(element)) return false;
        map.remove(element);
        return true;
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public Iterator<E> iterator() {
        return map.keys().iterator();
    }
}