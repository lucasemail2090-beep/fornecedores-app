# Coladinho

[Baixar o APK assinado para Android 8.0 ou mais recente](https://github.com/lucasemail2090-beep/fornecedores-app/raw/refs/heads/coladinho/Coladinho.apk)

Abra o arquivo baixado no Android e toque em **Instalar**. A primeira tela inclui quatro exemplos editáveis. Toque em **Novo post-it** para começar. Escolha Compras e escreva um item por linha ou escolha Lembrete e defina a data e a hora. Permita notificações para receber avisos. O Android pode adiar os alertas para economizar bateria.

O mural fica salvo no aparelho. Desinstalar o app ou limpar seus dados apaga as notas. O app não requer internet.

## Compilar

Use Linux com JDK 17 ou 21, zip e Android SDK com plataforma 35 e Build Tools 35.0.0. Defina ANDROID_HOME, KEYSTORE (caminho para um arquivo de assinatura com uma chave) e KS_PASS (senha do arquivo e da chave). Execute `bash build.sh`. A chave privada não é distribuída. Uma compilação com outra chave não atualiza uma instalação existente.

As fontes Nunito e Caveat acompanham as respectivas licenças em assets.

SHA-256 da versão 1.0

`0b22620579211a650022ef2cc1cee648999078c5f7f4cdcdb9c2dc94bd30ac2b`
