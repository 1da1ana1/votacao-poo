package client;

import common.VotePacket;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class ClientWindow extends JFrame implements ActionListener
   {
   private static final long serialVersionUID = 1L;
   
   // Componentes da tela
   private JPanel mainPanel;
   private JTextField cpfField;
   private JRadioButton optionA;
   private JRadioButton optionB;
   private JRadioButton optionNull;
   private ButtonGroup voteGroup;
   private JButton sendButton;
   
   // IP do servidor (localhost para teste)
   private static final String SERVER_IP = "127.0.0.1";
   private static final int SERVER_PORT = 5555;

   public ClientWindow(String title)
      {
      super(title);
      setupWindow();
      setupComponents();
      }

   private void setupWindow()
      {
      this.setSize(450, 600);
      this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      this.setLocationRelativeTo(null);
      this.setResizable(false);
      }

   private void setupComponents()
      {
      // Painel Principal
      mainPanel = new JPanel(new BorderLayout(10, 10));
      mainPanel.setBackground(Color.WHITE);
      
      // Header
      JPanel headerPanel = new JPanel(new BorderLayout());
      headerPanel.setBackground(Color.WHITE);
      headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

      // Tenta carregar a Logo
      JLabel logoLabel = new JLabel();
      try 
         {
         // Tentei carregar da pasta img
         ImageIcon originalIcon = new ImageIcon(getClass().getResource("/img/logo.png"));
         Image scaledImg = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
         logoLabel.setIcon(new ImageIcon(scaledImg));
         logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
         } 
      catch (Exception e) 
         {
         System.out.println("Imagem nao encontrada: " + e.getMessage());
         logoLabel.setText("[LOGO CAT]");
         logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
         }
      headerPanel.add(logoLabel, BorderLayout.NORTH);

      // Titulo com HTML basico para centralizar
      JLabel titleLabel = new JLabel("<html><center>ELEIÇÕES GERAIS 2025<br>DA-Lim & CAT</center></html>", SwingConstants.CENTER);
      titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
      // Cor Scarlet do CAT
      titleLabel.setForeground(new Color(217, 6, 8)); 
      titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
      headerPanel.add(titleLabel, BorderLayout.SOUTH);

      mainPanel.add(headerPanel, BorderLayout.NORTH);

      // --- CENTRO: FORMULÁRIO ---
      JPanel formPanel = new JPanel(new GridLayout(0, 1, 5, 5));
      formPanel.setBackground(Color.WHITE);
      formPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

      JLabel cpfLabel = new JLabel("Digite seu CPF (apenas números):");
      cpfLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
      // Cor Cool Steel
      cpfLabel.setForeground(new Color(135, 160, 167));
      formPanel.add(cpfLabel);

      cpfField = new JTextField();
      cpfField.setFont(new Font("Monospaced", Font.PLAIN, 16));
      cpfField.setBorder(BorderFactory.createLineBorder(new Color(135, 160, 167), 2));
      cpfField.setToolTipText("Insira os 11 dígitos do CPF");
      formPanel.add(cpfField);

      formPanel.add(new JLabel(" ")); 

      JLabel voteLabel = new JLabel("Selecione sua opção:");
      voteLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
      voteLabel.setForeground(new Color(135, 160, 167));
      formPanel.add(voteLabel);

      // Criando os Botoes (sem funcao auxiliar pra ficar mais simples)
      optionA = new JRadioButton("Chapa 1 - Integração FT");
      optionA.setBackground(Color.WHITE);
      optionA.setFont(new Font("Segoe UI", Font.PLAIN, 14));
      optionA.setForeground(Color.BLACK);
      optionA.setFocusPainted(false);

      optionB = new JRadioButton("Chapa 2 - Renovação Unicamp");
      optionB.setBackground(Color.WHITE);
      optionB.setFont(new Font("Segoe UI", Font.PLAIN, 14));
      optionB.setForeground(Color.BLACK);
      optionB.setFocusPainted(false);
      
      optionNull = new JRadioButton("Voto Nulo / Branco");
      optionNull.setBackground(Color.WHITE);
      optionNull.setFont(new Font("Segoe UI", Font.PLAIN, 14));
      optionNull.setForeground(Color.BLACK);
      optionNull.setFocusPainted(false);
      
      voteGroup = new ButtonGroup();
      voteGroup.add(optionA);
      voteGroup.add(optionB);
      voteGroup.add(optionNull);

      formPanel.add(optionA);
      formPanel.add(optionB);
      formPanel.add(optionNull);

      mainPanel.add(formPanel, BorderLayout.CENTER);

      // --- RODAPÉ ---
      JPanel footerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
      footerPanel.setBackground(Color.WHITE);
      footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));

      sendButton = new JButton("CONFIRMAR VOTO");
      sendButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
      // Cor Scarlet
      sendButton.setBackground(new Color(217, 6, 8));
      sendButton.setForeground(Color.WHITE);
      sendButton.setFocusPainted(false);
      sendButton.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
      sendButton.addActionListener(this);
      footerPanel.add(sendButton);

      JLabel infoLabel = new JLabel("<html><center>Votação Presencial: FCA e FT<br>24 e 25 de Novembro de 2025</center></html>", SwingConstants.CENTER);
      infoLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
      infoLabel.setForeground(Color.BLACK);
      footerPanel.add(infoLabel);

      mainPanel.add(footerPanel, BorderLayout.SOUTH);

      this.add(mainPanel);
      }

   public void start()
      {
      this.setVisible(true);
      }

   @Override
   public void actionPerformed(ActionEvent e)
      {
      if (e.getSource() == sendButton)
         {
         sendVote();
         }
      }

   private void sendVote()
      {
      String cpf = cpfField.getText().trim();
      String selectedCandidate = null;

      if (optionA.isSelected()) selectedCandidate = "Chapa 1";
      else if (optionB.isSelected()) selectedCandidate = "Chapa 2";
      else if (optionNull.isSelected()) selectedCandidate = "Nulo";

      if (cpf.isEmpty() || selectedCandidate == null)
         {
         JOptionPane.showMessageDialog(this, "Por favor, preencha seu CPF e escolha uma opção.");
         return;
         }
      
      if (cpf.length() != 11) 
         {
         JOptionPane.showMessageDialog(this, "O CPF deve conter exatamente 11 números.", "Formato Inválido", JOptionPane.WARNING_MESSAGE);
         return;
         }

      try (Socket socket = new Socket(SERVER_IP, SERVER_PORT);
           ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
           ObjectInputStream in = new ObjectInputStream(socket.getInputStream()))
         {
         
         VotePacket myVote = new VotePacket(VotePacket.TYPE_VOTE);
         myVote.setUserIdCpf(cpf);
         myVote.setCandidateName(selectedCandidate);

         out.writeObject(myVote);
         out.flush();

         VotePacket response = (VotePacket) in.readObject();

         if (response.getMsgType() == VotePacket.TYPE_FAILURE)
            {
            JOptionPane.showMessageDialog(this, "Erro: " + response.getMessageContent(), "Falha no Voto", JOptionPane.ERROR_MESSAGE);
            }
         else
            {
            JOptionPane.showMessageDialog(this, "Sucesso: " + response.getMessageContent());
            cpfField.setText("");
            voteGroup.clearSelection();
            }
         }
      catch (Exception ex)
         {
         JOptionPane.showMessageDialog(this, "Erro de Conexão: " + ex.getMessage());
         ex.printStackTrace();
         }
      }
   }