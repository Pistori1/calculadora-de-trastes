FROM clojure:lein-2.9.10

WORKDIR /app

# Copiar dependências
COPY project.clj .
RUN lein deps

# Copiar código
COPY src ./src

# Expor porta
EXPOSE 3000

# Comando padrão
CMD ["lein", "run"]
