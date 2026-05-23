const CATEGORY_COLORS = {
    '株式': '#4e79a7',
    '債券': '#f28e2b',
    '現金': '#76b7b2',
    '不動産': '#e15759',
    'その他': '#59a14f',
};

function colorFor(category) {
    return CATEGORY_COLORS[category] || '#aaa';
}

// 円グラフ: カテゴリ別内訳
(function initCategoryChart() {
    const ctx = document.getElementById('categoryChart');
    if (!ctx || !categoryData.length) return;
    new Chart(ctx, {
        type: 'pie',
        data: {
            labels: categoryData.map(d => d.category),
            datasets: [{
                data: categoryData.map(d => d.totalAmount),
                backgroundColor: categoryData.map(d => colorFor(d.category)),
            }]
        },
        options: {
            plugins: { legend: { position: 'right' } }
        }
    });
})();

// 折れ線グラフ: 月次資産推移
(function initPeriodChart() {
    const ctx = document.getElementById('periodChart');
    if (!ctx || !monthlyTotals.length) return;

    const labels = monthlyTotals.map(d => d.label);
    const values = monthlyTotals.map(d => Number(d.totalAmount));

    new Chart(ctx, {
        type: 'line',
        data: {
            labels,
            datasets: [{
                label: '月次合計',
                data: values,
                borderColor: '#4e79a7',
                backgroundColor: 'rgba(78,121,167,0.15)',
                tension: 0.3,
                fill: true,
            }]
        },
        options: {
            scales: { y: { beginAtZero: true } }
        }
    });
})();

// 棒グラフ(grouped): 期間×カテゴリ別
(function initBarChart() {
    const ctx = document.getElementById('barChart');
    if (!ctx || !periodData.length) return;

    const labels = [...new Set(periodData.map(d => d.label))].sort();
    const categories = [...new Set(periodData.map(d => d.category))];

    const datasets = categories.map(cat => {
        const data = labels.map(label => {
            const entry = periodData.find(d => d.label === label && d.category === cat);
            return entry ? Number(entry.totalAmount) : 0;
        });
        return {
            label: cat,
            data,
            backgroundColor: colorFor(cat),
        };
    });

    new Chart(ctx, {
        type: 'bar',
        data: { labels, datasets },
        options: {
            scales: { x: { stacked: true }, y: { beginAtZero: true, stacked: true } },
            plugins: {
                legend: { position: 'top' },
                tooltip: {
                    callbacks: {
                        label: ctx => `${ctx.dataset.label}: ${ctx.parsed.y.toLocaleString('ja-JP')} 円`
                    }
                }
            }
        }
    });
})();
