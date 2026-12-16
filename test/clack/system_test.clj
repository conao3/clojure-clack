(ns clack.system-test
  (:require
   [clack.system :as sut]
   [clojure.test :as t]
   [ring.adapter.jetty9 :as jetty]
   [unilog.config :as unilog]))

(t/deftest start-and-stop-test
  (let [started-with (atom [])
        stopped-with (atom [])]
    (with-redefs [unilog/start-logging! (constantly nil)
                  jetty/run-jetty (fn [handler opts]
                                    (swap! started-with conj [handler opts])
                                    ::server)
                  jetty/stop-server (fn [server]
                                      (swap! stopped-with conj server))]
      (doseq [[start expected]
              [[sut/start {:join? false :port 8000}]
               [#(sut/start {:server {:port 0 :host "127.0.0.1" :join? true}})
                {:join? false :port 0 :host "127.0.0.1"}]]]
        (let [system (start)]
          (try
            (let [[handler options] (peek @started-with)]
              (t/is (= expected options))
              (t/is (= {:status 200 :headers {} :body "Application is running"}
                       (handler {:request-method :get :uri "/health" :headers {}}))))
            (finally
              (let [stopped (sut/stop system)]
                (t/is (nil? (get-in stopped [:server :server])))
                (t/is (nil? (get-in stopped [:handler :handler]))))))))
      (t/is (= [::server ::server] @stopped-with)))))

(t/deftest config-validation-test
  (with-redefs [jetty/run-jetty (fn [& _] (t/is false "Invalid config must not start Jetty"))]
    (t/is (thrown-with-msg? clojure.lang.ExceptionInfo #"Configuration must be a map"
            (sut/start [])))
    (t/is (thrown-with-msg? clojure.lang.ExceptionInfo #":server must be a map"
            (sut/start {:server nil})))
    (doseq [port [nil "" "3000" -1 65536 1.5]]
      (t/is (thrown-with-msg? clojure.lang.ExceptionInfo #":port must be an integer"
              (sut/start {:server {:port port}}))))
    (doseq [host [nil 123 "" "   "]]
      (t/is (thrown-with-msg? clojure.lang.ExceptionInfo #":host must be a non-blank string"
              (sut/start {:server {:host host}}))))))
