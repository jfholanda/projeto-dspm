begin;

alter table public.study_materials enable row level security;

revoke all privileges on table public.study_materials from anon;
grant usage on schema public to anon;
grant select on table public.study_materials to anon;

drop policy if exists read_published_study_materials on public.study_materials;
create policy read_published_study_materials
    on public.study_materials
    for select
    to anon
    using (is_published = true);

insert into public.study_materials (
    id,
    title,
    subject,
    description,
    chapters,
    question,
    answers,
    correct_answer_index,
    is_published,
    updated_at
)
values
    (
        'machine-learning',
        'Aprendizado de Máquina',
        'Inteligência Artificial',
        'Modelos, treinamento e otimização, em textos introdutórios próprios.',
        jsonb_build_array(
            jsonb_build_object(
                'title', 'Introdução',
                'text', 'Um modelo aprende padrões em exemplos de treinamento. A avaliação usa outros exemplos para verificar se o aprendizado se aplica a dados novos.',
                'keyIdea', 'Treinar e avaliar são etapas distintas.'
            ),
            jsonb_build_object(
                'title', 'Gradiente descendente',
                'text', 'O gradiente indica a direção de maior crescimento do erro. O algoritmo atualiza os parâmetros na direção oposta. A taxa de aprendizado controla o tamanho de cada passo: valores altos podem ultrapassar a solução, e valores baixos exigem mais passos.',
                'keyIdea', 'A taxa de aprendizado controla o tamanho da atualização dos parâmetros.'
            )
        ),
        'O que a taxa de aprendizado controla?',
        jsonb_build_array(
            'O tamanho da atualização dos parâmetros',
            'A quantidade de exemplos',
            'O número de camadas'
        ),
        0,
        true,
        now()
    ),
    (
        'design-software',
        'Design de Software',
        'Engenharia de Software',
        'Organização de código e princípios de projeto, com exemplos próprios.',
        jsonb_build_array(
            jsonb_build_object(
                'title', 'Responsabilidades',
                'text', 'Uma responsabilidade representa um motivo para mudar. Separar responsabilidades permite alterar uma regra sem modificar partes que tratam de outras decisões.',
                'keyIdea', 'Uma unidade deve reunir comportamentos que mudam pelo mesmo motivo.'
            ),
            jsonb_build_object(
                'title', 'Inversão de dependência',
                'text', 'Regras de alto nível podem depender de contratos em vez de implementações concretas. Um adaptador implementa o contrato e pode ser substituído sem alterar a regra.',
                'keyIdea', 'Depender de abstrações permite substituir detalhes de infraestrutura.'
            )
        ),
        'O que facilita substituir uma implementação?',
        jsonb_build_array(
            'Depender de um contrato',
            'Usar estado global',
            'Acoplar a regra à infraestrutura'
        ),
        0,
        true,
        now()
    ),
    (
        'redes',
        'Redes de Computadores',
        'Sistemas Distribuídos',
        'Comunicação entre sistemas e transporte, em conteúdo demonstrativo próprio.',
        jsonb_build_array(
            jsonb_build_object(
                'title', 'Comunicação em camadas',
                'text', 'As camadas dividem responsabilidades da comunicação. Cada camada oferece serviços à camada superior e utiliza serviços da inferior.',
                'keyIdea', 'Camadas organizam responsabilidades e contratos de comunicação.'
            ),
            jsonb_build_object(
                'title', 'Camada de transporte',
                'text', 'O transporte conecta processos por meio de portas. TCP oferece um fluxo ordenado e confiável. UDP envia datagramas sem garantir entrega ou ordem.',
                'keyIdea', 'TCP oferece entrega confiável e ordenada de um fluxo de bytes.'
            )
        ),
        'Qual característica é oferecida pelo TCP?',
        jsonb_build_array(
            'Fluxo confiável e ordenado',
            'Entrega sem ordem garantida',
            'Ausência de portas'
        ),
        0,
        true,
        now()
    )
on conflict (id) do update set
    title = excluded.title,
    subject = excluded.subject,
    description = excluded.description,
    chapters = excluded.chapters,
    question = excluded.question,
    answers = excluded.answers,
    correct_answer_index = excluded.correct_answer_index,
    is_published = excluded.is_published,
    updated_at = excluded.updated_at;

commit;
