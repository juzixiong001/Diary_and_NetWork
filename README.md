## NetWork项目说明文档

### 一、项目概述

本项目为 **网络诊断与分析工具**，主要面向局域网/互联网基础排错与教学实验场景。  
工具集成了 **端口扫描** 与 **网络连通性测试（Ping）** 两大核心功能，并在此基础上扩展了多项创新功能，例如快速扫描常用端口、端口服务识别、扫描结果导出以及结果筛选和扫描速度统计等，能够较全面地展示 Java 在 GUI、多线程、网络编程和文件 IO 等方面的综合应用能力。

### 二、功能说明

#### 1. 端口扫描功能

- **目标主机配置**  
  - 在“端口扫描”页签中输入目标主机 IP 或域名（例如：`localhost`、`192.168.1.1`、`www.example.com`）。

- **端口范围配置**  
  - 起始端口、结束端口均可自定义，范围为 \\(1\\sim 65535\\)，程序会进行合法性检查。

- **多线程扫描**  
  - 用户可设置线程数（1–50），程序会将端口区间平均划分到多个线程中并行扫描，提高效率。

- **进度与统计信息**  
  - 底部进度条实时显示扫描百分比。  
  - 状态栏显示已扫描端口数、发现的开放端口数和当前扫描速度（端口/秒）。  
  - 扫描结束后，给出总扫描时间、平均扫描速度、开放端口数量及详细列表。

- **结果展示**  
  - 中部文本区域按行输出扫描日志，比如：  
    ` [线程2] 端口 80 开放 - HTTP (响应时间: 10ms)`  
  - 支持自动滚动到最新一行，便于观察实时结果。

- **扫描控制**  
  - “开始扫描”：启动一次新的扫描任务。  
  - “停止扫描”：安全地中止当前扫描（中断线程，并输出已完成的统计信息）。

#### 2. 网络连通性测试（Ping）

- **目标主机与次数配置**  
  - 在“网络连通性测试”页签中输入目标主机地址和 Ping 次数（1–100）。

- **结果展示**  
  - 每次 Ping 的结果会显示在文本区域中，包括每次往返时间，超时时会给出“请求超时 (第 n 次)”提示。

- **统计信息**  
  - Ping 结束后显示：  
    - 已发送/已接收/丢失包数  
    - 丢包率  
    - 最短、最长、平均往返时间  
  - 状态栏提示整体连通性（例如“Ping完成 - 成功率: 75%”）。

- **控制**  
  - “开始Ping”：启动 Ping 测试。  
  - “停止Ping”：中断测试，并在结果区域给出“Ping测试已停止”提示。

#### 3. 创新功能总结

- **快速扫描常用端口**  
  - 一键启用预置的常用端口列表（21, 22, 23, 25, 53, 80, 110, 143, 443, 3306, 3389, 5432, 8080, 8443），便于快速排查常见服务。

- **端口服务识别**  
  - 通过端口号与服务名的映射表（`Map<Integer, String>`），在结果中展示每个开放端口对应的常见服务，例如 HTTP、HTTPS、FTP、SSH、MySQL 等。

- **扫描结果导出**  
  - 可将端口扫描的统计结果和开放端口列表导出到文本文件，便于提交报告或后续分析。

- **结果筛选功能**  
  - 提供服务类型下拉筛选（如“HTTP/HTTPS”“FTP”“SSH”“数据库”“其他”），可以只查看感兴趣类型的开放端口。

- **扫描速度统计**  
  - 实时显示当前扫描速度（端口/秒），并在扫描完成后计算平均速度，帮助分析多线程参数设置的效果。

### 三、运行方法

#### 1. 使用命令行运行

假设当前目录为项目根目录 `Diary`：

```bash
cd src/main/java
javac -encoding UTF-8 NetWork/SimplePortScannerGUI.java
java NetWork.SimplePortScannerGUI
```

说明：
- 编译时指定 `-encoding UTF-8`，避免中文注释和字符串导致编码错误。
- 运行时使用 **包名 + 类名**：`NetWork.SimplePortScannerGUI`。

#### 2. 使用 IDE 运行（Eclipse / IDEA 等）

1. 将项目导入 IDE。  
2. 确认源码编码为 UTF-8。  
3. 在包 `NetWork` 下找到 `SimplePortScannerGUI` 类。  
4. 右键该类，选择 “Run” 或 “运行 main 方法” 即可。

### 四、界面与交互说明

- 主窗口标题为“网络诊断与分析工具”，包含两个选项卡：  
  - “端口扫描”  
  - “网络连通性测试”
- 颜色整体采用浅灰+浅蓝配色，输入框使用浅蓝背景，结果区域使用浅灰背景。  
- 所有按钮文本为深色字体，与背景形成高对比度，提升可读性。  
- 顶部参数区 + 工具栏 + 结果区 + 状态条分层清晰，用户只需从上到下依次设置参数、点击按钮、观察结果即可。

---

## 技术设计文档

### 一、总体结构设计

#### 1. 模块划分

项目主要由一个核心类 `SimplePortScannerGUI` 构成，但内部采用清晰的模块化设计：

- **界面层（UI）**  
  - `initComponents()`：初始化所有组件（文本框、按钮、进度条等）。  
  - `setupLayout()`：负责整体布局（BorderLayout + FlowLayout + BoxLayout），组织参数区、结果区和状态区。  
  - `setupListeners()`：为各个按钮绑定事件（ActionListener），将用户操作委托给业务逻辑方法。

- **业务逻辑层**  
  - 端口扫描相关方法：`startScanning()`、`scanPortRange(...)`、`stopScanning()`、`finishScanning()`、`quickScan()`。  
  - Ping 测试相关方法：`startPing()`、`performPing(...)`、`stopPing()`。  
  - 工具方法：`exportResults()`、`filterResults()`、`clearResults()`、`resetScanUI()`、`resetPingUI()` 等。

- **数据与状态管理**  
  - 扫描状态：`scanning`、`completedTasks`、`totalTasks`、`startTime`。  
  - 结果数据：`openPorts`（开放端口列表）、`portServices`（端口到服务名的映射）。  
  - Ping 状态：`pinging`、`pingThread`。

#### 2. 关键类与成员

- 核心窗口类：`SimplePortScannerGUI extends JFrame`  
  - 承担 GUI 初始化与事件调度。  
  - 内部封装端口扫描和 Ping 测试的业务逻辑。

- 线程控制：  
  - `Thread[] workerThreads`：端口扫描线程数组。  
  - `Thread pingThread`：Ping 测试后台线程。

### 二、关键算法与实现说明

#### 1. 多线程端口扫描算法

**目标**：在给定端口区间 `[startPort, endPort]` 内，使用指定数量的线程并行检测端口是否开放。

**核心思路**：

1. 计算总端口数：
   \\[
   totalTasks = endPort - startPort + 1
   \\]
2. 根据线程数 `threadCount` 进行区间划分，每个线程处理一段连续端口。  
3. 每个线程依次尝试连接自己负责区间中的每个端口，超时时间为 1000ms。  
4. 连接成功表示端口开放，记录端口号与估计服务名；无响应则视为关闭。  
5. 使用 `synchronized (this)` 保护 `completedTasks` 和 `openPorts` 等共享状态，并通过 `SwingUtilities.invokeLater(...)` 安全更新 Swing 组件。

**伪代码示例：**

```java
for (int port = startPort; port <= endPort && scanning; port++) {
    boolean isOpen = false;
    try {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), 1000);
        socket.close();
        isOpen = true;
    } catch (Exception ignore) {
        // 端口关闭或连接失败
    } finally {
        synchronized (this) {
            completedTasks++;
            int progress = (int) (completedTasks * 100.0 / totalTasks);
            int finalPort = port;
            boolean finalIsOpen = isOpen;

            SwingUtilities.invokeLater(() -> {
                progressBar.setValue(progress);
                progressBar.setString(progress + "%");
                if (finalIsOpen) {
                    openPorts.add(finalPort);
                    String service = PORT_SERVICE_MAP.getOrDefault(finalPort, "未知服务");
                    resultArea.append("端口 " + finalPort + " 开放 - " + service + "\n");
                }
            });
        }
    }
}
```

**技术要点：**

- 使用 `Socket.connect(InetSocketAddress, timeout)` 检测端口是否开放。  
- 使用 `volatile` + `synchronized` 确保多线程下状态一致。  
- 所有 Swing 组件更新都通过 `SwingUtilities.invokeLater` 在事件分发线程（EDT）中执行，保证线程安全。

#### 2. 扫描速度统计算法

在扫描过程中记录起始时间 `startTime`，每次更新完成任务数 `completedTasks` 后，计算已用时间与速度：

```java
long elapsed = (System.currentTimeMillis() - startTime) / 1000;
double speed = elapsed > 0 ? (double) completedTasks / elapsed : 0.0;
statusLabel.setText(
    String.format("扫描中... 已完成 %d/%d (%d%%) - 发现 %d 个开放端口 - 速度: %.1f 端口/秒",
        completedTasks, totalTasks, progress, openPorts.size(), speed)
);
```

扫描结束后再计算平均速度：

```java
long endTime = System.currentTimeMillis();
long duration = (endTime - startTime) / 1000;
double avgSpeed = duration > 0 ? (double) totalTasks / duration : 0.0;
```

#### 3. 端口服务识别与结果筛选

**服务映射表：**

```java
private static final Map<Integer, String> PORT_SERVICE_MAP = new HashMap<>();
static {
    PORT_SERVICE_MAP.put(80,  "HTTP");
    PORT_SERVICE_MAP.put(443, "HTTPS");
    PORT_SERVICE_MAP.put(21,  "FTP");
    PORT_SERVICE_MAP.put(22,  "SSH");
    PORT_SERVICE_MAP.put(3306,"MySQL");
    // ... 其他常见端口
}
```

扫描时，一旦发现端口开放，就从映射表中查找对应服务名，并存入 `portServices`：

```java
String service = PORT_SERVICE_MAP.getOrDefault(finalPort, "未知服务");
portServices.put(finalPort, service);
```

服务筛选时，根据下拉框选择的类型，仅输出匹配的端口行，从而实现结果过滤展示。

#### 4. Ping 连通性测试算法

**思路**：

1. 使用 `InetAddress.getByName(host)` 获取目标主机地址。  
2. 循环 `count` 次，每次调用 `isReachable(timeout)` 测试目标是否可达。  
3. 统计成功次数、失败次数以及每次往返时间，记录最短、最长与平均值。  
4. 将结果通过 `SwingUtilities.invokeLater` 输出到 UI。

关键代码逻辑示例：

```java
InetAddress address = InetAddress.getByName(host);
for (int i = 1; i <= count && pinging; i++) {
    long start = System.currentTimeMillis();
    boolean reachable = address.isReachable(3000);
    long time = System.currentTimeMillis() - start;

    if (reachable) {
        successCount++;
        totalTime += time;
        minTime = Math.min(minTime, time);
        maxTime = Math.max(maxTime, time);
    } else {
        failCount++;
    }
}
```

**异常处理**：

- `UnknownHostException`：主机名无法解析，提示“错误: 无法解析主机名”。  
- `IOException`：网络异常，提示“错误: 网络连接失败”。  
- `InterruptedException`：线程被中断时停止循环，并在 UI 上提示测试已中断。

#### 5. 扫描结果导出

使用 `JFileChooser` 让用户选择保存路径，再用 `PrintWriter` 将结果写入文本文件：

```java
JFileChooser fileChooser = new JFileChooser();
SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
fileChooser.setSelectedFile(new File("scan_result_" + sdf.format(new Date()) + ".txt"));

if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
    File file = fileChooser.getSelectedFile();
    try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
        writer.println("=== 端口扫描结果 ===");
        writer.println("导出时间: " + new Date());
        writer.println("目标主机: " + hostField.getText());
        // 依次写入开放端口及服务信息
    }
}
```

### 三、健壮性与异常处理设计

- 对所有用户输入（端口范围、线程数、Ping 次数等）进行严格的范围检查与格式校验。  
- 捕获网络层异常，统一转化为用户可理解的错误提示，而不会导致程序崩溃。  
- 停止扫描 / Ping 时，通过中断线程并适当 `join`，确保资源被正确释放。  
- 所有 UI 更新均在事件分发线程执行，避免因线程问题导致界面卡死或异常。

### 四、可扩展性说明

- 若需新增功能（如：Traceroute、HTTP 请求测试、带宽测试等），可以在现有 `JTabbedPane` 上添加新的页签，并仿照端口扫描与 Ping 的模式封装业务逻辑。  
- 端口服务映射表 `PORT_SERVICE_MAP` 可轻松扩展和外置化，例如从配置文件加载，以支持更多协议和自定义服务。  
- 扫描结果导出目前采用纯文本方式，后续可以扩展为 CSV/JSON 格式，方便导入其他分析工具。

