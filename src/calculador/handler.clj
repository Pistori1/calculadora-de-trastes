(ns calculador.handler
  (:require [calculador.core :as core]
            [ring.adapter.jetty :as jetty]
            [ring.middleware.json :refer [wrap-json-body wrap-json-response]]
            [ring.middleware.params :refer [wrap-params]]
            [ring.util.response :refer [response status]]
            [compojure.core :refer [defroutes GET POST OPTIONS]]
            [compojure.route :as route]
            [clojure.data.json :as json]))

;; ============================================
;; HANDLERS (Funções que processam requests)
;; ============================================

(defn calcular-trastes-handler
  "Handler para POST /calcular-trastes
   
   Body esperado: {:escala 650}
   Response: JSON com tabela de trastes"
  [request]
  (try
    (let [body (:body request)
          ;; Parse do body JSON
          params (if (string? body)
                   (json/read-str body :key-fn keyword)
                   body)
          escala (:escala params)
          
          ;; Validação
          _ (if (not escala)
              (throw (Exception. "Campo 'escala' é obrigatório")))]
      
      ;; Converter para número se for string
      (let [escala-num (if (string? escala) (Double/parseDouble escala) escala)
            resultado (core/gerar-tabela-trastes escala-num)]
        
        (if (:sucesso resultado)
          (response resultado)
          (status (response resultado) 400))))
    
    (catch Exception e
      (status (response {:erro (.getMessage e), :sucesso false}) 400))))

(defn info-handler
  "Handler para GET /info
   Retorna informações sobre a API"
  [request]
  (response {
    :nome "Calculador de Trastes"
    :versao "1.0.0"
    :descricao "API para calcular posição de trastes em instrumentos de cordas"
    :endpoints {
      :calcular {:metodo "POST", :caminho "/calcular-trastes"}
      :info {:metodo "GET", :caminho "/info"}
    }
  }))

(defn health-handler
  "Handler para GET /health
   Verifica se API está funcionando"
  [request]
  (response {:status "ok"}))

;; ============================================
;; CORS MIDDLEWARE
;; ============================================

(def cors-headers
  {"Access-Control-Allow-Origin"  "*"
   "Access-Control-Allow-Methods" "GET, POST, OPTIONS"
   "Access-Control-Allow-Headers" "Content-Type, X-Requested-With, Accept"})

(defn wrap-cors-custom [handler]
  (fn [request]
    (if (= (:request-method request) :options)
      {:status 200 :headers cors-headers :body ""}
      (let [resp (handler request)]
        (update resp :headers merge cors-headers)))))

;; ============================================
;; ROUTER (Roteamento de requisições)
;; ============================================

(defroutes app-routes
  (OPTIONS "/*" [] {:status 200 :headers cors-headers :body ""})
  (GET "/info" [] info-handler)
  (GET "/health" [] health-handler)
  (POST "/calcular-trastes" [] calcular-trastes-handler)
  (route/not-found (status (response {:erro "Rota não encontrada"}) 404)))

;; ============================================
;; MIDDLEWARE (Processamento de requisições/respostas)
;; ============================================

(def app-with-middleware
  (-> app-routes
      (wrap-json-body {:keywords? true})
      (wrap-json-response)
      (wrap-params)
      (wrap-cors-custom)))

;; ============================================
;; SERVIDOR
;; ============================================

(defn -main
  "Inicia o servidor na porta 3000"
  [& args]
  (let [port (Integer/parseInt (or (first args) "3000"))]
    (println (str "🚀 Iniciando Calculador de Trastes na porta " port "..."))
    (jetty/run-jetty app-with-middleware {:port port :join? false})
    (println (str "✅ Servidor iniciado em http://localhost:" port))))
