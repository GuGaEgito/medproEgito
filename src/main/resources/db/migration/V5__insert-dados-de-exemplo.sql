-- Dados de exemplo para testar o agendamento logo após o deploy.
insert into medicos (nome, email, telefone, crm, especialidade, logradouro, bairro, cep, numero, uf, cidade, ativo) values
('Ana Souza',      'ana.souza@medpro.com',      '19999990001', '123456', 'CARDIOLOGIA',  'Rua A', 'Centro', '13480000', '10', 'SP', 'Limeira', true),
('Bruno Lima',     'bruno.lima@medpro.com',     '19999990002', '234567', 'ORTOPEDIA',    'Rua B', 'Centro', '13480000', '20', 'SP', 'Limeira', true),
('Carla Mendes',   'carla.mendes@medpro.com',   '19999990003', '345678', 'DERMATOLOGIA', 'Rua C', 'Centro', '13480000', '30', 'SP', 'Limeira', true),
('Diego Ferreira', 'diego.ferreira@medpro.com', '19999990004', '456789', 'GINECOLOGIA',  'Rua D', 'Centro', '13480000', '40', 'SP', 'Limeira', false);

insert into pacientes (nome, email, telefone, cpf, logradouro, bairro, cep, numero, uf, cidade, ativo) values
('João Pereira',  'joao.pereira@email.com',  '19988880001', '11122233344', 'Rua E', 'Jardim', '13480000', '1', 'SP', 'Limeira', true),
('Maria Oliveira','maria.oliveira@email.com','19988880002', '22233344455', 'Rua F', 'Jardim', '13480000', '2', 'SP', 'Limeira', true),
('Pedro Santos',  'pedro.santos@email.com',  '19988880003', '33344455566', 'Rua G', 'Jardim', '13480000', '3', 'SP', 'Limeira', false);
