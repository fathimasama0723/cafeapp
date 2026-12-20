/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package view;
import javax.swing.*;
import java.sql.*;
import dao.ConnectionProvider;
import dao.PasswordUtil;

public class ForgetPassword extends JFrame {
    JTextField txtEmail = new JTextField();
    JLabel lblQuestion = new JLabel("Question inga varum");
    JTextField txtAnswer = new JTextField();
    JPasswordField txtNewPassword = new JPasswordField();
    JButton btnSearch = new JButton("Search");
    JButton btnUpdate = new JButton("Update");

    public ForgetPassword() {
        setTitle("Forgot Password");
        setSize(450, 400);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel l1 = new JLabel("Email");
        l1.setBounds(50, 40, 120, 30);
        txtEmail.setBounds(180, 40, 200, 30);
        btnSearch.setBounds(180, 80, 100, 30);
        btnSearch.addActionListener(e -> search());

        JLabel l2 = new JLabel("Question");
        l2.setBounds(50, 130, 120, 30);
        lblQuestion.setBounds(180, 130, 200, 30);

        JLabel l3 = new JLabel("Answer");
        l3.setBounds(50, 170, 120, 30);
        txtAnswer.setBounds(180, 170, 200, 30);

        JLabel l4 = new JLabel("New Password");
        l4.setBounds(50, 210, 120, 30);
        txtNewPassword.setBounds(180, 210, 200, 30);

        btnUpdate.setBounds(180, 260, 100, 30);
        btnUpdate.addActionListener(e -> updatePass());

        add(l1); add(txtEmail); add(btnSearch);
        add(l2); add(lblQuestion);
        add(l3); add(txtAnswer);
        add(l4); add(txtNewPassword);
        add(btnUpdate);
        setVisible(true);
    }

    void search() {
        try {
            Connection con = ConnectionProvider.getCon();
            PreparedStatement pst = con.prepareStatement("SELECT security_question FROM users WHERE email = ?");
            pst.setString(1, txtEmail.getText());
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                lblQuestion.setText(rs.getString("security_question"));
            } else {
                JOptionPane.showMessageDialog(null, "Email not found!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
        }
    }

    void updatePass() {
        try {
            Connection con = ConnectionProvider.getCon();
            String answerHashed = PasswordUtil.hash(txtAnswer.getText());
            PreparedStatement pst = con.prepareStatement("SELECT * FROM users WHERE email = ? AND answer_hash = ?");
            pst.setString(1, txtEmail.getText());
            pst.setString(2, answerHashed);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                String passHashed = PasswordUtil.hash(new String(txtNewPassword.getPassword()));
                PreparedStatement pst2 = con.prepareStatement("UPDATE users SET password_hash = ? WHERE email = ?");
                pst2.setString(1, passHashed);
                pst2.setString(2, txtEmail.getText());
                pst2.executeUpdate();
                JOptionPane.showMessageDialog(null, "Password Updated!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(null, "Wrong Answer!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
        }
    }

    public static void main(String[] args) {
        new ForgetPassword();
    }
}

