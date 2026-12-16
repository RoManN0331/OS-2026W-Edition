# Startprojekt zu Übungsblatt 2: Software Transactional Memory

Voraussetzungen: JDK 21 oder neuer (empfohlen: 25) und [Leiningen](https://leiningen.org).

| Befehl | Wirkung |
|---|---|
| `lein run` | Beispielprogramm (`src/clj/stm/bank.clj`) |
| `lein test` | alle mitgelieferten Tests |
| `lein test :only stm.java-stm-test` | nur die Tests zu Aufgabe 2 |
| `lein test :only stm.retry-test` | nur die Tests zu Aufgabe 4 |
| `lein repl` | interaktive Sitzung |

- `src/java/os/stm/`: Schnittstelle der Java-STM. Die öffentlichen Signaturen bleiben unverändert,
  weil die Tests sie verwenden. Alles Weitere dürfen Sie frei ergänzen.
- `src/clj/stm/bank.clj`: Beispiele für Futures, Promises und den Aufruf der Java-STM aus Clojure.
- `test/stm/`: Tests. Vor der Implementierung schlagen sie alle fehl.

Leiningen übersetzt geänderte Java-Dateien bei `lein run` und `lein test` automatisch. Eine laufende
REPL müssen Sie danach neu starten.

Die Meldung `Reflection warning, …/form-init….clj` stammt von Leiningen selbst und ist harmlos. Warnungen,
die eine Ihrer eigenen Dateien nennen, sollten Sie durch Type Hints beseitigen.

Ein Dockerfile und eine `compose.yaml` fehlen absichtlich: Sie sind Teil von Aufgabe 3. `project.clj` entfernt
die JVM-Voreinstellungen von Leiningen, weil diese den optimierenden JIT-Compiler abschalten und damit
Messungen verfälschen.
