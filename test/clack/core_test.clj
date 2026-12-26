(ns clack.core-test
  (:require
   [clack.core :as sut]
   [clack.system :as system]
   [clojure.java.io :as io]
   [clojure.test :as t])
  (:import
   (java.nio.file
    Files
    NoSuchFileException)
   (java.nio.file.attribute
    FileAttribute)))

(def ^:dynamic *config-file* nil)

(defn- with-config-file [run-test]
  (let [dir (.toFile (Files/createTempDirectory "clack-config-" (make-array FileAttribute 0)))]
    (binding [*config-file* (io/file dir "config.edn")]
      (try
        (run-test)
        (finally
          (io/delete-file *config-file* true)
          (io/delete-file dir))))))

(t/use-fixtures :each with-config-file)

(t/deftest load-config-test
  (t/testing "The explicit path and zero-argument loader both read UTF-8 configuration"
    (spit *config-file* "{:server {:port 3000} :example \"café\"}\n; trailing comment" :encoding "UTF-8")
    (let [expected {:server {:port 3000} :example "café"}]
      (t/is (= expected (sut/load-config-edn *config-file*)))
      (with-redefs [sut/config-file-path *config-file*]
        (t/is (= expected (sut/load-config-edn))))))
  (t/testing "An empty file, a non-map, and multiple forms are rejected"
    (doseq [contents ["" "[]" "{} {}"]]
      (spit *config-file* contents)
      (t/is (thrown-with-msg? clojure.lang.ExceptionInfo #"exactly one EDN map"
              (sut/load-config-edn *config-file*)))))
  (t/testing "Invalid EDN reports the file path"
    (spit *config-file* "{")
    (let [error (try
                  (sut/load-config-edn *config-file*)
                  (catch clojure.lang.ExceptionInfo e e))]
      (t/is (instance? clojure.lang.ExceptionInfo error))
      (t/is (= (.getPath *config-file*) (:path (ex-data error)))))))

(t/deftest entry-point-config-test
  (let [started-with (atom [])
        start (fn [config] (swap! started-with conj config))]
    (with-redefs [sut/config-file-path *config-file*
                  system/start start]
      (t/testing "A missing default file uses the built-in defaults"
        (sut/-main)
        (t/is (= [{}] @started-with)))
      (t/testing "An explicitly requested missing file fails rather than falling back"
        (t/is (thrown? NoSuchFileException
                (sut/-main "--config" (.getPath *config-file*))))
        (t/is (= [{}] @started-with)))
      (t/testing "A default config file is passed through at startup"
        (spit *config-file* "{:server {:port 3000}}")
        (sut/-main)
        (t/is (= {:server {:port 3000}} (peek @started-with))))
      (t/testing "An explicit config takes precedence over the default path"
        (with-redefs [sut/config-file-path (io/file (.getParentFile *config-file*) "unused.edn")]
          (sut/-main "--config" (.getPath *config-file*)))
        (t/is (= [{}
                  {:server {:port 3000}}
                  {:server {:port 3000}}]
                 @started-with)))
      (t/testing "Invalid arguments never start the server, even with a valid default"
        (reset! started-with [])
        (doseq [default [*config-file* (io/file (.getParentFile *config-file*) "missing.edn")]
                args [["--conf" "missing.edn"]
                      ["config.edn"]
                      ["--config"]
                      ["--config" (.getPath *config-file*) "extra"]]]
          (with-redefs [sut/config-file-path default]
            (t/is (thrown-with-msg? clojure.lang.ExceptionInfo #"--config FILE"
                    (apply sut/-main args)))))
        (t/is (empty? @started-with))))))
