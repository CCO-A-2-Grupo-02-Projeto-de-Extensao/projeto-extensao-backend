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
    (1, 'Cerâmica', 'Artes e Habilidades Manuais (HM)', 'Modelagem e queima de peças em argila, das técnicas de preparo da massa ao acabamento.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Ceramics_AY_Honor.png?width=120'),
    (2, 'Crochê', 'Artes e Habilidades Manuais (HM)', 'Pontos básicos do crochê e confecção de peças simples com agulha e linha.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Crocheting_AY_Honor.png?width=120'),
    (3, 'Decoração de Bolos', 'Artes e Habilidades Manuais (HM)', 'Técnicas de cobertura, bicos e acabamento na decoração de bolos.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cake_Decorating_AY_Honor.png?width=120'),
    (4, 'Confecção de Velas', 'Artes e Habilidades Manuais (HM)', 'Preparo de parafina, pavios e moldes para a produção artesanal de velas.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Candle_Making_AY_Honor.png?width=120'),
    (5, 'Esmaltado em Cobre', 'Artes e Habilidades Manuais (HM)', 'Aplicação de esmalte sobre peças de cobre com uso de forno e pigmentos.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Copper_Enameling_AY_Honor.png?width=120'),
    (6, 'Ponto Cruz Contado', 'Artes e Habilidades Manuais (HM)', 'Leitura de gráficos e execução de bordado em ponto cruz sobre tecido de trama contada.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Counted_Cross_Stitch_AY_Honor.png?width=120'),
    (7, 'Fuxico', 'Artes e Habilidades Manuais (HM)', 'Confecção de rosetas de tecido e sua aplicação em peças decorativas.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Fuxico_AY_Honor.png?width=120'),
    (8, 'Agricultura', 'Atividades Agrícolas (AA)', 'Preparo do solo, plantio, tratos culturais e colheita de culturas comuns.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Agriculture_AY_Honor.png?width=120'),
    (9, 'Apicultura', 'Atividades Agrícolas (AA)', 'Manejo de colmeias, comportamento das abelhas e extração segura do mel.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Beekeeping_AY_Honor.png?width=120'),
    (10, 'Criação de Gado', 'Atividades Agrícolas (AA)', 'Manejo, alimentação e cuidados sanitários na criação de bovinos.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cattle_Husbandry_AY_Honor.png?width=120'),
    (11, 'Cactos', 'Atividades Agrícolas (AA)', 'Identificação, cultivo e propagação de cactos e outras suculentas.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cacti_AY_Honor.png?width=120'),
    (12, 'Arte de Contar Histórias Cristãs', 'Atividades Missionárias e Comunitárias (AM)', 'Preparo e apresentação de histórias bíblicas para diferentes faixas etárias.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Christian_Storytelling_AY_Honor.png?width=120'),
    (13, 'Cidadania Cristã', 'Atividades Missionárias e Comunitárias (AM)', 'Deveres do cidadão e o papel do cristão na vida pública e comunitária.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Christian_Citizenship_AY_Honor.png?width=120'),
    (14, 'Adoração Cristã', 'Atividades Missionárias e Comunitárias (AM)', 'Formas de culto e participação do desbravador na adoração em grupo.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Christian_Worship_AY_Honor.png?width=120'),
    (15, 'Compaixão', 'Atividades Missionárias e Comunitárias (AM)', 'Prática do cuidado com o próximo por meio de ações concretas de serviço.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Compassion_AY_Honor.png?width=120'),
    (16, 'Melhoramento da Comunidade', 'Atividades Missionárias e Comunitárias (AM)', 'Diagnóstico de necessidades locais e execução de um projeto de melhoria.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Community_Improvement_AY_Honor.png?width=120'),
    (17, 'Prevenção ao Crime', 'Atividades Missionárias e Comunitárias (AM)', 'Noções de segurança pessoal, prevenção e apoio à comunidade.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Crime_Prevention_AY_Honor.png?width=120'),
    (18, 'Carpintaria', 'Atividades Profissionais (AP)', 'Uso de ferramentas manuais, tipos de madeira e execução de peças simples.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Carpentry_AY_Honor.png?width=120'),
    (19, 'Comunicações', 'Atividades Profissionais (AP)', 'Meios de comunicação, transmissão de mensagens e códigos usados no clube.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Communications_AY_Honor.png?width=120'),
    (20, 'Computadores', 'Atividades Profissionais (AP)', 'Componentes, uso responsável e noções de manutenção de computadores.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Computers_AY_Honor.png?width=120'),
    (21, 'Radioamadorismo', 'Atividades Profissionais (AP)', 'Operação de rádio de faixa cidadã, etiqueta de comunicação e alcance.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/CB_Radio_AY_Honor.png?width=120'),
    (22, 'Acampamento', 'Atividades Recreativas (AR)', 'Montagem de barracas, escolha do terreno e organização da vida no campo.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Camping_AY_Honor.png?width=120'),
    (23, 'Arte de Acampar', 'Atividades Recreativas (AR)', 'Técnicas de campo, uso de cordas, fogueiras e equipamentos de acampamento.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Camp_Craft_AY_Honor.png?width=120'),
    (24, 'Segurança no Acampamento', 'Atividades Recreativas (AR)', 'Prevenção de acidentes, cuidados com fogo e procedimentos de emergência no campo.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Camp_Safety_AY_Honor.png?width=120'),
    (25, 'Canoagem', 'Atividades Recreativas (AR)', 'Manejo da canoa, remadas básicas e segurança na água.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Canoeing_AY_Honor.png?width=120'),
    (26, 'Ciclismo', 'Atividades Recreativas (AR)', 'Manutenção da bicicleta, regras de trânsito e condução segura.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cycling_AY_Honor.png?width=120'),
    (27, 'Espeleologia', 'Atividades Recreativas (AR)', 'Formação de cavernas, equipamentos e segurança na exploração subterrânea.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Caving_AY_Honor.png?width=120'),
    (28, 'Xadrez', 'Atividades Recreativas (AR)', 'Movimentos das peças, aberturas básicas e conduta esportiva no jogo.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Chess_AY_Honor.png?width=120'),
    (29, 'Química', 'Ciência e Saúde (CS)', 'Estados da matéria, reações simples e segurança na manipulação de substâncias.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Chemistry_AY_Honor.png?width=120'),
    (30, 'Reanimação Cardiopulmonar', 'Ciência e Saúde (CS)', 'Reconhecimento da parada cardiorrespiratória e execução das manobras de RCP.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/CPR_AY_Honor.png?width=120'),
    (31, 'Sistema Cardiopulmonar', 'Ciência e Saúde (CS)', 'Anatomia e funcionamento do coração e dos pulmões e hábitos que os preservam.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cardiopulmonary_System_AY_Honor.png?width=120'),
    (32, 'Consciência sobre o Câncer', 'Ciência e Saúde (CS)', 'Fatores de risco, prevenção e importância do diagnóstico precoce.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cancer_Awareness_AY_Honor.png?width=120'),
    (33, 'Citologia', 'Ciência e Saúde (CS)', 'Estrutura da célula, suas organelas e o uso do microscópio.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cytology_AY_Honor.png?width=120'),
    (34, 'Recifes de Coral', 'Estudo da Natureza (EN)', 'Formação dos recifes, espécies associadas e ameaças à sua conservação.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Coral_Reefs_AY_Honor.png?width=120'),
    (35, 'Plantas Carnívoras', 'Estudo da Natureza (EN)', 'Espécies, mecanismos de captura e cultivo de plantas carnívoras.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Carnivorous_Plants_AY_Honor.png?width=120'),
    (36, 'Crustáceos', 'Estudo da Natureza (EN)', 'Características, ciclo de vida e importância ecológica dos crustáceos.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Crustaceans_AY_Honor.png?width=120'),
    (37, 'Cetáceos', 'Estudo da Natureza (EN)', 'Baleias e golfinhos: comportamento, migração e conservação.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cetaceans_AY_Honor.png?width=120'),
    (38, 'Gatos', 'Estudo da Natureza (EN)', 'Raças, comportamento e cuidados básicos com gatos domésticos.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cats_AY_Honor.png?width=120'),
    (39, 'Cigarras', 'Estudo da Natureza (EN)', 'Ciclo de vida, canto e papel das cigarras no ambiente.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cicadas_AY_Honor.png?width=120'),
    (40, 'Mudança Climática', 'Estudo da Natureza (EN)', 'Causas e efeitos da mudança do clima e atitudes de redução de impacto.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Climate_Change_AY_Honor.png?width=120'),
    (41, 'Cristais', 'Estudo da Natureza (EN)', 'Formação, sistemas cristalinos e identificação de cristais comuns.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Crystals_AY_Honor.png?width=120'),
    (42, 'Arte Culinária', 'Habilidades Domésticas (HD)', 'Higiene, medidas, métodos de cocção e preparo de refeições simples.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cooking_AY_Honor.png?width=120'),
    (43, 'Segurança na Cozinha', 'Habilidades Domésticas (HD)', 'Prevenção de queimaduras e cortes e manuseio seguro de alimentos.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cooking_Safety_AY_Honor.png?width=120'),
    (44, 'Preparo de Alimentos Culturais', 'Habilidades Domésticas (HD)', 'Pratos típicos de diferentes culturas e o contexto em que surgiram.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cultural_Food_Preparation_AY_Honor.png?width=120'),
    (45, 'Cuidado de Crianças', 'Habilidades Domésticas (HD)', 'Rotina, segurança e cuidados básicos no atendimento a crianças pequenas.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Child_Care_AY_Honor.png?width=120'),
    (46, 'Herança Cultural', 'Especialidades Regionais (ER)', 'Origens, costumes e manifestações culturais da própria região.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cultural_Heritage_AY_Honor.png?width=120'),
    (47, 'Diversidade Cultural', 'Especialidades Regionais (ER)', 'Convivência e respeito entre povos e culturas diferentes.', 'https://wiki.pathfindersonline.org/w/Special:FilePath/Cultural_Diversity_AY_Honor.png?width=120');

-- Disciplina
INSERT IGNORE INTO Disciplina (Classe_idClasse, Especialidade_idEspecialidade) VALUES
    (1, 22), (1, 42), (1, 38), (1, 12), (1, 26),
    (2, 23), (2, 25), (2, 35), (2, 19), (2, 15),
    (3, 24), (3, 34), (3, 29), (3, 2), (3, 13),
    (4, 30), (4, 36), (4, 18), (4, 43), (4, 16),
    (5, 31), (5, 40), (5, 20), (5, 6), (5, 46),
    (6, 27), (6, 37), (6, 8), (6, 28), (6, 47);
