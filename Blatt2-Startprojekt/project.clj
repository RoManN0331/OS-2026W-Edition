(defproject stm "0.1.0"
  :description "Betriebssysteme 2026W, Übungsblatt 2: Software Transactional Memory"
  :dependencies [[org.clojure/clojure "1.12.2"]]
  :source-paths ["src/clj"]
  :java-source-paths ["src/java"]
  :javac-options ["--release" "21" "-Xlint:all,-path"]
  ;; Leiningen schaltet sonst den optimierenden JIT-Compiler ab; das verfälscht Messungen.
  :jvm-opts ^:replace []
  :global-vars {*warn-on-reflection* true}
  :main ^:skip-aot stm.bank)
