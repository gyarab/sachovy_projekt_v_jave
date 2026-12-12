# Šachová simulace proti AI (Hackathon)

Desktopová šachová aplikace napsaná v Javě s grafickým rozhraním (GUI) a podporou umělé inteligence. Projekt navazuje na ročníkovou práci a rozšiřuje ji o pokročilé herní mechaniky a napojení na externí šachový engine.

## Obsah repozitáře
* `src/` – zdrojové soubory aplikace
* `sources.txt` – přehled struktury projektu
* `stockfish-linux-x86-64-universal/stockfish` – univerzální binární soubor open-source enginu Stockfish (Linux x86-64)
* Obrázky a grafické podklady pro figurky

## Požadavky a spuštění

* **Prostředí:** Java 8+ (vyvíjeno v NetBeans IDE 8.2, později v Apache Netbeans IDE 32)
* **OS:** Linux x86-64 (pro funkčnost přiloženého enginu Stockfish)

### Postup spuštění:
1. Naklonujte repozitář a otevřete projekt ve svém IDE (NetBeans, IntelliJ IDEA apod.).
2. *(Pouze Linux)* Ujistěte se, že má univerzální binární soubor Stockfishe práva ke spuštění:
   ```bash
   chmod +x stockfish-linux-x86-64-universal/stockfish
3. Nastavte jako hlavní spouštěcí třídu Chesswindow.

4. Spusťte soubor Chesswindow (v NetBeans nebo Apache NetBeans pomocí Shift + F6 nebo pravým tlačítkem myši -> Run File).

5. Po spuštění vyčkejte několik sekund na inicializaci GUI vlákna a komunikace se Stockfishem.
   
