# CampiñaConnect

Aplicación móvil Android nativa que digitaliza el comercio local de Azuaga (Badajoz), conectando vecinos y comerciantes mediante un mapa interactivo, un muro de publicaciones y (próximamente) chat en tiempo real.

> Proyecto Intermodular (PIDAM) del ciclo formativo **Desarrollo de Aplicaciones Multiplataforma (DAM) 2025/26** — thePower FP Oficial.

![Kotlin](https://img.shields.io/badge/Kotlin-100%25-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%C2%B7%20Firestore%20%C2%B7%20Storage-FFCA28?logo=firebase&logoColor=black)
![MVVM](https://img.shields.io/badge/arquitectura-MVVM%20%2B%20Repository-4A5C2A)

![Pantallas de CampiñaConnect](docs/img/pantallas.png)
*Pantallas con el rediseño visual 2.0: login, registro, muro, mapa, comercios y perfil.*

---

## Tabla de contenidos

- [Descripción](#descripción)
- [Funcionalidades](#funcionalidades)
- [Stack tecnológico](#stack-tecnológico)
- [Arquitectura](#arquitectura)
- [Requisitos del entorno](#requisitos-del-entorno)
- [Instalación](#instalación)
- [Configuración de Firebase](#configuración-de-firebase)
- [Configuración de Google Maps](#configuración-de-google-maps)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Roadmap](#roadmap)
- [Autor](#autor)
- [Licencia](#licencia)

---

## Descripción

CampiñaConnect nace para resolver un problema real: las tiendas tradicionales de los municipios pequeños como Azuaga carecen de presencia digital, y los vecinos solo se enteran de novedades, ofertas o cambios de horario si pasan físicamente por el comercio.

La aplicación ofrece a cada comercio un espacio digital propio sin costes, sin complejidad técnica y sin perder la cercanía del trato de barrio.

## Funcionalidades

| Módulo | Estado |
|---|---|
| Autenticación con roles (Cliente / Comerciante) | Implementado |
| Mapa interactivo con comercios geolocalizados | Implementado |
| Gestión de comercios (CRUD + logo) | Implementado |
| Muro de publicaciones (texto + imagen + likes) | Implementado |
| Chat en tiempo real | Fase 2 — roadmap post-piloto |

## Stack tecnológico

- **Lenguaje:** Kotlin (100% Android nativo)
- **IDE:** Android Studio
- **SDK mínimo:** Android 7.0 (API 24)
- **Arquitectura:** MVVM + Repository
- **Backend:** Firebase
  - Authentication (email + password)
  - Cloud Firestore (base de datos NoSQL)
  - Storage (imágenes)
- **Mapas:** Google Maps Android SDK
- **UI:** Material Design Components
- **Asincronía:** Kotlin Coroutines + LiveData / StateFlow

## Arquitectura

Patrón **MVVM (Model-View-ViewModel)** con capa de repositorio:

```
┌──────────────────────────┐
│       View (UI)          │  Activities + Fragments + XML
├──────────────────────────┤
│      ViewModel           │  LiveData / StateFlow
├──────────────────────────┤
│      Repository          │  Acceso a datos
├──────────────────────────┤
│  Firebase (Auth/DB/Storage) + Google Maps API │
└──────────────────────────┘
```

## Requisitos del entorno

- Android Studio Iguana (2023.2.1) o superior
- JDK 17
- Gradle 8.x (incluido vía wrapper)
- Cuenta de Firebase
- API key de Google Maps Platform

## Instalación

```bash
git clone https://github.com/Juancaa1103/CampinaConnect.git
cd CampinaConnect
```

Abrir el proyecto en Android Studio, dejar que Gradle sincronice, y ejecutar en un emulador o dispositivo físico con Android 7.0+.

## Configuración de Firebase

1. Crear un proyecto en [Firebase Console](https://console.firebase.google.com/).
2. Añadir una app Android con el package `com.morillo.campinaconnect`.
3. Descargar `google-services.json` y colocarlo en `app/`.
4. Habilitar **Authentication → Email/Password** y **Cloud Firestore**.
5. Reglas de seguridad mínimas en Firestore (ejemplo restrictivo):

```js
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth.uid == userId;
    }
    match /comercios/{comercioId} {
      allow read: if request.auth != null;
      allow create, update: if request.auth.uid == request.resource.data.dueno;
    }
    match /publicaciones/{publicacionId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
    }
  }
}
```

## Configuración de Google Maps

1. En [Google Cloud Console](https://console.cloud.google.com/), crear un proyecto.
2. Habilitar **Maps SDK for Android**.
3. Generar una **API key** en *Credenciales*.
4. Restringir la key por nombre de paquete (`com.morillo.campinaconnect`) y huella SHA-1.
5. Reemplazar el placeholder `TU_API_KEY_AQUI` en `app/src/main/AndroidManifest.xml` por la key generada.

## Estructura del proyecto

```
app/src/main/java/com/morillo/campinaconnect/
├── auth/         # Login y registro
├── home/         # Pantalla principal con bottom navigation
├── map/          # Mapa de comercios
├── comercios/    # CRUD de comercios
├── muro/         # Muro de publicaciones
├── perfil/       # Perfil de usuario
├── model/        # Modelos de datos (User, Comercio, Publicacion)
└── MainActivity.kt
```

## Roadmap

- [x] Auth + roles
- [x] Mapa de comercios
- [x] CRUD comercios
- [x] Muro de publicaciones
- [ ] Chat en tiempo real (fase 2 — despliegue piloto Azuaga)
- [ ] Notificaciones push (Firebase Cloud Messaging)
- [ ] Extensión a la Campiña Sur

## Autor

**Juan Carlos Morillo Muñoz** — Técnico Superior en DAM (thePower FP Oficial) · [LinkedIn](https://www.linkedin.com/in/juancamomu)

Localidad de despliegue piloto: **Azuaga (Badajoz)**.

## Licencia

Proyecto académico desarrollado como Trabajo de Fin de Grado. Uso educativo.
