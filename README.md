# Sistema de Votação Distribuída - POO II

Projeto desenvolvido para a disciplina de Programação Orientada a Objetos II (Si400).
Simula um sistema de urna eletrônica distribuída (Cliente-Servidor) via TCP/IP.

## 🚀 Como Rodar

Para executar o projeto no VS Code, siga **estritamente** esta ordem:

### 1. Iniciar o Servidor (Obrigatório ser o primeiro)
1. Abra o arquivo `src/server/ServerStart.java`.
2. Clique em **Run** (ou no botão de Play ▷).
3. Aguarde a mensagem no terminal: `Server listening on port: 5555`.
4. **Não feche** esse terminal.

### 2. Iniciar o Cliente (Eleitor)
1. Com o servidor rodando, abra o arquivo `src/client/ClientStart.java`.
2. Clique em **Run** (ou no botão de Play ▷).
3. A janela de votação abrirá.
4. Digite o CPF (apenas números) e vote.

### 3. Testando Múltiplos Votos
Para simular várias pessoas votando ao mesmo tempo:
* Rode o `ClientStart.java` novamente sem fechar o anterior.
* Uma nova janela abrirá. Use um CPF diferente para votar.

---

## ⚙️ Configuração para 2 Computadores (Opcional)
Para rodar em rede (um PC sendo Servidor e outro Cliente):

1. No **PC Servidor**: Descubra o IP (comando `ipconfig` no terminal).
2. No **PC Cliente**: Abra o arquivo `src/client/ClientWindow.java`.
3. Altere a linha do IP:
   ```java
   private static final String SERVER_IP = "SEU.IP.AQUI"; // Ex: 192.168.0.15
