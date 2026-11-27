public class File extends Node{
    protected int size;

    //to store file content
    protected String content;

    //Constructor
    public File(String name, int size){
        super(name);
        this.size = size;
        content = "";
    }

    //to get file size;
    @Override
    public int getSize(){
        return size;
    }

    //to get content of the file
    public String getContent(){
        return content;
    }

    //to write in file (as content)
    public void write(String text){
        content = text;
        size = text.length();
    }

    //to get the content of the file
    public void setSize(int size){
        this.size = size;
    }

    //file is not a directory
    @Override
    public boolean isDirectory() {
        return false;
    }
}
