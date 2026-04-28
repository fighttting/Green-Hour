/* ─────────────────────────────────────────────
   Green Hour – forecast.js
   Loads 24-48h forecast and renders Chart.js chart + colour table
   ───────────────────────────────────────────── */

let forecastChart = null;

const COLOR_MAP = {
    GREEN:  'rgba(76,175,80,.75)',
    YELLOW: 'rgba(249,168,37,.75)',
    RED:    'rgba(198,40,40,.75)'
};

async function loadForecast() {
    const zone = document.getElementById('zoneSelect').value;
    showLoading('forecastTable');

    try {
        const data = await apiGet(`energy/forecast?zone=${zone}`);

        if (!data || data.length === 0) {
            showError('alertArea',
                'No forecast data available yet. Trigger a manual poll: ' +
                '<code>POST /api/energy/poll</code>');
            document.getElementById('forecastTable').innerHTML = '';
            return;
        }

        renderChart(data);
        renderTable(data);

    } catch (e) {
        showError('alertArea', 'Failed to load forecast: ' + e.message);
        document.getElementById('forecastTable').innerHTML = '';
    }
}

function renderChart(data) {
    const labels   = data.map(s => new Date(s.hour).toLocaleTimeString('da-DK', { hour: '2-digit', minute: '2-digit', month: 'short', day: 'numeric' }));
    const prices   = data.map(s => s.spotPriceDkkKwh != null ? s.spotPriceDkkKwh.toFixed(4) : null);
    const co2vals  = data.map(s => s.co2IntensityGKwh != null ? Math.round(s.co2IntensityGKwh) : null);
    const bgColors = data.map(s => COLOR_MAP[s.trafficLight] || COLOR_MAP.YELLOW);

    const ctx = document.getElementById('forecastChart').getContext('2d');
    if (forecastChart) forecastChart.destroy();

    forecastChart = new Chart(ctx, {
        data: {
            labels,
            datasets: [
                {
                    type: 'bar',
                    label: 'Spot Price (DKK/kWh)',
                    data: prices,
                    backgroundColor: bgColors,
                    yAxisID: 'yPrice',
                    order: 2
                },
                {
                    type: 'line',
                    label: 'CO₂ (gCO₂/kWh)',
                    data: co2vals,
                    borderColor: '#1565c0',
                    backgroundColor: 'rgba(21,101,192,.1)',
                    tension: 0.3,
                    yAxisID: 'yCo2',
                    order: 1,
                    pointRadius: 3
                }
            ]
        },
        options: {
            responsive: true,
            interaction: { mode: 'index', intersect: false },
            plugins: {
                legend: { position: 'top' },
                tooltip: {
                    callbacks: {
                        label: ctx => {
                            if (ctx.dataset.label.includes('Price')) return `Price: ${ctx.parsed.y} DKK/kWh`;
                            if (ctx.dataset.label.includes('CO₂'))  return `CO₂: ${ctx.parsed.y} gCO₂/kWh`;
                            return ctx.formattedValue;
                        }
                    }
                }
            },
            scales: {
                yPrice: {
                    type: 'linear',
                    position: 'left',
                    title: { display: true, text: 'DKK/kWh' }
                },
                yCo2: {
                    type: 'linear',
                    position: 'right',
                    title: { display: true, text: 'gCO₂/kWh' },
                    grid: { drawOnChartArea: false }
                }
            }
        }
    });
}

function renderTable(data) {
    const rows = data.map(s => {
        const hour  = formatDateTime(s.hour);
        const price = s.spotPriceDkkKwh != null ? s.spotPriceDkkKwh.toFixed(4) : '—';
        const co2   = s.co2IntensityGKwh != null ? Math.round(s.co2IntensityGKwh) : '—';
        const wind  = s.windShareFraction != null ? Math.round(s.windShareFraction * 100) + '%' : '—';
        const light = s.trafficLight || 'YELLOW';
        return `
            <tr class="row-${light}">
                <td>${hour}</td>
                <td>${price}</td>
                <td>${co2}</td>
                <td>${wind}</td>
                <td>${trafficBadge(light)}</td>
            </tr>`;
    }).join('');

    document.getElementById('forecastTable').innerHTML = `
        <div class="table-responsive">
            <table class="table table-hover mb-0">
                <thead class="table-dark">
                    <tr>
                        <th>Hour</th>
                        <th>Price (DKK/kWh)</th>
                        <th>CO₂ (g/kWh)</th>
                        <th>Wind Share</th>
                        <th>Signal</th>
                    </tr>
                </thead>
                <tbody>${rows}</tbody>
            </table>
        </div>`;
}

document.addEventListener('DOMContentLoaded', loadForecast);
