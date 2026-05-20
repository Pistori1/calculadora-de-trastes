(defproject calculador-trastes "1.0.0"
  :description "API REST para cálculo de trastes em instrumentos musicais"
  :url "https://github.com/seu-usuario/calculador-trastes"
  :license {:name "MIT"}
  
  :dependencies [
    [org.clojure/clojure "1.11.1"]
    [ring "1.9.6"]
    [ring/ring-json "0.5.1"]
    [ring-cors "0.1.13"]
    [org.clojure/data.json "2.4.0"]
    [compojure "1.6.2"]
  ]
  
  :plugins [
    [lein-ring "0.12.5"]
  ]
  
  :ring {
    :handler calculador.handler/app-with-middleware
    :port 3000
  }
  
  :main calculador.handler
  
  :source-paths ["src"]
  :test-paths ["test"]
  
  :profiles {
    :dev {
      :dependencies [
        [javax.servlet/servlet-api "2.5"]
        [ring/ring-mock "0.4.0"]
      ]
    }
  })
