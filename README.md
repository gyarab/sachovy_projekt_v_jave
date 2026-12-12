# Hackathon

Tento repozitář obsahuje zdrojové soubory, strukturu projektu v textovém souboru sources.txt, open-source šachovy engine Stockfish v univerzálním binárním souboru stockfish-linux-x86-64-universal/stockfish  a obrázky k mojí ročníkové práci (IOČ).

# Spuštění programu

1) nejprve je potřeba stáhnout všechny třídy s obrázky figurek a následně je spustit v nějakém IDE (např. NetBeans, Apache Netbeans či JetBrains)
2) poté je třeba nastavit jako hlavní třídu Chesswindow, která obsahuje kód pro vykreslení hlavního okna programu
3) pak se program jednoduše spustí např. v editoru třídy Chesswindow pomocí klávesové zkratky Shift + F6 nebo stisknutím pravého tlačítka na daný soubor (v tomto případě třída Chesswindow) v okně projektu ("Projects") a zvolením "Run File", kde si mj. můžete všimnout, že je k ní uvedená také výše zmíněná klávesová zkratka
4) nakonec je třeba chvíli počkat než se spustí vlákno s GUI a vlákno s šachovým enginem Stockfish (původně se použil Minimax a Alpha-beta ořezávání)  a zavolají se příslušné třídy s metodami.

# Počítačová simulace šachové partie proti umělé inteligenci 

Ročníkový projekt napsaný v Javě, jehož cílem bylo vytvořit plnohodnotnou šachovou aplikaci s GUI, kde si hráč může zahrát proti AI. Aplikace umonžňuje uživateli detekovat všechny herní stavy včetně speciálních tahů a ukončovacích podmínek. Aplikace má vizuálně přivětivé prostředí, které je zábavné a srozumitelné i pro začátečníky. 

# Postup implementace

Navázání na stávající šachový program, který byl použit jako ročníkový projekt v rámci předmětu programovaní v 1. ročníku v jazyce Java 8 a prostředí NetBeans IDE 8.2. 

Přidání časomíry - vytvoření hodin, které zaznamenávají a spravují časy obou hráčů s možností nastavení limitů. 

Integrace šachového bota (AI) - přidání logiky pro hraní počítačem. Boti budou schopni vyhodnocovat pozice pomocí evaluačních funkcí a volit nejlepší tahy v závislosti na zvolené hloubce prohledávání podle algoritmů MiniMax, 
popř. pomocí vylepšeného algoritmu Minimax s Alfa-betou ořezávání. 

Přidání vizuálních efektů – zvýraznění možných tahů, efekty při braní figur, proměně pěšce, apod.

Bonus:


Implementace remízových stavů mimo patu – pravidlo 50 tahů a detekce nedostatku materiálu.


Možná nabídka manuální remízy hráčem ve druhém tahu (z pohledu bílého) a možnost se vzdát po prvních dvou tazích.
