import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.time.Millisecond;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Timer;
import java.util.TimerTask;

import com.sun.management.OperatingSystemMXBean;

public class ChartDashboard extends JFrame {

    DefaultTableModel tableModel;
    JTable table;

    JButton startButton;
    JButton stopButton;
    JButton addServerButton;
    JButton removeServerButton;
    JButton exportButton;
    JButton darkModeButton;
    JButton saveButton;
    JButton loadButton;

    JLabel statusLabel;
    JLabel uptimeLabel;
    JLabel speedLabel;

    boolean running = false;
    boolean darkMode = false;

    TimeSeries cpuSeries;
    TimeSeries memorySeries;

    long startTime;

    public ChartDashboard() {

        setTitle("Professional Network Monitoring Dashboard");
        setSize(1300,750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30,30,30));

        JLabel title = new JLabel(" Network Monitoring System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial",Font.BOLD,20));

        header.add(title,BorderLayout.WEST);

        uptimeLabel = new JLabel("Uptime: 0s");
        uptimeLabel.setForeground(Color.WHITE);

        header.add(uptimeLabel,BorderLayout.EAST);

        add(header,BorderLayout.NORTH);

        JPanel topPanel = new JPanel();

        startButton = new JButton("Start");
        stopButton = new JButton("Stop");
        addServerButton = new JButton("Add Server");
        removeServerButton = new JButton("Remove Server");
        exportButton = new JButton("Export CSV");
        darkModeButton = new JButton("Dark Mode");
        saveButton = new JButton("Save Servers");
        loadButton = new JButton("Load Servers");

        topPanel.add(startButton);
        topPanel.add(stopButton);
        topPanel.add(addServerButton);
        topPanel.add(removeServerButton);
        topPanel.add(exportButton);
        topPanel.add(saveButton);
        topPanel.add(loadButton);
        topPanel.add(darkModeButton);

        add(topPanel,BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(
                new String[]{"Server","Status","Response","CPU","Memory"},0);

        table = new JTable(tableModel);

        add(new JScrollPane(table),BorderLayout.CENTER);

        cpuSeries = new TimeSeries("CPU");
        memorySeries = new TimeSeries("Memory");

        TimeSeriesCollection dataset = new TimeSeriesCollection();
        dataset.addSeries(cpuSeries);
        dataset.addSeries(memorySeries);

        JFreeChart chart = ChartFactory.createTimeSeriesChart(
                "System Monitoring",
                "Time",
                "Usage %",
                dataset
        );

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(1200,250));

        add(chartPanel,BorderLayout.PAGE_END);

        startButton.addActionListener(this::startMonitoring);
        stopButton.addActionListener(e -> running = false);

        addServerButton.addActionListener(e -> addServer());
        removeServerButton.addActionListener(e -> removeServer());

        exportButton.addActionListener(e -> exportCSV());

        darkModeButton.addActionListener(e -> toggleDarkMode());

        saveButton.addActionListener(e -> saveServers());
        loadButton.addActionListener(e -> loadServers());

        startUptime();
    }

    private void startMonitoring(ActionEvent e) {

        running = true;

        new Thread(() -> {

            while(running){

                try {

                    for(int i=0;i<tableModel.getRowCount();i++){

                        String server =
                                tableModel.getValueAt(i,0).toString();

                        long start = System.currentTimeMillis();

                        boolean reachable =
                                InetAddress.getByName(server)
                                        .isReachable(2000);

                        long response =
                                System.currentTimeMillis() - start;

                        double cpu = getCPU();
                        double memory = getMemory();

                        cpuSeries.addOrUpdate(new Millisecond(),cpu);
                        memorySeries.addOrUpdate(new Millisecond(),memory);

                        String status =
                                reachable ? "Online" : "Offline";

                        tableModel.setValueAt(status,i,1);
                        tableModel.setValueAt(response,i,2);
                        tableModel.setValueAt(cpu,i,3);
                        tableModel.setValueAt(memory,i,4);

                        saveMonitoring(server,response,cpu,memory);

                        if(!reachable){
                            alert(server);
                        }

                    }

                    Thread.sleep(3000);

                }catch(Exception ex){
                    ex.printStackTrace();
                }

            }

        }).start();
    }

    private void addServer(){

        String server =
                JOptionPane.showInputDialog("Enter Server:");

        if(server!=null && !server.isEmpty()){
            tableModel.addRow(
                    new Object[]{server,"Waiting","","",""});
        }
    }

    private void removeServer(){

        int row = table.getSelectedRow();

        if(row>=0){
            tableModel.removeRow(row);
        }
    }

    private void exportCSV(){

        try{

            FileWriter writer =
                    new FileWriter("servers.csv");

            for(int i=0;i<tableModel.getRowCount();i++){

                for(int j=0;j<tableModel.getColumnCount();j++){

                    writer.write(
                            tableModel.getValueAt(i,j)+",");
                }

                writer.write("\n");
            }

            writer.close();

            JOptionPane.showMessageDialog(this,"Exported");

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    private void toggleDarkMode(){

        darkMode = !darkMode;

        if(darkMode){

            table.setBackground(Color.BLACK);
            table.setForeground(Color.WHITE);

        }else{

            table.setBackground(Color.WHITE);
            table.setForeground(Color.BLACK);
        }
    }

    private void saveServers(){

        try{

            PrintWriter writer =
                    new PrintWriter("servers.txt");

            for(int i=0;i<tableModel.getRowCount();i++){

                writer.println(
                        tableModel.getValueAt(i,0));
            }

            writer.close();

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    private void loadServers(){

        try{

            BufferedReader reader =
                    new BufferedReader(
                            new FileReader("servers.txt"));

            String line;

            while((line=reader.readLine())!=null){

                tableModel.addRow(
                        new Object[]{line,"Waiting","","",""});
            }

            reader.close();

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    private void alert(String server){

        Toolkit.getDefaultToolkit().beep();

        JOptionPane.showMessageDialog(
                this,
                "Server Down: "+server);
    }

    public double getCPU(){

        OperatingSystemMXBean osBean =
                (OperatingSystemMXBean)
                        ManagementFactory.getOperatingSystemMXBean();

        return osBean.getSystemCpuLoad()*100;
    }

    public double getMemory(){

        long total =
                Runtime.getRuntime().totalMemory();

        long free =
                Runtime.getRuntime().freeMemory();

        return ((total-free)*100.0)/total;
    }

    public void saveMonitoring(
            String server,
            long response,
            double cpu,
            double memory){

        try{

            Connection conn =
                    DriverManager.getConnection(
                            "jdbc:sqlite:users.db");

            PreparedStatement ps =
                    conn.prepareStatement(
                            "INSERT INTO monitoring(server,response,cpu,memory) VALUES(?,?,?,?)");

            ps.setString(1,server);
            ps.setLong(2,response);
            ps.setDouble(3,cpu);
            ps.setDouble(4,memory);

            ps.executeUpdate();

            conn.close();

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    private void startUptime(){

        startTime = System.currentTimeMillis();

        Timer timer = new Timer();

        timer.scheduleAtFixedRate(
                new TimerTask() {
                    public void run(){

                        long now =
                                System.currentTimeMillis();

                        long seconds =
                                (now-startTime)/1000;

                        uptimeLabel.setText(
                                "Uptime: "+seconds+"s");
                    }
                },0,1000);
    }
}