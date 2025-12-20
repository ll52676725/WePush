package com.fangxuele.tool.push.ui.dialog;

import com.fangxuele.tool.push.App;
import com.fangxuele.tool.push.dao.TUserMapper;
import com.fangxuele.tool.push.domain.TUser;
import com.fangxuele.tool.push.util.UserHolder;
import com.formdev.flatlaf.FlatClientProperties;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * <pre>
 * 登录对话框
 * </pre>
 *
 * @author AI Assistant
 * @since 2024/8/20
 */
@Slf4j
public class LoginDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton cancelButton;
    private JLabel messageLabel;

    private TUserMapper userMapper;

    public LoginDialog(Frame owner, boolean modal) {
        super(owner, modal);
        initComponents();
        init();
    }

    private void init() {
        userMapper = App.sqlSession.getMapper(TUserMapper.class);
        setTitle("登录 - WePush");
        setSize(400, 250);
        setLocationRelativeTo(getOwner());

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doLogin();
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                System.exit(0);
            }
        });

        // 支持 Enter 键登录
        passwordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doLogin();
            }
        });
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("用户名和密码不能为空");
            messageLabel.setForeground(Color.RED);
            return;
        }

        TUser user = userMapper.selectByUsername(username);
        if (user == null) {
            messageLabel.setText("用户名不存在");
            messageLabel.setForeground(Color.RED);
            return;
        }

        if (user.getStatus() == 0) {
            messageLabel.setText("用户已被禁用");
            messageLabel.setForeground(Color.RED);
            return;
        }

        // 简单的密码验证（实际项目中应该使用加密）
        if (user.getPassword().equals(password)) {
            UserHolder.setCurrentUser(user);
            messageLabel.setText("登录成功");
            messageLabel.setForeground(Color.GREEN);
            
            log.info("用户登录成功: {}", username);
            
            dispose();
        } else {
            messageLabel.setText("密码错误");
            messageLabel.setForeground(Color.RED);
        }
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel usernameLabel = new JLabel("用户名:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(usernameLabel, gbc);

        usernameField = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 0;
        mainPanel.add(usernameField, gbc);

        JLabel passwordLabel = new JLabel("密码:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(passwordLabel, gbc);

        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(passwordField, gbc);

        messageLabel = new JLabel("");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        mainPanel.add(messageLabel, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        loginButton = new JButton("登录");
        cancelButton = new JButton("取消");
        buttonPanel.add(loginButton);
        buttonPanel.add(cancelButton);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(mainPanel, BorderLayout.CENTER);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);

        // 设置 FlatLaf 样式
        mainPanel.putClientProperty(FlatClientProperties.STYLE, "background: #f0f0f0");
    }

    /**
     * 显示登录对话框并等待用户登录
     *
     * @param owner 父窗口
     * @return true-登录成功，false-登录失败
     */
    public static boolean showLogin(Frame owner) {
        LoginDialog dialog = new LoginDialog(owner, true);
        dialog.setVisible(true);
        return UserHolder.isLoggedIn();
    }
}
