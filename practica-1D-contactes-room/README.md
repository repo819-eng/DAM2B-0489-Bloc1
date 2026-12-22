# Contactes — projecte base (Pràctica 1D)

Projecte Android de partida de la Pràctica 1D del mòdul 0489
(Programació Multimèdia i Dispositius Mòbils).

El projecte **arrenca i compila**, però la llista encara no mostra cap contacte:
la part de dades (Room + ViewModel) i l'alta les has d'implementar tu. Busca els
comentaris `TODO`.

## Què hi ha

```
projecte-base/
├── app/
│   ├── build.gradle.kts                 Room (KSP), ViewModel, LiveData, coroutines
│   └── src/main/
│       ├── AndroidManifest.xml          Permisos i les tres Activities
│       ├── assets/contactes.json        Còpia local dels contactes
│       ├── java/cat/institut/dam/contactes/
│       │   ├── Contacte.kt              Model (ja és una @Entity de Room)
│       │   ├── ContactesService.kt      HTTP, JSON i fitxer local
│       │   ├── ContacteAdapter.kt       Adapter del RecyclerView (ja fet)
│       │   ├── Finestres.kt             Edge-to-edge i insets (ja fet)
│       │   ├── Notificacions.kt         Canal i notificació (ja fet)
│       │   ├── MainActivity.kt          Llista (esquelet amb els TODO; encara sense ViewModel)
│       │   ├── ContacteDetallActivity.kt Fitxa del contacte (amb els TODO)
│       │   └── AfegirContacteActivity.kt Formulari d'alta (amb els TODO)
│       └── res/                          Layouts, textos (ca/es/en) i tema clar/fosc
└── ...
```

## Què has de crear tu

- `ContacteDao.kt` — les consultes de Room
- `ContactesDatabase.kt` — la base de dades de Room
- `ContactesRepository.kt` — la capa que parla amb el DAO
- `ContactesViewModel.kt` — l'estat de la pantalla

## Execució

Obre la carpeta `projecte-base/` amb Android Studio (és la que conté
`settings.gradle.kts`).
