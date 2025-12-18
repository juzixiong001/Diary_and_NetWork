package NetWork;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 网络诊断与分析工具
 *
 * 功能包括：
 * 1. 端口扫描 - 支持多线程端口扫描，可配置线程数
 * 2. 网络连通性测试 - Ping功能，测试网络连通性和延迟
 * 3. 创新功能：
 *    - 扫描结果导出到文件
 *    - 常用端口快速扫描
 *    - 端口服务识别
 *    - 扫描速度统计
 *    - 结果筛选功能
 * @author ZhangXiang
 */
public class SimplePortScannerGUI extends JFrame {
    // 选项卡面板
    private JTabbedPane tabbedPane;
    
    // 端口扫描组件
    private JTextField hostField;
    private JTextField startPortField;
    private JTextField endPortField;
    private JTextField threadsField;
    private JTextArea resultArea;
    private JButton startButton;
    private JButton stopButton;
    private JButton exportButton;
    private JButton quickScanButton;
    private JButton clearButton;
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private JComboBox<String> serviceFilterCombo;
    
    // Ping测试组件
    private JTextField pingHostField;
    private JTextField pingCountField;
    private JTextArea pingResultArea;
    private JButton pingStartButton;
    private JButton pingStopButton;
    private JLabel pingStatusLabel;
    
    // 端口扫描控制变量
    private volatile boolean scanning = false;
    private volatile int completedTasks = 0;
    private volatile int totalTasks = 0;
    private long startTime;
    private ArrayList<Integer> openPorts;
    private Thread[] workerThreads;
    private Map<Integer, String> portServices; // 端口服务映射
    
    // Ping测试控制变量
    private volatile boolean pinging = false;
    private Thread pingThread;
    
    // 常用端口列表
    private static final int[] COMMON_PORTS = {
        21, 22, 23, 25, 53, 80, 110, 143, 443, 3306, 3389, 5432, 8080, 8443
    };
    
    // 端口服务映射表
    private static final Map<Integer, String> PORT_SERVICE_MAP = new HashMap<>();
    static {
        PORT_SERVICE_MAP.put(21, "FTP");
        PORT_SERVICE_MAP.put(22, "SSH");
        PORT_SERVICE_MAP.put(23, "Telnet");
        PORT_SERVICE_MAP.put(25, "SMTP");
        PORT_SERVICE_MAP.put(53, "DNS");
        PORT_SERVICE_MAP.put(80, "HTTP");
        PORT_SERVICE_MAP.put(110, "POP3");
        PORT_SERVICE_MAP.put(143, "IMAP");
        PORT_SERVICE_MAP.put(443, "HTTPS");
        PORT_SERVICE_MAP.put(3306, "MySQL");
        PORT_SERVICE_MAP.put(3389, "RDP");
        PORT_SERVICE_MAP.put(5432, "PostgreSQL");
        PORT_SERVICE_MAP.put(8080, "HTTP-Proxy");
        PORT_SERVICE_MAP.put(8443, "HTTPS-Alt");
    }
    
    public SimplePortScannerGUI() {
        super("网络诊断与分析工具");
        initComponents();
        setupLayout();
        setupListeners();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 700);
        setLocationRelativeTo(null);
        setResizable(true);
        setVisible(true);
    }
    
    /**
     * 初始化所有GUI组件
     */
    private void initComponents() {
        // 端口扫描组件
        hostField = new JTextField("localhost", 15);
        hostField.setToolTipText("输入目标主机IP地址或域名，如：192.168.1.1 或 www.example.com");
        hostField.setBackground(new Color(240, 248, 255)); // 浅蓝色背景
        
        startPortField = new JTextField("1", 5);
        startPortField.setToolTipText("起始端口号 (1-65535)");
        startPortField.setBackground(new Color(240, 248, 255));
        
        endPortField = new JTextField("100", 5);
        endPortField.setToolTipText("结束端口号 (1-65535)");
        endPortField.setBackground(new Color(240, 248, 255));
        
        threadsField = new JTextField("10", 5);
        threadsField.setToolTipText("扫描线程数 (1-50)，建议10-20");
        threadsField.setBackground(new Color(240, 248, 255));
        
        resultArea = new JTextArea(18, 50);
        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        resultArea.setBackground(new Color(248, 250, 252)); // 浅灰色背景
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        
        startButton = new JButton("开始扫描");
        startButton.setBackground(new Color(76, 175, 80));
        startButton.setForeground(Color.BLACK);
        startButton.setFocusPainted(false);
        startButton.setPreferredSize(new Dimension(90, 30));
        startButton.setToolTipText("开始端口扫描");
        
        stopButton = new JButton("停止扫描");
        stopButton.setBackground(new Color(244, 67, 54));
        stopButton.setForeground(Color.BLACK);
        stopButton.setFocusPainted(false);
        stopButton.setPreferredSize(new Dimension(90, 30));
        stopButton.setEnabled(false);
        stopButton.setToolTipText("停止当前扫描");
        
        exportButton = new JButton("导出结果");
        exportButton.setBackground(new Color(156, 39, 176)); // 紫色
        exportButton.setForeground(Color.BLACK);
        exportButton.setFocusPainted(false);
        exportButton.setPreferredSize(new Dimension(100, 32));
        exportButton.setToolTipText("将扫描结果导出到文件");
        
        quickScanButton = new JButton("快速扫描");
        quickScanButton.setBackground(new Color(33, 150, 243)); // 蓝色
        quickScanButton.setForeground(Color.BLACK);
        quickScanButton.setFocusPainted(false);
        quickScanButton.setPreferredSize(new Dimension(90, 30));
        quickScanButton.setToolTipText("扫描常用端口");
        
        clearButton = new JButton("清空结果");
        clearButton.setBackground(new Color(158, 158, 158)); // 灰色
        clearButton.setForeground(Color.BLACK);
        clearButton.setFocusPainted(false);
        clearButton.setPreferredSize(new Dimension(100, 32));
        clearButton.setToolTipText("清空扫描结果");
        
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(33, 150, 243));
        progressBar.setBackground(new Color(224, 224, 224)); // 浅灰色背景
        progressBar.setString("0%");
        
        statusLabel = new JLabel("就绪 - 请输入参数并点击开始扫描");
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        statusLabel.setForeground(new Color(100, 100, 100));
        
        serviceFilterCombo = new JComboBox<>(new String[]{"全部服务", "HTTP/HTTPS", "FTP", "SSH", "数据库", "其他"});
        serviceFilterCombo.setBackground(new Color(240, 248, 255));
        serviceFilterCombo.setToolTipText("按服务类型筛选结果");
        
        openPorts = new ArrayList<>();
        portServices = new HashMap<>();
        
        // Ping测试组件
        pingHostField = new JTextField("www.baidu.com", 15);
        pingHostField.setToolTipText("输入目标主机IP地址或域名");
        pingHostField.setBackground(new Color(240, 248, 255));
        
        pingCountField = new JTextField("4", 5);
        pingCountField.setToolTipText("Ping测试次数 (1-100)");
        pingCountField.setBackground(new Color(240, 248, 255));
        
        pingResultArea = new JTextArea(18, 50);
        pingResultArea.setEditable(false);
        pingResultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        pingResultArea.setBackground(new Color(248, 250, 252));
        pingResultArea.setLineWrap(true);
        pingResultArea.setWrapStyleWord(true);
        
        pingStartButton = new JButton("开始Ping");
        pingStartButton.setBackground(new Color(76, 175, 80));
        pingStartButton.setForeground(Color.BLACK);
        pingStartButton.setFocusPainted(false);
        pingStartButton.setPreferredSize(new Dimension(90, 30));
        pingStartButton.setToolTipText("开始Ping测试");
        
        pingStopButton = new JButton("停止Ping");
        pingStopButton.setBackground(new Color(244, 67, 54));
        pingStopButton.setForeground(Color.BLACK);
        pingStopButton.setFocusPainted(false);
        pingStopButton.setPreferredSize(new Dimension(90, 30));
        pingStopButton.setEnabled(false);
        pingStopButton.setToolTipText("停止当前Ping测试");
        
        pingStatusLabel = new JLabel("就绪 - 请输入目标主机并点击开始Ping");
        pingStatusLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        pingStatusLabel.setForeground(new Color(100, 100, 100));
        
        // 选项卡面板
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        tabbedPane.setBackground(new Color(240, 248, 255));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 245, 250)); // 浅灰蓝色背景
        
        // 端口扫描面板
        JPanel scanPanel = new JPanel(new BorderLayout(10, 10));
        scanPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scanPanel.setBackground(new Color(245, 245, 250));
        
        // 顶部参数面板
        JPanel scanTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 10));
        scanTop.setBorder(BorderFactory.createTitledBorder(null, "扫描参数", 
            TitledBorder.LEFT, TitledBorder.TOP, new Font(Font.SANS_SERIF, Font.BOLD, 12)));
        scanTop.setBackground(new Color(240, 248, 255)); // 浅蓝色背景
        scanTop.add(new JLabel("目标主机:"));
        scanTop.add(hostField);
        scanTop.add(Box.createHorizontalStrut(10));
        scanTop.add(new JLabel("起始端口:"));
        scanTop.add(startPortField);
        scanTop.add(new JLabel("结束端口:"));
        scanTop.add(endPortField);
        scanTop.add(Box.createHorizontalStrut(10));
        scanTop.add(new JLabel("线程数:"));
        scanTop.add(threadsField);
        scanTop.add(Box.createHorizontalStrut(20));
        scanTop.add(startButton);
        scanTop.add(stopButton);
        scanTop.add(quickScanButton);
        
        // 工具栏面板
        JPanel toolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        toolPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        toolPanel.setBackground(new Color(240, 248, 255));
        toolPanel.add(new JLabel("服务筛选:"));
        toolPanel.add(serviceFilterCombo);
        toolPanel.add(Box.createHorizontalStrut(10));
        toolPanel.add(exportButton);
        toolPanel.add(clearButton);
        
        // 中间结果面板
        JPanel scanCenter = new JPanel(new BorderLayout(5, 5));
        scanCenter.setBorder(BorderFactory.createTitledBorder(null, "扫描结果", 
            TitledBorder.LEFT, TitledBorder.TOP, new Font(Font.SANS_SERIF, Font.BOLD, 12)));
        scanCenter.setBackground(new Color(240, 248, 255));
        JScrollPane scanScroll = new JScrollPane(resultArea);
        scanScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scanScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scanScroll.setBackground(new Color(248, 250, 252));
        scanCenter.add(scanScroll, BorderLayout.CENTER);
        
        // 底部状态面板
        JPanel scanBottom = new JPanel(new BorderLayout(5, 5));
        scanBottom.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        scanBottom.setBackground(new Color(240, 248, 255));
        scanBottom.add(progressBar, BorderLayout.CENTER);
        scanBottom.add(statusLabel, BorderLayout.SOUTH);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 5));
        
        // 使用BoxLayout垂直排列
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(new Color(245, 245, 250));
        mainContent.add(scanTop);
        mainContent.add(toolPanel);
        mainContent.add(scanCenter);
        mainContent.add(scanBottom);
        
        scanPanel.add(mainContent, BorderLayout.CENTER);
        
        // Ping测试面板
        JPanel pingPanel = new JPanel(new BorderLayout(10, 10));
        pingPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pingPanel.setBackground(new Color(245, 245, 250));
        
        // 顶部参数面板
        JPanel pingTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pingTop.setBorder(BorderFactory.createTitledBorder(null, "Ping参数", 
            TitledBorder.LEFT, TitledBorder.TOP, new Font(Font.SANS_SERIF, Font.BOLD, 12)));
        pingTop.setBackground(new Color(240, 248, 255));
        pingTop.add(new JLabel("目标主机:"));
        pingTop.add(pingHostField);
        pingTop.add(Box.createHorizontalStrut(10));
        pingTop.add(new JLabel("Ping次数:"));
        pingTop.add(pingCountField);
        pingTop.add(Box.createHorizontalStrut(20));
        pingTop.add(pingStartButton);
        pingTop.add(pingStopButton);
        
        // 中间结果面板
        JPanel pingCenter = new JPanel(new BorderLayout(5, 5));
        pingCenter.setBorder(BorderFactory.createTitledBorder(null, "Ping结果", 
            TitledBorder.LEFT, TitledBorder.TOP, new Font(Font.SANS_SERIF, Font.BOLD, 12)));
        pingCenter.setBackground(new Color(240, 248, 255));
        JScrollPane pingScroll = new JScrollPane(pingResultArea);
        pingScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        pingScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        pingScroll.setBackground(new Color(248, 250, 252));
        pingCenter.add(pingScroll, BorderLayout.CENTER);
        
        // 底部状态面板
        JPanel pingBottom = new JPanel(new BorderLayout(5, 5));
        pingBottom.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        pingBottom.setBackground(new Color(240, 248, 255));
        pingBottom.add(pingStatusLabel, BorderLayout.CENTER);
        pingStatusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 5));
        
        pingPanel.add(pingTop, BorderLayout.NORTH);
        pingPanel.add(pingCenter, BorderLayout.CENTER);
        pingPanel.add(pingBottom, BorderLayout.SOUTH);
        
        // 添加选项卡
        tabbedPane.addTab("端口扫描", scanPanel);
        tabbedPane.addTab("网络连通性测试", pingPanel);
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private void setupListeners() {
        startButton.addActionListener(e -> startScanning());
        stopButton.addActionListener(e -> stopScanning());
        pingStartButton.addActionListener(e -> startPing());
        pingStopButton.addActionListener(e -> stopPing());
        exportButton.addActionListener(e -> exportResults());
        quickScanButton.addActionListener(e -> quickScan());
        clearButton.addActionListener(e -> clearResults());
        serviceFilterCombo.addActionListener(e -> filterResults());
    }
    
    /**
     * 快速扫描常用端口
     */
    private void quickScan() {
        String host = hostField.getText().trim();
        if (host.isEmpty()) {
            host = "localhost";
            hostField.setText(host);
        }
        
        startPortField.setText(String.valueOf(COMMON_PORTS[0]));
        endPortField.setText(String.valueOf(COMMON_PORTS[COMMON_PORTS.length - 1]));
        threadsField.setText("10");
        
        resultArea.append("=== 快速扫描模式 ===\n");
        resultArea.append("将扫描以下常用端口: " + Arrays.toString(COMMON_PORTS) + "\n\n");
        
        startScanning();
    }
    
    /**
     * 清空扫描结果
     */
    private void clearResults() {
        resultArea.setText("");
        openPorts.clear();
        portServices.clear();
        progressBar.setValue(0);
        progressBar.setString("0%");
        statusLabel.setText("结果已清空");
    }
    
    /**
     * 筛选结果
     */
    private void filterResults() {
        String filter = (String) serviceFilterCombo.getSelectedItem();
        if (filter == null || filter.equals("全部服务")) {
            return;
        }
        
        // 重新显示筛选后的结果
        StringBuilder sb = new StringBuilder();
        sb.append("=== 筛选结果: ").append(filter).append(" ===\n\n");
        
        for (int port : openPorts) {
            String service = portServices.getOrDefault(port, "未知");
            boolean show = false;
            
            switch (filter) {
                case "HTTP/HTTPS":
                    show = service.contains("HTTP");
                    break;
                case "FTP":
                    show = service.equals("FTP");
                    break;
                case "SSH":
                    show = service.equals("SSH");
                    break;
                case "数据库":
                    show = service.contains("SQL") || service.contains("PostgreSQL");
                    break;
                case "其他":
                    show = !service.contains("HTTP") && !service.equals("FTP") && 
                           !service.equals("SSH") && !service.contains("SQL");
                    break;
            }
            
            if (show) {
                sb.append(String.format("端口 %-5d - %s\n", port, service));
            }
        }
        
        resultArea.setText(sb.toString());
    }
    
    /**
     * 导出扫描结果到文件
     */
    private void exportResults() {
        if (openPorts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "没有可导出的结果！", "提示", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("保存扫描结果");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        fileChooser.setSelectedFile(new java.io.File("scan_result_" + sdf.format(new Date()) + ".txt"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.File file = fileChooser.getSelectedFile();
                PrintWriter writer = new PrintWriter(new FileWriter(file));
                
                writer.println("=== 端口扫描结果 ===");
                writer.println("导出时间: " + new Date());
                writer.println("目标主机: " + hostField.getText());
                writer.println("扫描端口范围: " + startPortField.getText() + " - " + endPortField.getText());
                writer.println("开放端口数: " + openPorts.size());
                writer.println("\n开放端口列表:");
                writer.println("端口\t服务");
                writer.println("-------------------");
                
                Collections.sort(openPorts);
                for (int port : openPorts) {
                    String service = portServices.getOrDefault(port, "未知");
                    writer.println(port + "\t" + service);
                }
                
                writer.close();
                JOptionPane.showMessageDialog(this, "结果已成功导出到: " + file.getAbsolutePath(), 
                    "导出成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "导出失败: " + e.getMessage(), 
                    "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * 开始端口扫描
     */
    private void startScanning() {
        try {
            String host = hostField.getText().trim();
            if (host.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "请输入目标主机地址！", "输入错误", JOptionPane.WARNING_MESSAGE);
                hostField.requestFocus();
                return;
            }
            
            int startPort = Integer.parseInt(startPortField.getText().trim());
            int endPort = Integer.parseInt(endPortField.getText().trim());
            int threadCount = Integer.parseInt(threadsField.getText().trim());
            
            // 输入验证
            if (startPort < 1 || endPort > 65535 || startPort > endPort) {
                JOptionPane.showMessageDialog(this, 
                    "端口范围无效！\n起始端口应在1-65535之间，且起始端口应小于等于结束端口。", 
                    "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (threadCount < 1 || threadCount > 50) {
                JOptionPane.showMessageDialog(this, 
                    "线程数应在1-50之间！", "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // 初始化扫描状态
            scanning = true;
            completedTasks = 0;
            totalTasks = endPort - startPort + 1;
            openPorts.clear();
            portServices.clear();
            resultArea.setText("");
            startTime = System.currentTimeMillis();
            
            // 更新UI状态
            startButton.setEnabled(false);
            stopButton.setEnabled(true);
            exportButton.setEnabled(false);
            quickScanButton.setEnabled(false);
            progressBar.setValue(0);
            progressBar.setString("0%");
            statusLabel.setText("正在扫描 " + host + " 的端口 " + startPort + "-" + endPort + " (共" + totalTasks + "个端口)...");
            statusLabel.setForeground(new Color(33, 150, 243));
            
            // 显示开始信息
            resultArea.append("=== 开始端口扫描 ===\n");
            resultArea.append("目标主机: " + host + "\n");
            resultArea.append("端口范围: " + startPort + " - " + endPort + " (共 " + totalTasks + " 个端口)\n");
            resultArea.append("线程数: " + threadCount + "\n");
            SimpleDateFormat startSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            resultArea.append("开始时间: " + startSdf.format(new Date()) + "\n");
            resultArea.append("----------------------------------------\n");
            
            workerThreads = new Thread[threadCount];
            
            int portsPerThread = totalTasks / threadCount;
            int remainingPorts = totalTasks % threadCount;
            
            int currentStart = startPort;
            
            for (int i = 0; i < threadCount; i++) {
                int threadStart = currentStart;
                int threadEnd = currentStart + portsPerThread - 1;
                
                if (i < remainingPorts) {
                    threadEnd++;
                }
                
                if (threadEnd > endPort) {
                    threadEnd = endPort;
                }
                
                final int finalStart = threadStart;
                final int finalEnd = threadEnd;
                final int threadId = i;
                
                workerThreads[i] = new Thread(() -> scanPortRange(host, finalStart, finalEnd, threadId));
                workerThreads[i].start();
                
                currentStart = threadEnd + 1;
                if (currentStart > endPort) {
                    break;
                }
            }
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "请输入有效的数字！", "输入错误", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "启动扫描时发生错误: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            resetScanUI();
        }
    }
    
    /**
     * 扫描指定范围的端口
     */
    private void scanPortRange(String host, int startPort, int endPort, int threadId) {
        for (int port = startPort; port <= endPort && scanning; port++) {
            if (Thread.currentThread().isInterrupted() || !scanning) break;
            
            boolean isOpen = false;
            long connectTime = 0;
            try {
                long startConnect = System.currentTimeMillis();
                Socket socket = new Socket();
                socket.connect(new InetSocketAddress(host, port), 1000);
                connectTime = System.currentTimeMillis() - startConnect;
                socket.close();
                isOpen = true;
            } catch (Exception e) {
                // 端口关闭，忽略异常
            } finally {
                // 线程安全地更新进度和结果
                synchronized (this) {
                    completedTasks++;
                    final int progress = totalTasks > 0 ? (int) ((completedTasks * 100.0) / totalTasks) : 0;
                    final int finalPort = port;
                    final boolean finalIsOpen = isOpen;
                    final long finalConnectTime = connectTime;
                    
                    SwingUtilities.invokeLater(() -> {
                        progressBar.setValue(progress);
                        progressBar.setString(progress + "%");
                        if (finalIsOpen) {
                            openPorts.add(finalPort);
                            String service = PORT_SERVICE_MAP.getOrDefault(finalPort, "未知服务");
                            portServices.put(finalPort, service);
                            resultArea.append(String.format("[线程%d] 端口 %-5d 开放 - %s (响应时间: %dms)\n", 
                                threadId, finalPort, service, finalConnectTime));
                            resultArea.setCaretPosition(resultArea.getDocument().getLength());
                        }
                        // 更新状态信息（包含扫描速度）
                        long elapsed = (System.currentTimeMillis() - startTime) / 1000;
                        double speed = elapsed > 0 ? (double) completedTasks / elapsed : 0;
                        statusLabel.setText(String.format("扫描中... 已完成 %d/%d (%d%%) - 发现 %d 个开放端口 - 速度: %.1f 端口/秒", 
                            completedTasks, totalTasks, progress, openPorts.size(), speed));
                        if (completedTasks == totalTasks && scanning) {
                            finishScanning();
                        }
                    });
                }
            }
        }
    }
    
    /**
     * 停止端口扫描
     */
    private void stopScanning() {
        scanning = false;
        statusLabel.setText("正在停止扫描...");
        statusLabel.setForeground(new Color(244, 67, 54));
        
        if (workerThreads != null) {
            for (Thread thread : workerThreads) {
                if (thread != null && thread.isAlive()) {
                    thread.interrupt();
                }
            }
        }
        
        // 等待线程结束
        try {
            if (workerThreads != null) {
                for (Thread thread : workerThreads) {
                    if (thread != null) {
                        thread.join(1000);
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        SwingUtilities.invokeLater(() -> {
            resultArea.append("\n=== 扫描已停止 ===\n");
            resultArea.append("已扫描端口数: " + completedTasks + " / " + totalTasks + "\n");
            resultArea.append("发现开放端口数: " + openPorts.size() + "\n");
            statusLabel.setText("扫描已停止");
            statusLabel.setForeground(new Color(100, 100, 100));
            resetScanUI();
        });
    }
    
    /**
     * 重置扫描UI状态
     */
    private void resetScanUI() {
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        exportButton.setEnabled(true);
        quickScanButton.setEnabled(true);
        statusLabel.setText("就绪");
        statusLabel.setForeground(new Color(100, 100, 100));
    }
    
    /**
     * 完成端口扫描
     */
    private void finishScanning() {
        if (!scanning) return;
        scanning = false;
        
        long endTime = System.currentTimeMillis();
        long duration = (endTime - startTime) / 1000;
        double avgSpeed = duration > 0 ? (double) totalTasks / duration : 0;
        Collections.sort(openPorts);
        
        SwingUtilities.invokeLater(() -> {
            String result = "\n=== 扫描完成 ===\n";
            result += "扫描时间: " + duration + " 秒\n";
            result += "扫描端口数: " + totalTasks + "\n";
            result += "开放端口数: " + openPorts.size() + "\n";
            result += String.format("平均扫描速度: %.2f 端口/秒\n", avgSpeed);
            result += "\n开放端口详情:\n";
            result += "端口\t服务\n";
            result += "-------------------\n";
            
            for (int port : openPorts) {
                String service = portServices.getOrDefault(port, "未知服务");
                result += String.format("%-5d\t%s\n", port, service);
            }
            
            if (openPorts.isEmpty()) {
                result += "未发现开放端口\n";
            }
            result += "\n完成时间: " + new java.util.Date() + "\n";
            resultArea.append(result);
            statusLabel.setText(String.format("扫描完成 - 耗时 %d 秒，发现 %d 个开放端口，平均速度 %.2f 端口/秒", 
                duration, openPorts.size(), avgSpeed));
            statusLabel.setForeground(new Color(76, 175, 80));
            resetScanUI();
            progressBar.setString("100%");
        });
    }
    
    /**
     * 开始Ping测试
     */
    private void startPing() {
        try {
            String host = pingHostField.getText().trim();
            if (host.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "请输入目标主机地址！", "输入错误", JOptionPane.WARNING_MESSAGE);
                pingHostField.requestFocus();
                return;
            }
            
            int count = Integer.parseInt(pingCountField.getText().trim());
            if (count < 1 || count > 100) {
                JOptionPane.showMessageDialog(this, 
                    "Ping次数应在1-100之间！", "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // 初始化Ping状态
            pinging = true;
            pingResultArea.setText("");
            pingStartButton.setEnabled(false);
            pingStopButton.setEnabled(true);
            pingStatusLabel.setText("正在Ping " + host + "...");
            pingStatusLabel.setForeground(new Color(33, 150, 243));
            
            pingResultArea.append("=== 开始Ping测试 ===\n");
            pingResultArea.append("目标主机: " + host + "\n");
            pingResultArea.append("Ping次数: " + count + "\n");
            SimpleDateFormat pingSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            pingResultArea.append("开始时间: " + pingSdf.format(new Date()) + "\n");
            pingResultArea.append("----------------------------------------\n");
            
            final String finalHost = host;
            final int finalCount = count;
            
            pingThread = new Thread(() -> performPing(finalHost, finalCount));
            pingThread.start();
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "请输入有效的数字！", "输入错误", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "启动Ping测试时发生错误: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            resetPingUI();
        }
    }
    
    /**
     * 执行Ping测试
     */
    private void performPing(String host, int count) {
        int successCount = 0;
        int failCount = 0;
        long totalTime = 0;
        long minTime = Long.MAX_VALUE;
        long maxTime = 0;
        
        try {
            InetAddress address = InetAddress.getByName(host);
            String ip = address.getHostAddress();
            
            SwingUtilities.invokeLater(() -> {
                pingResultArea.append("正在Ping " + host + " [" + ip + "]\n\n");
            });
            
            for (int i = 1; i <= count && pinging; i++) {
                if (Thread.currentThread().isInterrupted() || !pinging) break;
                
                long startTime = System.currentTimeMillis();
                boolean reachable = address.isReachable(3000);
                long endTime = System.currentTimeMillis();
                long time = endTime - startTime;
                
                if (reachable) {
                    successCount++;
                    totalTime += time;
                    if (time < minTime) minTime = time;
                    if (time > maxTime) maxTime = time;
                    
                    final long finalTime = time;
                    SwingUtilities.invokeLater(() -> {
                        pingResultArea.append("来自 " + ip + " 的回复: 时间=" + finalTime + "ms\n");
                        pingResultArea.setCaretPosition(pingResultArea.getDocument().getLength());
                    });
                } else {
                    failCount++;
                    final int finalI = i;
                    SwingUtilities.invokeLater(() -> {
                        pingResultArea.append("请求超时 (第 " + finalI + " 次)\n");
                    });
                }
                
                if (i < count && pinging) {
                    Thread.sleep(500);
                }
            }
            
            // 显示统计信息
            final int finalSuccess = successCount;
            final int finalFail = failCount;
            final long finalMin = minTime == Long.MAX_VALUE ? 0 : minTime;
            final long finalMax = maxTime;
            final long finalAvg = successCount > 0 ? totalTime / successCount : 0;
            
            SwingUtilities.invokeLater(() -> {
                pingResultArea.append("\n=== Ping统计 ===\n");
                pingResultArea.append("已发送: " + (finalSuccess + finalFail) + "\n");
                pingResultArea.append("已接收: " + finalSuccess + "\n");
                pingResultArea.append("丢失: " + finalFail + " (" + 
                    (finalFail * 100 / (finalSuccess + finalFail)) + "% 丢失)\n");
                if (finalSuccess > 0) {
                    pingResultArea.append("最短 = " + finalMin + "ms，最长 = " + finalMax + "ms，平均 = " + finalAvg + "ms\n");
                }
                
                if (finalSuccess > 0) {
                    pingStatusLabel.setText("Ping完成 - 成功率: " + 
                        (finalSuccess * 100 / (finalSuccess + finalFail)) + "%");
                    pingStatusLabel.setForeground(new Color(76, 175, 80));
                } else {
                    pingStatusLabel.setText("Ping完成 - 目标主机不可达");
                    pingStatusLabel.setForeground(new Color(244, 67, 54));
                }
                
                pingResultArea.append("完成时间: " + new java.util.Date() + "\n");
                pingStartButton.setEnabled(true);
                pingStopButton.setEnabled(false);
            });
            
        } catch (UnknownHostException e) {
            SwingUtilities.invokeLater(() -> {
                pingResultArea.append("错误: 无法解析主机名 " + host + "\n");
                pingStatusLabel.setText("错误: 无法解析主机名");
                pingStatusLabel.setForeground(new Color(244, 67, 54));
                resetPingUI();
            });
        } catch (IOException e) {
            SwingUtilities.invokeLater(() -> {
                pingResultArea.append("错误: 网络连接失败 - " + e.getMessage() + "\n");
                pingStatusLabel.setText("错误: 网络连接失败");
                pingStatusLabel.setForeground(new Color(244, 67, 54));
                resetPingUI();
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            SwingUtilities.invokeLater(() -> {
                pingResultArea.append("\nPing测试已中断\n");
                pingStatusLabel.setText("Ping测试已中断");
                resetPingUI();
            });
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> {
                pingResultArea.append("错误: " + e.getMessage() + "\n");
                pingStatusLabel.setText("错误: " + e.getMessage());
                pingStatusLabel.setForeground(new Color(244, 67, 54));
                resetPingUI();
            });
        }
    }
    
    /**
     * 停止Ping测试
     */
    private void stopPing() {
        pinging = false;
        if (pingThread != null && pingThread.isAlive()) {
            pingThread.interrupt();
        }
        SwingUtilities.invokeLater(() -> {
            pingResultArea.append("\n=== Ping测试已停止 ===\n");
            pingStatusLabel.setText("Ping测试已停止");
            pingStatusLabel.setForeground(new Color(100, 100, 100));
            resetPingUI();
        });
    }
    
    /**
     * 重置Ping UI状态
     */
    private void resetPingUI() {
        pingStartButton.setEnabled(true);
        pingStopButton.setEnabled(false);
    }
    
    /**
     * 程序入口
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // 使用默认外观
            }
            new SimplePortScannerGUI();
        });
    }
}
