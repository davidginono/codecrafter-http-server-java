import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {
  public static void main(String[] args) {
    // You can use print statements as follows for debugging, they'll be visible when running tests.
    System.out.println("Logs from your program will appear here!");

    // Uncomment this block to pass the first stage
    //
    try {
       ServerSocket serverSocket = new ServerSocket(4221);
       // Since the tester restarts your program quite often, setting SO_REUSEADDR
       // ensures that we don't run into 'Address already in use' errors
       serverSocket.setReuseAddress(true);
    while (true) {
       Socket clientSocket =serverSocket.accept(); // Wait for connection from client.
       BufferedReader input_stream = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
       PrintWriter out_stream = new PrintWriter(clientSocket.getOutputStream());
       String s;
       String[] message;
       String[] subs=null;
       while((s = input_stream.readLine())!=null){
        if(s.isEmpty()){
          break;
      }
        message=s.split("\\\r\n");
        subs=message[0].split(" ");
          if(subs[1]!= "/"){
          System.out.println("This is the one"+subs[1]);
       out_stream.write("HTTP/1.1 404 Not Found\r\n\r\n");
      }else if(subs[1]== "/"){
        out_stream.write("HTTP/1.1 200 OK\r\n\r\n");
      }
    }
       out_stream.flush();

    }

       
     } catch (IOException e) {
       System.out.println("IOException: " + e.getMessage());
      }
  }
}
