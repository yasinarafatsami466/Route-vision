package routevision.common;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.InetAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Small localhost TCP server for the CSE222 client/server demonstration. */
public class RouteVisionServer {
    private final int port;
    private volatile boolean running;
    private ServerSocket serverSocket;
    private ExecutorService clients;
    private Thread listener;

    public RouteVisionServer(int port) {
        if(port<1||port>65535) throw new IllegalArgumentException("Port must be between 1 and 65535.");
        this.port=port;
    }
    public synchronized void start() throws Exception {
        if(running) return;
        serverSocket=new ServerSocket(port,50,InetAddress.getByName("127.0.0.1"));
        clients=Executors.newCachedThreadPool();
        running=true;
        listener=new Thread(new Runnable(){public void run(){listen();}},"route-vision-socket-listener");
        listener.setDaemon(true); listener.start();
    }
    private void listen() {
        while(running) {
            try {
                final Socket socket=serverSocket.accept();
                clients.submit(new Runnable(){public void run(){handle(socket);}});
            } catch(Exception ex) { if(running) ex.printStackTrace(); }
        }
    }
    private void handle(Socket socket) {
        try(Socket client=socket;
            BufferedReader in=new BufferedReader(new InputStreamReader(client.getInputStream(),"UTF-8"));
            PrintWriter out=new PrintWriter(client.getOutputStream(),true)) {
            client.setSoTimeout(5000);
            String request=in.readLine();
            if("STATUS".equalsIgnoreCase(request)) {
                out.println("OK|Route Vision server is running|Buses="+AppData.getBusSnapshot().size()
                    +"|Routes="+AppData.getRouteSnapshot().size());
            } else out.println("ERROR|Unknown request. Supported command: STATUS");
        } catch(Exception ex) { if(running) System.err.println("Socket client error: "+ex.getMessage()); }
    }
    public synchronized void stop() {
        running=false;
        try { if(serverSocket!=null) serverSocket.close(); } catch(Exception ignored) { }
        if(clients!=null) {
            clients.shutdown();
            try { if(!clients.awaitTermination(2,TimeUnit.SECONDS)) clients.shutdownNow(); }
            catch(InterruptedException ex) { clients.shutdownNow(); Thread.currentThread().interrupt(); }
        }
        if(listener!=null && listener!=Thread.currentThread()) {
            try { listener.join(1000); } catch(InterruptedException ex) { Thread.currentThread().interrupt(); }
        }
        serverSocket=null; clients=null; listener=null;
    }
    public boolean isRunning(){return running;}
}
