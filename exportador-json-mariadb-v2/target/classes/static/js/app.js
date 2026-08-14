const $ = id => document.getElementById(id);

function formatarData(valor) {
    if (!valor) return '—';
    const d = new Date(valor);
    return Number.isNaN(d.getTime()) ? valor : d.toLocaleString('pt-BR');
}

function ajustarCampos() {
    const tipo = $('tipoFrequencia').value;
    $('grupoIntervalo').classList.toggle('hidden', tipo === 'MENSAL');
    $('grupoHorario').classList.toggle('hidden', tipo === 'HORAS');
    $('grupoDiaMes').classList.toggle('hidden', tipo !== 'MENSAL');
}

async function json(url, options = {}) {
    const response = await fetch(url, {headers: {'Content-Type': 'application/json'}, ...options});
    const body = await response.json().catch(() => ({}));
    if (!response.ok) throw new Error(body.mensagem || body.message || 'Erro na operação');
    return body;
}

async function carregarAgendamento() {
    const a = await json('/api/agendamento');
    $('ativo').checked = a.ativo;
    $('tipoFrequencia').value = a.tipoFrequencia;
    $('intervalo').value = a.intervalo ?? 1;
    $('horario').value = a.horario ? a.horario.substring(0, 5) : '08:00';
    $('diaMes').value = a.diaMes ?? 1;
    ajustarCampos();
}

async function carregarStatus() {
    const s = await json('/api/exportacao/status');
    $('statusBadge').textContent = s.agendamentoAtivo ? 'Agendamento ativo' : 'Agendamento inativo';
    $('statusBadge').className = 'badge ' + (s.agendamentoAtivo ? 'on' : 'off');
    $('ultimaExecucao').textContent = formatarData(s.ultimaExecucao);
    $('proximaExecucao').textContent = formatarData(s.proximaExecucao);
    $('ultimoResultado').textContent = s.ultimoResultado?.status ?? '—';
    $('quantidade').textContent = s.ultimoResultado?.quantidadeRegistros ?? '—';
}

async function carregarHistorico() {
    const itens = await json('/api/exportacao/historico?limit=20');
    $('historicoBody').innerHTML = itens.length ? itens.map(h => `
        <tr>
            <td>${formatarData(h.dataExecucao)}</td>
            <td>${h.origem}</td>
            <td class="${h.status === 'SUCESSO' ? 'status-ok' : 'status-error'}">${h.status}</td>
            <td>${h.quantidadeRegistros ?? '—'}</td>
            <td>${h.mensagem ?? ''}</td>
        </tr>`).join('') : '<tr><td colspan="5">Nenhuma execução registrada.</td></tr>';
}

async function atualizarTudo() {
    await Promise.all([carregarAgendamento(), carregarStatus(), carregarHistorico()]);
}

$('tipoFrequencia').addEventListener('change', ajustarCampos);

$('btnSalvar').addEventListener('click', async () => {
    const el = $('btnSalvar');
    el.disabled = true;
    $('configMensagem').className = 'message';
    $('configMensagem').textContent = 'Salvando...';
    try {
        const payload = {
            ativo: $('ativo').checked,
            tipoFrequencia: $('tipoFrequencia').value,
            intervalo: Number($('intervalo').value || 1),
            horario: $('horario').value || null,
            diaMes: Number($('diaMes').value || 1)
        };
        await json('/api/agendamento', {method: 'PUT', body: JSON.stringify(payload)});
        $('configMensagem').className = 'message ok';
        $('configMensagem').textContent = 'Configuração salva.';
        await atualizarTudo();
    } catch (e) {
        $('configMensagem').className = 'message error';
        $('configMensagem').textContent = e.message;
    } finally {
        el.disabled = false;
    }
});

$('btnExecutar').addEventListener('click', async () => {
    const el = $('btnExecutar');
    el.disabled = true;
    $('execucaoMensagem').className = 'message';
    $('execucaoMensagem').textContent = 'Executando...';
    try {
        const r = await json('/api/exportacao/executar', {method: 'POST'});
        $('execucaoMensagem').className = 'message ok';
        $('execucaoMensagem').textContent = `${r.quantidadeRegistros} registros exportados.`;
        await Promise.all([carregarStatus(), carregarHistorico()]);
    } catch (e) {
        $('execucaoMensagem').className = 'message error';
        $('execucaoMensagem').textContent = e.message;
        await carregarHistorico().catch(() => {});
    } finally {
        el.disabled = false;
    }
});

atualizarTudo().catch(e => {
    $('statusBadge').textContent = 'Erro ao conectar';
    $('statusBadge').className = 'badge off';
    $('execucaoMensagem').className = 'message error';
    $('execucaoMensagem').textContent = e.message;
});
