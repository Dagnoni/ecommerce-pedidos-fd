# gera os arquivos do site
FROM node:24-slim AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
# o navegador chama /api, e o nginx repassa ao back
ENV VITE_API_URL=/api
RUN npm run build

# serve o site
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
