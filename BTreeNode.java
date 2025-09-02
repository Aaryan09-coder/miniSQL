import java.util.ArrayList;
import java.util.List;

public class BTreeNode<K extends Comparable<K>, V>{
    // List that stores all the KEY
    List<K> keys = new ArrayList<>();

    // List of lists of values
    // many students can have same marks, if we take marks as the K
    List<List<V>> values = new ArrayList<>();

    // List of child nodes
    List<BTreeNode<K,V>> children = new ArrayList<>();

    // flag for node is leaf or not
    boolean leaf = true;
}
