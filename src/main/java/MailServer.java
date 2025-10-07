import java.io.*;
import java.net.*;
import java.util.*;

public class MailServer {
    private static final int PORT = 9000;
    private static final String MAILBOX_DIR =
            "D:\\network_programming\\UDP_Socket\\src\\main\\java\\mailboxes";

    public static void main(String[] args) {
        try {
            DatagramSocket serverSocket = new DatagramSocket(PORT);
            System.out.println("Mail Server is running on port " + PORT);

            File mailboxRoot = new File(MAILBOX_DIR);
            if (!mailboxRoot.exists()) mailboxRoot.mkdirs();

            byte[] receiveBuffer = new byte[4096];

            while (true) {
                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                serverSocket.receive(receivePacket);

                String request = new String(receivePacket.getData(), 0, receivePacket.getLength());
                InetAddress clientAddress = receivePacket.getAddress();
                int clientPort = receivePacket.getPort();

                String response = handleRequest(request);

                byte[] sendBuffer = response.getBytes();
                DatagramPacket sendPacket = new DatagramPacket(sendBuffer, sendBuffer.length, clientAddress, clientPort);
                serverSocket.send(sendPacket);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String handleRequest(String request) {
        try {
            String[] parts = request.split(" ", 3);
            String command = parts[0];

            switch (command) {
                case "CREATE":
                    return createAccount(parts[1]);
                case "SEND":
                    return sendEmail(parts[1], parts[2]);
                case "LOGIN":
                    return listEmails(parts[1]);
                default:
                    return "ERROR: Unknown command";
            }
        } catch (Exception e) {
            return "ERROR: Invalid request format";
        }
    }

    private static String createAccount(String username) throws IOException {
        File userDir = new File(MAILBOX_DIR, username);
        if (!userDir.exists()) {
            userDir.mkdirs();
            File welcome = new File(userDir, "new_email.txt");
            try (FileWriter fw = new FileWriter(welcome)) {
                fw.write("Thank you for using this service. We hope that you will feel comfortable...");
            }
            return "Account '" + username + "' created successfully.";
        } else {
            return "Account '" + username + "' already exists.";
        }
    }

    private static String sendEmail(String toUser, String content) throws IOException {
        File userDir = new File(MAILBOX_DIR, toUser);
        if (!userDir.exists()) {
            return "ERROR: Account '" + toUser + "' does not exist.";
        }
        int count = Objects.requireNonNull(userDir.list()).length;
        File emailFile = new File(userDir, "email_" + (count + 1) + ".txt");
        try (FileWriter fw = new FileWriter(emailFile)) {
            fw.write(content);
        }
        return "Email sent to '" + toUser + "'.";
    }

    private static String listEmails(String username) {
        File userDir = new File(MAILBOX_DIR, username);
        if (!userDir.exists()) {
            return "ERROR: Account '" + username + "' does not exist.";
        }
        StringBuilder sb = new StringBuilder("Emails of " + username + ":\n");
        for (String file : Objects.requireNonNull(userDir.list())) {
            sb.append(file).append("\n");
        }
        return sb.toString();
    }
}
