# Afinador

Afinador de violão para Android, feito com Kotlin e Jetpack Compose. O app ouve o violão pelo microfone, reconhece a corda tocada e mostra se é preciso apertar ou afrouxar.

O som é analisado no próprio celular. Nada é gravado nem enviado.

<p align="center">
  <img src="docs/prints/ajustando.png" width="270" alt="Tela do afinador com a corda Lá 21 cents abaixo do tom e o aviso Aperte a corda">
  <img src="docs/prints/afinada.png" width="270" alt="Tela do afinador com a corda Lá afinada, tudo em verde">
</p>

## O que ele faz

- Reconhece a corda sozinho, ou deixa você fixar uma corda tocando na nota
- Mostra a nota, a frequência em Hz e a diferença em cents
- Marca as cordas que já estão afinadas
- Oferece quatro afinações:

| Afinação | Notas, da 6ª à 1ª corda |
| --- | --- |
| Padrão | Mi Lá Ré Sol Si Mi |
| Meio tom abaixo | Ré♯ Sol♯ Dó♯ Fá♯ Lá♯ Ré♯ |
| Um tom abaixo | Ré Sol Dó Fá Lá Ré |
| Ré grave (Drop D) | Ré Lá Ré Sol Si Mi |

## Como rodar

Você precisa do Android Studio e de um celular com Android 7.0 (API 24) ou mais recente. Prefira um aparelho de verdade, porque o app depende do microfone.

1. Clone o repositório:

   ```
   git clone https://github.com/robsonrodriguesjunior/afinador.git
   ```

2. Abra a pasta no Android Studio e espere o Gradle sincronizar.
3. Rode o app e permita o uso do microfone.

Para rodar os testes:

```
./gradlew testDebugUnitTest
```

No Windows, use `.\gradlew.bat testDebugUnitTest`.

## Como funciona

1. `Microphone.kt` captura o áudio a 44.100 Hz e entrega blocos de 4.096 amostras.
2. `PitchDetector.kt` compara o som com cópias atrasadas dele mesmo. O atraso em que os dois mais se parecem é o período da onda, e dele sai a frequência. A técnica é baseada no algoritmo YIN.
3. `Tuner.kt` usa a mediana das últimas leituras para evitar saltos, escolhe a corda mais próxima e calcula a diferença em cents.
4. `TunerScreen.kt` desenha o resultado na tela.

Um cent é um centésimo de semitom. A corda conta como afinada quando a diferença é de até 5 cents.

## Estrutura

O código fica em `app/src/main/java/io/github/robsonrjunior/afinador`:

| Caminho | Conteúdo |
| --- | --- |
| `audio/` | Captura do microfone e detecção da frequência |
| `tuning/` | Notas, afinações e lógica do afinador |
| `ui/` | Tela, cores e tema |
| `MainActivity.kt` | Permissão do microfone e ligação entre as partes |
