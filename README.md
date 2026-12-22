# iCamera Pro — projeto Android

Projeto inicial em Kotlin + CameraX, com interface escura inspirada na organização dos controles da câmera do iPhone.

## Compatibilidade
- Android 10 (API 29) ou superior.
- O Galaxy S21 FE 5G atende ao requisito mínimo.
- A base não bloqueia outros Androids compatíveis; ainda não há validação exclusiva de modelos Galaxy S20+.

## Recursos que funcionam nesta base
- Preview da câmera traseira e frontal.
- Captura de fotos.
- Gravação de vídeo.
- Salvamento em `Pictures/iCameraPro` e `Movies/iCameraPro`.
- Botão Fotos abre o seletor de mídia do Android.
- Interface inicial com seletores de filtros e modos.

## Recursos ainda não implementados
Live Photo, filtros aplicados à imagem, câmera lenta, time-lapse, zoom por gesto, foco por toque, exposição manual e controles avançados. Os botões/seletores de alguns desses recursos aparecem na interface, mas não significam que a função esteja pronta.

## Compilar pelo GitHub Actions
1. Crie um repositório no GitHub.
2. Extraia o ZIP e envie o conteúdo da pasta `iCameraPro` para a raiz do repositório. A pasta `.github` precisa ser enviada também.
3. Use a branch `main` (ou `master`).
4. Abra a aba **Actions** no repositório.
5. Se necessário, habilite GitHub Actions para o repositório.
6. O workflow **Build iCamera Pro APK** será executado automaticamente após o push. Também pode ser iniciado em **Actions > Build iCamera Pro APK > Run workflow**.
7. Quando terminar com sucesso, abra a execução e baixe o arquivo em **Artifacts > iCameraPro-debug-apk**.
8. Extraia o artifact ZIP baixado para encontrar `app-debug.apk`.

## Requisitos da compilação
O workflow usa Ubuntu, Java 17, Gradle 8.9 e executa `gradle assembleDebug`. O APK é de depuração, não assinado para publicação na Play Store.

## Sobre o limite de 3 MB
Não há garantia de APK abaixo de 3 MB. CameraX e as dependências Android podem ultrapassar esse limite. O tamanho real só pode ser confirmado depois da compilação.
