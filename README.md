# 📍 GPS 360 — Versión 2.0

Aplicación móvil nativa para Android (`mx.uth.edu.app_gps_360`) diseñada para el registro en tiempo real, almacenamiento, consulta y visualización avanzada de rutas y trayectos GPS mediante mapas `osmdroid` y consumo de servicios REST.

---

## 👥 Integrantes del Equipo y Módulos Desarrollados


| # | Integrante                       | Usuario en GitHub     | Módulo Asignado |
| :-: |:---------------------------------|:----------------------| :--- |
| 1 | `Valentin Cedeño Rodriguez`      | `CEROV777`            | Configuración Base, Identidad Visual y Soporte Modo Oscuro |
| 2 | `Rey David Torres Lara`          | `reydavid33`          | Módulo Login con Indicador de Carga y Pantalla de Bienvenida |
| 3 | `Angel Isai RAmirez Perez`       | `3525130530-svg`      | Menú Principal Moderno con Tarjetas y Cierre de Sesión |
| 4 | `Benjamin Miguel Sanchez`        | `BenjaminJus`         | Captura GPS en Tiempo Real (Cronómetro, Pausa y Distancia) |
| 5 | `Yuleisy Ramirez Gonzalez`       | `yulyram`             | Historial de Trayectos, Formato de Fecha y Buscador en Vivo |
| 6 | `[Nombre completo Integrante 6]` | `[@usuario_github_6]` | Visualización Avanzada de Mapa (Marcadores, Distancia km y Centrado) |

---

## 🚀 Lista de Mejoras Implementadas (Versión 2.0)

* **Identidad Visual y Modo Oscuro:** Actualización del nombre oficial a **GPS 360**, renovación de paleta de colores corporativa (Azul Petróleo y Esmeralda) y soporte nativo para tema nocturno (`values-night/themes.xml`).
* **Login y Perfil de Bienvenida:** Incorporación de logotipo institucional en la pantalla de acceso, indicador de carga (`ProgressBar`) para evitar envíos duplicados y botón de acceso rápido al menú principal.
* **Menú Principal Interactivo:** Saludo dinámico personalizado con el nombre del usuario activo, reemplazo del listado básico por tarjetas `MaterialCardView` con íconos y botón de cierre de sesión con cuadro de confirmación.
* **Captura GPS en Tiempo Real:** Integración de cronómetro nativo (`Chronometer`), función para pausar y reanudar la grabación sin pérdida de tiempo y cálculo acumulado de distancia recorrida en vivo.
* **Historial y Buscador de Trayectos:** Contador total de rutas registradas, formateo automático de fechas a formato legible (`dd MMM yyyy · hh:mm a`) y buscador instantáneo por nombre.
* **Mapa Avanzado (`osmdroid`):** Marcadores diferenciados de inicio y fin con hora de registro, trazado personalizado de ruta, cálculo de distancia total en kilómetros y botón flotante (`FAB`) para re-centrar el recorrido.

---

## 📸 Capturas de Pantalla de la Aplicación

> **INSTRUCCIÓN PARA TI:** Toma 6 capturas de pantalla de la app funcionando en tu celular o emulador, guárdalas en formato `.png` dentro de una carpeta llamada `capturas` en la raíz del proyecto y respeta exactamente estos nombres de archivo:

### 1. Pantalla de Inicio de Sesión (Login)
* **Archivo requerido:** `capturas/01_login.png` *(Muestra el logo GPS 360 y el formulario de acceso)*
![Pantalla de Login](capturas/01_login.png.jpeg)

### 2. Menú Principal Moderno
* **Archivo requerido:** `capturas/03_menu_principal.png` *(Muestra el saludo con el usuario, las tarjetas y el botón Cerrar sesión)*
![Menú Principal](capturas/02_menu_principal.png.jpeg)

### 3. Captura GPS en Tiempo Real
* **Archivo requerido:** `capturas/04_captura_gps.png` *(Muestra el cronómetro corriendo, botón Pausar/Reanudar y distancia en vivo)*
![Captura GPS](capturas/03_captura_gps.png.jpeg)

### 4. Historial y Buscador de Trayectos
* **Archivo requerido:** `capturas/05_historial.png` *(Muestra el buscador superior, el contador total y las tarjetas con fecha legible)*
![Historial de Trayectos](capturas/04_historial.png.jpeg)

### 5. Visualización de Ruta en el Mapa
* **Archivo requerido:** `capturas/06_mapa_ruta.png` *(Muestra los marcadores Inicio/Fin, distancia total en km y botón flotante para centrar)*
![Mapa de Ruta](capturas/05_mapa_ruta.png.jpeg)