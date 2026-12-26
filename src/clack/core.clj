(ns clack.core
  (:gen-class)
  (:require
   [clack.system :as c.system]
   [clojure.edn :as edn]
   [clojure.java.io :as io]
   [clojure.string :as string])
  (:import
   (java.io
    PushbackReader)
   (java.nio.file
    Files
    NoSuchFileException)))

(def config-file-path (str
                       (System/getProperty "user.home")
                       "/.config/clack/config.edn"))

(defn load-config-edn
  "Read exactly one EDN map from the specified file or the default config path."
  ([] (load-config-edn config-file-path))
  ([path]
   (with-open [reader (PushbackReader. (Files/newBufferedReader (.toPath (io/file path))))]
     (let [eof (Object.)
           [config trailing] (try
                               [(edn/read {:eof eof} reader)
                                (edn/read {:eof eof} reader)]
                               (catch RuntimeException e
                                 (throw (ex-info "Configuration is not valid EDN"
                                                 {:path (str path)} e))))]
       (when-not (and (map? config) (identical? eof trailing))
         (throw (ex-info "Configuration must contain exactly one EDN map"
                         {:path (str path)})))
       config))))

(defn- load-default-config []
  (try
    (load-config-edn)
    (catch NoSuchFileException _
      {})))

(defn -main [& args]
  (c.system/start
   (if (seq args)
     (let [[flag path & extra] args]
       (when (or (not= "--config" flag) (string/blank? path) (seq extra))
         (throw (ex-info "Usage: clack.core [--config FILE]" {})))
       (load-config-edn path))
     (load-default-config))))
