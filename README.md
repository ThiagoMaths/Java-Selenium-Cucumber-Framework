# Framework de automação web com Java, Selenium e Cucumber

[![Status dos testes](https://github.com/ThiagoMaths/Java-Selenium-Cucumber-Framework/actions/workflows/CI-pipeline.yml/badge.svg?branch=fix%2Fci-failure-reporting)](https://github.com/ThiagoMaths/Java-Selenium-Cucumber-Framework/actions/workflows/CI-pipeline.yml)

Projeto de automação de testes de interface com **Java 21**, **Selenium WebDriver** e **Cucumber**. Utiliza Page Object Model para separar a interação com as páginas das etapas e validações dos cenários.

Há dois ambientes de execução: uma página local controlada, usada para validar o framework no CI, e a aplicação pública TutorialsNinja, com cenários de busca, login e cadastro.

## Tecnologias e organização

- **Java 21 e Maven:** compilação, dependências e execução.
- **Selenium:** controle de Chrome e Firefox.
- **Cucumber e JUnit:** cenários em Gherkin e testes de unidade.
- **Allure:** relatórios HTML dos cenários Cucumber.
- **SQLite, OpenCSV e JavaFaker:** armazenamento e geração de dados dos cenários da demo.
- **GitHub Actions:** execução automática e armazenamento dos resultados.

```text
.github/workflows/CI-pipeline.yml
TutorialsNinja/
├── pom.xml
└── src/
    ├── main/java/com/tutorialsninja/automation/
    │   ├── base/
    │   ├── config/
    │   ├── framework/
    │   └── utils/
    ├── main/resources/ConfigurationFile/config.properties
    ├── test/java/com/tutorialsninja/automation/
    │   ├── fixtures/
    │   ├── framework/
    │   ├── pages/
    │   ├── runner/
    │   └── stepdef/
    └── test/resources/
        ├── FeatureFiles/
        └── csv/
```

O `DriverManager` mantém a referência do navegador em `ThreadLocal` e a remove mesmo se o fechamento da sessão falhar. A execução dos cenários continua sequencial: configurações compartilhadas e dados de teste ainda precisam ser isolados antes de habilitar paralelismo.

## Executar os testes locais

Pré-requisitos: JDK 21, Maven e Chrome ou Firefox instalados. O gerenciamento do driver pode precisar de acesso à internet no primeiro uso. Allure Commandline é necessário apenas para visualizar o relatório HTML localmente.

```shell
git clone https://github.com/ThiagoMaths/Java-Selenium-Cucumber-Framework.git
cd Java-Selenium-Cucumber-Framework
mvn -f TutorialsNinja/pom.xml clean verify -Dbrowser.type=chrome -Dbrowser.headless=true -Dcucumber.filter.tags=@local
```

Para executar com Firefox, substitua `-Dbrowser.type=chrome` por `-Dbrowser.type=firefox`. Os comandos acima partem da raiz do repositório; também é possível entrar em `TutorialsNinja` e executar o Maven sem `-f TutorialsNinja/pom.xml`.

A seleção `@local` executa **três cenários de navegador**:

1. Busca de MacBook.
2. Busca de iPhone.
3. Busca de um produto inexistente e validação da mensagem de resultado vazio.

Cada cenário inicia e encerra um servidor HTTP local com uma página mínima de loja e catálogo fixo. O Selenium utiliza os mesmos objetos de página de busca do projeto. Também são executados **dois testes de unidade** sobre a limpeza da referência do driver.

Esses testes validam o framework em uma interface controlada. Eles não comprovam o comportamento da demo externa, dos fluxos de conta ou de uma loja em produção.

## Suítes da demo externa

| Tag | Cobertura |
| --- | --- |
| `@local` | Três cenários na página local controlada. |
| `@smoke` | Quatro cenários da demo: login sem credenciais, buscas por MacBook e iPhone e busca sem resultado. |
| `@regression` | Os 12 cenários da demo, incluindo login, recuperação de senha, cadastro e busca. |

```shell
mvn -f TutorialsNinja/pom.xml clean test -Dbrowser.type=chrome -Dbrowser.headless=true -Dcucumber.filter.tags=@smoke
```

Para selecionar a suíte completa da demo, troque `@smoke` por `@regression`. Sem filtro, o Maven inclui os cenários locais e externos, além dos testes de unidade.

As buscas parametrizadas conferem o nome do produto; a busca negativa verifica o texto da mensagem. Login e cadastro possuem validações explícitas, incluindo a rejeição de e-mail duplicado.

**Limitação atual:** a demo apresenta uma tela de verificação de acesso para a automação no GitHub. Os 12 cenários externos ainda não foram validados funcionalmente nesta atualização. Sua execução exige um ambiente autorizado que permita automação, além dos dados necessários aos fluxos de conta. A suíte local não substitui essa validação.

## Configuração

O arquivo `TutorialsNinja/src/main/resources/ConfigurationFile/config.properties` define a URL da demo, o navegador padrão e o tempo de carregamento.

| Propriedade da JVM | Finalidade |
| --- | --- |
| `browser.type` | Selecionar `chrome` ou `firefox`. |
| `browser.headless` | Usar `true` para executar sem janela visível. |
| `app.url` | Sobrescrever a URL da aplicação externa. |
| `pageLoadTimeout` | Definir o limite de carregamento em segundos. |
| `cucumber.filter.tags` | Selecionar os cenários por expressão de tags. |
| `cucumber.execution.dry-run` | Conferir os passos sem executar a interação com o navegador. |

Nos cenários `@local`, a URL é substituída temporariamente pelo servidor local e restaurada ao final.

Para conferir os vínculos dos passos dos 15 cenários Cucumber:

```shell
mvn -f TutorialsNinja/pom.xml test -Dcucumber.execution.dry-run=true
```

Essa conferência não valida o comportamento da aplicação. Os dois testes de unidade continuam sendo executados normalmente.

## Integração contínua e relatórios

O workflow `.github/workflows/CI-pipeline.yml` acompanha pushes e pull requests para `fix/ci-failure-reporting` (branch padrão), `master` e `Refactor`.

Nas execuções automáticas, ele roda os três cenários locais e os dois testes de unidade em **Chrome e Firefox**, em sequência para reutilizar os caches. A execução manual permite escolher um navegador e a expressão de tags.

O pipeline prepara Java 21, executa os testes, gera o relatório Allure e disponibiliza os resultados por navegador. Falhas de teste fazem o CI falhar. Maven e Allure utilizam cache; o download do Allure tem tentativas limitadas para falhas temporárias.

Os artefatos `ui-results-chrome` e `ui-results-firefox` incluem o relatório HTML e os resultados do Surefire. Os arquivos ficam disponíveis na página da execução do GitHub Actions por sete dias.

Para visualizar os resultados locais dos cenários Cucumber:

```shell
allure serve TutorialsNinja/target/allure-results
```

Os resultados de unidade e dos cenários também ficam em `TutorialsNinja/target/surefire-reports`. Os arquivos atuais do Allure ficam dentro de `target`, para evitar misturar resultados antigos com uma nova execução.

A etapa existente de publicação no GitHub Pages está restrita ao Chrome em execuções de `master` fora de pull requests. Ela não publica a partir da nova branch padrão e não foi validada nesta atualização. Os artefatos da execução são a referência para os resultados recentes.

## Validação da atualização de novembro de 2026

- Cinco testes passaram em Chrome e em Firefox no GitHub Actions: três cenários locais e dois testes de unidade por navegador.
- Os relatórios Allure e os artefatos dos dois navegadores foram gerados.
- Os 15 cenários Cucumber passaram na conferência de vínculos dos passos.
- A suíte externa e a publicação no GitHub Pages permanecem sem validação funcional.

[Consultar a execução validada](https://github.com/ThiagoMaths/Java-Selenium-Cucumber-Framework/actions/runs/46330168749).

As alterações estão registradas em [CHANGELOG.md](CHANGELOG.md).
