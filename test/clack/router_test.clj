(ns clack.router-test
  (:require
   [clack.component.handler :as handler]
   [clojure.test :as t]
   [com.stuartsierra.component :as component]
   [jsonista.core :as json]
   [ring.util.http-response :as res])
  (:import
   (java.io
    ByteArrayInputStream)))

(t/deftest route-responses-test
  (let [app (:handler (component/start (handler/map->Handler {})))
        request #(app {:request-method %1 :uri %2
                       :headers {"accept" "application/json"}})]
    (t/testing "Existing routes keep their status and body"
      (let [{:keys [status headers body]} (request :get "/api/hello")]
        (t/is (= 200 status))
        (t/is (re-find #"^application/json" (get headers "Content-Type" "")))
        (with-open [input body]
          (t/is (= {"greeting" "Hello cljapi!"} (json/read-value input)))))
      (t/is (= {:status 200 :headers {} :body "Goodbye"}
               (request :get "/api/goodbye")))
      (t/is (= {:status 200 :headers {} :body "Application is running"}
               (request :get "/health"))))
    (t/testing "Unmatched routes and unsupported methods return a Ring 404"
      (doseq [[method path] [[:get "/missing"] [:get "/api/missing"] [:post "/api/hello"]]]
        (t/is (= {:status 404 :headers {} :body "not found"}
                 (request method path)))))
    (t/testing "JSON keyword names become camelCase without losing namespaces"
      (with-redefs [res/ok (fn [_] {:status 200 :headers {}
                                    :body {:outer-key [{:nested-value 1
                                                        :example/namespaced-key 2
                                                        "keep_this" 3}]}})]
        (with-open [body (:body (request :get "/api/hello"))]
          (t/is (= {"outerKey" [{"nestedValue" 1
                                 "example/namespacedKey" 2
                                 "keep_this" 3}]}
                   (json/read-value body))))))))

(t/deftest malformed-json-request-test
  (let [app (:handler (component/start (handler/map->Handler {})))]
    (doseq [path ["/api/hello" "/api/goodbye"]
            body ["{bad" "{\"a\":"]]
      (t/is (= {:status 400
                :headers {"Content-Type" "text/plain"}
                :body "Malformed application/json request."}
               (app {:request-method :post
                     :uri path
                     :headers {"content-type" "application/json"}
                     :body (ByteArrayInputStream. (.getBytes ^String body "UTF-8"))}))))))
