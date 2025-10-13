#!/bin/bash
set -e

dbname=todo_db
username=todo_user

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname="$POSTGRES_DB" <<-EOF
    CREATE USER $username PASSWORD 'todo-PASS';

    CREATE DATABASE $dbname ENCODING UTF8;
    GRANT ALL PRIVILEGES ON DATABASE $dbname TO $username;

    \connect $dbname;
    GRANT ALL PRIVILEGES ON SCHEMA public TO $username;
EOF
