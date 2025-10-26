# Basic WebSocket Demo

A simple Spring Boot application demonstrating basic WebSocket functionality using the raw WebSocket API with `TextWebSocketHandler`.

## 📋 Overview

This project showcases the fundamental concepts of WebSocket communication in Spring Boot without additional messaging protocols like STOMP. It provides a basic echo server that responds to text messages sent from WebSocket clients.

## 🏗️ Architecture

```
┌─────────────┐    WebSocket    ┌─────────────┐
│   Client    │◄──────────────►│ Spring Boot │
│             │   Connection    │ Application │
└─────────────┘                └─────────────┘
                                      │
                                      ▼
                               ┌─────────────┐
                               │ TextWebSocket│
                               │   Handler    │
                               └─────────────┘
```

## 🚀 Features

- **Simple Echo Server**: Receives text messages and echoes them back to the sender
- **Connection Management**: Logs WebSocket connection establishment and termination
- **Lightweight Implementation**: Uses raw WebSocket API without additional protocols
- **CORS Support**: Configurable cross-origin resource sharing

## 🛠️ Technology Stack

- **Java 17**
- **Spring Boot 3.3.5**
- **Spring WebSocket**

## 📁 Project Structure

```
src/main/java/com/example/socketdemo/
├── SocketDemoApplication.java          # Main application class
└── config/
    ├── WebSocketConfig.java            # WebSocket configuration
    └── SimpleTextSocketHandler.java    # WebSocket message handler
```

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Running the Application

1. **Clone and navigate to the project:**
   ```bash
   cd socket-demo
   ```

2. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

3. **Test the WebSocket connection:**
   The WebSocket endpoint will be available at: `ws://localhost:8080/chat`

### Testing with JavaScript

Create a simple HTML file to test the WebSocket connection:

```html
<!DOCTYPE html>
<html>
<head>
    <title>Basic WebSocket Test</title>
</head>
<body>
    <h2>Basic WebSocket Echo Test</h2>
    <input type="text" id="messageInput" placeholder="Enter message...">
    <button onclick="sendMessage()">Send</button>
    <div id="messages"></div>

    <script>
        let socket = null;

        function connect() {
            socket = new WebSocket('ws://localhost:8080/chat');

            socket.onopen = function(event) {
                addMessage('Connected to WebSocket');
            };

            socket.onmessage = function(event) {
                addMessage('Received: ' + event.data);
            };

            socket.onclose = function(event) {
                addMessage('Connection closed');
            };

            socket.onerror = function(error) {
                addMessage('Error: ' + error);
            };
        }

        function sendMessage() {
            const message = document.getElementById('messageInput').value;
            if (socket && socket.readyState === WebSocket.OPEN && message) {
                socket.send(message);
                addMessage('Sent: ' + message);
                document.getElementById('messageInput').value = '';
            } else if (!socket || socket.readyState !== WebSocket.OPEN) {
                connect();
                setTimeout(() => sendMessage(), 100);
            }
        }

        function addMessage(message) {
            const messages = document.getElementById('messages');
            messages.innerHTML += '<div>' + message + '</div>';
        }

        // Connect on page load
        connect();
    </script>
</body>
</html>
```

### Testing with WebSocket Clients

You can also test using WebSocket client tools like:
- **WebSocket King** (Chrome Extension)
- **wscat** (Node.js tool)
- **Online WebSocket testers**

## 📝 Code Examples

### WebSocket Configuration

```java
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(simpleTextSocketHandler(), "/chat")
                .setAllowedOrigins("*");
    }

    @Bean
    public SimpleTextSocketHandler simpleTextSocketHandler() {
        return new SimpleTextSocketHandler();
    }
}
```

### Message Handler Implementation

```java
public class SimpleTextSocketHandler extends TextWebSocketHandler {

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("🔗 WebSocket connected: " + session.getId());
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message)
            throws Exception {
        String received = message.getPayload();
        System.out.println("📨 Received: " + received);

        // Echo response back to the same client
        session.sendMessage(new TextMessage("Server echo: " + received));
    }
}
```

## 🔄 Message Flow

1. **Connection Establishment**: Client connects to `ws://localhost:8080/chat`
2. **Server Acknowledgment**: Server logs the connection with session ID
3. **Message Reception**: Client sends a text message
4. **Server Processing**: Server logs the received message
5. **Echo Response**: Server sends "Server echo: [original message]" back to client
6. **Connection Termination**: Either client or server closes the connection

## ⚙️ Configuration

### Application Properties

Create `src/main/resources/application.properties`:

```properties
server.port=8080
logging.level.com.example.socketdemo=DEBUG

# WebSocket configuration
spring.websocket.allowed-origins=*
```

## 📊 Monitoring

### Connection Logs

The application logs WebSocket connections and messages to the console:

```
🔗 WebSocket connected: 0b7c8d9e-f1a2-3b4c-5d6e-7f8g9h0i1j2k
📨 Received: Hello WebSocket!
```

### Health Check

- **Application Health**: `http://localhost:8080/actuator/health`

## 🔧 Customization

### Adding Binary Message Support

To handle binary messages, override additional methods:

```java
public class SimpleTextSocketHandler extends TextWebSocketHandler {

    @Override
    public void handleBinaryMessage(WebSocketSession session, BinaryMessage message) {
        // Handle binary messages
        byte[] payload = message.getPayload().array();
        // Process binary data...
    }
}
```

### Adding Connection Limits

Configure connection limits in `application.properties`:

```properties
server.tomcat.max-connections=1000
server.tomcat.max-http-header-size=8192
```

## 🧪 Testing

### Unit Tests

Create tests for the WebSocket handler:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SimpleTextSocketHandlerTest {

    @Test
    public void testWebSocketConnection() {
        // Test WebSocket functionality
    }
}
```

## 🚦 Performance Notes

- **Connection Overhead**: Each WebSocket connection uses server resources
- **Message Throughput**: Suitable for low to medium message volumes
- **Scalability**: Single-threaded message handling by default
- **Memory Usage**: In-memory message buffering

## 🔒 Security Considerations

### CORS Configuration

For production, specify allowed origins explicitly:

```java
registry.addHandler(simpleTextSocketHandler(), "/chat")
        .setAllowedOrigins("https://yourdomain.com", "https://anotherdomain.com");
```

### Input Validation

Add message validation:

```java
@Override
public void handleTextMessage(WebSocketSession session, TextMessage message) {
    String received = message.getPayload();

    // Validate message length
    if (received.length() > 1000) {
        session.sendMessage(new TextMessage("Message too long"));
        return;
    }

    System.out.println("📨 Received: " + received);
    session.sendMessage(new TextMessage("Server echo: " + received));
}
```

## 📚 Next Steps

This basic implementation provides a foundation for understanding WebSocket concepts. For more advanced features, consider:

- **Message Broadcasting**: Send messages to multiple clients
- **Room Management**: Group clients into chat rooms
- **Authentication**: Add user authentication and authorization
- **STOMP Protocol**: Use higher-level messaging protocol (see `socket-demo-stamp`)
- **External Broker**: Integrate with message brokers like RabbitMQ (see `socket-demo-stamp-rabbitmq`)

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Add your improvements
4. Add tests for new functionality
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License.