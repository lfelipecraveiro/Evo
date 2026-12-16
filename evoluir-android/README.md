# Evoluir

App Android nativo (Kotlin + Jetpack Compose) de desenvolvimento pessoal com gamificação. Funciona offline; os dados ficam no aparelho.

## Recursos (v0.1)
- Hábitos diários em 9 áreas, com versão mínima, pausa e modo baixa energia
- XP, níveis, missão diária, sequência tolerante a um dia de falha e conquistas
- Gráfico semanal, totais por área, tema claro e escuro

## Gerar o APK
Faça push para o GitHub, abra **Actions > Android** e baixe o artefato `evoluir-apk`.
Localmente: abra a pasta no Android Studio (JDK 17).

O APK é de teste (debug). Cada build do Actions usa uma chave nova: para atualizar é preciso desinstalar o anterior, **o que apaga os dados**. Antes do uso contínuo, configure uma chave de assinatura fixa.

## Arquitetura
`Rules.kt` (regras e gamificação), `Store.kt` (persistência), `MainActivity.kt` (interface).

## Próximas etapas
Objetivos e metas, frequência e horários, notificações, relatórios mensais e anuais, temporadas, moedas, social e IA.

## Licença
Ainda não definida. Escolha uma antes de aceitar contribuições.
