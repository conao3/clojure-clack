(ns clack.router
  (:require
   [camel-snake-kebab.core :as csk]
   [clack.handler :as c.handler]
   [clojure.core.memoize :as memo]
   [muuntaja.core :as muu]
   [muuntaja.middleware :as muu.middleware]
   [reitit.ring :as ring]))

(defn- camel-case-key [k]
  (let [camel-name (csk/->camelCaseString k)]
    (if-let [ns-name (namespace k)]
      (str ns-name "/" camel-name)
      camel-name)))

(def ^:private memoized-camel-case-key
  (memo/lru camel-case-key {} :lru/threshold 1024))

(def ^:private muuntaja-config
  (-> muu/default-options
      (update :formats select-keys ["application/json"])
      (update-in [:formats "application/json" :encoder]
                 (fn [[encoder opts]]
                   [encoder (assoc opts :encode-key-fn memoized-camel-case-key)]))
      muu/create))

(def router
  (ring/router
   [["/health" {:name ::health :handler c.handler/handler}]
    ["/api" {:middleware [muu.middleware/wrap-exception
                          [muu.middleware/wrap-format muuntaja-config]
                          muu.middleware/wrap-params]}
     ["/hello" {:name ::hello :handler c.handler/handler}]
     ["/goodbye" {:name ::goodbye :handler c.handler/handler}]]]))
