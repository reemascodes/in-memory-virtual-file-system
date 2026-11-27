import java.util.HashMap;

public class Directory extends Node{
    private HashMap<String, Node> children;

    //constructor
    public Directory(String name){
        super(name);
        children = new HashMap<>();
    }

    //to get directory size from children (files and subdirectories) sizes
    @Override
    public int getSize(){
        int dirSize = 0;
        for (Node n: children.values())
            dirSize += n.getSize();

        return dirSize;
    }

    //to check if hashTable contains key
    public boolean contains(String name){
        return children.containsKey(name);
    }

    //to add a child (node) from hashTable
    public void addChild(Node n){
        children.put(n.getName(),n);
        n.setParent(this);
    }

    //to remove a child (node) from hashTable
    public String removeChild(String name){
        children.remove(name);
        return name;
    }

    //to get a child (node) from hashTable
    public Node getChild(String name){
        return children.get(name);
    }

    //to get array containing children nodes
    public Node[] getChildren() {
        Node[] arr = new Node[children.size()];

        int i = 0;
        //go through children values and store them in the array
        for (Node n : children.values()) {
            arr[i] = n;
            i++;
        }

        return arr;
    }

    //to confirm that it is a directory
    @Override
    public boolean isDirectory() {
        return true;
    }

    //to check if the directory is empty (no children)
    public boolean isEmpty(){
        return children.isEmpty();
    }
}
