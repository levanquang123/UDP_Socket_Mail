import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.*;

public class MailClient extends JFrame {
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 9000;

    private DatagramSocket clientSocket;
    private InetAddress serverAddress;

    private JTextArea outputArea;
    private JTextField inputField1, inputField2;

    public MailClient() {
        try {
            clientSocket = new DatagramSocket();
            serverAddress = InetAddress.getByName(SERVER_HOST);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Cannot connect to server!");
            System.exit(1);
        }

        setTitle("UDP Mail Client");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- Panel trên: nhập dữ liệu ---
        JPanel inputPanel = new JPanel(new GridLayout(2, 2));
        inputPanel.add(new JLabel("Receiver: "));
        inputField1 = new JTextField();
        inputPanel.add(inputField1);
        inputPanel.add(new JLabel("Content: "));
        inputField2 = new JTextField();
        inputPanel.add(inputField2);
        add(inputPanel, BorderLayout.NORTH);

        // --- Khu vực hiển thị kết quả ---
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(outputArea);
        add(scroll, BorderLayout.CENTER);

        // --- Các nút chức năng ---
        JPanel buttonPanel = new JPanel();
        JButton btnCreate = new JButton("Create Account");
        JButton btnSend = new JButton("Send Email");
        JButton btnLogin = new JButton("Login");
        JButton btnExit = new JButton("Exit");

        buttonPanel.add(btnCreate);
        buttonPanel.add(btnSend);
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnExit);
        add(buttonPanel, BorderLayout.SOUTH);

        // --- Action cho từng nút ---
        btnCreate.addActionListener(e -> {
            String username = inputField1.getText().trim();
            if (!username.isEmpty()) {
                sendRequest("CREATE " + username);
            } else {
                appendOutput("Please enter username in Field 1.");
            }
        });

        btnSend.addActionListener(e -> {
            String toUser = inputField1.getText().trim();
            String content = inputField2.getText().trim();
            if (!toUser.isEmpty() && !content.isEmpty()) {
                sendRequest("SEND " + toUser + " " + content);
            } else {
                appendOutput("Please enter receiver (Field 1) and content (Field 2).");
            }
        });

        btnLogin.addActionListener(e -> {
            String username = inputField1.getText().trim();
            if (!username.isEmpty()) {
                sendRequest("LOGIN " + username);
            } else {
                appendOutput("Please enter username in Field 1.");
            }
        });

        btnExit.addActionListener(e -> {
            clientSocket.close();
            System.exit(0);
        });
    }

    private void sendRequest(String request) {
        try {
            byte[] sendBuffer = request.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(sendBuffer, sendBuffer.length, serverAddress, SERVER_PORT);
            clientSocket.send(sendPacket);

            byte[] receiveBuffer = new byte[4096];
            DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
            clientSocket.receive(receivePacket);

            String response = new String(receivePacket.getData(), 0, receivePacket.getLength());
            appendOutput("Server: " + response);
        } catch (Exception e) {
            appendOutput("Error: " + e.getMessage());
        }
    }

    private void appendOutput(String msg) {
        outputArea.append(msg + "\n");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MailClient().setVisible(true);
        });
    }
}
