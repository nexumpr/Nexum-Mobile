# Runbook — `434-Push-FCM-Recordatorios`

## Entorno
- Windows 11 / PowerShell 5.1.
- Ejecutar desde la raíz del repositorio `Nexum-Mobile`.
- Android Studio JBR y Gradle Wrapper del proyecto.
- Sin `google-services.json` obligatorio; sin dispositivo obligatorio para compilación.

## Comandos
1. Verificar dispositivos:
   - `adb devices`
2. Pruebas unitarias y regresión V6.0.2:
   - `.\gradlew.bat testDebugUnitTest`
3. Compilación de aplicación:
   - `.\gradlew.bat assembleDebug`
4. Análisis estático:
   - `.\gradlew.bat lintDebug`
5. Compilación de suite instrumentada:
   - `.\gradlew.bat assembleDebugAndroidTest`
6. Solo si `adb devices` muestra un dispositivo `device` autorizado:
   - `.\gradlew.bat connectedDebugAndroidTest`

## Registro
- Anotar duración, resultado y conteo real de tests.
- Si no hay dispositivo o está `unauthorized`: `connectedDebugAndroidTest = NO EJECUTADO` con causa.
- No ejecutar commit, push, merge, firma real ni despliegue.
