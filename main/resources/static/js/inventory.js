/**
 * 在庫照会ページのJavaScript
 * 商品ごとの入庫合計・出庫合計・現在庫数を一覧表示する
 */

document.addEventListener('DOMContentLoaded', () => {
    loadInventory();
});

/**
 * APIから在庫一覧を取得してテーブルに表示する
 */
async function loadInventory() {
    try {
        const response = await fetch('/api/inventory');
        const items = await response.json();

        const tbody = document.getElementById('inventory-tbody');
        const countLabel = document.getElementById('count-label');

        if (items.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="empty-message">商品が登録されていません</td></tr>';
            countLabel.textContent = '0件';
            return;
        }

        countLabel.textContent = items.length + '件';

        tbody.innerHTML = items.map(item => {
            // 現在庫数が10以下の場合は赤色（在庫少）、それ以外は緑色で表示する
            const stockClass = item.currentStock <= 10 ? 'stock-low' : 'stock-ok';
            return `
                <tr>
                    <td><code>${escapeHtml(item.productCode)}</code></td>
                    <td>${escapeHtml(item.productName)}</td>
                    <td>${escapeHtml(item.unit)}</td>
                    <td style="text-align:right;">${item.totalStockIn.toLocaleString()}</td>
                    <td style="text-align:right;">${item.totalStockOut.toLocaleString()}</td>
                    <td style="text-align:right;" class="${stockClass}">
                        ${item.currentStock.toLocaleString()} ${escapeHtml(item.unit)}
                    </td>
                </tr>
            `;
        }).join('');

    } catch (error) {
        console.error('在庫一覧の取得に失敗しました:', error);
        document.getElementById('inventory-tbody').innerHTML =
            '<tr><td colspan="6" class="empty-message" style="color:#e74c3c;">データの取得に失敗しました</td></tr>';
    }
}

function escapeHtml(str) {
    if (str == null) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}
