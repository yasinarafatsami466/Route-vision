package routevision.common;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.InetSocketAddress;

/** TCP client used by the GUI and tests to request server status. */
public class RouteVisionClient {
    public String requestStatus(String host,int port) throws Exception {
        try(Socket socket=new Socket()) {
            socket.connect(new InetSocketAddress(host,port),3000);
            socket.setSoTimeout(3000);
            try(PrintWriter out=new PrintWriter(socket.getOutputStream(),true);
                BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream(),"UTF-8"))) {
                out.println("STATUS");
                String response=in.readLine();
                if(response==null) throw new IllegalStateException("Server closed the connection without a response.");
                return response;
            }
        }
    }
}
