package ui;

import data.DiaryEntry;
import data.DiaryManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.List;

public class AdaptJFrame extends JFrame implements ActionListener {

    JTextField idText = new JTextField();
    JTextField titleText = new JTextField();
    JTextArea contentText = new JTextArea();

    JButton adapt = new JButton("修改");
    JButton cancel = new JButton("取消");

    // 存储行号信息
    String rowId;

    public AdaptJFrame(String id, String title, String content) {
        this.rowId = id;
        initJFrame();
        initView();
        // 把传入的行号、标题和正文设置到文本框中
        idText.setText(id);
        titleText.setText(title);
        contentText.setText(content);
    }

    private void initView() {
        JLabel title = new JLabel("每日一记");
        title.setBounds(230, 20, 200, 50);
        title.setFont(new Font("宋体", Font.BOLD, 32));
        this.getContentPane().add(title);

        JLabel idLabel = new JLabel("行号");
        idLabel.setBounds(80, 80, 80, 35);
        idLabel.setFont(new Font("宋体", Font.PLAIN, 16));
        this.getContentPane().add(idLabel);

        idText.setBounds(140, 80, 340, 35);
        idText.setFont(new Font("宋体", Font.PLAIN, 16));
        idText.setEditable(false); // 行号不可编辑
        this.getContentPane().add(idText);

        JLabel subject = new JLabel("标题");
        subject.setBounds(80, 135, 80, 35);
        subject.setFont(new Font("宋体", Font.PLAIN, 16));
        this.getContentPane().add(subject);

        titleText.setBounds(140, 135, 340, 35);
        titleText.setFont(new Font("宋体", Font.PLAIN, 16));
        this.getContentPane().add(titleText);

        JLabel content = new JLabel("内容");
        content.setBounds(80 , 190 , 80 , 35);
        content.setFont(new Font("宋体", Font.PLAIN, 16));
        this.getContentPane().add(content);

        contentText.setBounds(140, 190, 340, 315);
        contentText.setFont(new Font("宋体", Font.PLAIN, 16));
        this.getContentPane().add(contentText);

        adapt.setBounds(150, 550, 100, 35);
        adapt.setFont(new Font("宋体", Font.PLAIN, 16));
        this.getContentPane().add(adapt);

        cancel.setBounds(350, 550, 100, 35);
        cancel.setFont(new Font("宋体", Font.PLAIN, 16));
        this.getContentPane().add(cancel);

        adapt.addActionListener(this);
        cancel.addActionListener(this);
    }

    private void initJFrame() {
        this.setSize(600, 700);
        this.setTitle("每日一记(修改日记)");
        this.setAlwaysOnTop(true);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.setLayout(null);
        this.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == adapt) {

            int id = Integer.parseInt(idText.getText().charAt(3) + "");
            String title = titleText.getText();
            String content = contentText.getText();
            if (title.isEmpty() || content.isEmpty()) {
                JOptionPane.showMessageDialog(this, "标题和内容不能为空");
                return;
            }

            List<DiaryEntry> entries;
            try {
                entries = DiaryManager.loadDiaryEntries();
            } catch (IOException | ClassNotFoundException ex) {
                throw new RuntimeException(ex);
            }

            for (DiaryEntry entry : entries) {
                if (entry.getId() == id) {
                    entry.setTitle(title);
                    entry.setContent(content);
                    break;
                }
            }

            try {
                DiaryManager.saveDiaryEntries(entries);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }

            this.setVisible(false);
            new DataJFrame();
            System.out.println("修改");
        } else if (e.getSource() == cancel) {
                this.setVisible(false);
                new DataJFrame();
            System.out.println("取消");
        }
    }
}