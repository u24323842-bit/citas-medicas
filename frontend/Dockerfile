# Portal web de Clinica Vitalis (Angular). Imagen en dos etapas:
# 1) compila la aplicacion en modo produccion; 2) la sirve con nginx, que
# ademas reenvia /api al contenedor de la API (mismo origen, sin CORS).
# Construir:  docker build -t citas-medicas-web ./frontend

FROM node:20-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY . .
RUN npm run build

FROM nginx:1.27-alpine
COPY docker/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/citas-medicas-frontend/browser /usr/share/nginx/html
EXPOSE 80
HEALTHCHECK --interval=30s --timeout=5s --retries=3 CMD wget -qO- http://127.0.0.1/ || exit 1
