-- =====================================================
-- Loja de Games - Dados de exemplo (Parte 3: consultas)
--
-- Execute DEPOIS do script.sql, no mesmo banco (loja_games).
-- Cadastra gêneros, jogos, clientes e compras com os jogos
-- comprados (tabela compra_jogo), que a aplicação ainda não
-- cadastra por tela. Pode ser executado mais de uma vez:
-- o que já existe é ignorado e as compras não são duplicadas.
-- =====================================================

-- Gêneros
insert into genero (nome) values
    ('Ação'), ('Aventura'), ('RPG'), ('Esporte'), ('Corrida')
on conflict (nome) do nothing;

-- Jogos
insert into jogo (titulo, preco_venda, preco_aluguel, lancamento, classificacao_indicativa) values
    ('The Legend of Zelda: Breath of the Wild',  299.90, 29.90, '2017-03-03', 'Livre'),
    ('The Legend of Zelda: Tears of the Kingdom', 349.90, 34.90, '2023-05-12', '12 anos'),
    ('God of War',                                199.90, 19.90, '2018-04-20', '18 anos'),
    ('The Witcher 3: Wild Hunt',                  129.90, 14.90, '2015-05-19', '18 anos'),
    ('Forza Horizon 5',                           249.90, 24.90, '2021-11-09', 'Livre'),
    ('FC 25',                                     299.90, 29.90, '2024-09-27', 'Livre'),
    ('Hollow Knight',                              46.99,  9.90, '2017-02-24', '10 anos'),
    ('Celeste',                                    36.99,  7.90, '2018-01-25', 'Livre')
on conflict (titulo) do nothing;

-- Gênero de cada jogo
insert into jogo_genero (id_jogo, id_genero)
select j.id_jogo, g.id_genero
from (values
    ('The Legend of Zelda: Breath of the Wild',   'Aventura'),
    ('The Legend of Zelda: Breath of the Wild',   'Ação'),
    ('The Legend of Zelda: Tears of the Kingdom', 'Aventura'),
    ('The Legend of Zelda: Tears of the Kingdom', 'Ação'),
    ('God of War',                                'Ação'),
    ('God of War',                                'Aventura'),
    ('The Witcher 3: Wild Hunt',                  'RPG'),
    ('Forza Horizon 5',                           'Corrida'),
    ('FC 25',                                     'Esporte'),
    ('Hollow Knight',                             'Aventura'),
    ('Hollow Knight',                             'Ação'),
    ('Celeste',                                   'Aventura')
) as v(titulo, genero)
join jogo j   on j.titulo = v.titulo
join genero g on g.nome   = v.genero
on conflict do nothing;

-- Clientes
insert into cliente (nome, cpf, telefone) values
    ('Ana Beatriz Lima',     '11111111111', '83991110001'),
    ('Carlos Eduardo Souza', '22222222222', '83991110002'),
    ('Mariana Alves',        '33333333333', '83991110003'),
    ('João Pedro Santos',    '44444444444', '83991110004')
on conflict (cpf) do nothing;

-- Compras e os jogos de cada compra.
-- O valor_total de cada compra é a soma dos preços dos jogos.
do $$
declare
    r        record;
    v_compra int;
begin
    -- só cadastra as compras de exemplo uma vez
    if exists (select 1 from compra_jogo) then
        raise notice 'Compras de exemplo já cadastradas. Nada a fazer.';
        return;
    end if;

    for r in
        select * from (values
            ('11111111111', 'Pix',               '2026-11-03'::date, 'Paga',      array['The Legend of Zelda: Breath of the Wild']),
            ('11111111111', 'Cartão de crédito', '2026-11-20',       'Paga',      array['The Legend of Zelda: Tears of the Kingdom', 'Hollow Knight']),
            ('22222222222', 'Cartão de débito',  '2026-11-12',       'Paga',      array['God of War']),
            ('22222222222', 'Boleto',            '2026-11-25',       'Pendente',  array['The Witcher 3: Wild Hunt', 'Celeste']),
            ('33333333333', 'Pix',               '2026-11-18',       'Paga',      array['FC 25']),
            ('33333333333', 'Cartão de crédito', '2026-12-01',       'Cancelada', array['Forza Horizon 5']),
            ('44444444444', 'Pix',               '2026-12-02',       'Paga',      array['The Legend of Zelda: Breath of the Wild', 'Celeste']),
            ('44444444444', 'Cartão de débito',  '2026-12-05',       'Paga',      array['Forza Horizon 5'])
        ) as t(cpf, pagamento, data_venda, status, jogos)
    loop
        insert into compra (data_venda, valor_total, status, id_cliente, id_pagamento)
        values (
            r.data_venda,
            (select sum(preco_venda) from jogo where titulo = any(r.jogos)),
            r.status,
            (select id_cliente   from cliente         where cpf  = r.cpf),
            (select id_pagamento from forma_pagamento where tipo = r.pagamento)
        )
        returning id_compra into v_compra;

        insert into compra_jogo (id_compra, id_jogo)
        select v_compra, id_jogo from jogo where titulo = any(r.jogos);
    end loop;
end
$$;
