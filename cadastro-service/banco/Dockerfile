FROM postgres:17

# Credenciais apenas para desenvolvimento local
ENV POSTGRES_DB=cadastro \
    POSTGRES_USER=cadastro \
    POSTGRES_PASSWORD=cadastro

EXPOSE 5432

HEALTHCHECK --interval=5s --timeout=5s --retries=10 \
  CMD pg_isready -U "$POSTGRES_USER" -d "$POSTGRES_DB"
