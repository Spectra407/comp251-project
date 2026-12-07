import java.util.*;

/****************************
*
* COMP251 template file
*
* Final Project, DisjointSet
*
*****************************/

// A naive disjoint set (union-find).
public class DisjointSet<T> {
    private final HashMap<T, T> parent = new HashMap<>();

    // Creates a new set containing only x.
    public void makeSet(T x) {
        parent.put(x, x);
    }

    public T find(T x) {
        // TODO: path compression.
        T current = x;
        while (!parent.get(current).equals(current)) {
            current = parent.get(current);
        }
        return current;
    }
    
    public boolean union(T a, T b) {
        // TODO: modified union method.
        T rootA = find(a);
        T rootB = find(b);
        if (rootA.equals(rootB)) {
            return false;
        }
        parent.put(rootA, rootB);
        return true;
    }
}
