# Contactes amb Room (Pràctica 1D)

Renzo Povis · DAM2B · 0489 Programació multimèdia i dispositius mòbils

Agenda que desa els contactes en una base de dades local (Room). Té tres
pantalles: la llista amb cercador i favorits, la fitxa de cada contacte i el
formulari per afegir-ne de nous.

## Capes

Activity → `ContactesViewModel` → `ContactesRepository` → `ContacteDao` → `ContactesDatabase` (`contactes.db`)

L'Activity només observa els `LiveData` del ViewModel: quan canvia la taula, la llista s'actualitza sola.

## Com executar-la

Android Studio: **File > Open** i tria aquesta carpeta. Cal JDK 17 o 21.
