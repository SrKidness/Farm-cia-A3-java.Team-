# Farmácia — sistema Java pelo terminal

Projeto acadêmico de gerenciamento de uma farmácia, com POO, controle de estoque,
vendas e três perfis de acesso. Não utiliza bibliotecas externas nem banco de dados.

## Requisitos de execução

- **JDK 17 ou superior**, com `java` e `javac` disponíveis no PATH.
- Terminal com suporte a UTF-8.
- Não é necessário instalar Maven, Gradle ou bibliotecas adicionais.

Confira a instalação com `java -version` e `javac -version`.
Se apenas `java` funcionar, configure ou instale um **JDK**, não somente o JRE.

## Executar no Windows

1. Extraia o ZIP inteiro, preservando as pastas.
2. Abra a pasta `farmacia-terminal`.
3. Clique duas vezes em `executar.bat`.

Também é possível executar pelo PowerShell, dentro dessa pasta:

```powershell
.\executar.bat
```

O script compila os arquivos e inicia o sistema. O `pause` mantém a janela aberta
após o encerramento ou se houver uma falha na compilação.

## Executar no Linux ou macOS

Dentro da pasta `farmacia-terminal`:

```sh
sh executar.sh
```

## Compilar e executar manualmente

Execute na pasta que contém `fontes.txt`. Crie `out` caso ainda não exista:

```sh
mkdir out
javac -encoding UTF-8 --release 17 -d out @fontes.txt
java -Dfile.encoding=UTF-8 -cp out farmacia.Main
```

O arquivo `fontes.txt` contém a lista de fontes, evitando diferenças de expansão
de curingas entre terminais. Se criar novos arquivos Java, acrescente-os à lista.
O primeiro comando pode avisar que `out` já existe; nesse caso, prossiga com os demais.

## Executar no IntelliJ IDEA ou VS Code

Abra a pasta do projeto, selecione um JDK 17 ou superior e execute o método
`main` de `src/farmacia/Main.java`. No IntelliJ, marque `src` como *Sources Root*
caso a IDE não reconheça os pacotes automaticamente. A classe principal é
`farmacia.Main`. Não é preciso juntar os arquivos em um só.

## Contas iniciais para demonstração

| Perfil | Login | Senha |
| --- | --- | --- |
| Administrador | `admin` | `admin123` |
| Estoquista | `estoque` | `estoque123` |
| Atendente | `atendente` | `atendente123` |

Essas são credenciais públicas de demonstração acadêmica. A classe `Senhas`
utiliza PBKDF2 com sal individual para não armazenar as senhas em texto puro
nos objetos. As credenciais iniciais constam no código para permitir a demonstração.
Em um terminal compatível, a digitação da senha fica oculta; no console da IDE
ou em entrada redirecionada, ela pode ficar visível.

## Permissões

| Operação | Administrador | Estoquista | Atendente |
| --- | --- | --- | --- |
| Consultar/pesquisar medicamentos e estoque | Sim | Sim | Sim |
| Cadastrar medicamento/lote | Sim | Sim | Não |
| Alterar nome, fabricante e preço | Sim | Sim | Não |
| Registrar entrada de estoque | Sim | Sim | Não |
| Desativar medicamento/lote | Sim | Sim | Não |
| Registrar venda | Sim | Não | Sim |
| Consultar histórico de vendas | Todas | Não | Apenas as próprias |
| Cadastrar/listar/desativar usuários | Sim | Não | Não |

Os menus exibem somente as operações permitidas. Digitar o número de uma opção
oculta também resulta em bloqueio. As classes de serviço fazem sua própria
validação de permissão, além da interface.

Os números das opções são fixos entre perfis. Por isso, alguns menus têm saltos
na numeração: a opção 6 é sempre venda, quando permitida.

## Funcionalidades e regras

- Autenticação por login e senha e troca de conta sem encerrar o programa.
- Cadastro, pesquisa por parte do nome, listagem, atualização e desativação de medicamentos.
- Cada cadastro representa um **medicamento/apresentação de um lote específico**.
  Quantidades e validade pertencem àquele lote.
- Lote e validade não podem ser alterados; um lote diferente exige novo cadastro.
- Entradas de estoque devem representar unidades do mesmo lote.
- Não permite cadastrar lote vencido, preço nulo/negativo/zero ou quantidade negativa.
- O preço aceita ponto ou vírgula e até duas casas decimais. Digite sem separador de milhar.
- Utiliza `BigDecimal` para os cálculos monetários.
- Datas são validadas de forma estrita: `31/02/2027`, por exemplo, é rejeitada.
- A validade abrange o dia informado. A partir do dia seguinte, o lote é considerado vencido.
- Não permite vender medicamento inativo, vencido ou em quantidade superior ao estoque.
- A venda aceita vários itens. Repetir um ID acumula a quantidade no carrinho.
- Todos os itens são validados antes de qualquer baixa de estoque.
- A confirmação exibe os subtotais e o total. Cancelar não altera o estoque.
- O comprovante e o histórico preservam nome, lote, preço e quantidade da compra original.
- A desativação impede novas operações sobre o registro e preserva o histórico.
- Logins são únicos, inclusive entre usuários inativos; letras maiúsculas são normalizadas.
- O administrador não pode desativar a própria conta, preservando um acesso administrativo ativo.
- Não existe exclusão definitiva de vendas, medicamentos ou usuários pela interface.
- A apresentação do medicamento (como dosagem e embalagem) faz parte de seu nome.

## Armazenamento e limites do escopo

**Todos os dados ficam em memória**, usando coleções `ArrayList` e `LinkedHashMap`.
Ao sair apenas da conta, eles permanecem na mesma execução. Ao fechar o programa,
todos os cadastros e vendas dessa sessão são perdidos. Na próxima execução,
reaparecem as três contas e os dois medicamentos de exemplo.

As validades dos exemplos são calculadas a partir do dia de execução para que
possam ser usados na apresentação. O sistema não lê nem grava arquivos de dados.
Persistência e banco de dados não foram exigidos no enunciado fornecido.

Este é um sistema acadêmico de estoque e vendas: não inclui emissão fiscal,
processamento de pagamento, receitas, medicamentos controlados ou integração
com sistemas regulatórios. 

## Organização e POO

| Arquivo ou grupo | Responsabilidade |
| --- | --- |
| `Main.java` | Instancia os serviços, cria os exemplos e inicia o menu. |
| `modelo/Usuario.java` | Classe abstrata com identidade, autenticação e contrato dos perfis. |
| `modelo/Administrador.java`, `Estoquista.java`, `Atendente.java` | Herdam de `Usuario` e definem perfil e permissões. |
| `modelo/Permissao.java` | Enumeração das permissões possíveis. |
| `modelo/Medicamento.java` | Dados e regras de um lote de medicamento. |
| `modelo/ItemVenda.java` | Dados e subtotal de cada item comprado. |
| `modelo/Venda.java` | Vendedor, data, itens e cálculo do total. |
| `servico/ControleAcesso.java` | Rejeita operações não autorizadas. |
| `servico/UsuarioService.java` | Autenticação e administração dos usuários. |
| `servico/EstoqueService.java` | Cadastros, consultas e operações de estoque. |
| `servico/VendaService.java` | Validação e registro das vendas e consulta do histórico. |
| `ui/Entrada.java` | Leitura e validação das entradas do terminal. |
| `ui/Menu.java` | Navegação e apresentação das informações. |
| `util/Senhas.java` | Geração de sal e verificação de senhas com recursos do JDK. |

- **Classes, objetos e construtores:** entidades e serviços são instanciados no sistema.
- **Encapsulamento:** atributos privados; métodos controlam as alterações; listas
  retornadas pelos serviços não permitem adicionar ou remover elementos.
- **Herança:** os três tipos de usuário herdam os atributos e comportamentos comuns.
- **Polimorfismo:** uma referência `Usuario` utiliza `getPerfil()` e `getPermissoes()`
  de acordo com a implementação concreta do objeto autenticado.
- **Condicionais:** permissões, estoque, validade e validações.
- **Repetições:** navegação, pesquisa, listagem e processamento dos itens da venda.
- **Coleções:** listas de entidades e mapa de IDs/quantidades do carrinho.
- **Tratamento de situações inválidas:** entradas são repetidas ou a operação é
  rejeitada com uma mensagem, mantendo o programa em funcionamento.

Veja `APRESENTACAO.md` para um roteiro prático de demonstração.

## Entrega no GitHub

O pacote está preparado para ser publicado, mas **a criação do repositório e a
publicação não foram realizadas**.

1. Crie um repositório **público** na conta da equipe.
2. Envie o conteúdo da pasta `farmacia-terminal`, mantendo a estrutura de `src`.
3. Coloque este `README.md` na raiz do repositório, junto de `fontes.txt` e dos scripts.
4. Envie os arquivos extraídos; não entregue somente um ZIP dentro do repositório.
5. Não envie a pasta gerada `out`, arquivos `.class` ou configurações pessoais da IDE.
6. Complete as informações de autoria abaixo.
7. Baixe uma cópia do repositório em outra pasta e execute para conferir a entrega.

O prazo informado no enunciado é **27/11**. A equipe deve compreender e conseguir
explicar o código.

## Autoria

Preencher antes da entrega:

- Integrantes:
- Curso / turma:
- Unidade curricular:
- Professor(a):
