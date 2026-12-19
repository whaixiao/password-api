# 🔐 Generador de Contraseñas Seguro (Full-Stack)

[![CI](https://github.com/whaixiao/password-api/actions/workflows/ci.yml/badge.svg)](https://github.com/whaixiao/password-api/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java_21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_4-6DB33F?style=flat-square&logo=spring-boot&logoColor=white)
![React](https://img.shields.io/badge/React-20232A?style=flat-square&logo=react&logoColor=61DAFB)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-38B2AC?style=flat-square&logo=tailwind-css&logoColor=white)

**[▶ Probar la demo](https://whaixiao.github.io/password-api/)**

> La demo usa el plan gratuito de Render: si lleva un rato sin visitas, la primera petición tarda ~50 s en despertar el servidor.

Aplicación cliente-servidor para generar contraseñas criptográficamente seguras. La lógica de seguridad vive en una **API REST con Java y Spring Boot**. La interfaz es una SPA en **React + Tailwind CSS v4**.

<p align="center"><img src="docs/screenshots/password-api.png" alt="Generador con una contraseña de 24 caracteres y medidor de fortaleza" width="480"></p>

## ✨ Características

- **Aleatoriedad criptográfica**: una única instancia de `java.security.SecureRandom`, segura entre hilos.
- **Garantía de composición**: la contraseña incluye siempre al menos un carácter de cada tipo marcado. Después se baraja para que esos caracteres no queden en posiciones previsibles.
- **Medidor de fortaleza** basado en la entropía real (`longitud × log2(tamaño del alfabeto)`), calculada en el servidor.
- **Excluir caracteres ambiguos** (`I l 1 O 0 o |`) para contraseñas que se teclean a mano.
- **Longitud de 8 a 128**, validada en cliente y servidor.
- **Errores claros**: un `@RestControllerAdvice` responde 400 con `{ "error": "..." }` ante parámetros no válidos.
- **Seguridad HTTP**: `Cache-Control: no-store` en cada respuesta y CORS limitado a los orígenes configurados.
- **UX accesible**: copiar con un clic, `aria-live`, no deja desmarcar el último tipo de carácter y funciona con teclado.

## 🏗️ Arquitectura

```
frontend/ (React + Vite)  ──GET /api/passwords/generate──▶  password-api/ (Spring Boot)
                                                              ├── controller/  PasswordController, ApiExceptionHandler
                                                              ├── service/     PasswordService (SecureRandom)
                                                              ├── dto/         PasswordResponse, ErrorResponse
                                                              └── config/      CorsConfig
```

### API

`GET /api/passwords/generate`

| Parámetro | Tipo | Por defecto | Descripción |
| :-- | :-- | :-- | :-- |
| `length` | int | `16` | Entre 8 y 128 |
| `lower` / `upper` / `digits` / `symbols` | bool | `true` | Tipos de carácter |
| `excludeAmbiguous` | bool | `false` | Excluye `I l 1 O 0 o \|` |

```json
{ "password": "q7$Lm...", "length": 16, "entropyBits": 104.9, "strength": "fuerte" }
```

## 🚀 Puesta en marcha

**Requisitos:** Java 21 y Node.js 22+ con pnpm (o Docker para el backend).

```bash
# Backend → http://localhost:8080
cd password-api
./mvnw spring-boot:run          # o: docker build -t password-api . && docker run -p 8080:8080 password-api

# Frontend → http://localhost:5173
cd frontend
cp .env.example .env
pnpm install
pnpm dev
```

Variables de entorno del backend: `PORT` (por defecto 8080) y `CORS_ALLOWED_ORIGINS` (por defecto `http://localhost:5173`, separados por comas).

## ☁️ Despliegue

- **Backend**: [Render](https://render.com) (plan gratuito) con el `Dockerfile` y el blueprint [`render.yaml`](render.yaml). Crea un *Blueprint* apuntando a este repo; solo hay que aceptar. En el plan gratuito el servicio se duerme tras 15 min sin tráfico y la primera petición tarda unos 50 s en despertarlo.
- **Frontend**: GitHub Pages, desplegado por [`pages.yml`](.github/workflows/pages.yml) en cada push a `main`. Necesita la variable de repositorio `VITE_API_URL` (*Settings → Secrets and variables → Actions → Variables*) con la URL pública del backend. Mientras no exista, el despliegue se omite.
- **CORS**: el backend solo acepta peticiones del dominio configurado en `CORS_ALLOWED_ORIGINS` (en `render.yaml` ya apunta a `https://whaixiao.github.io`).

## 🧪 Tests

```bash
cd password-api && ./mvnw verify
```

- `PasswordServiceTest`: longitud, composición garantizada (200 repeticiones), exclusión de ambiguos, límites y cálculo de entropía.
- `PasswordControllerTest` (MockMvc): respuestas 200/400, `Cache-Control` y CORS.

GitHub Actions ejecuta los tests del backend y el lint y build del frontend en cada push y pull request.
