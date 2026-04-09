# FitSync

Projeto Android nativo criado do zero para juntar:

- corpo: peso, alimentacao, calorias e meta diaria
- treino: exercicios, timer, dicas e suporte a midia
- BLE: balanca bluetooth e relogio generico na mesma base

## Stack

- Kotlin
- Jetpack Compose
- Hilt
- Room
- Navigation Compose
- Bluetooth LE nativo

## O que ja esta pronto

- onboarding com 4 passos: nome, idade, peso atual e peso alvo
- duas abas principais: Corpo e Treino
- calculo de BMR, manutencao e meta diaria com deficit de 500 kcal
- base inicial de alimentos com busca, refeicoes rapidas e lancamento por gramas
- registro manual de peso e grafico simples de tendencia semanal
- catalogo inicial de treinos com exercicio atual, series, descanso e timer
- scan BLE para descobrir balanca e relogio
- classificacao heuristica por nome e servicos GATT
- conexao BLE com descoberta de servicos, leitura e subscribe
- leitura padrao de bateria, FC, peso e body composition quando o hardware expuser GATT compativel
- persistencia local de perfil, alimentos, dispositivos, medicoes e payloads brutos

## Limite atual de hardware

- a balanca ja entra no fluxo de scan, conexao, leitura padrao e captura do payload bruto
- o relogio generico ja entra no fluxo de scan, conexao e leitura padrao de bateria e FC quando o firmware expuser servicos conhecidos
- parser proprietario final ainda depende do protocolo real anunciado pelos aparelhos

## Build local

1. Abra a pasta `fitness-ble-hub` no Android Studio.
2. Aguarde o sync do Gradle.
3. Rode `app` em um Android com Bluetooth habilitado.

## Continuar depois

Se quiser retomar o projeto mais tarde sem depender do historico da conversa, use:

`CONTINUAR.md`

## Git independente

Esta pasta tambem pode ser usada como repositorio Git proprio, separado do monorepo maior.

## APK gerado

O build debug compila em:

`app/build/outputs/apk/debug/app-debug.apk`

## Proximo passo recomendado

Com a balanca e o relogio em maos:

1. abrir a aba Corpo
2. permitir BLE
3. buscar aparelhos
4. conectar e observar servicos, bateria, FC e payloads
5. usar os frames salvos para fechar o parser vendor-specific que faltar
