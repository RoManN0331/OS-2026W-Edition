(ns stm.retry-test
  "Tests für Aufgabe 4: retry() und BoundedBuffer."
  (:require [clojure.test :refer [deftest is testing]]
            [stm.java-stm-test :refer [in-time once put!]])
  (:import (java.lang.management ManagementFactory)
           (os.stm BoundedBuffer Ref STM Tx)))

(defn await-true [^Ref r before-retry]
  (STM/atomic (fn [^Tx tx]
                (if (.get tx r)
                  :ok
                  (do (before-retry) (.retry tx))))))

(deftest retry-wakes-up
  (let [r (Ref. false)
        waiter (future (await-true r (fn [])))]
    (is (= :waiting (deref waiter 300 :waiting)))
    (put! r true)
    (is (= :ok (deref waiter 10000 :timeout)))))

(deftest no-lost-wakeup
  (testing "Die Änderung geschieht nach dem Lesen, aber vor dem Blockieren"
    (let [r (Ref. false)]
      (is (= :ok (in-time (await-true r (once #(put! r true)))))))))

(deftest retry-does-not-spin
  (let [r (Ref. false)
        bean (ManagementFactory/getThreadMXBean)
        id (promise)
        waiter (future (deliver id (.threadId (Thread/currentThread)))
                       (await-true r (fn [])))]
    (Thread/sleep 200)
    (let [before (.getThreadCpuTime bean (long @id))]
      (Thread/sleep 1000)
      (is (< (- (.getThreadCpuTime bean (long @id)) before) 200000000)))
    (put! r true)
    (is (= :ok (deref waiter 10000 :timeout)))))

(deftest buffer-fifo-and-close
  (let [b (BoundedBuffer. 3)]
    (doseq [x [1 2 3]] (is (true? (.put b x))))
    (is (= 1 (.get (.take b))))
    (is (true? (.put b 4)))
    (.close b)
    (is (false? (.put b 5)))
    (is (= [2 3 4] (vec (repeatedly 3 #(.get (.take b))))))
    (is (= :empty (in-time (if (.isEmpty (.take b)) :empty :element))))))

(def stuck (atom false))

(deftest buffer-delivers-exactly-once
  (reset! stuck false)
  (doseq [[capacity producers consumers] [[1 1 1] [1 4 4] [8 4 2] [8 2 6]]
          :when (not @stuck)] ; nach einer Blockade nicht auch noch die übrigen Fälle abwarten
    (testing (str "Kapazität " capacity ", " producers " Produzenten, " consumers " Konsumenten")
      (let [n 2000
            b (BoundedBuffer. capacity)
            ps (doall (for [p (range producers)]
                        (future (dotimes [i n] (.put b [p i])))))
            cs (doall (repeatedly consumers
                                  #(future (loop [got []]
                                             (let [x (.take b)]
                                               (if (.isEmpty x) got (recur (conj got (.get x)))))))))]
        (is (not= :timeout (in-time (run! deref ps))))
        (.close b)
        (let [got (in-time (mapv deref cs))]
          (is (not= :timeout got))
          (when (= :timeout got) (reset! stuck true))
          (when (not= :timeout got)
            (is (= (* producers n) (reduce + (map count got))))
            (is (= (set (for [p (range producers) i (range n)] [p i]))
                   (into #{} cat got)))))))))
