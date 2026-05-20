(ns calculador.core-test
  (:require [clojure.test :refer :all]
            [calculador.core :as core]))

;; ============================================
;; TESTES DE VALIDAÇÃO
;; ============================================

(deftest test-validar-escala
  (testing "Escala válida"
    (is (:valido? (core/validar-escala 650))))
  
  (testing "Escala nil"
    (is (not (:valido? (core/validar-escala nil)))))
  
  (testing "Escala negativa"
    (is (not (:valido? (core/validar-escala -100)))))
  
  (testing "Escala zero"
    (is (not (:valido? (core/validar-escala 0)))))
  
  (testing "Escala muito pequena (< 300)"
    (is (not (:valido? (core/validar-escala 200)))))
  
  (testing "Escala muito grande (> 1000)"
    (is (not (:valido? (core/validar-escala 1500)))))
  
  (testing "Escala não numérica"
    (is (not (:valido? (core/validar-escala "abc"))))))

;; ============================================
;; TESTES DE CÁLCULO
;; ============================================

(deftest test-calcular-posicao-traste
  (testing "1º traste deve ser maior que 0"
    (let [pos (core/calcular-posicao-traste 650 1)]
      (is (> pos 0))))
  
  (testing "1º traste deve ser menor que escala"
    (let [pos (core/calcular-posicao-traste 650 1)]
      (is (< pos 650))))
  
  (testing "12º traste deve ser metade da escala (650/2 = 325)"
    (is (= 325.0 (core/calcular-posicao-traste 650 12))))
  
  (testing "Trastes sucessivos devem aumentar de distância"
    (let [t1 (core/calcular-posicao-traste 650 1)
          t2 (core/calcular-posicao-traste 650 2)
          t3 (core/calcular-posicao-traste 650 3)]
      (is (< t1 t2))
      (is (< t2 t3)))))

(deftest test-calcular-distancia-ponte
  (testing "Distância ponte deve ser positiva"
    (let [dist (core/calcular-distancia-ponte 650 50)]
      (is (> dist 0))))
  
  (testing "Distância ponte + posição pestana = escala"
    (let [pos-pestana 100
          dist-ponte (core/calcular-distancia-ponte 650 pos-pestana)]
      (is (= 650.0 (+ pos-pestana dist-ponte))))))

;; ============================================
;; TESTES DE GERAÇÃO DE TABELA
;; ============================================

(deftest test-gerar-tabela-trastes
  (let [resultado (core/gerar-tabela-trastes 650)]
    
    (testing "Resultado deve ter sucesso"
      (is (:sucesso resultado)))
    
    (testing "Deve ter 22 trastes"
      (is (= 22 (count (:trastes resultado)))))
    
    (testing "Escala deve ser mantida"
      (is (= 650 (:escala resultado))))
    
    (testing "Trastes devem ter números sequenciais"
      (let [numeros (map :numero (:trastes resultado))]
        (is (= (range 1 23) numeros))))
    
    (testing "Espaçamento deve diminuir"
      (let [espacamentos (map :espacamento (:trastes resultado))]
        (is (every? true? (map > espacamentos (rest espacamentos))))))
    
    (testing "12º traste deve ser metade da escala"
      (let [traste-12 (nth (:trastes resultado) 11)]
        (is (= 325.0 (:distancia_pestana traste-12)))))))

;; ============================================
;; TESTES DE ARREDONDAMENTO
;; ============================================

(deftest test-arredondar
  (testing "Arredondamento para 2 casas decimais"
    (is (= 36.48 (core/arredondar 36.48125)))
    (is (= 36.49 (core/arredondar 36.48625))))
  
  (testing "Número inteiro mantém 1 casa"
    (is (= 325.0 (core/arredondar 325.0)))))

;; ============================================
;; TESTES DE INTEGRAÇÃO
;; ============================================

(deftest test-integracao-violao-classico
  (let [resultado (core/gerar-tabela-trastes 650)]
    (testing "Violão clássico com escala 650mm"
      (is (:sucesso resultado))
      (is (= 22 (count (:trastes resultado))))
      
      ;; Verificar alguns trastes conhecidos
      (let [t1 (nth (:trastes resultado) 0)
            t12 (nth (:trastes resultado) 11)]
        (is (= 1 (:numero t1)))
        (is (= 12 (:numero t12)))
        (is (= 325.0 (:distancia_pestana t12)))))))

(deftest test-integracao-guitarra-eletrica
  (let [resultado (core/gerar-tabela-trastes 635)]
    (testing "Guitarra elétrica com escala 635mm"
      (is (:sucesso resultado))
      (is (= 22 (count (:trastes resultado))))
      (let [t12 (nth (:trastes resultado) 11)]
        (is (= 317.5 (:distancia_pestana t12)))))))

(deftest test-integracao-viola-caipira
  (let [resultado (core/gerar-tabela-trastes 510)]
    (testing "Viola caipira com escala 510mm"
      (is (:sucesso resultado))
      (is (= 22 (count (:trastes resultado))))
      (let [t12 (nth (:trastes resultado) 11)]
        (is (= 255.0 (:distancia_pestana t12)))))))

;; ============================================
;; TESTES DE ERRO
;; ============================================

(deftest test-erro-escala-invalida
  (testing "Erro com escala inválida"
    (let [resultado (core/gerar-tabela-trastes -100)]
      (is (not (:sucesso resultado)))
      (is (string? (:erro resultado)))))
  
  (testing "Erro com escala muito pequena"
    (let [resultado (core/gerar-tabela-trastes 200)]
      (is (not (:sucesso resultado)))))
  
  (testing "Erro com escala muito grande"
    (let [resultado (core/gerar-tabela-trastes 1500)]
      (is (not (:sucesso resultado))))))
