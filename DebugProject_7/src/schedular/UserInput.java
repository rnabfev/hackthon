package schedular;
import java.util.Scanner;
public class UserInput {
	private static final Scanner sc = new Scanner(System.in);

	public static int getInt()
	{
		while(true){
			try{
				int no = Integer.parseInt(sc.nextLine().trim());
				return no;
			}
			catch(NumberFormatException e){
				System.out.println("Enter a valid no ...");
			}
		}
	}
	
	public static String getString()
	{
		return sc.nextLine();
	}
}
