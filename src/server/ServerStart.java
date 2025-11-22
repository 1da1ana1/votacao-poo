package server;

import javax.swing.SwingUtilities;

public class ServerStart implements Runnable
   {
   public static void main(String[] args)
      {
      System.out.println("Server is starting...");
      try
         {
         SwingUtilities.invokeLater(new ServerStart());
         }
      catch (Exception exceptionValue)
         {
         exceptionValue.printStackTrace();
         }
      }

   @Override
   public void run()
      {
      ServerWindow myServer = new ServerWindow("Distributed Voting Server - 2025");
      myServer.startServerLogic(); 
      }
   }