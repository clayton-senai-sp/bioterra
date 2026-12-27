# Padrão dos cadastros da Bioterra

O cadastro de **Empreendimento** é a implementação de referência. Não existe uma entidade `Cliente` no modelo vigente: a organização e seu contato ficam no próprio empreendimento.

## Camadas

- `model`: entidade e validações;
- `repository`: acesso ao banco com Spring Data JPA;
- `service`: regras de negócio e transações;
- `controller`: rotas, validação e navegação;
- `templates`: listagem, formulário de inclusão/alteração e consulta.

## Rotas adotadas

| Ação | Método | Rota |
|---|---|---|
| Listar | GET | `/empreendimentos` |
| Abrir inclusão | GET | `/empreendimentos/novo` |
| Incluir | POST | `/empreendimentos` |
| Consultar | GET | `/empreendimentos/{id}` |
| Abrir alteração | GET | `/empreendimentos/{id}/editar` |
| Alterar | POST | `/empreendimentos/{id}` |

Depois de gravar, o controller redireciona para a listagem para evitar uma nova gravação ao atualizar a página.

## Fragments Thymeleaf

As partes compartilhadas ficam em `templates/fragments/fragments.html`: `head`, itens de navegação, menu lateral, barra superior, rodapé, atalhos móveis e scripts das tabelas.

Cada controller informa `activePage`, permitindo que o fragment destaque a seção atual. Novas telas devem reutilizar esses fragments, sem copiar o menu ou o rodapé.

## Ordem sugerida para os próximos cadastros

1. Empreendimento; **implementado**;
2. Contrato, relacionado a Empreendimento; **implementado**;
3. Local de trabalho, relacionado a Empreendimento; **implementado**;
4. Atividade; **implementado**;
5. Usuário e permissões; **implementado**;
6. Ordem de serviço, usando os cadastros anteriores; **implementado o cadastro-base**;
7. Serviços realizados (itens da OS); **implementado**;
8. Fotos dos serviços realizados; **implementado**;
9. Finalização e revisão das ordens; **implementado**.

## Ordem de serviço

A ordem nasce com situação `ABERTA` e registra contrato, data de execução, operador e observação. Somente ordens `ABERTA` ou `DEVOLVIDA` podem ser alteradas. A data do serviço é validada contra a vigência do contrato.

O operador é obtido automaticamente da sessão autenticada. Operadores somente visualizam e alteram ordens dos contratos aos quais estão vinculados em seu cadastro.

Finalização e cancelamento ficam disponíveis ao operador enquanto a ordem permite edição. Aprovação e devolução são ações exclusivas da gestão.

## Serviços realizados (itens da OS)

Cada item pertence a uma única ordem de serviço e registra atividade, local, descrição efetiva, resultado e, opcionalmente, quantidade com unidade. Quantidade e unidade são preenchidas juntas, a quantidade deve ser positiva e o local precisa pertencer ao empreendimento do contrato da ordem.

Itens podem ser incluídos ou alterados somente enquanto a ordem estiver `ABERTA` ou `DEVOLVIDA`. A atividade e o local são limitados aos registros ativos, preservando seleções antigas quando um cadastro é posteriormente inativado.

## Fotos e revisão da ordem

Fotos JPEG, PNG ou WebP de até 10 MB são armazenadas no banco de dados e também recebem uma cópia física em `uploads/fotos`. A tabela `fotos` mantém os metadados e o vínculo com o serviço; a tabela `foto_conteudos` mantém o conteúdo binário em `LONGBLOB`, evitando carregar imagens pesadas durante as listagens. Cada foto registra tipo (`ANTES`, `DEPOIS` ou `GERAL`), legenda, data de captura opcional, origem dessa data, envio e situação de revisão.

Registros anteriores, cujo arquivo ainda esteja no diretório configurado em `bioterra.upload-dir`, continuam disponíveis por compatibilidade. Nos novos uploads, o banco é a fonte principal da imagem e a pasta configurada mantém a cópia local.

O operador possui uma tela simplificada em `/itens-os/{id}/registro`. Nela, os botões de antes e depois acionam o seletor com preferência pela câmera traseira do dispositivo, exibem uma prévia antes do envio e salvam a imagem diretamente na galeria correspondente. O acesso continua limitado aos contratos autorizados para o operador autenticado.

A finalização exige ao menos um item e uma foto para cada item. Uma ordem finalizada pode ser aprovada ou devolvida por um usuário ativo. A aprovação também aprova suas fotos; a devolução reabre a edição e registra o motivo. Ordens abertas ou devolvidas também podem ser canceladas com justificativa.

Os HTML antigos de `prototipo-v2/dist/clientes` são apenas referência histórica. Não devem receber controller, rota nem item de menu.

## Dados de apresentação

Na inicialização, `DataInitializer` executa `db/dados-exemplo-relatorios.sql` de forma idempotente. A massa fictícia inclui três empreendimentos, contratos ativos e encerrados, atividades, locais operacionais, usuários de demonstração e ordens com serviços realizados em diferentes situações, além de evidências para os relatórios.

A carga é desabilitada por padrão. Em homologação, configure `BIOTERRA_DADOS_INICIAIS=true` e uma senha forte em `BIOTERRA_SENHA_INICIAL`. Os inicializadores independentes de administrador e operador continuam funcionando quando a carga de demonstração está desabilitada.

### Homologação com Docker Compose

Use um banco MySQL da Clever Cloud exclusivo para homologação e confirme que ele aceita conexões do servidor da aplicação. No servidor com Docker Compose, copie `.env.example` para `.env.homologacao` e substitua os marcadores pelo host, porta, nome, usuário e senha do banco e por senhas fortes e distintas para os usuários. Mantenha o arquivo privado: ele é ignorado pelo Git e não deve entrar na imagem Docker.

Execute `docker compose up -d --build` no diretório do projeto. O Compose injeta `.env.homologacao` no processo da aplicação; o Spring Boot lê as variáveis diretamente do ambiente. O serviço expõe a porta 8080 do servidor e mantém a cópia local de fotos no volume `bioterra-uploads`. Se alterar `SERVER_PORT`, ajuste também a porta interna no `compose.yaml`. O build da imagem não executa os testes porque os testes de integração escrevem no banco configurado; execute-os separadamente em um banco de teste isolado.

A carga inicial grava dados fictícios e cria usuários; confirme o banco antes da implantação. `BIOTERRA_SENHA_INICIAL` é obrigatória quando a carga está habilitada. Os usuários de demonstração do script herdam a senha do usuário `operador`, inclusive se ele já existia; variáveis de inicialização não alteram senhas existentes. Após a primeira carga, configure `BIOTERRA_DADOS_INICIAIS=false` e recrie o contêiner com `docker compose up -d` para evitar novas inserções. Nunca coloque senhas reais no repositório.

## Autenticação e autorização

O acesso utiliza formulário de login e as senhas permanecem armazenadas como hash PBKDF2. A sessão identifica automaticamente o usuário responsável pelas operações e o logout é realizado por uma requisição POST protegida contra CSRF.

- `OPERADOR`: acessa operações, itens e fotos somente dos contratos autorizados em seu cadastro;
- `GESTORA`: acessa cadastros, operações, relatórios, aprovação e devolução de ordens;
- `ADMINISTRADOR`: possui os acessos da gestão e administra usuários e permissões.

Em uma instalação sem usuários, o primeiro administrador pode ser criado sem registrar a senha no código. Antes de iniciar a aplicação, defina `BIOTERRA_ADMIN_LOGIN` e `BIOTERRA_ADMIN_SENHA`; opcionalmente, defina `BIOTERRA_ADMIN_NOME`. O cadastro somente é criado se o login ainda não existir. Depois do primeiro acesso, as variáveis podem ser removidas e os demais usuários devem ser mantidos pela tela de Usuários.
