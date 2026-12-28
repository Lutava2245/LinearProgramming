function buildGrid() {
    const originInput = document.getElementById('origin-count');
    const destInput = document.getElementById('destination-count');
    const container = document.getElementById('container-transport-grid');

    if (originInput.value.trim() === '' || destInput.value.trim() === '') {
        container.innerHTML = '';
        return;
    }

    let originCount = parseInt(originInput.value, 10);
    let destinationCount = parseInt(destInput.value, 10);

    if (isNaN(originCount) || isNaN(destinationCount)) {
        container.innerHTML = '';
        return;
    }

    if (originCount > 12) {
        originCount = 12;
        originInput.value = 12;
    }
    if (destinationCount > 12) {
        destinationCount = 12;
        destInput.value = 12;
    }

    if (originCount < 2 || destinationCount < 2) {
        container.innerHTML = '';
        return;
    }

    container.innerHTML = '';
    container.className = 'overflow-x-auto bg-white rounded-2xl p-6 border border-zinc-200';

    const objWrapper = document.createElement('table');
    objWrapper.className = 'w-full border-collapse text-center text-lg';

    let html = `
        <thead><tr class="border-b border-zinc-500">
            <th class="border-r border-zinc-500"></th>
    `;
    for (let i = 0; i < destinationCount; i++) {
        html += `
            <th class="p-2 text-zinc-600">Destino ${i + 1}</th>
        `;
    }
    html += `
            <th class="p-2 font-bold text-zinc-700 bg-zinc-100">Oferta</th>
        </tr></thead>
        <tbody>
    `;

    for (let i = 0; i < originCount; i++) {
        html += `
            <tr><th class="p-2 border-r border-zinc-500 text-zinc-600">Origem ${i + 1}</th>
        `;

        for (let j = 0; j < destinationCount; j++) {
            html += `
                <td class="p-1.5">
                    <input type="number" step="any"
                        name="costs[${i}][${j}]"
                        placeholder="0" required
                        class="w-16 p-1 border-b-2 focus:outline-none focus:border-zinc-500" />
                </td>
            `;
        }

        html += `
                <td class="p-1.5 bg-zinc-100">
                    <input type="number" step="any" min="0.01"
                        name="origins[${i}]"
                        placeholder="0" required
                        oninput="updateBalancePreview()"
                        class="supply-input w-16 p-1 border-b-2 bg-zinc-100 border-zinc-300 focus:outline-none focus:border-zinc-500" />
                </td>
            </tr>
        `;
    }

    html += `
        </tbody>
        <tfoot><tr class="bg-zinc-100">
            <th class="p-2 font-bold border-r border-zinc-500 text-zinc-700">Demanda</th>
    `;

    for (let j = 0; j < destinationCount; j++) {
        html += `
            <td class="p-1.5">
                <input type="number" step="any" min="0.01"
                    name="destinations[${j}]"
                    placeholder="0" required
                    oninput="updateBalancePreview()"
                    class="demand-input w-16 p-1 border-b-2 bg-zinc-100 border-zinc-300 focus:outline-none focus:border-zinc-500" />
            </td>
        `;
    }

    html += `
            <td class="p-2 text-xs font-medium">—</td>
        </tr></tfoot></table>
    `;

    objWrapper.innerHTML = html;
    container.appendChild(objWrapper);
    updateBalancePreview();
}

function updateBalancePreview() {
    const summary = document.getElementById('balance-summary');
    if (!summary) return;

    const supplyEls = document.querySelectorAll('.supply-input');
    const demandEls = document.querySelectorAll('.demand-input');

    let totalSupply = 0;
    let totalDemand = 0;

    supplyEls.forEach(el => {
        const v = parseFloat(el.value);
        if (!isNaN(v)) totalSupply += v;
    });
    demandEls.forEach(el => {
        const v = parseFloat(el.value);
        if (!isNaN(v)) totalDemand += v;
    });

    if (totalSupply === 0 && totalDemand === 0) {
        summary.textContent = 'Preencha ofertas e demandas para verificar o balanceamento.';
        return;
    }

    const diff = totalSupply - totalDemand;
    if (Math.abs(diff) < 1e-9) {
        summary.textContent = `Problema balanceado (Oferta total = Demanda total = ${totalSupply}).`;
    } else if (diff > 0) {
        summary.textContent = `Excesso de oferta (${diff}): um Destino fictício será criado.`;
    } else {
        summary.textContent = `Excesso de demanda (${Math.abs(diff)}): uma Origem fictícia será criada.`;
    }
}

document.addEventListener('DOMContentLoaded', buildGrid);