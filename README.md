# SmartHome IoT Monitor — Android Nativo (Kotlin + Jetpack Compose)

Proyecto nativo de **Android Studio** en **Kotlin** (`compileSdk 34`, `minSdk 24`) listo para compilar y exportar como **APK**, diseñado para monitorear en tiempo real tu maqueta de **Casa Inteligente IoT con ESP32** por red local Wi-Fi.

## Cómo abrir y generar el APK en Android Studio

1. Abre **Android Studio** (Hedgehog, Iguana, Jellyfish o superior).
2. Selecciona **Open** y elige esta carpeta: `IOT APK`.
3. Espera a que **Gradle Sync** descargue las dependencias automáticamente (requiere conexión a Internet la primera vez).
4. Para generar el APK instalable:
   - Ve al menú **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
   - Al terminar, haz clic en **locate** para obtener `app/build/outputs/apk/debug/app-debug.apk`.
5. Instálalo en tu celular Android (asegúrate de estar en la misma red Wi-Fi del ESP32).

## Características implementadas

- **Red local y permisos (`AndroidManifest.xml`)**:
  - `INTERNET` y `ACCESS_NETWORK_STATE`.
  - `android:usesCleartextTraffic="true"` para permitir peticiones HTTP locales (`http://192.168.1.XX/...`) sin bloqueo SSL.
- **Polling en tiempo real cada 2 segundos**:
  - Usa corrutinas de Kotlin (`lifecycleScope` + `Dispatchers.IO`) con `HttpURLConnection` hacia `http://[IP]/api/sensores`.
  - Guarda la IP configurada en `SharedPreferences` desde el ícono de engranaje superior.
- **Control del Buzzer Pasivo**:
  - Botones superiores: **Armar** (`?modo=on`), **Silenciar** (`?modo=off`) y **Probar** (`?modo=test`).
- **Interruptor de Modo Simulación**:
  - Permite probar todas las animaciones y alertas desde un panel desplegable con sliders y botones sin necesidad del ESP32 conectado.
- **Interfaz moderna en modo oscuro (Jetpack Compose + Material 3)**:
  - Menú principal en cuadrícula **2×2** con 4 tarjetas grandes.
  - 4 pantallas detalladas animadas con `Canvas` y transiciones fluidas:
    1. **Clima Interior (DHT22)**: Termómetro vertical dinámico (azul `<18°C`, verde `18–26°C`, rojo `>26°C`) + arco circular animado de humedad e indicador de confort térmico.
    2. **Detector de Lluvia (LM393)**: Nube azul tranquila en seco vs. nube oscura con gotas cayendo y banner de alerta en lluvia, más hora de última detección.
    3. **Nivel de Agua (ADC)**: Tanque animado con doble ola según `aguaPorcentaje`, línea roja punteada en **32% / ADC > 1000** y alerta roja parpadeante de desborde.
    4. **Seguridad PIR (HC-SR501)**: Radar circular con barrido verde ("Zona Segura") que cambia a rojo con ondas expansivas al detectar movimiento, contador `contadorPir`, hora exacta y lista de los últimos **6 eventos**.

## Código ESP32 (CasaIoT_ESP32.ino)

```cpp
#include <WiFi.h>
#include <HTTPClient.h>
#include <WiFiClientSecure.h>
#include <WebServer.h>
#include <DHT.h>
#include "soc/soc.h"
#include "soc/rtc_cntl_reg.h"

const char* ssid     = "WISK192";
const char* password = "12345678";

const char* googleScriptUrl = "https://script.google.com/macros/s/AKfycbwZRewvRr6BoQgcW8IDXGjkNCOzI4jXcowwgacODvTbtKscvq_OVz3S3eCIypbWywvjow/exec";

#define PIN_DHT     4
#define DHTTYPE     DHT22
#define PIN_PIR     27
#define PIN_LLUVIA  26
#define PIN_AGUA    34
#define PIN_BUZZER  32

DHT dht(PIN_DHT, DHTTYPE);
WebServer server(80);

volatile float temperatura = 0.0;
volatile float humedad     = 0.0;
volatile bool errorDht     = false;
volatile bool movimiento   = false;
volatile bool lloviendo    = false;
volatile int nivelAguaAdc  = 0;
volatile int nivelAguaPct  = 0;
volatile int contadorPir   = 0;
volatile bool alarmaActiva = true;

String motivoPendiente = "NORMAL";
volatile bool enviarAhora = false;

int estadoPirAnterior = LOW;
unsigned long ultimaLectura = 0;

void tareaGoogleSheets(void * parameter) {
  unsigned long ultimoEnvio = 0;

  for (;;) {

    if (WiFi.status() == WL_CONNECTED && (enviarAhora || millis() - ultimoEnvio >= 15000)) {
      enviarAhora = false;
      ultimoEnvio = millis();

      String mot = motivoPendiente;
      mot.replace(" ", "%20");

      String url = String(googleScriptUrl) + "?dispositivo=ESP32-CasaIoT"
                 + "&temp=" + String(temperatura, 1)
                 + "&hum=" + String(humedad, 1)
                 + "&pir=" + String(movimiento ? "DETECTADO" : "Quieto")
                 + "&lluvia=" + String(lloviendo ? "LLUVIA" : "Seco")
                 + "&aguaAdc=" + String(nivelAguaAdc)
                 + "&aguaPct=" + String(nivelAguaPct)
                 + "&estado=" + mot
                 + "&rssi=" + String(WiFi.RSSI());

      WiFiClientSecure client;
      client.setInsecure();

      HTTPClient http;
      http.setTimeout(4000);
      http.setFollowRedirects(HTTPC_STRICT_FOLLOW_REDIRECTS);

      if (http.begin(client, url)) {
        int code = http.GET();
        Serial.printf("[Sheets Core0] HTTP %d -> %s\n", code, mot.c_str());
        http.end();
      }
    }

    vTaskDelay(200 / portTICK_PERIOD_MS);
  }
}

void enviarHeadersCORS() {
  server.sendHeader("Access-Control-Allow-Origin", "*");
  server.sendHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
  server.sendHeader("Access-Control-Allow-Headers", "*");
}

void handleSensores() {
  enviarHeadersCORS();
  String json = "{";
  json += "\"temperatura\":" + String(temperatura, 1) + ",";
  json += "\"humedad\":" + String(humedad, 1) + ",";
  json += "\"errorDht\":" + String(errorDht ? "true" : "false") + ",";
  json += "\"pir\":" + String(movimiento ? "true" : "false") + ",";
  json += "\"contadorPir\":" + String(contadorPir) + ",";
  json += "\"lluvia\":" + String(lloviendo ? "true" : "false") + ",";
  json += "\"aguaAdc\":" + String(nivelAguaAdc) + ",";
  json += "\"aguaPorcentaje\":" + String(nivelAguaPct) + ",";
  json += "\"alarmaActiva\":" + String(alarmaActiva ? "true" : "false");
  json += "}";
  server.send(200, "application/json", json);
}

void handleBuzzer() {
  enviarHeadersCORS();
  if (server.hasArg("modo")) {
    String modo = server.arg("modo");
    if (modo == "on") {
      alarmaActiva = true;
      tone(PIN_BUZZER, 2200, 120);
    } else if (modo == "off") {
      alarmaActiva = false;
      noTone(PIN_BUZZER);
    } else if (modo == "test") {
      tone(PIN_BUZZER, 2000, 150);
      delay(180);
      tone(PIN_BUZZER, 2400, 200);
    }
  }
  server.send(200, "application/json", "{\"ok\":true}");
}

void setup() {

  WRITE_PERI_REG(RTC_CNTL_BROWN_OUT_REG, 0);

  Serial.begin(115200);
  dht.begin();

  pinMode(PIN_PIR, INPUT);
  pinMode(PIN_LLUVIA, INPUT);
  pinMode(PIN_BUZZER, OUTPUT);

  WiFi.mode(WIFI_STA);
  WiFi.setSleep(false);
  WiFi.begin(ssid, password);

  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }

  Serial.println("\nWI-FI CONECTADO! IP: " + WiFi.localIP().toString());

  tone(PIN_BUZZER, 2000, 150);
  delay(200);
  tone(PIN_BUZZER, 2400, 150);

  server.on("/api/sensores", HTTP_GET, handleSensores);
  server.on("/api/buzzer", HTTP_GET, handleBuzzer);
  server.begin();

  xTaskCreatePinnedToCore(tareaGoogleSheets, "SheetsTask", 8192, NULL, 1, NULL, 0);
}

void loop() {
  server.handleClient();

  if (millis() - ultimaLectura >= 1000) {
    ultimaLectura = millis();

    float t = dht.readTemperature();
    float h = dht.readHumidity();
    if (!isnan(t) && !isnan(h)) {
      temperatura = t;
      humedad = h;
      errorDht = false;
    } else {
      errorDht = true;
    }

    int lecPir = digitalRead(PIN_PIR);
    movimiento = (lecPir == HIGH);
    bool nuevoMovimiento = (lecPir == HIGH && estadoPirAnterior == LOW);
    if (nuevoMovimiento) {
      contadorPir++;
    }
    estadoPirAnterior = lecPir;

    lloviendo = (digitalRead(PIN_LLUVIA) == LOW);
    nivelAguaAdc = analogRead(PIN_AGUA);
    nivelAguaPct = constrain(map(nivelAguaAdc, 0, 3200, 0, 100), 0, 100);

    if (nivelAguaAdc > 1000) {
      motivoPendiente = "ALERTA AGUA";
      enviarAhora = true;
      if (alarmaActiva) tone(PIN_BUZZER, 1800, 400);
    } else if (lloviendo) {
      motivoPendiente = "ALERTA LLUVIA";
      enviarAhora = true;
      if (alarmaActiva) {
        tone(PIN_BUZZER, 2400, 150);
        delay(180);
        tone(PIN_BUZZER, 2400, 150);
      }
    } else if (movimiento) {
      motivoPendiente = "MOVIMIENTO PIR";

      if (nuevoMovimiento && alarmaActiva) {
        tone(PIN_BUZZER, 2200, 120);
      }
    } else {
      motivoPendiente = "NORMAL";
      noTone(PIN_BUZZER);
    }
  }
}
```
