(ns stm.bank
  "Ausgangspunkt für die Aufgaben 1 und 3."
  (:import (os.stm Ref STM Tx)))

(defn start-together
  "Führt die parameterlose Funktion f in n Futures aus. Ein Promise dient als Startschuss.
  Liefert die Ergebnisse aller Futures."
  [n f]
  (let [start (promise)
        workers (doall (repeatedly n #(future @start (f))))]
    (deliver start true)
    (mapv deref workers)))

;; Zwei Zähler mit derselben Aufgabe: einmal mit Clojure-Refs, einmal mit Ihrer Java-STM.
;; Clojure-Funktionen werden beim Aufruf von STM/atomic automatisch in java.util.function.Function
;; umgewandelt. Die Type Hints (^Tx, ^Ref) vermeiden Reflection, die Messungen verfälschen würde.

(defn clojure-counter [threads n]
  (let [counter (ref 0)]
    (start-together threads #(dotimes [_ n] (dosync (alter counter inc))))
    @counter))

(defn java-counter [threads n]
  (let [^Ref counter (Ref. 0)]
    (start-together threads
                    #(dotimes [_ n]
                       (STM/atomic (fn [^Tx tx] (.set tx counter (inc (.get tx counter)))))))
    (.value counter)))

(defn -main [& _]
  (println "Clojure-STM:" (clojure-counter 4 10000))
  (println "Java-STM:   " (try (java-counter 4 10000)
                               (catch UnsupportedOperationException e
                                 (str "noch nicht implementiert (" (.getMessage e) ")"))))
  ;; Beendet den Threadpool der Futures; sonst endet das Programm erst nach etwa einer Minute.
  (shutdown-agents))
