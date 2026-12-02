create table usuarios (
    id bigserial not null,
    login varchar(100) not null unique,
    senha varchar(255) not null,

    primary key (id)
);

-- Usuário de teste para obter o token (POST /login)
-- login: admin@medpro.com   senha: medpro123
insert into usuarios (login, senha)
values ('admin@medpro.com', '$2a$10$J5wRDzfb8xFd49aFrpGGMev30QdgmVQYQ9KcK4n0CIWj1FYYu3QXq');
