import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.zip.GZIPOutputStream;

public class Main {
  public static void main(String[] args) {
    // You can use print statements as follows for debugging, they'll be visible
    // when running tests.
    System.out.println("Logs from your program will appear here!");

    // Uncomment this block to pass the first stage
    //
    try (ServerSocket serverSocket = new ServerSocket(4221)) {

      // Since the tester restarts your program quite often, setting SO_REUSEADDR
      // ensures that we don't run into 'Address already in use' errors
      serverSocket.setReuseAddress(true);
      while (true) {
        Socket clientSocket = serverSocket.accept(); // Wait for connection from client.

        Runnable request = () -> {

          try {
            BufferedReader input_stream = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            OutputStream out = clientSocket.getOutputStream();
            PrintWriter out_stream = new PrintWriter(out);
            int ofs = 0;
            boolean keepAlive = true;
            String s;
            String[] message;
            String[] subs = null;
            String[] comp = null;
            // System.out.println("After whileloop: "+s);
            // if (s.isEmpty()) {
            // break;
            // }
            while (keepAlive) {
              s = input_stream.readLine();
              message = s.split("\\\r\n");// reads "GET / HTTP/1.1\r\nHost: localhost:4221\r\n\r\n" uses '\r\n' as a
                                          // nextline so be carefull
              subs = message[0].split(" ");// reads GET / HTTP/1.1
              String uri = subs[1];
              switch (subs[0]) {
                case "GET":
                {
                  if (uri.startsWith("/echo/")) {
                    while (!((s = input_stream.readLine()).isEmpty())) {
                      if(s.startsWith("Connection: close")){
                        keepAlive=false;
                      }
                      if (s.startsWith("Accept-Encoding")) {
                        comp = s.split(", ");
                        
                      }
                    }
  
                    String[] url = uri.split("\\/");
                    String str = url[2];
                    int l = url[2].length();
                    System.out.println("Checking..");
                    byte[] compressed = null;
                    try {
                      if (comp != null) {
                        int m = 0;
                        for (int i = 0; i < comp.length; i++) {
                          if (comp[i].equals("gzip")) {
                            // compression
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            GZIPOutputStream gzpos = new GZIPOutputStream(baos);
                            gzpos.write(str.getBytes(StandardCharsets.UTF_8));
                            gzpos.finish();
                            compressed = baos.toByteArray();
                            l = compressed.length;
                            System.out.println("The compressed and the string str=" + str);
                            System.out.println(compressed);
  
                            PrintWriter outs = new PrintWriter(out, true, StandardCharsets.UTF_8);
                            outs.print("HTTP/1.1 200 OK\r\n");
                            if(keepAlive==false){
                              outs.print("Connection: close\r\n");
                            }
                            outs.print("Content-Encoding: gzip\r\n");
                            outs.print("Content-Type: text/plain\r\n");
                            outs.print("Content-Length: " + compressed.length + "\r\n");
                            outs.print("\r\n"); // End of headers
                            outs.flush(); // Flushing the headers before writing the body
  
                            // 3. Write the binary body directly to the raw OutputStream
                            out.write(compressed);
                            out.flush();
  
                            //String[] subarr = comp[i].split(" ");
                            System.out.println("compresseds length" + l);
  
                            m = i;
                            System.out.println("comp[m]=" + comp[m]);
                            break;
                          } else if (comp[i].startsWith("Accept-Encoding:")) {
                            // compression
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            GZIPOutputStream gzpos = new GZIPOutputStream(baos);
                            gzpos.write(str.getBytes(StandardCharsets.UTF_8));
                            gzpos.finish();
                            compressed = baos.toByteArray();
                            l = compressed.length;
                            System.out.println("The compressed and the string str=" + str);
                            System.out.println(compressed);
  
                            String[] subarr = comp[i].split(" ");
                            if (subarr[1].equals("gzip")) {
                              PrintWriter outs = new PrintWriter(out, true, StandardCharsets.UTF_8);
                              outs.print("HTTP/1.1 200 OK\r\n");
                              if(keepAlive==false){
                                outs.print("Connection: close\r\n");
                              }
                              outs.print("Content-Encoding: gzip\r\n");
                              outs.print("Content-Type: text/plain\r\n");
                              outs.print("Content-Length: " + compressed.length + "\r\n");
                              outs.print("\r\n"); // End of headers
                              outs.flush(); // Flushing the headers before writing the body
  
                              // 3. Write the binary body directly to the raw OutputStream
                              out.write(compressed);
                              out.flush();
                            }
                          }
                          // else {
                          // out_stream
                          // .write(
                          // "HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nContent-Length: " + l +
                          // "\r\n\r\n" + str);
                          // out_stream.flush();
                          // }
                        }
  
                        if (!(comp[m].equals("gzip"))) {
                          out_stream
                              .write("HTTP/1.1 200 OK\r\n");
                              if(keepAlive==false){
                                out_stream.write("Connection: close\r\n");
                              }   
                          out_stream.write("Content-Type: text/plain\r\n\r\n");
                          out_stream.flush();
                        }
                      } else {
                        out_stream
                            .write(
                                "HTTP/1.1 200 OK\r\n");
                                if(keepAlive==false){
                                  out_stream.write("Connection: close\r\n");
                                }   
                                out_stream.write("Content-Type: text/plain\r\n");
                                out_stream.write("Content-Length: " + l + "\r\n\r\n" + str);
                        out_stream.flush();
                      }
                      if (s == null && s.isEmpty()) {
                        // String requestBody = null;
                        if (l > 0) {
                          char[] body = new char[l];
                          int bytesRead = 0;
                          while (bytesRead < l) {
                            int read = input_stream.read(body, bytesRead, l - bytesRead);
                            if (read == -1)
                              break;
                            bytesRead += read;
                          }
                          // requestBody = new String(body, 0, bytesRead);
                        }
                      }
  
                    } catch (NullPointerException e) {
                      System.out.println("A null pointer exception occured!");
                    }
  
                  } else if (uri.startsWith("/files/")) {
                    String[] url = uri.split("\\/");
                    String fname = url[2];
                    System.out.println("The args value " + args[1] + " file name " + fname);
                    while (!((s = input_stream.readLine()).isEmpty())) {
                      if(s.startsWith("Connection: close")){
                        keepAlive=false;
                        break;
                      }
                    }
                    // int l = url[2].length();
                    String data = null;
                    File file = new File(args[1], fname);
  
                    if (file.exists()) {
                      Scanner reader = new Scanner(file);
                      while (reader.hasNext()) {
                        data = reader.nextLine();
                      }
                      int l = data.length();
  
                      out_stream
                          .write("HTTP/1.1 200 OK\r\n");
                          if(keepAlive==false){
                            out_stream.write("Connection: close\r\n");
                          }   
                          out_stream.write("Content-Type: application/octet-stream\r\nContent-Length: " + l
                              + "\r\n\r\n" + data);
                      out_stream.flush();
                      reader.close();
                    } else {
                      out_stream.write("HTTP/1.1 404 Not Found\r\n\r\n");
                      out_stream.flush();
                    }
                      //offset to next request
                      while(!(s==null)&&!(s.isEmpty())){
                        s=input_stream.readLine();
                      }
                  } else if (uri.equals("/")) {
                    while (!((s = input_stream.readLine()).isEmpty())) {
                      if(s.startsWith("Connection: close")){
                        keepAlive=false;
                        break;
                      }
                    }
                    out_stream.write("HTTP/1.1 200 OK\r\n");
                    if(keepAlive==false){
                      out_stream.write("Connection: close\r\n\r\n");
                    }else{ out_stream.write("\r\n");
                    }   
                    out_stream.flush();
                    //offset to next request
                    while(!(s==null)&&!(s.isEmpty())){
                      s=input_stream.readLine();
                    }
                  } else if (uri.equals("/user-agent")) {
                    int l=0;
                    while ((s = input_stream.readLine()) != null) {
                      System.out.println("Check it out: " + s);
                      if(s.startsWith("Connection: close")){
                        keepAlive=false;
                        
                      }
                      if (s.startsWith("User-Agent:")) {
                        
                        String[] arrStr = s.split(" ");
                        String str = arrStr[1];
                        l = str.length();
                        out_stream
                            .write(
                                "HTTP/1.1 200 OK\r\n");
                                if(keepAlive==false){
                                  out_stream.write("Connection: close\r\n");
                                }
                        out_stream.write("Content-Type: text/plain\r\nContent-Length: " + l + "\r\n\r\n" + str);
                        out_stream.flush();
                        
                      } else {
                        continue;
                      }
                    }
                    
                     //offset to next request
                     while(!(s==null)&&!(s.isEmpty())){
                      s=input_stream.readLine();
                    }
  
                  } else {
                    out_stream.write("HTTP/1.1 404 Not Found\r\n\r\n");
                    out_stream.flush();
                    //offset to next request
                    while(!(s==null)&&!(s.isEmpty())){
                      s=input_stream.readLine();
                    }
                  }
                }
                  break;
                case "POST": {
                  if (uri.startsWith("/files/")) {
                    String[] url = uri.split("\\/");
                    String fname = url[2];
                    System.out.println("The args value " + args[1] + " file name " + fname);
                    File file = new File(args[1], fname);
                    int contentLength = 0;
  
                    if (file.createNewFile()) {
  
                      while (!((s = input_stream.readLine()).isEmpty())) {
                      
                        
                          if(s.startsWith("Connection: close")){
                            keepAlive=false;
                          }
                          
                        if (s.toLowerCase().startsWith("content-length:")) {
                          contentLength = Integer.parseInt(s.split(":")[1].trim());
                        }
                        // System.out.println("look at dis..."+s);
  
                      }
                      char[] body = new char[contentLength];
                      input_stream.read(body, 0, contentLength);
  
                      FileWriter writer = new FileWriter(file);
                      writer.write(new String(body));
  
                      out_stream.write("HTTP/1.1 201 Created\r\n");
                      if(keepAlive==false){
                        out_stream.write("Connection: close\r\n\r\n");
                      }else{ out_stream.write("\r\n");}
                      out_stream.flush();
                      writer.close();
                      
                      System.out.println("The next read  " + body);
  
                    }
                  }
                }
                break; 
                default: System.out.println("Something wrong with the server ");
                  break;
              }
              
            }
            input_stream.close();
            clientSocket.close();
          } catch (IOException e) {

            e.printStackTrace();
          }

        };

        new Thread(request).start();

      }

    } catch (IOException e) {
      System.out.println("IOException: " + e.getMessage());
    }
  }
}
