package main.java;

public class SecureMain {
	
	public static void main(String[] args) {
		//Retrieving the password from the server 
		String password = System.getenv("CHAT_TLS_PASSWORD");
		//Checking if user entered a password
		if (password == null || password.isEmpty()) {
			System.err.println("TLS password is missing. Please enter a password: ");
			return;
		}
		
		//using a secure connection factory
		ConnectionFactory factory = new SecureConnectionFactory(password);
		
		//Registering the chat commands that are available
		CommandRegistry cr = new CommandRegistry();
		cr.registerCommand("help", new HelpCommand());
		cr.registerCommand("quit", new QuitCommand());
		
		int port= 8080;
		
		//Creating and starting a safe chat server
		ChatServer server = new ChatServer(factory, cr);
		
		System.out.println("Connection Mode: TLS");
		
		server.start(port);
	}
}
