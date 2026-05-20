// ============================================
// CALCULADOR DE TRASTES - FRONTEND
// ============================================

const API_URL = 'http://localhost:3000';
const btnCalcular = document.getElementById('btnCalcular');
const inputEscala = document.getElementById('escala');
const divMensagem = document.getElementById('mensagem');
const sectionResultados = document.getElementById('resultados');
const tabelaTrastes = document.getElementById('tabelaTrastes').getElementsByTagName('tbody')[0];
const escalaInfo = document.getElementById('escalaInfo');
const verificacao = document.getElementById('verificacao');
const btnDownload = document.getElementById('btnDownload');
const statusText = document.getElementById('statusText');
const statusDot = document.querySelector('.status-badge .dot');

let ultimosDados = null;

// ============================================
// EVENT LISTENERS
// ============================================

btnCalcular.addEventListener('click', calcular);
btnDownload.addEventListener('click', exportarTabela);
inputEscala.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') calcular();
});

// Verificar conexão com API ao carregar
window.addEventListener('load', verificarConexao);

// ============================================
// FUNÇÕES
// ============================================

function validarEntrada(escala) {
    if (!escala || escala === '') {
        mostrarErro('Por favor, informe a escala do instrumento');
        return false;
    }

    const num = parseFloat(escala);
    if (isNaN(num)) {
        mostrarErro('A escala deve ser um número');
        return false;
    }

    if (num <= 0) {
        mostrarErro('A escala deve ser um número positivo');
        return false;
    }

    if (num < 300) {
        mostrarErro('A escala deve ser maior que 300mm');
        return false;
    }

    if (num > 1000) {
        mostrarErro('A escala deve ser menor que 1000mm');
        return false;
    }

    return true;
}

function mostrarErro(mensagem) {
    divMensagem.textContent = mensagem;
    divMensagem.className = 'mensagem erro';
    sectionResultados.style.display = 'none';
}

function mostrarSucesso(mensagem) {
    divMensagem.textContent = mensagem;
    divMensagem.className = 'mensagem sucesso';
    setTimeout(() => {
        divMensagem.style.display = 'none';
    }, 3000);
}

function setarStatusConexao(conectado) {
    if (conectado) {
        statusDot.classList.remove('offline');
        statusDot.classList.add('online');
        statusText.textContent = 'Conectado';
    } else {
        statusDot.classList.remove('online');
        statusDot.classList.add('offline');
        statusText.textContent = 'Desconectado';
    }
}

function verificarConexao() {
    fetch(`${API_URL}/health`)
        .then(() => {
            setarStatusConexao(true);
        })
        .catch(() => {
            setarStatusConexao(false);
        });
}

function calcular() {
    const escala = inputEscala.value.trim();

    // Validar entrada
    if (!validarEntrada(escala)) {
        return;
    }

    // Desabilitar botão
    btnCalcular.disabled = true;
    btnCalcular.textContent = 'CALCULANDO...';
    divMensagem.style.display = 'none';

    // Fazer requisição
    fetch(`${API_URL}/calcular-trastes`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            escala: parseFloat(escala)
        })
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('Erro ao chamar API: ' + response.status);
        }
        return response.json();
    })
    .then(dados => {
        if (dados.sucesso) {
            mostrarSucesso('✅ Cálculo realizado com sucesso!');
            exibirResultados(dados);
            setarStatusConexao(true);
        } else {
            mostrarErro('❌ Erro: ' + dados.erro);
        }
    })
    .catch(erro => {
        mostrarErro('❌ Erro ao conectar com o servidor: ' + erro.message);
        setarStatusConexao(false);
    })
    .finally(() => {
        btnCalcular.disabled = false;
        btnCalcular.textContent = 'CALCULAR';
    });
}

function exibirResultados(dados) {
    // Guardar dados para export
    ultimosDados = dados;

    // Limpar tabela
    tabelaTrastes.innerHTML = '';

    // Informação da escala
    escalaInfo.textContent = `Escala: ${dados.escala} mm`;

    // Preenchher tabela
    dados.trastes.forEach(traste => {
        const linha = document.createElement('tr');
        
        // Destacar 12º traste
        if (traste.numero === 12) {
            linha.classList.add('destaque-12');
        }
        
        linha.innerHTML = `
            <td>${traste.numero}</td>
            <td>${traste.espacamento.toFixed(2)}</td>
            <td>${traste.distancia_ponte.toFixed(2)}</td>
            <td>${traste.distancia_pestana.toFixed(2)}</td>
        `;
        tabelaTrastes.appendChild(linha);
    });

    // Verificação do 12º traste
    const meia_escala = (dados.escala / 2).toFixed(2);
    verificacao.textContent = meia_escala;

    // Mostrar seção de resultados
    sectionResultados.style.display = 'block';
    sectionResultados.scrollIntoView({ behavior: 'smooth' });
}

function exportarTabela() {
    if (!ultimosDados) {
        alert('Calcule primeiro!');
        return;
    }

    // Criar CSV
    let csv = 'Calculador de Trastes - Valderrama\n\n';
    csv += `Escala: ${ultimosDados.escala}mm\n`;
    csv += `Data: ${new Date().toLocaleDateString('pt-BR')}\n\n`;
    csv += 'Traste Nº,Espaçamento (mm),Distância ao Rastilho (mm),Distância à Pestana (mm)\n';
    
    ultimosDados.trastes.forEach(traste => {
        csv += `${traste.numero},${traste.espacamento.toFixed(2)},${traste.distancia_ponte.toFixed(2)},${traste.distancia_pestana.toFixed(2)}\n`;
    });

    // Download
    const blob = new Blob([csv], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `trastes_${ultimosDados.escala}mm.csv`;
    document.body.appendChild(a);
    a.click();
    window.URL.revokeObjectURL(url);
    document.body.removeChild(a);
}

function mostrarInfo() {
    const modal = document.getElementById('modalInfo');
    const infoConteudo = document.getElementById('infoConteudo');

    fetch(`${API_URL}/info`)
        .then(r => r.json())
        .then(data => {
            infoConteudo.innerHTML = `
                <p><strong>${data.nome}</strong></p>
                <p>Versão: ${data.versao}</p>
                <p>${data.descricao}</p>
                <h3>Endpoints:</h3>
                <ul>
                    <li><code>${data.endpoints.calcular.metodo} ${data.endpoints.calcular.caminho}</code></li>
                    <li><code>${data.endpoints.info.metodo} ${data.endpoints.info.caminho}</code></li>
                </ul>
            `;
            modal.style.display = 'block';
        })
        .catch(err => {
            infoConteudo.innerHTML = '<p style="color: red;">Erro ao buscar informações da API</p>';
            modal.style.display = 'block';
        });
}

function fecharModal() {
    document.getElementById('modalInfo').style.display = 'none';
}

// Fechar modal ao clicar fora
window.onclick = function(event) {
    const modal = document.getElementById('modalInfo');
    if (event.target == modal) {
        modal.style.display = 'none';
    }
}

// Verificar conexão a cada 30 segundos
setInterval(verificarConexao, 30000);
