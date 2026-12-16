package main.java;

public class SecureChatClient {

	public static void main(String[] args) {
		//Defining the address and port of the server
		String host = "localhost";
		int port = 8080;
		
		//Retrieving the password from client truststore
		String password = System.getenv("CHAT_TLS_PASSWORD");
		
		//Checking if User provided a password
		if (password == null || password.isEmpty()) {
			System.err.println("The password is required. Please Enter the password: ");
			return;
		}
		//Creating a safe connection factory
		ConnectionFactory factory = new SecureConnectionFactory(password);
		
		//Connecting the ChatClient class
		ChatClient client = new ChatClient(host, port, factory);
		System.out.println("Connection Mode: TLS");
		
		//Start the secured client
		client.start();
	}
}
