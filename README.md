Viikko 6: Room ToDo -sovellus
Mitä Room tekee
Room on ORM (Object-Relational Mapping) -kirjasto Androidille, joka helpottaa SQLite-tietokannan käyttöä. 
Sen avulla voit määritellä:
- Entity – Kotlin-dataluokka, joka vastaa tietokantataulua (TaskEntity).
- DAO (Data Access Object) – rajapinta, jossa määritellään SQL-kyselyt (TaskDao).
- Database – luokka, joka perii RoomDatabase-luokan ja tarjoaa pääsyn DAO:ihin (AppDatabase).
- Repository – kerros, joka abstrahoi DAO:n ja tarjoaa datan Flow-muodossa UI:lle (TaskRepository).
- ViewModel – pitää yllä UI-tilaa, kerää Flow:n repository:ltä ja tarjoaa tehtävät Compose-sovellukselle (TaskViewModel).
- UI (Jetpack Compose) – kuuntelee ViewModelin StateFlow:ta ja päivittää tehtävälistan dynaamisesti.

app/src/main/java/com/example/viikko1/
├─ model/
│  ├─ Task.kt
│  └─ TaskEntity.kt
├─ local/
│  ├─ AppDatabase.kt
│  ├─ TaskDao.kt
│  └─ Converters.kt
├─ repository/
│  └─ TaskRepository.kt
├─ view/
│  ├─ HomeScreen.kt
│  ├─ CalendarScreen.kt
│  ├─ DetailDialog.kt
│  └─ AddTaskDialog.kt
├─ viewmodel/
│  └─ TaskViewModel.kt
├─ navigation/
│  └─ Routes.kt
└─ MainActivity.kt
