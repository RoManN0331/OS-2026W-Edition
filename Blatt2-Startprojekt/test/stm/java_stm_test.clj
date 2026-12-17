(ns stm.java-stm-test
  "Tests für Aufgabe 2. Viele erzwingen eine bestimmte Verzahnung, statt auf Zufall zu hoffen:
  Im ersten Versuch der Transaktion läuft eine zweite Transaktion vollständig in einem anderen Thread."
  (:require [clojure.test :refer [deftest is testing]])
  (:import (os.stm Ref STM Tx)))

(defmacro in-time
  "Wertet body in einem Future aus; liefert :timeout, wenn das länger als 20 Sekunden dauert."
  [& body]
  `(deref (future ~@body) 20000 :timeout))

(defn put! [^Ref r v]
  (STM/atomic (fn [^Tx tx] (.set tx r v) nil)))

(defn once
  "Liefert eine Funktion, die f nur beim ersten Aufruf ausführt, und zwar in einem anderen Thread."
  [f]
  (let [first? (atom true)]
    (fn [] (when (compare-and-set! first? true false)
             (when (= :timeout (deref (future (f) :done) 10000 :timeout))
               (throw (IllegalStateException. "Zweite Transaktion ist blockiert")))))))

(deftest basics
  (let [a (Ref. 1) b (Ref. 2)]
    (testing "Ergebnis, eigene Schreibzugriffe sichtbar"
      (is (= 11 (STM/atomic (fn [^Tx tx] (.set tx a 11) (.get tx a))))))
    (is (= 11 (.value a)))
    (testing "Vor dem Commit ist nichts sichtbar"
      (is (= 2 (STM/atomic (fn [^Tx tx] (.set tx b 3) (.value b)))))
      (is (= 3 (.value b))))
    (testing "null ist ein gültiger Wert"
      (is (nil? (STM/atomic (fn [^Tx tx] (.set tx a nil) (.get tx a)))))
      (is (nil? (STM/atomic (fn [^Tx tx] (.get tx a))))))))

(deftest exception-discards-writes
  (let [a (Ref. 1)]
    (is (thrown? ArithmeticException
                 (STM/atomic (fn [^Tx tx] (.set tx a 2) (throw (ArithmeticException.))))))
    (is (= 1 (.value a)))))

(deftest conflicting-update-is-repeated
  (let [a (Ref. 0)
        interfere (once #(put! a 100))]
    (is (not= :timeout
              (in-time (STM/atomic (fn [^Tx tx]
                                     (let [v (.get tx a)]
                                       (interfere)
                                       (.set tx a (inc v))))))))
    (is (= 101 (.value a)))))

(deftest snapshot-is-consistent
  (testing "Auch ein Versuch, der später scheitert, darf nie a und b aus verschiedenen Zuständen sehen"
    (let [a (Ref. 0) b (Ref. 0)
          interfere (once #(STM/atomic (fn [^Tx tx] (.set tx a 1) (.set tx b 1) nil)))
          seen (atom [])]
      (in-time (STM/atomic (fn [^Tx tx]
                             (let [x (.get tx a)]
                               (interfere)
                               (let [y (.get tx b)]
                                 (swap! seen conj [x y]))))))
      (is (= [[1 1]] @seen)))))

(deftest write-skew-is-prevented
  (let [a (Ref. 100) b (Ref. 100)
        withdraw (fn [^Ref from between]
                   (STM/atomic (fn [^Tx tx]
                                 (let [sum (+ (.get tx a) (.get tx b))]
                                   (between)
                                   (when (>= sum 150)
                                     (.set tx from (- (.get tx from) 150)))
                                   nil))))]
    (in-time (withdraw a (once #(withdraw b (fn [])))))
    (is (= 50 (+ (.value a) (.value b))))))

(deftest stress-counter
  (let [a (Ref. 0)
        workers (doall (repeatedly 8 #(future (dotimes [_ 5000]
                                               (STM/atomic (fn [^Tx tx] (.set tx a (inc (.get tx a)))))))))]
    (is (not= :timeout (in-time (run! deref workers))))
    (is (= 40000 (.value a)))))

(deftest stress-snapshot
  (testing "Leser sehen alle Refs stets mit demselben Wert"
    (let [refs (vec (repeatedly 20 #(Ref. 0)))
          stop (atom false)
          bad (atom 0)
          writers (doall (repeatedly 3 #(future (while (not @stop)
                                                  (STM/atomic (fn [^Tx tx]
                                                                (let [v (inc (.get tx (refs 0)))]
                                                                  (doseq [r refs] (.set tx r v)))))))))
          readers (doall (repeatedly 4 #(future (while (not @stop)
                                                  (STM/atomic (fn [^Tx tx]
                                                                (when-not (apply = (mapv (fn [r] (.get tx r)) refs))
                                                                  (swap! bad inc))))))))]
      (Thread/sleep 2000)
      (reset! stop true)
      (is (not= :timeout (in-time (run! deref (concat writers readers)))))
      (is (zero? @bad)))))
