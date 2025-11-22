package common;

import java.io.Serializable;

public class VotePacket implements Serializable
   {
   private static final long serialVersionUID = 1L;
   
   // Tipos de mensagem
   public static final int TYPE_LOGIN = 1;
   public static final int TYPE_VOTE = 2;
   public static final int TYPE_RESULT = 3;
   public static final int TYPE_FAILURE = 99;
   public static final int TYPE_SUCCESS = 4;

   private int msgType;
   private String userIdCpf;
   private String candidateName;
   private String messageContent; 

   public VotePacket(int type)
      {
      this.msgType = type;
      }

   public int getMsgType() { return msgType; }
   public void setUserIdCpf(String cpf) { this.userIdCpf = cpf; }
   public String getUserIdCpf() { return userIdCpf; }
   public void setCandidateName(String name) { this.candidateName = name; }
   public String getCandidateName() { return candidateName; }
   public void setMessageContent(String msg) { this.messageContent = msg; }
   public String getMessageContent() { return messageContent; }
   }