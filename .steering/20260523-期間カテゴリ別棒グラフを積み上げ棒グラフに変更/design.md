# 設計: 期間×カテゴリ別棒グラフを積み上げ棒グラフに変更

## 変更箇所

`src/main/resources/static/js/dashboard.js` の `initBarChart()` のみ。

### 変更前

```js
options: {
    scales: { x: { stacked: false }, y: { beginAtZero: true } },
    plugins: { legend: { position: 'top' } }
}
```

### 変更後

```js
options: {
    scales: { x: { stacked: true }, y: { beginAtZero: true, stacked: true } },
    plugins: { legend: { position: 'top' } }
}
```

## Chart.js の stacked bar chart 仕様

Chart.js 4.x で積み上げ棒グラフにするには:
- `scales.x.stacked: true`
- `scales.y.stacked: true`

の両方を設定する必要がある。datasets の構造（カテゴリごとに分けた配列）はそのまま利用できる。
