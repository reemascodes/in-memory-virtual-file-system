public abstract class Node {
    protected String name;
    protected Directory parent;

    //constructor
    public Node(String name){
        this.name = name;
        parent = null;
    }


    //to get name
    public String getName(){
        return name;
    }

    //to get the parent directory
    public Directory getParent(){
        return parent;
    }

    //to set the parent directory
    public void setParent(Directory p){
        parent = p;
    }

    //these methods will be implemented in the concrete classes File and Directory
    public abstract int getSize();

    public abstract boolean isDirectory();
}
