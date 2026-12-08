FROM node:24-alpine AS test
WORKDIR /build
COPY package.json package-lock.json ./
RUN npm ci
COPY angular.json tsconfig*.json ./
COPY public ./public
COPY src ./src
RUN npm test -- --watch=false

FROM test AS build
RUN npm run build -- --configuration production,docker

FROM nginx:1.28-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist/hotel-services-frontend/browser/ /usr/share/nginx/html/
