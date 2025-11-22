package client;

import javax.swing.SwingUtilities;

public class ClientStart implements Runnable
   {
   public static void main(String[] args)
      {
      try
         {
         SwingUtilities.invokeLater(new ClientStart());
         }
      catch (Exception exceptionValue)
         {
         exceptionValue.printStackTrace();
         }
      }

   @Override
   public void run()
      {
      ClientWindow app = new ClientWindow("Voting Client System");
      
      app.start();
      }
   }