FROM node:20-alpine

WORKDIR /app

COPY package*.json ./
RUN npm ci --omit=dev

COPY . .

RUN addgroup -S expressgroup && adduser -S expressuser -G expressgroup
RUN chown -R expressuser:expressgroup /app

USER expressuser

ENV NODE_ENV=production
ENV PORT=8080

EXPOSE 8080

CMD ["node", "server.js"]