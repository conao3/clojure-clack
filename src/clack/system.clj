(ns clack.system
  (:require
   [clack.component.handler :as c.handler]
   [clack.component.server :as c.server]
   [clojure.string :as string]
   [clojure.tools.logging :as logging]
   [com.stuartsierra.component :as component]
   [unilog.config :as unilog]))

(defn- server-options [config]
  (when-not (map? config)
    (throw (ex-info "Configuration must be a map" {})))
  (let [server-config (get config :server {})]
    (when-not (map? server-config)
      (throw (ex-info ":server must be a map" {:option [:server]})))
    (let [{:keys [port host] :as opts}
          (merge {:join? false :port 8000}
                 (select-keys server-config [:port :host]))]
      (when-not (and (integer? port) (<= 0 port 65535))
        (throw (ex-info ":server :port must be an integer from 0 to 65535"
                        {:option [:server :port]})))
      (when (and (contains? opts :host)
                 (not (and (string? host) (not (string/blank? host)))))
        (throw (ex-info ":server :host must be a non-blank string"
                        {:option [:server :host]})))
      opts)))

(defn- new-system [config]
  (component/system-map
   :handler (c.handler/map->Handler {})
   :server (component/using
            (c.server/map->Jetty9Server {:opts (server-options config)})
            [:handler])))

(defonce logging-config {:level :debug
                         :console true
                         :overrides {"org.eclipse.jetty" :info}})

(defn start
  "Start a Clack system using the default server options or a configuration map."
  ([] (start {}))
  ([config]
   (let [system (new-system config)]
     (unilog/start-logging! logging-config)
     (logging/info "system is ready to start")
     (let [started-system (component/start system)]
       (logging/info "system is started")
       started-system))))

(defn stop [system]
  (component/stop system))
