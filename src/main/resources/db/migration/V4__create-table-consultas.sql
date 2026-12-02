create table consultas (
    id bigserial not null,
    medico_id bigint not null,
    paciente_id bigint not null,
    data timestamp not null,
    motivo_cancelamento varchar(100),

    primary key (id),
    constraint fk_consultas_medico_id foreign key (medico_id) references medicos (id),
    constraint fk_consultas_paciente_id foreign key (paciente_id) references pacientes (id),
    constraint ck_consultas_motivo_cancelamento
        check (motivo_cancelamento in ('PACIENTE_DESISTIU', 'MEDICO_CANCELOU', 'OUTROS'))
);

create index idx_consultas_medico_data on consultas (medico_id, data);
create index idx_consultas_paciente_data on consultas (paciente_id, data);
