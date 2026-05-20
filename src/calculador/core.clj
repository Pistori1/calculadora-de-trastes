(ns calculador.core
  (:require [clojure.math :as math]))

;; ============================================
;; FUNÇÕES PRINCIPAIS DE CÁLCULO
;; ============================================

(defn validar-escala
  "Valida se a escala é um número positivo realista"
  [escala]
  (cond
    (nil? escala)
      {:valido? false, :erro "Escala não informada"}
    
    (not (number? escala))
      {:valido? false, :erro "Escala deve ser um número"}
    
    (<= escala 0)
      {:valido? false, :erro "Escala deve ser positiva"}
    
    (< escala 300)
      {:valido? false, :erro "Escala muito pequena (mínimo 300mm)"}
    
    (> escala 1000)
      {:valido? false, :erro "Escala muito grande (máximo 1000mm)"}
    
    :else
      {:valido? true}))

(defn arredondar
  "Arredonda um número para 2 casas decimais"
  [numero]
  (/ (Math/round (* numero 100.0)) 100.0))

(defn calcular-posicao-traste
  "Calcula a distância da pestana até o traste n
   Fórmula: d_n = L * (1 - 1 / 2^(n / 12))
   
   Args:
     L = escala em mm
     n = número do traste (1-22)
   
   Returns:
     distância em mm (arredondado a 2 casas decimais)"
  [escala n]
  (let [expoente (/ n 12.0)
        potencia (math/pow 2.0 expoente)
        resultado (* escala (- 1 (/ 1.0 potencia)))]
    (arredondar resultado)))

(defn calcular-distancia-ponte
  "Calcula a distância do traste até a ponte (rastilho)
   Fórmula: distância_ponte = L - d_n"
  [escala distancia-pestana]
  (arredondar (- escala distancia-pestana)))

(defn gerar-tabela-trastes
  "Gera tabela completa de trastes para um instrumento
   
   Args:
     escala = comprimento da escala em mm
     num-trastes = número de trastes (default: 22)
   
   Returns:
     Map com dados estruturados para JSON"
  [escala & {:keys [num-trastes] :or {num-trastes 22}}]
  
  ;; Validar entrada
  (let [validacao (validar-escala escala)]
    (if (not (:valido? validacao))
      {:erro (:erro validacao), :sucesso false}
      
      ;; Gerar trastes
      (let [trastes (map (fn [n]
                          (let [dist-pestana (calcular-posicao-traste escala n)
                                dist-ponte (calcular-distancia-ponte escala dist-pestana)
                                dist-anterior (if (> n 1)
                                               (calcular-posicao-traste escala (dec n))
                                               0)
                                espacamento (arredondar (- dist-pestana dist-anterior))]
                            {
                              :numero n
                              :espacamento espacamento
                              :distancia_ponte dist-ponte
                              :distancia_pestana dist-pestana
                            }))
                        (range 1 (inc num-trastes)))]
        
        {
          :sucesso true
          :escala escala
          :num_trastes num-trastes
          :formula "d_n = L * (1 - 1 / 2^(n / 12))"
          :unidade "mm"
          :trastes (vec trastes)
          :verificacao {
            :12_traste_deve_ser_metade_escala (arredondar (/ escala 2.0))
            :observacao "No 12º traste, a distância deve ser exatamente metade da escala"
          }
        }))))
