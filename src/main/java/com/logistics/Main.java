package com.logistics;

import com.logistics.gui.GameWindow;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== 物流网络统筹游戏 ===");
        System.out.println("正在启动游戏...");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("无法设置系统外观: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            GameWindow window = new GameWindow();
            System.out.println("游戏窗口已创建！");
            System.out.println("游戏说明：");
            System.out.println("1. 点击'开始'按钮启动游戏循环");
            System.out.println("2. 使用顶部工具栏选择操作模式");
            System.out.println("3. 添加工厂(绿色)、商场(蓝色)和枢纽(橙色)节点");
            System.out.println("4. 使用'添加连接'模式依次点击两个节点创建连接");
            System.out.println("5. 注意应对随机出现的灾害事件");
            System.out.println("6. 查看右侧信息栏了解操作日志和当前状态");
        });
    }
}
