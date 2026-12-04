# 📍 GPS 360 — Versión 2.0

Aplicación móvil nativa para Android (`mx.uth.edu.app_gps_360`) diseñada para el registro en tiempo real, almacenamiento, consulta y visualización avanzada de rutas y trayectos GPS mediante mapas `osmdroid` y consumo de servicios REST.

---

## 👥 Integrantes del Equipo y Módulos Desarrollados

> **INSTRUCCIÓN PARA TI:** Reemplaza los textos entre corchetes `[Nombre completo ...]` y `[@usuario...]` con los nombres reales y usuarios de GitHub de los 6 integrantes de tu equipo.

| # | Integrante                       | Usuario en GitHub                | Módulo Asignado |
| :-: |:---------------------------------|:---------------------------------| :--- |
| 1 | `[Nombre completo Integrante 1]` | `[@usuario_github_1]`            | Configuración Base, Identidad Visual y Soporte Modo Oscuro |
| 2 | `[Nombre completo Integrante 2]` | `[@usuario_github_2]`            | Módulo Login con Indicador de Carga y Pantalla de Bienvenida |
| 3 | `[Nombre completo Integrante 3]` | `[@usuario_github_3]`            | Menú Principal Moderno con Tarjetas y Cierre de Sesión |
| 4 | `[Benjamin Miguel Sanchez]`      | `[BenjaminJus]`                  | Captura GPS en Tiempo Real (Cronómetro, Pausa y Distancia) |
| 5 | `[Nombre completo Integrante 5]` | `[@usuario_github_5]`            | Historial de Trayectos, Formato de Fecha y Buscador en Vivo |
| 6 | `[Nombre completo Integrante 6]` | `[@usuario_github_6]`            | Visualización Avanzada de Mapa (Marcadores, Distancia km y Centrado) |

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
![Pantalla de Login](capturas/01_login.png)

### 2. Pantalla de Bienvenida / Perfil
* **Archivo requerido:** `capturas/02_bienvenida.png` *(Muestra la tarjeta de perfil y el botón "Ir al Menú Principal")*
![Pantalla de Bienvenida](capturas/02_bienvenida.png)

### 3. Menú Principal Moderno
* **Archivo requerido:** `capturas/03_menu_principal.png` *(Muestra el saludo con el usuario, las tarjetas y el botón Cerrar sesión)*
![Menú Principal](capturas/03_menu_principal.png)

### 4. Captura GPS en Tiempo Real
* **Archivo requerido:** `capturas/04_captura_gps.png` *(Muestra el cronómetro corriendo, botón Pausar/Reanudar y distancia en vivo)*
![Captura GPS](capturas/04_captura_gps.png)

### 5. Historial y Buscador de Trayectos
* **Archivo requerido:** `capturas/05_historial.png` *(Muestra el buscador superior, el contador total y las tarjetas con fecha legible)*
![Historial de Trayectos](capturas/05_historial.png)

### 6. Visualización de Ruta en el Mapa
* **Archivo requerido:** `capturas/06_mapa_ruta.png` *(Muestra los marcadores Inicio/Fin, distancia total en km y botón flotante para centrar)*
![Mapa de Ruta](capturas/06_mapa_ruta.png)