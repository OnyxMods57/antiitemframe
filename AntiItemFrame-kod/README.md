# AntiItemFrame

Mod na Fabric dla Minecrafta 1.21 – 1.21.11 (jeden plik na wszystkie te wersje).

## Działanie

Do ramki (zwykłej i świecącej) nie da się nic włożyć. Obracanie przedmiotu w pełnej ramce działa jak zwykle.

Przełącznik „Wkładanie do ramek” jest domyślnie wyłączony. Ustawienia otworzysz z listy Mod Menu
albo klawiszem, który przypiszesz w Opcje → Sterowanie → AntiItemFrame.

## Budowanie

Potrzebna jest Java 25.

Windows:

```
.\gradlew.bat test bundle
```

Linux / macOS:

```
./gradlew test bundle
```

Gotowy plik pojawi się w folderze `gotowe`.

## Układ kodu

- `src` – wspólna część moda i testy
- `game` – kod gry wspólny dla wszystkich wersji
- `compat` – różnice między wersjami Minecrafta
- `narzedzia` – skrypt, który rysuje grafiki okna (Python i Pillow)

Napisy w oknie używają czcionki Inter Tight na licencji SIL OFL 1.1 (`narzedzia/OFL.txt`).
