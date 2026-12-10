-- Dados de referência: catálogos que o sistema precisa para funcionar.
-- Roda em toda inicialização (spring.sql.init.mode=always); INSERT IGNORE
-- não sobrescreve o que já existe. Pessoas, usuários e demais dados
-- fictícios ficam em demo.sql, que só roda com APP_DEMO_ENABLED=true.

ALTER TABLE Documento MODIFY Pessoa_idPessoa INT NULL;

-- Genero
INSERT IGNORE INTO Genero (idGenero, nome) VALUES (1, 'Masculino'), (2, 'Feminino');

-- Classe
INSERT IGNORE INTO Classe (idClasse, nome) VALUES
    (1, 'Amigo'), (2, 'Companheiro'), (3, 'Pesquisador'), (4, 'Pioneiro'), (5, 'Guia'), (6, 'Excursionista');

-- Cargo
INSERT IGNORE INTO Cargo (idCargo, Nome) VALUES
    (1, 'Diretor'), (2, 'Secretário'), (3, 'Tesoureiro'), (4, 'Desbravador'), (5, 'Instrutor');

-- Unidade
INSERT IGNORE INTO Unidade (idUnidade, nome, Genero_idGenero, faixa_etaria) VALUES
    (1, 'Falcões', 1, '10 - 11'),
    (2, 'Tigres', 1, '12 - 13'),
    (3, 'Panteras', 1, '14 - 15'),
    (4, 'Lobos', 1, '12 - 13'),
    (5, 'Andorinhas', 2, '10 - 11'),
    (6, 'Corujas', 2, '12 - 13'),
    (7, 'Águias', 2, '14 - 15'),
    (8, 'Gaivotas', 2, '10 - 11');

-- Medicamento
INSERT IGNORE INTO Medicamento (idMedicamento, Nome) VALUES
    (1, 'Paracetamol'), (2, 'Ibuprofeno'), (3, 'Amoxicilina'), (4, 'Dipirona'), (5, 'Loratadina');

-- Comorbidade
INSERT IGNORE INTO Comorbidade (idComorbidade, Nome) VALUES
    (1, 'Diabetes Tipo 1'), (2, 'Hipertensão'), (3, 'Asma'), (4, 'Rinite Alérgica'), (5, 'Epilepsia');

-- turma
INSERT IGNORE INTO turma (idTurma, Classe_idClasse, Unidade_idUnidade) VALUES
    (1, 1, 1),
    (2, 2, 1),
    (3, 3, 2),
    (4, 4, 2),
    (5, 6, 3),
    (6, 5, 3),
    (7, 3, 4),
    (8, 4, 4),
    (9, 1, 5),
    (10, 2, 5),
    (11, 3, 6),
    (12, 4, 6),
    (13, 6, 7),
    (14, 5, 7),
    (15, 1, 8),
    (16, 2, 8);

-- Especialidade
INSERT IGNORE INTO Especialidade (idEspecialidade, nome, categoria, descricao, imagem) VALUES
    (1, 'Cerâmica', 'Artes e Habilidades Manuais (HM)', 'Modelagem e queima de peças em argila, das técnicas de preparo da massa ao acabamento.', '/insignias/ceramica.webp'),
    (2, 'Crochê', 'Artes e Habilidades Manuais (HM)', 'Pontos básicos do crochê e confecção de peças simples com agulha e linha.', '/insignias/croche.webp'),
    (3, 'Decoração de Bolos', 'Artes e Habilidades Manuais (HM)', 'Técnicas de cobertura, bicos e acabamento na decoração de bolos.', '/insignias/decoracao-de-bolos.webp'),
    (4, 'Confecção de Velas', 'Artes e Habilidades Manuais (HM)', 'Preparo de parafina, pavios e moldes para a produção artesanal de velas.', '/insignias/confeccao-de-velas.webp'),
    (5, 'Esmaltado em Cobre', 'Artes e Habilidades Manuais (HM)', 'Aplicação de esmalte sobre peças de cobre com uso de forno e pigmentos.', '/insignias/esmaltado-em-cobre.webp'),
    (6, 'Ponto Cruz Contado', 'Artes e Habilidades Manuais (HM)', 'Leitura de gráficos e execução de bordado em ponto cruz sobre tecido de trama contada.', '/insignias/ponto-cruz-contado.webp'),
    (7, 'Fuxico', 'Artes e Habilidades Manuais (HM)', 'Confecção de rosetas de tecido e sua aplicação em peças decorativas.', '/insignias/fuxico.webp'),
    (8, 'Agricultura', 'Atividades Agrícolas (AA)', 'Preparo do solo, plantio, tratos culturais e colheita de culturas comuns.', '/insignias/agricultura.webp'),
    (9, 'Apicultura', 'Atividades Agrícolas (AA)', 'Manejo de colmeias, comportamento das abelhas e extração segura do mel.', '/insignias/apicultura.webp'),
    (10, 'Criação de Gado', 'Atividades Agrícolas (AA)', 'Manejo, alimentação e cuidados sanitários na criação de bovinos.', '/insignias/criacao-de-gado.webp'),
    (11, 'Cactos', 'Atividades Agrícolas (AA)', 'Identificação, cultivo e propagação de cactos e outras suculentas.', '/insignias/cactos.webp'),
    (12, 'Arte de Contar Histórias Cristãs', 'Atividades Missionárias e Comunitárias (AM)', 'Preparo e apresentação de histórias bíblicas para diferentes faixas etárias.', '/insignias/arte-de-contar-historias-cristas.webp'),
    (13, 'Cidadania Cristã', 'Atividades Missionárias e Comunitárias (AM)', 'Deveres do cidadão e o papel do cristão na vida pública e comunitária.', '/insignias/cidadania-crista.webp'),
    (14, 'Adoração Cristã', 'Atividades Missionárias e Comunitárias (AM)', 'Formas de culto e participação do desbravador na adoração em grupo.', '/insignias/adoracao-crista.webp'),
    (18, 'Carpintaria', 'Atividades Profissionais (AP)', 'Uso de ferramentas manuais, tipos de madeira e execução de peças simples.', '/insignias/carpintaria.webp'),
    (19, 'Comunicações', 'Atividades Profissionais (AP)', 'Meios de comunicação, transmissão de mensagens e códigos usados no clube.', '/insignias/comunicacoes.webp'),
    (20, 'Computadores', 'Atividades Profissionais (AP)', 'Componentes, uso responsável e noções de manutenção de computadores.', '/insignias/computadores.webp'),
    (21, 'Radioamadorismo', 'Atividades Profissionais (AP)', 'Operação de rádio de faixa cidadã, etiqueta de comunicação e alcance.', '/insignias/radioamadorismo.webp'),
    (22, 'Acampamento', 'Atividades Recreativas (AR)', 'Montagem de barracas, escolha do terreno e organização da vida no campo.', '/insignias/acampamento.webp'),
    (23, 'Arte de Acampar', 'Atividades Recreativas (AR)', 'Técnicas de campo, uso de cordas, fogueiras e equipamentos de acampamento.', '/insignias/arte-de-acampar.webp'),
    (24, 'Segurança no Acampamento', 'Atividades Recreativas (AR)', 'Prevenção de acidentes, cuidados com fogo e procedimentos de emergência no campo.', '/insignias/seguranca-no-acampamento.webp'),
    (25, 'Canoagem', 'Atividades Recreativas (AR)', 'Manejo da canoa, remadas básicas e segurança na água.', '/insignias/canoagem.webp'),
    (26, 'Ciclismo', 'Atividades Recreativas (AR)', 'Manutenção da bicicleta, regras de trânsito e condução segura.', '/insignias/ciclismo.webp'),
    (27, 'Espeleologia', 'Atividades Recreativas (AR)', 'Formação de cavernas, equipamentos e segurança na exploração subterrânea.', '/insignias/espeleologia.webp'),
    (29, 'Química', 'Ciência e Saúde (CS)', 'Estados da matéria, reações simples e segurança na manipulação de substâncias.', '/insignias/quimica.webp'),
    (30, 'Reanimação Cardiopulmonar', 'Ciência e Saúde (CS)', 'Reconhecimento da parada cardiorrespiratória e execução das manobras de RCP.', '/insignias/reanimacao-cardiopulmonar.webp'),
    (33, 'Citologia', 'Ciência e Saúde (CS)', 'Estrutura da célula, suas organelas e o uso do microscópio.', '/insignias/citologia.webp'),
    (35, 'Plantas Carnívoras', 'Estudo da Natureza (EN)', 'Espécies, mecanismos de captura e cultivo de plantas carnívoras.', '/insignias/plantas-carnivoras.webp'),
    (36, 'Crustáceos', 'Estudo da Natureza (EN)', 'Características, ciclo de vida e importância ecológica dos crustáceos.', '/insignias/crustaceos.webp'),
    (37, 'Cetáceos', 'Estudo da Natureza (EN)', 'Baleias e golfinhos: comportamento, migração e conservação.', '/insignias/cetaceos.webp'),
    (38, 'Gatos', 'Estudo da Natureza (EN)', 'Raças, comportamento e cuidados básicos com gatos domésticos.', '/insignias/gatos.webp'),
    (39, 'Cigarras', 'Estudo da Natureza (EN)', 'Ciclo de vida, canto e papel das cigarras no ambiente.', '/insignias/cigarras.webp'),
    (42, 'Arte Culinária', 'Habilidades Domésticas (HD)', 'Higiene, medidas, métodos de cocção e preparo de refeições simples.', '/insignias/arte-culinaria.webp'),
    (45, 'Cuidado de Crianças', 'Habilidades Domésticas (HD)', 'Rotina, segurança e cuidados básicos no atendimento a crianças pequenas.', '/insignias/cuidado-de-criancas.webp'),
    (46, 'Herança Cultural', 'Especialidades Regionais (ER)', 'Origens, costumes e manifestações culturais da própria região.', '/insignias/heranca-cultural.webp'),
    (47, 'Diversidade Cultural', 'Especialidades Regionais (ER)', 'Convivência e respeito entre povos e culturas diferentes.', '/insignias/diversidade-cultural.webp');

-- Instalações antigas ainda guardam o link da wiki.pathfindersonline.org, que
-- passou a bloquear as imagens. Troca só as que continuam com esse link (não
-- mexe em insígnia enviada pelo clube): as que têm cópia em public/insignias do
-- frontend passam a usá-la, as outras ficam nulas e saem no DELETE abaixo.
UPDATE Especialidade SET imagem = CASE idEspecialidade
        WHEN 1 THEN '/insignias/ceramica.webp'
        WHEN 2 THEN '/insignias/croche.webp'
        WHEN 3 THEN '/insignias/decoracao-de-bolos.webp'
        WHEN 4 THEN '/insignias/confeccao-de-velas.webp'
        WHEN 5 THEN '/insignias/esmaltado-em-cobre.webp'
        WHEN 6 THEN '/insignias/ponto-cruz-contado.webp'
        WHEN 7 THEN '/insignias/fuxico.webp'
        WHEN 8 THEN '/insignias/agricultura.webp'
        WHEN 9 THEN '/insignias/apicultura.webp'
        WHEN 10 THEN '/insignias/criacao-de-gado.webp'
        WHEN 11 THEN '/insignias/cactos.webp'
        WHEN 12 THEN '/insignias/arte-de-contar-historias-cristas.webp'
        WHEN 13 THEN '/insignias/cidadania-crista.webp'
        WHEN 14 THEN '/insignias/adoracao-crista.webp'
        WHEN 18 THEN '/insignias/carpintaria.webp'
        WHEN 19 THEN '/insignias/comunicacoes.webp'
        WHEN 20 THEN '/insignias/computadores.webp'
        WHEN 21 THEN '/insignias/radioamadorismo.webp'
        WHEN 22 THEN '/insignias/acampamento.webp'
        WHEN 23 THEN '/insignias/arte-de-acampar.webp'
        WHEN 24 THEN '/insignias/seguranca-no-acampamento.webp'
        WHEN 25 THEN '/insignias/canoagem.webp'
        WHEN 26 THEN '/insignias/ciclismo.webp'
        WHEN 27 THEN '/insignias/espeleologia.webp'
        WHEN 29 THEN '/insignias/quimica.webp'
        WHEN 30 THEN '/insignias/reanimacao-cardiopulmonar.webp'
        WHEN 33 THEN '/insignias/citologia.webp'
        WHEN 35 THEN '/insignias/plantas-carnivoras.webp'
        WHEN 36 THEN '/insignias/crustaceos.webp'
        WHEN 37 THEN '/insignias/cetaceos.webp'
        WHEN 38 THEN '/insignias/gatos.webp'
        WHEN 39 THEN '/insignias/cigarras.webp'
        WHEN 42 THEN '/insignias/arte-culinaria.webp'
        WHEN 45 THEN '/insignias/cuidado-de-criancas.webp'
        WHEN 46 THEN '/insignias/heranca-cultural.webp'
        WHEN 47 THEN '/insignias/diversidade-cultural.webp'
        ELSE NULL
    END
WHERE imagem LIKE 'https://wiki.pathfindersonline.org/%';

-- As 11 especialidades sem insígnia em nenhuma fonte saíram do seed (dez/2026).
-- Em instalações que já existem, saem só se o clube não usou: sem insígnia
-- enviada e sem desbravador que a tenha concluído. Os vínculos com classes vão
-- antes, porque o esquema criado pelo Hibernate não tem ON DELETE CASCADE.
DELETE d FROM Disciplina d
    JOIN Especialidade e ON e.idEspecialidade = d.Especialidade_idEspecialidade
WHERE e.idEspecialidade IN (15, 16, 17, 28, 31, 32, 34, 40, 41, 43, 44)
  AND e.nome IN ('Compaixão', 'Melhoramento da Comunidade', 'Prevenção ao Crime', 'Xadrez', 'Sistema Cardiopulmonar', 'Consciência sobre o Câncer', 'Recifes de Coral', 'Mudança Climática', 'Cristais', 'Segurança na Cozinha', 'Preparo de Alimentos Culturais')
  AND e.imagem IS NULL AND e.Documento_idInsignia IS NULL
  AND NOT EXISTS (SELECT 1 FROM Especialidade_concluida c WHERE c.Especialidade_idEspecialidade = e.idEspecialidade);

DELETE e FROM Especialidade e
WHERE e.idEspecialidade IN (15, 16, 17, 28, 31, 32, 34, 40, 41, 43, 44)
  AND e.nome IN ('Compaixão', 'Melhoramento da Comunidade', 'Prevenção ao Crime', 'Xadrez', 'Sistema Cardiopulmonar', 'Consciência sobre o Câncer', 'Recifes de Coral', 'Mudança Climática', 'Cristais', 'Segurança na Cozinha', 'Preparo de Alimentos Culturais')
  AND e.imagem IS NULL AND e.Documento_idInsignia IS NULL
  AND NOT EXISTS (SELECT 1 FROM Especialidade_concluida c WHERE c.Especialidade_idEspecialidade = e.idEspecialidade);


-- Disciplina: as classes começam sem especialidades. Quais especialidades cada
-- classe exige é o clube que define, na aba Especialidades da classe; o seed
-- antigo ligava 5 por classe sem base nenhuma. Instalações que ainda têm
-- exatamente essas ligações antigas, sem nenhuma mudança do clube, ficam vazias;
-- se o clube mexeu em qualquer uma, nada é apagado.
DELETE FROM Disciplina
WHERE (Classe_idClasse, Especialidade_idEspecialidade) IN ((1, 22), (1, 42), (1, 38), (1, 12), (1, 26), (2, 23), (2, 25), (2, 35), (2, 19), (3, 24), (3, 29), (3, 2), (3, 13), (4, 30), (4, 36), (4, 18), (5, 20), (5, 6), (5, 46), (6, 27), (6, 37), (6, 8), (6, 47))
  AND (SELECT n FROM (SELECT COUNT(*) AS n FROM Disciplina) total) = 23
  AND (SELECT n FROM (SELECT COUNT(*) AS n FROM Disciplina
        WHERE (Classe_idClasse, Especialidade_idEspecialidade) IN ((1, 22), (1, 42), (1, 38), (1, 12), (1, 26), (2, 23), (2, 25), (2, 35), (2, 19), (3, 24), (3, 29), (3, 2), (3, 13), (4, 30), (4, 36), (4, 18), (5, 20), (5, 6), (5, 46), (6, 27), (6, 37), (6, 8), (6, 47))) antigas) = 23;
