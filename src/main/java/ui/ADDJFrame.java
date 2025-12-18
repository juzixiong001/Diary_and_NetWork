package ui;

import data.DiaryEntry;
import data.DiaryManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;
import java.util.List;

public class ADDJFrame extends JFrame implements ActionListener , KeyListener {

    JTextField titleText = new JTextField();
    JTextArea contentText = new JTextArea();

    JButton save = new JButton("保存");
    JButton cancel = new JButton("取消");

    public ADDJFrame() {
        initJFrame();
        initView();
        this.setVisible(true);
    }

    private void initView() {
        JLabel title = new JLabel("每日一记");
        title.setBounds(230, 20, 200, 50);
        title.setFont(new Font("宋体", Font.BOLD, 32));
        this.getContentPane().add(title);

        JLabel subject = new JLabel("标题");
        subject.setBounds(80, 80, 80, 35);
        subject.setFont(new Font("宋体", Font.PLAIN, 16));
        this.getContentPane().add(subject);

        JLabel content = new JLabel("内容");
        content.setBounds(80 , 135 , 80 , 35);
        content.setFont(new Font("宋体", Font.PLAIN, 16));
        this.getContentPane().add(content);

        titleText.setBounds(140, 80, 340, 35);
        titleText.setFont(new Font("宋体", Font.PLAIN, 16));
        this.getContentPane().add(titleText);

        contentText.setBounds(140, 135, 340, 370);
        contentText.setFont(new Font("宋体", Font.PLAIN, 16));
        this.getContentPane().add(contentText);

        save.setBounds(150, 550, 100, 35);
        save.setFont(new Font("宋体", Font.PLAIN, 16));
        this.getContentPane().add(save);

        cancel.setBounds(350, 550, 100, 35);
        cancel.setFont(new Font("宋体", Font.PLAIN, 16));
        this.getContentPane().add(cancel);

        save.addActionListener(this);
        cancel.addActionListener(this);

    }


    private void initJFrame() {
        this.setSize(600, 700);
        this.setTitle("每日一记(添加日记)");
        this.setAlwaysOnTop(true);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.setLayout(null);
        this.setVisible(true);
        this.addKeyListener(this);
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == save) {
            save();
        } else if (e.getSource() == cancel) {
            // 取消操作
            this.setVisible(false);
            new DataJFrame();
            System.out.println("取消按钮被点击");
        }
    }

    private void save() {
        // 保存操作
        // 1. 获取标题和内容
        String title = titleText.getText();
        String content = contentText.getText();

        // 2. 校验标题和内容是否为空
        if (title.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "标题和内容不能为空");
            return;
        }

        // 3. 从文件加载现有数据
        List<DiaryEntry> entries;
        try {
            entries = DiaryManager.loadDiaryEntries();
        } catch (IOException | ClassNotFoundException ex) {
            throw new RuntimeException(ex);
        }

        // 4. 生成新的ID（最大ID+1）
        int newId = DiaryManager.generateNewId(entries);

        // 5. 添加新的日记条目
        entries.add(new DiaryEntry(newId, title, content));

        // 6. 保存更新后的日记条目列表到文件
        try {
            DiaryManager.saveDiaryEntries(entries);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

        this.setVisible(false);
        new DataJFrame();
        System.out.println("保存按钮被点击");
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
