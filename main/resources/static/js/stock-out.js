/**
 * 出庫管理一覧ページのJavaScript
 */

document.addEventListener('DOMContentLoaded', () => {
    loadStockOut();
});

/**
 * APIから出庫一覧を取得してテーブルに表示する
 */
async function loadStockOut() {
    try {
        const response = await fetch('/api/stock-out');
        const list = await response.json();

        const tbody = document.getElementById('stock-out-tbody');
        const countLabel = document.getElementById('count-label');

        if (list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="empty-message">出庫記録がありません</td></tr>';
            countLabel.textContent = '0件';
            return;
        }

        countLabel.textContent = list.length + '件';

        tbody.innerHTML = list.map(item => `
            <tr>
                <td>${item.id}</td>
                <td>${escapeHtml(item.stockDate)}</td>
                <td>${escapeHtml(item.productName)}</td>
                <td style="text-align:right;">${item.quantity.toLocaleString()} ${escapeHtml(item.unit)}</td>
                <td>${escapeHtml(item.note || '-')}</td>
                <td>${escapeHtml(item.createdAt)}</td>
            </tr>
        `).join('');

    } catch (error) {
        console.error('出庫一覧の取得に失敗しました:', error);
        document.getElementById('stock-out-tbody').innerHTML =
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
