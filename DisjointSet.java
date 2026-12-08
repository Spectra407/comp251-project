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
    private final HashMap<T, Integer> size = new HashMap<>();

    // Creates a new set containing only x.
    public void makeSet(T x) {
        parent.put(x, x);
        size.put(x, 1);
    }

    public T find(T x) {
        // DONE: path compression.
        T current = x;
        if (parent.get(current).equals(current)){
            return current;
        }
        else{
            parent.put(current, find(parent.get(current)));
            return parent.get(current);
        }
    }
    
    public boolean union(T a, T b) {
        // DONE: modified union method.
        T rootA = find(a);
        T rootB = find(b);
        if (rootA.equals(rootB)) {
            return false;
        }
        int sizeA = size.get(rootA);
        int sizeB = size.get(rootB);
        if (sizeA > sizeB){
            parent.put(rootB, rootA);
            size.put(rootA, sizeA + sizeB);
        }
        else{
            parent.put(rootA, rootB);
            size.put(rootB, sizeA + sizeB);
        }
        return true;
    }
}
