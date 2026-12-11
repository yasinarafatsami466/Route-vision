package routevision.ui;

import routevision.user.User;
import routevision.common.AppData;
import routevision.common.TripUpdateDAO;
import routevision.bus.Bus;
import routevision.bus.BusDAO;
import routevision.route.Route;
import routevision.route.RouteDAO;
import routevision.driver.Driver;
import routevision.driver.DriverDAO;
import routevision.admin.AdminService;
import routevision.user.UserDAO;
import routevision.security.DashboardPermission;
import routevision.security.PermissionFactory;
import routevision.common.RouteVisionServer;
import routevision.common.RouteVisionClient;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Professional post-login dashboard. Uses local ArrayList data and bundled images. */
public class DashboardFrame extends JFrame {
    private static final Color NAVY = new Color(12, 35, 68);
    private static final Color BLUE = new Color(25, 105, 210);
    private static final Color BG = new Color(242, 246, 252);
    private static final Color TEXT = new Color(35, 49, 68);
    private final User user;
    private final DashboardPermission permission;
    private RouteVisionServer socketServer;
    private final JTable table = new JTable();
    private final JLabel pageTitle = new JLabel("Overview");
    private final JPanel content = new JPanel(new BorderLayout(12, 12));

    public DashboardFrame(User user) {
        this.user = user;
        this.permission = PermissionFactory.forRole(user.getRole());
        setTitle("Route Vision | Dashboard");
        setSize(1180, 760);
        setMinimumSize(new Dimension(980, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                if (socketServer != null) socketServer.stop();
                dispose();
                System.exit(0);
            }
        });
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainArea(), BorderLayout.CENTER);
        showOverview();
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(NAVY);
        side.setPreferredSize(new Dimension(225, 0));
        side.setBorder(BorderFactory.createEmptyBorder(24, 15, 20, 15));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("ROUTE VISION");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Arial", Font.BOLD, 21));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(brand);
        JLabel subtitle = new JLabel("CAMPUS TRANSPORT SYSTEM");
        subtitle.setForeground(new Color(160, 190, 225));
        subtitle.setFont(new Font("Arial", Font.PLAIN, 9));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(subtitle);
        side.add(Box.createVerticalStrut(35));
        navButton(side, "Dashboard", this::showOverview);
        navButton(side, "Buses", this::viewBuses);
        navButton(side, "Routes", this::viewRoutes);
        navButton(side, "Drivers", this::viewDrivers);
        if (permission.canUpdateTrip()) {
            navButton(side, "Update My Bus", this::updateTripStatus);
        } else {
            navButton(side, "Bus Updates", this::viewTripUpdates);
            navButton(side, "Search Bus", this::searchBus);
            if (permission.canGiveFeedback()) navButton(side, "Give Feedback", this::feedback);
        }
        if (permission.canManageFleet()) {
            side.add(Box.createVerticalStrut(12));
            JLabel admin = new JLabel("ADMIN TOOLS");
            admin.setForeground(new Color(130, 165, 205));
            admin.setFont(new Font("Arial", Font.BOLD, 10));
            admin.setAlignmentX(Component.LEFT_ALIGNMENT);
            side.add(admin);
            navButton(side, "Add Bus", this::addBus);
            navButton(side, "Manage Buses", this::manageBuses);
            navButton(side, "Add Route", this::addRoute);
            navButton(side, "Manage Routes", this::manageRoutes);
            navButton(side, "Add Driver", this::addDriver);
            navButton(side, "Manage Drivers", this::manageDrivers);
            navButton(side, "Assign Driver", this::assignDriverToBus);
            navButton(side, "Feedback", this::viewFeedback);
            navButton(side, "Start Socket Server", this::startSocketServer);
            navButton(side, "Test Socket Client", this::testSocketClient);
            navButton(side, "Stop Socket Server", this::stopSocketServer);
        }
        side.add(Box.createVerticalGlue());
        JLabel signed = new JLabel("Signed in as " + user.getName());
        signed.setForeground(new Color(190, 207, 228));
        signed.setFont(new Font("Arial", Font.PLAIN, 11));
        signed.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(signed);
        side.add(Box.createVerticalStrut(10));
        JButton logout = new JButton("Log out");
        logout.setFocusPainted(false);
        logout.setForeground(Color.WHITE);
        logout.setBackground(new Color(35, 75, 125));
        logout.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        side.add(logout);
        return side;
    }

    private void navButton(JPanel side, String label, Runnable action) {
        JButton b = new JButton(label);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(195, 42));
        b.setForeground(new Color(232, 240, 250));
        b.setBackground(NAVY);
        b.setFont(new Font("Arial", Font.PLAIN, 14));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 8));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addActionListener(e -> action.run());
        side.add(b);
        side.add(Box.createVerticalStrut(4));
    }

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout(18, 18));
        main.setBackground(BG);
        main.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        pageTitle.setFont(new Font("Arial", Font.BOLD, 26));
        pageTitle.setForeground(NAVY);
        JLabel welcome = new JLabel("Welcome back, " + user.getName() + "  •  " + user.getRole());
        welcome.setFont(new Font("Arial", Font.PLAIN, 13));
        welcome.setForeground(new Color(105, 119, 139));
        titles.add(pageTitle);
        titles.add(Box.createVerticalStrut(5));
        titles.add(welcome);
        header.add(titles, BorderLayout.WEST);
        JLabel badge = new JLabel("  ●  SYSTEM ONLINE  ");
        badge.setOpaque(true);
        badge.setBackground(new Color(225, 245, 236));
        badge.setForeground(new Color(30, 130, 80));
        badge.setFont(new Font("Arial", Font.BOLD, 10));
        badge.setBorder(BorderFactory.createEmptyBorder(9, 8, 9, 8));
        header.add(badge, BorderLayout.EAST);
        main.add(header, BorderLayout.NORTH);
        content.setOpaque(false);
        main.add(content, BorderLayout.CENTER);
        return main;
    }

    private void showOverview() {
        pageTitle.setText("Dashboard Overview");
        content.removeAll();
        JPanel body = new JPanel(new BorderLayout(14, 18));
        body.setOpaque(false);
        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("TOTAL BUSES", String.valueOf(AppData.buses.size()), "Registered campus buses"));
        stats.add(statCard("TOTAL ROUTES", String.valueOf(AppData.routes.size()), "Available travel routes"));
        stats.add(statCard("TOTAL DRIVERS", String.valueOf(AppData.drivers.size()), "Registered bus drivers"));
        body.add(stats, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 3, 16, 0));
        cards.setOpaque(false);
        cards.add(imageCard("Buses", "Explore the campus bus fleet", "/images/bus-card.jpg", "View Buses", this::viewBuses));
        cards.add(imageCard("Routes", "Explore roads and campus routes", "/images/road-card.jpg", "View Routes", this::viewRoutes));
        cards.add(infoCard("Drivers", "Meet the drivers assigned to campus transport", "DRIVER DIRECTORY", this::viewDrivers));
        body.add(cards, BorderLayout.CENTER);

        JLabel note = new JLabel("  Driver updates are shared manually. Route Vision does not use live GPS tracking.");
        note.setOpaque(true);
        note.setBackground(Color.WHITE);
        note.setForeground(new Color(90, 108, 130));
        note.setBorder(BorderFactory.createEmptyBorder(13, 12, 13, 12));
        body.add(note, BorderLayout.SOUTH);
        content.add(body, BorderLayout.CENTER);
        content.revalidate(); content.repaint();
    }

    private JPanel statCard(String label, String value, String hint) {
        JPanel p = new JPanel(); p.setBackground(Color.WHITE); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225,232,241)), BorderFactory.createEmptyBorder(16,18,16,18)));
        JLabel l = new JLabel(label); l.setForeground(new Color(110,125,145)); l.setFont(new Font("Arial",Font.BOLD,10));
        JLabel v = new JLabel(value); v.setForeground(BLUE); v.setFont(new Font("Arial",Font.BOLD,30));
        JLabel h = new JLabel(hint); h.setForeground(new Color(125,137,153)); h.setFont(new Font("Arial",Font.PLAIN,11));
        p.add(l); p.add(Box.createVerticalStrut(7)); p.add(v); p.add(Box.createVerticalStrut(3)); p.add(h); return p;
    }

    private JPanel imageCard(String title, String description, String imagePath, String buttonText, Runnable action) {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createLineBorder(new Color(225,232,241)));
        JLabel image = imageLabel(imagePath, 175);
        p.add(image, BorderLayout.NORTH);
        JPanel details = new JPanel(); details.setBackground(Color.WHITE); details.setBorder(BorderFactory.createEmptyBorder(13,14,14,14)); details.setLayout(new BoxLayout(details,BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title); t.setFont(new Font("Arial",Font.BOLD,19)); t.setForeground(NAVY);
        JLabel d = new JLabel("<html><div style='width:210px'>"+description+"</div></html>"); d.setFont(new Font("Arial",Font.PLAIN,12)); d.setForeground(new Color(105,119,139));
        JButton b = actionButton(buttonText, action); b.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.add(t); details.add(Box.createVerticalStrut(6)); details.add(d); details.add(Box.createVerticalStrut(15)); details.add(b);
        p.add(details,BorderLayout.CENTER); return p;
    }
    private JPanel infoCard(String title, String description, String tag, Runnable action) {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(Color.WHITE); p.setBorder(BorderFactory.createLineBorder(new Color(225,232,241)));
        JPanel visual = new JPanel(new GridBagLayout()); visual.setPreferredSize(new Dimension(200,175)); visual.setBackground(new Color(225,237,252));
        JLabel icon = new JLabel("DRIVER"); icon.setFont(new Font("Arial",Font.BOLD,27)); icon.setForeground(BLUE); visual.add(icon);
        p.add(visual,BorderLayout.NORTH);
        JPanel d = new JPanel(); d.setBackground(Color.WHITE); d.setBorder(BorderFactory.createEmptyBorder(13,14,14,14)); d.setLayout(new BoxLayout(d,BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title); t.setFont(new Font("Arial",Font.BOLD,19)); t.setForeground(NAVY);
        JLabel desc = new JLabel("<html><div style='width:210px'>"+description+"</div></html>"); desc.setFont(new Font("Arial",Font.PLAIN,12)); desc.setForeground(new Color(105,119,139));
        JLabel badge = new JLabel(tag); badge.setFont(new Font("Arial",Font.BOLD,9)); badge.setForeground(BLUE);
        d.add(t); d.add(Box.createVerticalStrut(6)); d.add(desc); d.add(Box.createVerticalStrut(12)); d.add(badge); d.add(Box.createVerticalStrut(8)); d.add(actionButton("View Drivers",action));
        p.add(d,BorderLayout.CENTER); return p;
    }
    private JLabel imageLabel(String path, int height) {
        java.net.URL url = getClass().getResource(path);
        JLabel label = new JLabel(); label.setPreferredSize(new Dimension(250,height)); label.setOpaque(true); label.setBackground(new Color(220,232,246));
        if (url != null) { ImageIcon icon = new ImageIcon(url); Image scaled = icon.getImage().getScaledInstance(400,height,Image.SCALE_SMOOTH); label.setIcon(new ImageIcon(scaled)); }
        return label;
    }
    private JButton actionButton(String text, Runnable action) {
        JButton b = new JButton(text); b.setBackground(BLUE); b.setForeground(Color.WHITE); b.setFont(new Font("Arial",Font.BOLD,12)); b.setFocusPainted(false); b.setBorder(BorderFactory.createEmptyBorder(9,14,9,14)); b.addActionListener(e -> action.run()); return b;
    }

    private void showTable(String title, String[] columns, List<String[]> rows) {
        pageTitle.setText(title); content.removeAll();
        DefaultTableModel model = new DefaultTableModel(columns,0) { public boolean isCellEditable(int r,int c){return false;} };
        for(String[] row:rows) model.addRow(row);
        table.setModel(model); table.setRowHeight(30); table.setFont(new Font("Arial",Font.PLAIN,13));
        table.getTableHeader().setFont(new Font("Arial",Font.BOLD,12)); table.getTableHeader().setBackground(new Color(225,237,252));
        JPanel wrap = new JPanel(new BorderLayout()); wrap.setBackground(Color.WHITE); wrap.setBorder(BorderFactory.createEmptyBorder(12,12,12,12)); wrap.add(new JScrollPane(table),BorderLayout.CENTER);
        content.add(wrap,BorderLayout.CENTER); content.revalidate(); content.repaint();
    }
    private void runDb(RunnableWithException action) { try { action.run(); } catch(Exception ex) { JOptionPane.showMessageDialog(this,ex.getMessage(),"Application error",JOptionPane.ERROR_MESSAGE); } }
    private void viewBuses() { runDb(() -> showTable("Campus Buses",new String[]{"ID","Bus No.","Capacity","Seats","Status","Route ID"},new BusDAO().getAllBuses())); }
    private void viewRoutes() { runDb(() -> showTable("Campus Routes",new String[]{"ID","Route","Start","Destination","Stops","Schedule"},new RouteDAO().getAllRoutes())); }
    private void viewDrivers() { runDb(() -> showTable("Driver Directory",new String[]{"ID","Name","Phone","License","Bus ID","Rating"},new DriverDAO().getAllDrivers())); }
    private void searchBus() { String route=JOptionPane.showInputDialog(this,"Enter route name:"); if(route!=null) runDb(() -> showTable("Search Results",new String[]{"Bus No.","Seats","Status","Route"},new BusDAO().searchByRoute(route))); }
    private void feedback() {
        JTextArea message = new JTextArea(4, 24);
        JComboBox<String> rating = new JComboBox<String>(new String[]{"5","4","3","2","1"});
        Object[] fields = {"Your feedback:", new JScrollPane(message), "Rating (1-5):", rating};
        if (JOptionPane.showConfirmDialog(this, fields, "Submit Feedback", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            runDb(() -> { new UserDAO().giveFeedback(user.getUserId(), message.getText(), Integer.parseInt((String)rating.getSelectedItem()));
                JOptionPane.showMessageDialog(this, "Thank you for your feedback and rating."); });
        }
    }
    private void updateTripStatus() {
        Driver assigned=new DriverDAO().findByName(user.getName());
        if(assigned==null){JOptionPane.showMessageDialog(this,"No bus is assigned to this driver. Please contact the admin.");return;}
        final int busId=assigned.getBusId(); Bus bus=null; for(Bus b:AppData.buses) if(b.getBusId()==busId) bus=b;
        if(bus==null){JOptionPane.showMessageDialog(this,"Assigned bus was not found.");return;}
        JComboBox<String> status=new JComboBox<String>(new String[]{"Trip Started","On the Way","Reached Destination"}); JTextField note=new JTextField();
        Object[] fields={"Assigned bus:",bus.getBusNumber(),"Trip status:",status,"Message / reached location:",note};
        if(JOptionPane.showConfirmDialog(this,fields,"Update Bus Trip",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION) runDb(() -> {
            new TripUpdateDAO().updateStatus(busId,(String)status.getSelectedItem(),note.getText().trim(),user.getName());
            JOptionPane.showMessageDialog(this,"Bus status updated successfully.");
        });
    }
    private void viewTripUpdates() { runDb(() -> {List<String[]> rows=new TripUpdateDAO().getAllUpdates();showTable("Latest Bus Updates",new String[]{"Bus No.","Trip Status","Driver Message","Updated By","Updated At"},rows);}); }
    private void viewFeedback() { runDb(() -> showTable("User Feedback",new String[]{"Feedback ID","User","Message","Rating","Date"},new AdminService().getAllFeedback())); }
    private void addBus() { JTextField no=new JTextField(),cap=new JTextField(),seats=new JTextField(),route=new JTextField(); JComboBox<String> status=new JComboBox<String>(new String[]{"Available","On Route","Unavailable"}); Object[] f={"Bus number:",no,"Capacity:",cap,"Available seats:",seats,"Status:",status,"Route ID (blank/0 if none):",route}; if(JOptionPane.showConfirmDialog(this,f,"Add Bus",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION) runDb(() -> new BusDAO().addBus(no.getText().trim(),Integer.parseInt(cap.getText()),Integer.parseInt(seats.getText()),(String)status.getSelectedItem(),route.getText().trim().isEmpty()?0:Integer.parseInt(route.getText().trim()))); }
    private void addRoute() { JTextField name=new JTextField(),start=new JTextField(),dest=new JTextField(),stops=new JTextField(),time=new JTextField(); Object[] f={"Route name:",name,"Start point:",start,"Destination:",dest,"Stops (comma separated):",stops,"Schedule:",time}; if(JOptionPane.showConfirmDialog(this,f,"Add Route",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION) runDb(() -> new RouteDAO().addRoute(name.getText().trim(),start.getText().trim(),dest.getText().trim(),stops.getText().trim(),time.getText().trim())); }
    private void addDriver() {
        JTextField name=new JTextField(),phone=new JTextField(),license=new JTextField(),bus=new JTextField(),email=new JTextField();
        JPasswordField password=new JPasswordField();
        Object[] f={"Driver name:",name,"Phone:",phone,"License number:",license,"Bus ID (blank/0 if none):",bus,"Login email:",email,"Initial password (min 6 chars):",password};
        if(JOptionPane.showConfirmDialog(this,f,"Add Driver",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION)
            runDb(() -> new DriverDAO().addDriver(name.getText().trim(),phone.getText().trim(),license.getText().trim(),
                bus.getText().trim().isEmpty()?0:Integer.parseInt(bus.getText().trim()),email.getText().trim(),new String(password.getPassword())));
    }
    private void manageBuses() {
        List<String[]> rows = new BusDAO().getAllBuses();
        if (rows.isEmpty()) { JOptionPane.showMessageDialog(this, "No buses to manage."); return; }
        String[] choices = new String[rows.size()];
        for (int i=0;i<rows.size();i++) choices[i]=rows.get(i)[0]+" - "+rows.get(i)[1];
        String selected=(String)JOptionPane.showInputDialog(this,"Select bus:","Manage Buses",JOptionPane.PLAIN_MESSAGE,null,choices,choices[0]);
        if(selected==null)return;
        int id=Integer.parseInt(selected.split(" - ")[0]);
        Object[] actions={"Edit","Delete"};
        int action=JOptionPane.showOptionDialog(this,"Choose an action.","Manage Bus",JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,null,actions,actions[0]);
        if(action==1) runDb(() -> { new BusDAO().deleteBus(id); viewBuses(); });
        else if(action==0) {
            String[] old=null; for(String[] row:rows) if(Integer.parseInt(row[0])==id) old=row;
            JTextField number=new JTextField(old[1]), capacity=new JTextField(old[2]), seats=new JTextField(old[3]), route=new JTextField(old[5]);
            JComboBox<String> status=new JComboBox<String>(new String[]{"Available","On Route","Unavailable"}); status.setSelectedItem(old[4]);
            Object[] fields={"Bus number:",number,"Capacity:",capacity,"Available seats:",seats,"Status:",status,"Route ID (0 for none):",route};
            if(JOptionPane.showConfirmDialog(this,fields,"Edit Bus",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION)
                runDb(() -> {new BusDAO().updateBus(id,number.getText().trim(),Integer.parseInt(capacity.getText()),Integer.parseInt(seats.getText()),(String)status.getSelectedItem(),Integer.parseInt(route.getText().trim()));viewBuses();});
        }
    }
    private void manageRoutes() {
        List<String[]> rows=new RouteDAO().getAllRoutes();
        if(rows.isEmpty()){JOptionPane.showMessageDialog(this,"No routes to manage.");return;}
        String[] choices=new String[rows.size()]; for(int i=0;i<rows.size();i++)choices[i]=rows.get(i)[0]+" - "+rows.get(i)[1];
        String selected=(String)JOptionPane.showInputDialog(this,"Select route:","Manage Routes",JOptionPane.PLAIN_MESSAGE,null,choices,choices[0]);
        if(selected==null)return; int id=Integer.parseInt(selected.split(" - ")[0]);
        Object[] actions={"Edit","Delete"}; int action=JOptionPane.showOptionDialog(this,"Choose an action.","Manage Route",JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,null,actions,actions[0]);
        if(action==1)runDb(() -> {new RouteDAO().deleteRoute(id);viewRoutes();});
        else if(action==0) {
            String[] old=null;for(String[] row:rows)if(Integer.parseInt(row[0])==id)old=row;
            JTextField name=new JTextField(old[1]),start=new JTextField(old[2]),dest=new JTextField(old[3]),stops=new JTextField(old[4]),time=new JTextField(old[5]);
            Object[] fields={"Route name:",name,"Start:",start,"Destination:",dest,"Stops:",stops,"Schedule:",time};
            if(JOptionPane.showConfirmDialog(this,fields,"Edit Route",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION)
                runDb(() -> {new RouteDAO().updateRoute(id,name.getText(),start.getText(),dest.getText(),stops.getText(),time.getText());viewRoutes();});
        }
    }
    private void manageDrivers() {
        List<String[]> rows=new DriverDAO().getAllDrivers();
        if(rows.isEmpty()){JOptionPane.showMessageDialog(this,"No drivers to manage.");return;}
        String[] choices=new String[rows.size()];for(int i=0;i<rows.size();i++)choices[i]=rows.get(i)[0]+" - "+rows.get(i)[1];
        String selected=(String)JOptionPane.showInputDialog(this,"Select driver:","Manage Drivers",JOptionPane.PLAIN_MESSAGE,null,choices,choices[0]);
        if(selected==null)return;int id=Integer.parseInt(selected.split(" - ")[0]);
        Object[] actions={"Edit profile","Delete"};int action=JOptionPane.showOptionDialog(this,"Choose an action.","Manage Driver",JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,null,actions,actions[0]);
        if(action==1)runDb(() -> {new DriverDAO().deleteDriver(id);viewDrivers();});
        else if(action==0) {
            String[] old=null;for(String[] row:rows)if(Integer.parseInt(row[0])==id)old=row;
            JTextField name=new JTextField(old[1]),phone=new JTextField(old[2]),license=new JTextField(old[3]);
            Object[] fields={"Name:",name,"Phone:",phone,"License:",license};
            if(JOptionPane.showConfirmDialog(this,fields,"Edit Driver",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION)
                runDb(() -> {new DriverDAO().updateDriver(id,name.getText(),phone.getText(),license.getText());viewDrivers();});
        }
    }

    private void assignDriverToBus() {
        if (AppData.drivers.isEmpty() || AppData.buses.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add at least one driver and one bus first.");
            return;
        }
        JComboBox<String> driverBox = new JComboBox<String>();
        for (Driver d : AppData.drivers) driverBox.addItem(d.getDriverId() + " - " + d.getName());
        JComboBox<String> busBox = new JComboBox<String>();
        busBox.addItem("0 - Unassign");
        for (Bus b : AppData.buses) busBox.addItem(b.getBusId() + " - " + b.getBusNumber());
        Object[] fields = {"Select driver:", driverBox, "Select bus:", busBox};
        if (JOptionPane.showConfirmDialog(this, fields, "Assign / Reassign Driver", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                int driverId = Integer.parseInt(((String) driverBox.getSelectedItem()).split(" - ")[0]);
                int busId = Integer.parseInt(((String) busBox.getSelectedItem()).split(" - ")[0]);
                new DriverDAO().assignDriver(driverId, busId);
                JOptionPane.showMessageDialog(this, busId == 0 ? "Driver assignment removed." : "Driver assigned successfully.");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Application error", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private void startSocketServer() {
        runDb(() -> {
            if (socketServer != null && socketServer.isRunning()) {
                JOptionPane.showMessageDialog(this, "Socket server is already running on port 5050.");
                return;
            }
            socketServer = new RouteVisionServer(5050);
            socketServer.start();
            JOptionPane.showMessageDialog(this, "Local socket server started on port 5050.");
        });
    }

    private void testSocketClient() {
        if (socketServer == null || !socketServer.isRunning()) {
            JOptionPane.showMessageDialog(this, "Start the socket server first.");
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<String, Void>() {
            protected String doInBackground() throws Exception {
                return new RouteVisionClient().requestStatus("127.0.0.1", 5050);
            }
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try { JOptionPane.showMessageDialog(DashboardFrame.this, get(), "Socket Client Response", JOptionPane.INFORMATION_MESSAGE); }
                catch (Exception ex) { JOptionPane.showMessageDialog(DashboardFrame.this, ex.getMessage(), "Socket error", JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }

    private void stopSocketServer() {
        if (socketServer == null || !socketServer.isRunning()) {
            JOptionPane.showMessageDialog(this, "Socket server is not running.");
            return;
        }
        socketServer.stop();
        JOptionPane.showMessageDialog(this, "Socket server stopped.");
    }

    private interface RunnableWithException { void run() throws Exception; }
}
