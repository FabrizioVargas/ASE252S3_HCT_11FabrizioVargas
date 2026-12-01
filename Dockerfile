FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build -- --configuration=production

FROM nginx:1.27-alpine
COPY --from=builder /app/dist/valexpress-frontend/browser /usr/share/nginx/html
COPY nginx.conf /etc/nginx/templates/default.conf.template

ENV BACKEND_HOST=localhost \
    BACKEND_PORT=8080

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
