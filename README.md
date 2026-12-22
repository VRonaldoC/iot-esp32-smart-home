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
