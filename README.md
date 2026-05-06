# IOT Lab 4

App Android para el Laboratorio 4 (RecyclerView, Fragmentos, Navigation Component y Sensores) usando TheMealDB.

## Requisitos
- Android Studio reciente
- Gradle Wrapper incluido

## Ejecutar
Abrir la carpeta del proyecto en Android Studio y ejecutar en un emulador o dispositivo.

## Funcionalidades
- Pantalla principal con validacion de internet y boton de ingreso.
- BottomNavigation con tres fragments: Categories, Meals y Recipe.
- Consumo de TheMealDB (GET1, GET2A, GET2B, GET3, GET4).
- Acelerometro: si detecta agitacion (> 4 m/s2) carga receta aleatoria.

## Nota
Modificar el texto "Elaborado por" con tu nombre y codigo.

## SDK y local.properties
`local.properties` se genera automaticamente por Android Studio en cada PC y no debe subirse al repo.
Si clonas el proyecto en otra maquina, Android Studio lo recreara con la ruta de tu SDK.

## Tests
Si quieres ejecutar tests unitarios localmente, primero asegurate de tener el SDK configurado.
