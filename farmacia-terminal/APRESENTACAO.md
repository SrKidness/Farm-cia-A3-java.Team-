# Roteiro de apresentação

## Preparação

1. Instale o JDK 17 ou superior na máquina da apresentação.
2. Execute `executar.bat` (Windows) ou `sh executar.sh` (Linux/macOS).
3. Mantenha o sistema aberto enquanto alterna entre as contas. Fechar o programa
   reinicia os dados; sair da conta com a opção 0 preserva a sessão do sistema.
4. Os IDs iniciais dos medicamentos são 1 e 2. As contas iniciais são:
   `admin/admin123`, `estoque/estoque123`, `atendente/atendente123`.

## 1. Apresentar a proposta

“Este sistema gerencia medicamentos por lote, controla o estoque e registra
vendas. Administrador, estoquista e atendente têm responsabilidades diferentes.
A aplicação roda no terminal e usa coleções em memória.”

## 2. Demonstrar o estoquista

- Entre com `estoque` / `estoque123`.
- Use a opção 1 e pressione Enter na pesquisa para listar os exemplos.
- Use a opção 4 para adicionar 5 unidades ao medicamento de ID 1.
- Liste novamente: o estoque passou de 30 para 35.
- Digite a opção 6, embora ela não apareça: o acesso à venda será negado.
- Se houver tempo, cadastre um lote novo pela opção 2, com validade futura.
- Saia da conta com a opção 0.

## 3. Demonstrar o atendente

- Entre com `atendente` / `atendente123`.
- Mostre que não aparecem as opções de gestão de estoque e usuários.
- Digite a opção 4: a entrada de estoque é negada.
- Use a opção 6 para iniciar uma venda.
- Informe ID 1, quantidade 2; ID 2, quantidade 1; depois ID 0 para finalizar.
- Confira o total de **R$ 23,90** e confirme com `s`.
- Consulte os medicamentos: os estoques serão 33 e 19, se seguiu os passos acima.
- Consulte o histórico pela opção 7.
- Tente comprar quantidade superior ao estoque: o item será rejeitado.
- Para demonstrar cancelamento, monte outra compra, finalize com 0 e responda `n`.
- Saia da conta.

## 4. Demonstrar o administrador

- Entre com `admin` / `admin123` e mostre o menu completo.
- Consulte o histórico: o administrador vê também a venda feita pelo atendente.
- Altere o preço do medicamento 1 pela opção 3 e consulte novamente o histórico:
  a venda anterior continua com o preço original.
- Cadastre um usuário de teste pela opção 8 e liste os usuários pela opção 9.
- Desative esse usuário pela opção 10 e tente entrar com a conta: o acesso é negado.
- Opcionalmente, desative um medicamento e demonstre que ele não pode mais ser vendido.

## 5. Explicar o código

| Conceito | Onde mostrar |
| --- | --- |
| Separação de responsabilidades | `Main`, `Menu` e os três serviços. |
| Encapsulamento | Atributos privados de `Medicamento` e métodos de atualização/estoque. |
| Herança | `Administrador`, `Estoquista` e `Atendente` estendem `Usuario`. |
| Polimorfismo | `Usuario usuario` na autenticação; chamadas a `getPermissoes()` e `getPerfil()`. |
| Condicionais | Validações e controle de acesso. |
| Repetição | `while` dos menus e `for` de itens/listagens. |
| Coleções | `ArrayList` dos serviços e `LinkedHashMap` do carrinho. |
| Regra de negócio | `validarVenda` e validação completa antes da baixa em `VendaService`. |
| Precisão monetária | `BigDecimal` nos preços e totais. |

## Perguntas que a equipe deve saber responder

- Por que separar em arquivos? Para organizar responsabilidades e permitir manutenção.
- Por que não colocar tudo no `Main`? Para que a classe principal só inicialize a aplicação.
- O que o atendente não pode fazer? Gerenciar estoque e usuários ou consultar vendas de outros atendentes.
- Esconder uma opção basta? Não: os serviços também verificam a permissão.
- O que acontece se o segundo item de uma compra for inválido? Nenhum item tem o estoque baixado.
- Por que desativar em vez de excluir? Para bloquear operações futuras e preservar referências históricas.
- O que acontece ao fechar? Os dados são perdidos; o escopo atual usa memória, sem persistência.
- O que é polimorfismo neste projeto? A mesma referência `Usuario` apresenta perfil e permissões específicos de sua subclasse.

O README e o repositório público devem estar prontos antes da entrega. Estudem os
arquivos e ajustem o projeto às orientações efetivamente trabalhadas na turma.
