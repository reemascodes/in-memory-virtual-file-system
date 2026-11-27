import java.util.Scanner;

public class Main {
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);

        FileSystem fs = new FileSystem();

        while(true){
            //starting by providing user with the prompt
            System.out.print(fs.prompt());

            //if there is no more input, exit the loop
            if(!sc.hasNextLine())
                break;

            String line = sc.nextLine().strip();
            //if input is not empty, execute
            if(line.length() > 0)
                fs.execute(line);
            //otherwise (input is empty), do nothing and continue the loop
        }
    }
}
