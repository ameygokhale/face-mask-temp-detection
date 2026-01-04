
#include <ESP8266WiFi.h>
#include <Wire.h>
#include <Adafruit_MLX90614.h>

const char* ssid     = "YOUR_SSID";
const char* password = "YOUR_PASSWORD";

WiFiServer server(80);
Adafruit_MLX90614 mlx = Adafruit_MLX90614();

void setup() {
  Serial.begin(115200);
  delay(1000);
  Serial.println();
  Serial.println("Booting...");

  Wire.begin(D2, D1); // SDA, SCL
  if (!mlx.begin()) {
    Serial.println("Error connecting to MLX90614 sensor. Check wiring!");
  } else {
    Serial.println("MLX90614 sensor initialized.");
  }

  WiFi.mode(WIFI_STA);
  WiFi.begin(ssid, password);
  Serial.print("Connecting to WiFi");
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  Serial.println();
  Serial.print("Connected! IP address: ");
  Serial.println(WiFi.localIP());

  server.begin();
  Serial.println("HTTP server started.");
}

void loop() {
  WiFiClient client = server.available();
  if (!client) {
    return;
  }

  Serial.println("New client connected");
  String request = client.readStringUntil('\r');
  Serial.println(request);
  client.flush();

  // Simple routing: check if request contains "/temperature"
  if (request.indexOf("/temperature") != -1) {
    float tempC = mlx.readObjectTempC();

    String json = "{\\\"temperature\\\":" + String(tempC, 2) + "}";

    client.println("HTTP/1.1 200 OK");
    client.println("Content-Type: application/json");
    client.println("Connection: close");
    client.println();
    client.print(json);
  } else {
    client.println("HTTP/1.1 404 Not Found");
    client.println("Content-Type: text/plain");
    client.println("Connection: close");
    client.println();
    client.println("Not found");
  }

  delay(1);
  client.stop();
  Serial.println("Client disconnected");
}
