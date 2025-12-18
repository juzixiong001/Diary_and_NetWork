package ui;

import data.DiaryEntry;
import data.DiaryManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.*;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipError;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class DataJFrame extends JFrame implements KeyListener, ActionListener {


    JMenuItem importItem = new JMenuItem("导入");
    JMenuItem exportItem = new JMenuItem("导出");
    JButton AddButton = new JButton("添加");
    JButton AdaptButton = new JButton("修改");
    JButton DeleteButton = new JButton("删除");

    JTable table = new JTable();
    List<DiaryEntry> diaryEntries;

    public DataJFrame() {
        initJFrame();

        initJMenuBar();

        initView();

        try {
            DiaryManager.loadDiaryEntries();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private void initView() {
        JLabel title = new JLabel("每日一记");
        title.setBounds(230, 20, 200, 50);
        title.setFont(new Font("宋体", Font.BOLD, 32));
        this.getContentPane().add(title);

        //从文件加载日记数据
        try {
            diaryEntries = DiaryManager.loadDiaryEntries();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        Object[] tableTitle = {"编号", "标题", "正文"};
        Object[][] tableData = new Object[diaryEntries.size()][3];
        for (int i = 0; i < diaryEntries.size(); i++) {
            DiaryEntry entry = diaryEntries.get(i);
            tableData[i][0] = "编号 " + entry.getId();
            tableData[i][1] = entry.getTitle();
            tableData[i][2] = entry.getContent();
        }

        //定义表格组件 设置内容和标题
        table = new JTable(tableData, tableTitle);
        table.setBounds(48, 80, 500, 400);

        //创建可滚动组件，把表格放到滚动组件中间
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(48, 80, 500, 400);
        this.getContentPane().add(scrollPane);

        // 添加按钮
        AddButton.setBounds(100, 500, 100, 50);
        AddButton.setBorderPainted(false);
        AddButton.setFont(new Font("宋体", Font.PLAIN, 24));
        AddButton.addActionListener(this);

        AdaptButton.setBounds(250, 500, 100, 50);
        AdaptButton.setBorderPainted(false);
        AdaptButton.setFont(new Font("宋体", Font.PLAIN, 24));
        AdaptButton.addActionListener(this);

        DeleteButton.setBounds(400, 500, 100, 50);
        DeleteButton.setBorderPainted(false);
        DeleteButton.setFont(new Font("宋体", Font.PLAIN, 24));
        DeleteButton.addActionListener(this);

        this.getContentPane().add(AddButton);
        this.getContentPane().add(AdaptButton);
        this.getContentPane().add(DeleteButton);

    }

    private void initJMenuBar() {
        JMenuBar jMenuBar = new JMenuBar();
        
        JMenu Function = new JMenu("功能");
        
        Function.add(importItem);
        Function.add(exportItem);
        jMenuBar.add(Function);
        
        importItem.addActionListener(this);
        exportItem.addActionListener(this);
        
        this.setJMenuBar(jMenuBar);
        
        
    }

    private void initJFrame() {
        this.setSize(600, 700);
        this.setTitle("每日一记");
        this.setAlwaysOnTop(true);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.setLayout(null);
        this.addKeyListener(this);
        this.setVisible(true);
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == AddButton) {
            // 添加操作

            this.setVisible(false);
            new ADDJFrame();
            System.out.println("添加按钮被点击");
        }else if (e.getSource() == AdaptButton) {
            // 修改操作
            int index = table.getSelectedRow();
            if (index == -1) {
                JOptionPane.showMessageDialog(this, "请选择要修改的行");
                return;
            } else {
                // 获取选中行的行号、标题和正文
                String id = (String) table.getValueAt(index, 0);
                String title = (String) table.getValueAt(index, 1);
                String content = (String) table.getValueAt(index, 2);

                this.setVisible(false);
                new AdaptJFrame(id, title, content);
            }
            System.out.println("修改按钮被点击");
            System.out.println("当前选中行号: " + index);
        } else if (e.getSource() == DeleteButton) {
            // 删除操作
            int index = table.getSelectedRow();
            if(index == -1 ) {
                JOptionPane.showMessageDialog(this, "请选择要删除的行");
                return;
            } else {
                //删除选中行
                try {
                    diaryEntries = DiaryManager.loadDiaryEntries();
                } catch (IOException | ClassNotFoundException ex) {
                    throw new RuntimeException(ex);
                }
                diaryEntries.remove(index);

                //更新编号
                for (int i = 0; i < diaryEntries.size(); i++) {
                    diaryEntries.get(i).setId(i + 1);
                }

                try {
                    DiaryManager.saveDiaryEntries(diaryEntries);
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }

                this.setVisible(false);
                new DataJFrame();
            }
            System.out.println("删除按钮被点击");
            
        } else if (e.getSource() == exportItem) {
            File srcFile = new File("src\\main\\resources\\Data.txt");
            File zipFile = new File("src\\main\\resources\\data.zip");

            try (
                    FileInputStream fis = new FileInputStream(srcFile);  // 源文件输入流
                    ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))  // ZIP输出流
            ) {
                // 创建ZIP条目（压缩包内的文件名）
                ZipEntry zipEntry = new ZipEntry(srcFile.getName());
                zos.putNextEntry(zipEntry);

                byte[] buffer = new byte[1024];
                int len;
                while ((len = fis.read(buffer)) != -1) {
                    zos.write(buffer, 0, len);
                }

                zos.closeEntry();

                System.out.println("导出成功！压缩包路径：" + zipFile.getAbsolutePath());
                 JOptionPane.showMessageDialog(this, "导出成功！\n路径：" + zipFile.getAbsolutePath());

            } catch (FileNotFoundException ioe) { // 单独捕获“文件找不到”（更精准）
                System.err.println("导出失败：文件不存在 → " + ioe.getMessage());
            } catch (IOException ioe) { // 捕获所有其他IO异常（写文件、关流失败等）
                System.err.println("导出失败：IO异常 → " + ioe.getMessage());
            }

            System.out.println("导出按钮被点击");
        } else if (e.getSource() == importItem) {
            // 跨平台路径（适配Windows/Mac/Linux）
            String resourcePath = "src" + File.separator + "main" + File.separator + "resources";
            File zipSrcFile = new File(resourcePath, "data.zip");   // 源ZIP文件
            File unzipDesDir = new File(resourcePath, "unzip");     // 解压目标目录

            if (!zipSrcFile.exists() || zipSrcFile.length() == 0) {
                JOptionPane.showMessageDialog(this, "导入失败：未找到data.zip或文件为空！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // 2. 自动创建解压目录（不存在则创建）
            if (!unzipDesDir.exists()) {
                if (!unzipDesDir.mkdirs()) {
                    JOptionPane.showMessageDialog(this, "导入失败：无法创建unzip解压目录！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            byte[] buffer = new byte[1024]; // 缓冲区提升效率
            try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipSrcFile))) {
                ZipEntry zipEntry = zis.getNextEntry();

                if (zipEntry == null || zipEntry.isDirectory()) {
                    JOptionPane.showMessageDialog(this, "导入失败：data.zip内无有效文件（或仅含文件夹）！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                File targetFile = new File(unzipDesDir, zipEntry.getName());

                try (FileOutputStream fos = new FileOutputStream(targetFile)) {
                    int len;
                    while ((len = zis.read(buffer)) != -1) {
                        fos.write(buffer, 0, len);
                    }
                }

                zis.closeEntry();

                // 导入成功提示
                JOptionPane.showMessageDialog(this,
                        "导入成功！\n解压文件：" + targetFile.getName() + "\n保存路径：" + targetFile.getAbsolutePath(),
                        "导入完成",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (IOException E) {
                E.printStackTrace();
            }

            System.out.println("导入按钮被点击（单文件ZIP解压完成）");
        }

    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

}