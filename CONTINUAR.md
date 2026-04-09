# Continuacao do Projeto

Este arquivo existe para voce conseguir retomar o app sem depender da conversa.

## Onde estamos

- Projeto: `apps/fitness-ble-hub`
- Branch atual no Git: `codex/fitsync-android-ble-hub`
- APK debug gerado em: `app/build/outputs/apk/debug/app-debug.apk`
- Ultimo build validado: `:app:assembleDebug`
- Esta pasta agora tambem e um repositorio Git independente, com branch local `main`

## O que ja funciona

- onboarding com nome, idade, peso atual e peso alvo
- abas `Corpo` e `Treino`
- calculo de BMR, manutencao e meta com deficit de 500 kcal
- lancamento de alimentos e saldo calorico diario
- registro manual de peso e grafico simples de tendencia
- catalogo inicial de exercicios e timer de descanso
- scan BLE, conexao GATT, descoberta de services e subscribe
- leitura padrao de bateria, frequencia cardiaca, peso e body composition quando o aparelho expoe GATT compativel
- diagnostico BLE copiavel dentro da aba `Corpo`

## O que ainda falta

- parser proprietario da balanca real
- parser proprietario do relogio para passos, sono, SpO2, calorias e sync mais completo
- teste em aparelho fisico com os dois hardwares
- refinamentos de produto, historico e analytics

## Como rodar

No Android Studio:

1. abrir a pasta `apps/fitness-ble-hub`
2. esperar o sync
3. rodar o modulo `app`

No terminal PowerShell:

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat :app:assembleDebug --no-build-cache
```

## Como coletar os dados BLE

1. instalar o app no Android
2. abrir a aba `Corpo`
3. tocar em `Permitir BLE`
4. tocar em `Buscar aparelhos`
5. conectar na balanca ou no relogio
6. rolar ate `Diagnostico BLE`
7. tocar em `Copiar diagnostico BLE`
8. salvar o texto copiado

O diagnostico inclui:

- nome e endereco do aparelho
- tipo inferido: balanca, relogio ou generico
- RSSI
- service UUIDs anunciados
- manufacturer ID
- manufacturer data em hex
- scan record bruto em hex
- services descobertos na conexao
- metadata lida do GATT
- payloads recentes
- eventos BLE persistidos

## Arquivos mais importantes

### BLE

- `app/src/main/java/com/playtecnologia/fitnessblehub/ble/AndroidBleScanner.kt`
- `app/src/main/java/com/playtecnologia/fitnessblehub/ble/AndroidBleConnector.kt`
- `app/src/main/java/com/playtecnologia/fitnessblehub/core/BlePayloadParser.kt`
- `app/src/main/java/com/playtecnologia/fitnessblehub/core/BleDeviceClassifier.kt`
- `app/src/main/java/com/playtecnologia/fitnessblehub/data/repository/BleRepository.kt`

### UI

- `app/src/main/java/com/playtecnologia/fitnessblehub/ui/FitnessBleHubRoot.kt`
- `app/src/main/java/com/playtecnologia/fitnessblehub/ui/screen/body/BodyScreen.kt`
- `app/src/main/java/com/playtecnologia/fitnessblehub/ui/screen/training/TrainingScreen.kt`
- `app/src/main/java/com/playtecnologia/fitnessblehub/ui/screen/onboarding/OnboardingScreen.kt`
- `app/src/main/java/com/playtecnologia/fitnessblehub/ui/components/FitSyncComponents.kt`

### Estado e regra de negocio

- `app/src/main/java/com/playtecnologia/fitnessblehub/ui/viewmodel/BodyViewModel.kt`
- `app/src/main/java/com/playtecnologia/fitnessblehub/ui/viewmodel/TrainingViewModel.kt`
- `app/src/main/java/com/playtecnologia/fitnessblehub/ui/viewmodel/OnboardingViewModel.kt`
- `app/src/main/java/com/playtecnologia/fitnessblehub/core/FitnessGoalEngine.kt`
- `app/src/main/java/com/playtecnologia/fitnessblehub/data/repository/FitnessRepository.kt`

## Proximo passo recomendado

Ordem mais eficiente:

1. coletar o diagnostico BLE real da balanca
2. mapear o payload de peso
3. repetir o processo com o relogio
4. so depois fechar extras de produto

## Se for continuar o parser

Regra pratica:

- se o dado vier em service padrao, implemente em `BlePayloadParser.kt`
- se o dado vier em UUID proprietario, registre o UUID e crie um bloco especifico com comentario do aparelho
- sempre compare o valor mostrado fisicamente no aparelho com o hex capturado no mesmo instante

## Avisos

- o workspace Git maior tem muitas mudancas em outros projetos; quando for commitar este app, prefira sempre stagear so `apps/fitness-ble-hub`
- para trabalhar de forma isolada, voce pode usar o Git deste proprio diretorio:

```powershell
cd apps/fitness-ble-hub
git status
git add .
git commit -m "sua mensagem"
```

- para conectar um remoto novo depois:

```powershell
git remote add origin <url-do-repositorio>
git push -u origin main
```
- o banco Room esta em versao `2` e usa `fallbackToDestructiveMigration`, entao alterar entidades pode limpar os dados locais de teste
