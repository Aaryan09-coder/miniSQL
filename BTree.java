import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BTree<K extends Comparable<K>, V>{

    // degree of the BTree
    private int degree;

    // BTreeNode type root
    private BTreeNode<K,V> root;

    public BTree(int degree){
        this.degree = degree;
        root = new BTreeNode<>();
    }

    // index of keys matches the index of values.0
    public void insert(K key, V value){
        BTreeNode<K,V> r = root;

        // check if root is full
        // if degree = 2; then max val = 3;
        if(r.keys.size() == 2 * degree - 1){
            BTreeNode<K,V> s = new BTreeNode<>();
            s.leaf = false;
            s.children.add(r);
            splitChild(s, 0, r);
            root = s;
            insertNonFull(s, key, value);
        }else{
            insertNonFull(r, key, value);
        }
    }

    private void insertNonFull(BTreeNode<K,V> node, K key, V value){
        int idx = node.keys.size() - 1;
        if(node.leaf){
            int pos = Collections.binarySearch(node.keys, key);
            if(pos >= 0){
                node.values.get(pos).add(value);
                return;
            }

            int insertPos = -pos - 1;
            node.keys.add(insertPos, key);
            List<V> list = new ArrayList<>();
            list.add(value);
            node.values.add(insertPos, list);
        }else{
            while(idx >= 0 && key.compareTo(node.keys.get(idx)) < 0){
                idx--;
            }
            idx++;
            if(node.children.get(idx).keys.size() == 2*degree-1){
                splitChild(node, idx, node.children.get(idx));
                if(key.compareTo(node.keys.get(idx)) > 0){
                    idx++;
                }
            }
            insertNonFull(node.children.get(idx), key, value);
        }
    }

    public void splitChild(BTreeNode<K, V> parent, int idx, BTreeNode<K, V> newNode){
        BTreeNode<K,V> tempNode = new BTreeNode<>();
        tempNode.leaf = newNode.leaf;

        // Move degree-1 keys/values to newNode
        for(int j=0; j<degree-1; j++){
            tempNode.keys.add(newNode.keys.remove(degree));
            tempNode.values.add(newNode.values.remove(degree));
        }

        // Move children if not leaf
        if(!newNode.leaf){
            for(int j=0; j<degree; j++){
                tempNode.children.add(newNode.children.remove(degree));
            }
        }

        // Insert into parent
        parent.children.add(idx+1, tempNode);
        parent.keys.add(idx, newNode.keys.remove(degree-1));
        parent.values.add(idx, newNode.values.remove(degree-1));
    }

    public List<V> search(K key){
        return search(root, key);
    }

    public List<V> search(BTreeNode<K, V> node, K key){
        int i = 0;
        while(i < node.keys.size() && key.compareTo(node.keys.get(i)) > 0){
            i++;
        }
        if(i < node.keys.size() && key.compareTo(node.keys.get(i)) == 0){
            return node.values.get(i);
        }

        if(node.leaf) return new ArrayList<>();

        return search(node.children.get(i), key);
    }

    public List<V> rangeSearch(K low, K high) {
        List<V> out = new ArrayList<>();
        rangeSearch(root, low, high, out);
        return out;
    }

    private void rangeSearch(BTreeNode<K, V> node, K low, K high, List<V> out){
        int i = 0;

        // skip keys < low
        while(i < node.keys.size() && node.keys.get(i).compareTo(low) < 0) i++;

        // process keys in [low, high] - FIXED: now includes high value
        while(i < node.keys.size() && node.keys.get(i).compareTo(high) <= 0){
            if(!node.leaf){
                rangeSearch(node.children.get(i), low, high, out);
            }
            out.addAll(node.values.get(i));
            i++;
        }

        // descend into the last child if needed
        if(!node.leaf && i < node.children.size()){
            rangeSearch(node.children.get(i), low, high, out);
        }
    }
}
