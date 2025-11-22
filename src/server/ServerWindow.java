package server;

import common.VotePacket;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class ServerWindow extends JFrame 
   {
   private static final long serialVersionUID = 1L;
   private static final int PORT = 5555;

   private JTextArea logArea;
   private JPanel mainPanel;
   private JLabel statusLabel;

   // Dados em memoria
   private Set<String> votersCpfList;
   private Map<String, Integer> candidatesResults;

   public ServerWindow(String title) 
      {
      super(title);

      votersCpfList = new HashSet<>();
      candidatesResults = new HashMap<>();
      
      // Inicializa os candidatos com 0 votos
      candidatesResults.put("Chapa 1", 0);
      candidatesResults.put("Chapa 2", 0);
      candidatesResults.put("Nulo", 0);

      setupWindow();
      setupComponents();
      this.setVisible(true);
      }

   private void setupWindow() 
      {
      this.setSize(600, 400);
      this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      this.setLayout(new BorderLayout());
      this.setLocationRelativeTo(null);
      }

   private void setupComponents() 
      {
      mainPanel = new JPanel();
      mainPanel.setLayout(new BorderLayout());

      // Cor Vermelha do CAT
      mainPanel.setBackground(new Color(217, 6, 8));

      logArea = new JTextArea();
      logArea.setEditable(false);
      logArea.setFont(new Font("Consolas", Font.PLAIN, 14));
      logArea.setBackground(Color.BLACK);
      logArea.setForeground(new Color(135, 160, 167)); // Cool Steel
      logArea.setCaretColor(Color.RED);

      JScrollPane scroll = new JScrollPane(logArea);
      scroll.setBorder(null);
      mainPanel.add(scroll, BorderLayout.CENTER);

      statusLabel = new JLabel(" Servidor de Votação CAT - Status: Aguardando conexões...");
      statusLabel.setOpaque(true);
      statusLabel.setBackground(new Color(50, 50, 50));
      statusLabel.setForeground(Color.WHITE);
      statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
      statusLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 5));

      mainPanel.add(statusLabel, BorderLayout.SOUTH);
      
      this.add(mainPanel);
      }

   public void appendLog(String text) 
      {
      SwingUtilities.invokeLater(() -> 
         {
         logArea.append(text + "\n");
         // Rola para baixo automatico
         logArea.setCaretPosition(logArea.getDocument().getLength());
         });
      }

   public void startServerLogic() 
      {
      new Thread(() -> 
         {
         try (ServerSocket serverSocket = new ServerSocket(PORT)) 
            {
            appendLog("Server listening on port: " + PORT);
            statusLabel.setText("Status: Running on port " + PORT);

            while (true) 
               {
               Socket clientSocket = serverSocket.accept();
               appendLog("New connection from: " + clientSocket.getInetAddress());
               // Thread para atender o cliente
               new Thread(new ClientHandler(clientSocket, this)).start();
               }
            } 
         catch (Exception e) 
            {
            appendLog("Critical Error: " + e.getMessage());
            e.printStackTrace();
            }
         }).start();
      }

   // Classe interna para tratar conexao
   private class ClientHandler implements Runnable 
      {
      private Socket myListenedSocket;
      private ServerWindow guiRef;

      public ClientHandler(Socket socket, ServerWindow gui) 
         {
         this.myListenedSocket = socket;
         this.guiRef = gui;
         }

      @Override
      public void run() 
         {
         ObjectOutputStream out = null;
         ObjectInputStream in = null;
         try 
            {
            out = new ObjectOutputStream(myListenedSocket.getOutputStream());
            in = new ObjectInputStream(myListenedSocket.getInputStream());

            VotePacket received = (VotePacket) in.readObject();

            if (received.getMsgType() == VotePacket.TYPE_VOTE) 
               {
               String cpf = received.getUserIdCpf();
               String vote = received.getCandidateName();

               if (cpf == null || cpf.length() != 11) 
                  {
                  VotePacket response = new VotePacket(VotePacket.TYPE_FAILURE);
                  response.setMessageContent("Invalid CPF format.");
                  out.writeObject(response);
                  } 
               else
                  {
                  // Sincroniza para evitar erro de contagem
                  synchronized (guiRef) 
                     {
                     if (votersCpfList.contains(cpf)) 
                        {
                        guiRef.appendLog("Denied: CPF " + cpf + " already voted.");
                        VotePacket response = new VotePacket(VotePacket.TYPE_FAILURE);
                        response.setMessageContent("Voce ja votou nesta eleicao!");
                        out.writeObject(response);
                        } 
                     else 
                        {
                        votersCpfList.add(cpf);
                        
                        // Logica manual de contagem (mais simples)
                        if(candidatesResults.containsKey(vote))
                           {
                           int oldVal = candidatesResults.get(vote);
                           candidatesResults.put(vote, oldVal + 1);
                           }
                        else
                           {
                           candidatesResults.put(vote, 1);
                           }

                        guiRef.appendLog("Vote accepted for " + vote + " from CPF " + cpf);
                        guiRef.appendLog("Parcial: " + candidatesResults.toString());

                        VotePacket response = new VotePacket(VotePacket.TYPE_SUCCESS);
                        response.setMessageContent("Voto confirmado com sucesso.");
                        out.writeObject(response);
                        }
                     }
                  }
               }
            } 
         catch (Exception e) 
            {
            guiRef.appendLog("Client error: " + e.getMessage());
            } 
         finally 
            {
            try 
               {
               myListenedSocket.close();
               } 
            catch (Exception e) 
               {
               // ignora erro de fechamento
               }
            }
         }
      }
   }