# Contactes — Pràctica 1C

**Autor:** Renzo Povis · DAM2B · Mòdul 0489 Programació Multimèdia i Dispositius Mòbils

Aplicació Android (Kotlin) que mostra una agenda de contactes carregada d'Internet
(`https://jsonplaceholder.typicode.com/users`). Si no hi ha connexió, carrega la còpia local
`assets/contactes.json` i avisa l'usuari.

## Què fa

- **Llista** (`MainActivity`): `RecyclerView` amb les inicials, el nom, la ciutat, el correu i
  una casella de favorit. Cercador que filtra pel nom, la ciutat o el correu, botó
  «Actualitza», barra de progrés, avís taronja sense xarxa i missatge quan la cerca no troba res.
  En acabar la càrrega demana el permís de notificacions i mostra una notificació amb el
  nombre de contactes.
- **Fitxa** (`ContacteDetallActivity`): foto baixada de la xarxa (o el dibuix per defecte),
  dades del contacte, favorit i sis botons amb Intents implícits: Trucar, Escriu, Mapa, Web,
  Alarma i Galeria.
- Traduïda al català, al castellà i a l'anglès. Tema clar i tema nocturn. Edge-to-edge
  (Android 15).

## Classes

| Fitxer | Responsabilitat |
|---|---|
| `Contacte.kt` | Model de dades (`data class`) i conversió des de `JSONObject` |
| `ContactesRepository.kt` | `object` amb les dades compartides: llista, favorits, cerca i fotos |
| `ContactesService.kt` | Petició HTTP, lectura de la còpia local i baixada d'imatges |
| `ContacteAdapter.kt` | Adapter i ViewHolder del `RecyclerView` |
| `MainActivity.kt` | Càrrega en segon pla, cerca, clic a la fila i permís de notificacions |
| `ContacteDetallActivity.kt` | Fitxa del contacte i els sis Intents implícits |
| `Notificacions.kt` | Canal i notificació de «contactes carregats» |
| `Finestres.kt` | Insets de les barres del sistema (ja venia fet) |

Les dues pantalles comparteixen les dades amb `ContactesRepository` (singleton). L'Intent
que obre la fitxa només porta l'`id` del contacte (`EXTRA_ID`).

## Com executar-lo

1. Android Studio → `File` → `Open` → aquesta carpeta (la que conté `settings.gradle.kts`).
2. Si el Gradle Sync dona *Incompatible Gradle JVM*, a `Settings → Build Tools → Gradle`
   tria un JDK 21 (per exemple Eclipse Temurin 21) com a *Gradle JDK*.
3. Tria un emulador (API 35 recomanat) i prem **Run ▶**.

## Proves fetes

Totes les proves de l'apartat 5 de l'enunciat, amb captures a l'informe
(`informe/informe-prac1c.pdf`): càrrega amb xarxa, cerca, favorits, fitxa, els sis botons,
sense xarxa (dades locals i cerca «Barcelona»), permís denegat, idiomes, temes i edge-to-edge.
