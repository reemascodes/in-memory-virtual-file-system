import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

public class FileSystem {
    protected Directory root;
    protected Directory current;

    //constructor
    public FileSystem(){
        root = new Directory("/");
        current = root;
    }

    //prompt that shows the current working directory
    public String prompt(){
        return currentPath()+"$";
    }

    //to get the current path of user
    private String currentPath(){
        if (current == root)
            return root.getName();

        //create a stack and push directories names as we go upward (through parents)
        //stack is used to reverse order (so that when we pop, we get the order starting from parents to children)
        Stack<String> path = new Stack<>();
        //start by current directory
        Directory temp = current;

        //while temp directory is not null and did not reach the root,
        //push to stack and continue moving upward through parents
        while (temp != null && temp!= root){
            path.push(temp.getName());
            temp = temp.getParent();
        }

        //start by "/" as this is the root directory
        String result = "/";
        //then add the rest by getting the current path directories names from the stack
        while (!path.isEmpty()) {
            result += path.pop();
            //if did not reach the end of stack (which is the current directory)
            //add "/" to separate directories on the path
            if (!path.isEmpty())
                result += "/";
        }
        return result;
    }

    //method that maps user input to the corresponding command (does the execution)
    public void execute(String line){
        //to store command and input
        String cmd;
        String input;

        //find index of first ' ' to acknowledge the command
        int separator = line.indexOf(' ');
        //in case there is no ' ' (command has no input)
        if (separator == -1){
            cmd = line;
            input = "";
        }
        else{
            //first characters before the ' ' is the command
            cmd = line.substring(0,separator);
            //the rest of the string is the input
            input = line.substring(separator + 1);
        }

        //call corresponding commands
        if (cmd.equals("mkdir")) {
            mkdir(input);
        } else if (cmd.equals("touch")) {
            touch(input);
        } else if (cmd.equals("echo")) {
            echo(input);
        } else if (cmd.equals("ls")) {
            ls(input);
        } else if (cmd.equals("cd")) {
            cd(input);
        } else if (cmd.equals("pwd")) {
            pwd(input);
        } else if (cmd.equals("rm")) {
            rm(input);
        } else if (cmd.equals("tree")) {
            tree(input);
        }else if (cmd.equals("grep")) {
            grep(input);
        }  else if (cmd.equals("du")) {
            du(input);
        } else {
            System.out.println("Error: No such command.");
        }
    }

    //helper method to divide the string
    private String[] stringDivider(String input){
        String[] parts;
        //if input is empty, return an empty array
        if (input.length() == 0) {
            parts = new String[0];
            return parts;
        }
        //split input by ' '
        parts = input.split(" ");
        //creating ArrayList to add valid parts
        ArrayList<String> list = new ArrayList<>();
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].length() > 0) {
                list.add(parts[i].strip());
            }
        }
        //convert from String ArrayList to String Array
        return list.toArray(new String[list.size()]);
    }

    //mkdir command
    private void mkdir(String input){
        //in case input is empty
        if (input.length() == 0) {
            System.out.println("Error: mkdir requires a name.");
            return;
        }

        String[] parts = stringDivider(input);
        //a boolean that confirms whether mkdir has to create any parent
        //directories that don't already exist or not
        boolean createParents = false;
        //iterator through parts[] array
        int index = 0;

        //checking that parts array is not empty and if first substring (parts[0]) is "-p"
        if (parts.length > 0 && parts[0].equals("-p")) {
            //then mkdir has to create parent
            createParents = true;
            //first element in the array is accessed, iterator shifted to next index
            index = 1;
            //in case one input was given that only corresponds to "-p"
            if (parts.length == 1) {
                System.out.println("Error: mkdir -p requires a name.");
                return;
            }
        }

        //go through all input parts (names)
        for (int i = index; i < parts.length; i++) {
            String name = parts[i];
            //if part (name) has "/",then it represents a path
            //we will use helper method to handle it
            if (name.indexOf('/') != -1) {
                mkdirHelper(name, createParents);
            }
            else {   //otherwise, it is a simple directory creation
                if (current.contains(name)) {   //if current directory has a node with the given name, error
                    System.out.println("Error: '" + name + "' already exists.");
                }
                else {  //otherwise, create new directory and add as a child to the current directory
                    current.addChild(new Directory(name));
                }
            }
        }

    }

    //helper method to handle path cases
    private void mkdirHelper(String path, boolean createParents){
        Directory temp;

        //checking where is path starting from and adjusting it accordingly if needed
        //also assigning value of temp accordingly
        if (path.substring(0,1).equals("/")) {
            temp = root;
            path = path.substring(1);
        } else {
            temp = current;
        }

        //splitting path by "/" into parts
        String[] parts = path.split("/");

        //to indicate if last part is reached
        boolean isLast = false;
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];

            //checking if last part is reached
            if (i == parts.length - 1)
                isLast = true;

            Node child = temp.getChild(part);  //to get child node with name stored in the part
            //if child exists, check if it's a directory to update temp value (move to child), otherwise error
            if (child != null) {
                if (!child.isDirectory()) {
                    System.out.println("Error: '" + part + "' is not a directory.");
                    return;
                }
                temp = (Directory) child; //cast to Directory as child is confirmed to be a directory and temp's type is Directory
            }
            else { //in case child doesn't exist

                //if without creating any parent directories (no "-p" was provided) and is not last part, error
                if (!createParents && !isLast) {
                    System.out.println("Error: Path segment '" + part + "' not found.");
                    return;
                }
                //otherwise
                //create directory and add as child to temp directory
                Directory newDir = new Directory(part);
                temp.addChild(newDir);
                temp = newDir; //update temp directory to the new directory created
            }
        }

    }

    //touch command
    private void touch(String input){
        //in case input is empty
        if (input.length() == 0) {
            System.out.println("Error: touch requires input.");
            return;
        }

        String[] parts = stringDivider(input);
        //touch must have two inputs
        if (parts.length != 2) {
            System.out.println("Error: touch requires <name> <size>.");
            return;
        }

        //first input is the name
        String name = parts[0];
        int size;

        //checking if second input (representing size) is an integer
        try {
            size = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            System.out.println("Error: size must be an integer.");
            return;
        }

        //if current directory has a node with the given name, get it and check, if it is a Directory then error
        //otherwise (it's a file) then set the size of the file with the given name
        if (current.contains(name)) {
            Node n = current.getChild(name);
            if (n.isDirectory()) {
                System.out.println("Error: '" + name + "' is a directory.");
            } else {
                //we need to cast as setSize method is in the File class only
                ((File) n).setSize(size);
            }
        }
        else { //in case the current directory does not have a node with the given name, create a new file
            current.addChild(new File(name, size));
        }
    }

    //echo command
    private void echo(String input){
        //in case input is empty
        if (input.length() == 0) {
            System.out.println("Error: echo requires input.");
            return;
        }

        //getting index for " " in input to get the text
        int q1 = input.indexOf('"');
        int q2 = input.indexOf('"', q1 + 1);

        //if any of the quotes doesn't exist, error
        if (q1 == -1 || q2 == -1) {
            System.out.println("Error: echo requires quoted text.");
            return;
        }

        //text is between the two quotes
        String text = input.substring(q1 + 1, q2);

        //getting index of the greater than symbol ">",
        //starting searching after the second quote in case the text in between quotes uses it
        int gt = input.indexOf('>', q2);
        //in case ">" does not exist
        if (gt == -1) {
            System.out.println("Error: echo requires '> filename'.");
            return;
        }

        String fileName = input.substring(gt + 1).strip();
        //if fileName was not entered
        if (fileName.length() == 0) {
            System.out.println("Error: echo requires filename.");
            return;
        }

        //if current directory has a node with the given name, get it and check, if it is a Directory then error
        //otherwise (it's a file) then write the text inside it
        if (current.contains(fileName)) {
            Node n = current.getChild(fileName);
            if (n.isDirectory()) {
                System.out.println("Error: '" + fileName + "' is a directory.");
                return;
            }
            //not a directory, write text into file
            ((File) n).write(text); //we need to cast as write method is in the File class only
        } else {     //in case the current directory does not have a node with the given name, create a new file
            File f = new File(fileName, text.length());  //text.length() represents the size
            f.write(text);   //write text into file
            current.addChild(f);    //add file as a child to the current directory
        }
    }

    //ls command
    private void ls(String input){
        //if input is not empty, error
        if (input.length() != 0) {
            System.out.println("Error: ls does not take input.");
            return;
        }

        //two ArrayLists to store child directories and files of the current directory
        ArrayList<String> dirs = new ArrayList<>();
        ArrayList<String> files = new ArrayList<>();

        //array holding current directory children values
        Node[] children = current.getChildren();

        //go through current directory children
        for (int i = 0; i < children.length; i++) {
            Node n = children[i];
            if (n.isDirectory()) {
                //add directory names to directory ArrayList, followed by "/"
                dirs.add(n.getName() + "/");
            } else {
                //add file names to files ArrayList, with the files sizes
                files.add(n.getName() + " (" + n.getSize() + "B)");
            }
        }

        //sort both lists
        Collections.sort(dirs);
        Collections.sort(files);

        //print results
        for (int i = 0; i < dirs.size(); i++) {
            System.out.print(dirs.get(i) + " ");
        }
        for (int i = 0; i < files.size(); i++) {
            System.out.print(files.get(i) + " ");
        }
        System.out.println();
    }

    //cd command
    private void cd(String input){
        //removes cd part
        String path = input;
        // makes sure that there is an input
        if(path.isEmpty()) {
            System.out.println("cd: requires input.");
            return;
        }
        Directory pointer;
        // case 1 : start from root
        if (path.charAt(0) == '/') {
            pointer = root;
            path = path.substring(1);
        }
        // case 2 starts from current
        else {
            pointer = current;
        }
        // process the path
        if(!path.isEmpty()) {
            String[] parts = path.split("/");
            for (int i = 0; i < parts.length; i++) {
                String part = parts[i];
                // skip empty parts or current directory dot " . "
                if(part.equals("") || part.equals(".")) {
                    continue; //skip
                }
                // handle parent directory
                if (part.equals("..")) {
                    if(pointer.getParent() != null) {
                        pointer = pointer.getParent();
                    }
                    continue;
                }
                // traverse
                Node child = pointer.getChild(part);
                // child doesn't exist
                if (child == null) {
                    System.out.println("Error: '" + part + "' does not exist.");
                    return;
                }
                // child is a file
                if (!child.isDirectory()) {
                    System.out.println("Error: '" + part + "' is not a directory.");
                    return;
                }
                // move the pointer
                pointer = (Directory) child;
            }
        }
        // updates current
        current = pointer;
    }

    //pwd command
    private void pwd(String input){
        Directory pointer = current;
        Stack<String> stack = new Stack<>();

        // climb up to parents and push each name
        while (pointer != null) {
            String part = pointer.getName();
            if(pointer.getParent() == null) {
                break;
            }
            stack.push(part);
            pointer = pointer.getParent();
        }
        //root
        System.out.print("/");
        //print in order
        while (!stack.isEmpty()) {
            System.out.print(stack.pop());
            if (!stack.isEmpty()) {
                System.out.print("/");
            }
        }
        System.out.println();
    }

    //rm command (which incudes rm -r)
    private void rm(String input) {
        input = input.trim();
        if(input.isEmpty()) {
            System.out.println("rm: missing arguments.");
            return;
        }
        String[] parts = input.split("\\s+");
        boolean rec = false;
        String target;
        // check for recursive -r
        if(parts[0].equals("-r")) {
            if(parts.length < 2) {
                System.out.println("rm: missing argument.");
                return;
            }
            rec = true;
            target = parts[1];
        }
        //rm name
        else {
            target = parts[0];
        }
        // locate the target node
        Node node = current.getChild(target);
        if (node == null) {
            System.out.println("Error: '" + target + "' does not exist.");
            return;
        }
        // Directory case
        if (node.isDirectory()) {
            Directory dir = (Directory) node;
            // fails if directory is not empty
            if (!rec) {
                if (!dir.isEmpty()) {
                    System.out.println("Error: Cannot remove directory " + target + " It is not empty.");
                    return;
                }
                current.removeChild(target);
                return;
            }
            //rec delete
            recursiveDelete(dir);
            current.removeChild(target);
            return;
        }
        // File case
        current.removeChild(target);


    }
    private void recursiveDelete(Directory d) {
        List<Node> children = new ArrayList<>();
        for (Node c : d.getChildren()) {
            children.add(c);
        }
        for (Node ch : children) {
            if(ch.isDirectory()) {
                recursiveDelete((Directory) ch);
            }
            d.removeChild(ch.getName());
        }

    }



    //tree command
    private void tree(String input){
        // no input is required for the tree command
        if(input.length() != 0) {
            System.out.println("tree: requires input.");
            return;
        }
        System.out.println(".");
        Node[] children = current.getChildren();
        // iterate over children to print 
        for (int i = 0; i < children.length; i++) {
            boolean last = (i == children.length - 1);
            printTree(children[i], "", last);
        }
    }
    private void printTree(Node node,String pre,boolean last){
        String connector;
        // choose connector 
        if (last) {
            connector = "└── ";
        } else {
            connector = "├── ";
        }
        System.out.print(pre + connector + node.getName());
        if (node.isDirectory()) {
            System.out.println("/");
            String prefix;
            // extend prefix 
            if (last) {
                prefix = pre + "    ";  // add spaces for the last item
            } else {
                prefix = pre + "│   ";  // add vertical line for non last items
            }
            Directory dir = (Directory) node;
            Node[] children = dir.getChildren();
            for (int i = 0; i < children.length; i++) {
                boolean lastchild = (i == children.length - 1);
                printTree(children[i], prefix, lastchild);
            }
            
        }else{
            // prints file size if its a file
            System.out.println(" (" + node.getSize() + "B)");
            }
    }

    //grep command
    private void grep(String input) {
        // handling quotes 
        int first = input.indexOf('"');
        int last = input.lastIndexOf('"');

        if(first == -1 || last == -1 || first == last) {
            System.out.println("grep: requires input.");
            return;
        }
        String pattern = input.substring(first + 1, last);
        String filename = input.substring(last + 1).trim();
        if(filename.isEmpty()) {
            System.out.println("grep: missing filename.");
            return;
        }
        Node node = current.getChild(filename);
        if (node == null) {
            System.out.println("Error: '" + filename + "' does not exist.");
            return;
        }
        if(node.isDirectory()) {
            System.out.println("grep:" + filename + " is a directory ");
            return;
        }
        // does kmp search on file content
        File file = (File) node;
        String text = file.getContent();
        int[] matches = kmpSearch(text , pattern);
        if(matches.length > 0){
            System.out.println("Pattern " + pattern + " found in " + filename + ".");
        }
        else{
            System.out.println("Pattern " + pattern + " not found in " + filename + ".");
        }
    }
    private int[] kmpSearch(String text, String pattern) {
        if (pattern.length() == 0) {
            return new int[0];
        }
        int n = text.length();
        int p = pattern.length();
        int[] lps = computeLPS(pattern); 

        ArrayList<Integer> matches = new ArrayList<>();
        int i = 0; // index for text
        int j = 0; // index for pattern
        while (i < n) {
            if (pattern.charAt(j) == text.charAt(i)) {
                j++;
                i++;
            }
            if (j == p) {
                // pattern found
                matches.add(i - j);
                j = lps[j - 1];
            } else if (i < n && pattern.charAt(j) != text.charAt(i)) {
                // mismatch
                if (j != 0) {
                    j = lps[j - 1];
                } else {
                    i = i + 1;
                }
            }
        }
            // convert array
            int[] result = new int[matches.size()];
            for (int k = 0; k < result.length; k++) {
                result[k] = matches.get(k);
            }
            return result;
        }

    private int[] computeLPS(String pattern) {
        int m = pattern.length();
        int[] lps = new int[m];
        int len = 0;
        int i =1;
        lps[0] = 0;
        while (i < m) {
            if(pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                lps[i] = len;
                i++;
            }
            else {
                if(len !=0){
                    len = lps[len-1];
                }
                else {
                    lps[i] = 0;
                    i++;
                }
            }
        }
        return lps;
    }
    //du command
    private void du(String input){
        if(input.length() != 0) {
            System.out.println("du: requires input.");
            return;
        }
        int total = calculateSize(current);
        System.out.println("Total size: " + total + "B");
    }
    private int calculateSize(Node current) {
        // if it is a file return its size
        if(!current.isDirectory()) {
            return current.getSize();
        }
        // recursive sum size of all children
        int total = 0;
        Directory dir = (Directory) current;
        Node[] children = dir.getChildren();
        for (int i = 0; i < children.length; i++) {
            total += calculateSize(children[i]);
        }
        return total;
    }
}
