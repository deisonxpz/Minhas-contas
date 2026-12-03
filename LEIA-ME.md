# Minhas Contas — app Android

Aplicativo para lembrar suas contas a pagar.
- Cadastre as contas: nome, valor e dia do vencimento.
- Toque em "Paguei" quando pagar.
- Todo dia às 9h o celular manda uma notificação com as contas que vencem em até 3 dias e com as atrasadas.

## Como gerar o APK pelo GitHub (faça no computador)

1. Descompacte este .zip. Vai aparecer a pasta **MinhasContas**.
2. Entre em **github.com** com sua conta.
3. Clique no **+** (canto de cima, à direita) e escolha **New repository**.
   - Em "Repository name", escreva: `minhas-contas`
   - Deixe marcado **Public** e clique em **Create repository**.
4. Na página que abrir, clique no link **uploading an existing file**.
5. Abra a pasta **MinhasContas** no computador, selecione **tudo o que está dentro dela**
   (inclusive a pasta `.github`) e arraste para a página do GitHub.
   - No Windows, se a pasta `.github` não aparecer, vá em Exibir → marque "Itens ocultos".
6. Espere terminar de enviar e clique em **Commit changes**.
7. Clique na aba **Actions**. Vai aparecer "Gerar APK" rodando (bolinha amarela).
   Espere uns 5 minutos até ficar com o ✓ verde.
8. Volte para a página principal do repositório e, à direita, clique em **Releases**.
   Lá estará o arquivo **MinhasContas.apk**.

## Como instalar no celular

1. No celular, abra github.com/SEU-USUARIO/minhas-contas/releases
2. Toque em **MinhasContas.apk** para baixar.
3. Abra o arquivo baixado e toque em **Instalar**.
   - Se o Android avisar sobre "fontes desconhecidas", toque em **Configurações** e
     permita a instalação para o Chrome (ou o app que você usou para baixar).
   - Se aparecer o aviso do Play Protect, toque em **Instalar mesmo assim**.
     Ele aparece porque o app não veio da Play Store.
4. Abra o app e **permita as notificações** quando ele pedir.
5. Toque em **Testar notificação** para ver se está funcionando.

## Dica
Se a notificação não chegar com o celular parado, vá em
Configurações → Apps → Minhas Contas → Bateria e escolha **Sem restrições**.
