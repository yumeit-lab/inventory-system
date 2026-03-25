/**
 * 商品マスタ一覧ページのJavaScript
 * APIから商品一覧を取得してテーブルに表示する
 */

// ページ読み込み時に商品一覧を取得する
document.addEventListener('DOMContentLoaded', () => {
    loadProducts();
});

/**
 * APIから商品一覧を取得してテーブルに表示する
 */
async function loadProducts() {
    try {
        const response = await fetch('/api/products');
        const products = await response.json();

        const tbody = document.getElementById('products-tbody');
        const countLabel = document.getElementById('count-label');

        if (products.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="empty-message">商品が登録されていません</td></tr>';
            countLabel.textContent = '0件';
            return;
        }

        countLabel.textContent = products.length + '件';

        // テーブル行を生成する
        tbody.innerHTML = products.map(p => `
            <tr>
                <td>${p.id}</td>
                <td><code>${escapeHtml(p.productCode)}</code></td>
                <td>${escapeHtml(p.productName)}</td>
                <td>${escapeHtml(p.unit)}</td>
                <td>${escapeHtml(p.description || '-')}</td>
                <td>${escapeHtml(p.createdAt)}</td>
                <td>
                    <a href="/products/edit?id=${p.id}" class="btn btn-sm btn-primary">編集</a>
                    <button class="btn btn-sm btn-danger" onclick="deleteProduct(${p.id}, '${escapeHtml(p.productName)}')">削除</button>
                </td>
            </tr>
        `).join('');

    } catch (error) {
        console.error('商品一覧の取得に失敗しました:', error);
        document.getElementById('products-tbody').innerHTML =
            '<tr><td colspan="7" class="empty-message" style="color:#e74c3c;">データの取得に失敗しました</td></tr>';
    }
}

/**
 * 商品を削除する
 * 確認ダイアログを表示してからAPIを呼び出す
 */
async function deleteProduct(id, name) {
    if (!confirm(`「${name}」を削除しますか？\n入出庫履歴がある場合は削除できません。`)) {
        return;
    }

    try {
        const response = await fetch(`/api/products/${id}`, {
            method: 'DELETE'
        });
        const result = await response.json();

        if (result.success) {
            showMessage('success', result.message);
            loadProducts(); // 一覧を再読み込みする
        } else {
            showMessage('error', result.message);
        }

    } catch (error) {
        console.error('商品削除に失敗しました:', error);
        showMessage('error', 'サーバーとの通信に失敗しました');
    }
}

/**
 * メッセージを表示する
 */
function showMessage(type, text) {
    const msg = document.getElementById('message');
    msg.textContent = text;
    msg.className = 'message ' + (type === 'success' ? 'message-success' : 'message-error');
    // 5秒後に自動で非表示にする
    setTimeout(() => {
        msg.className = 'message message-hidden';
    }, 5000);
}

/**
 * XSS対策: HTML特殊文字をエスケープする
 */
function escapeHtml(str) {
    if (str == null) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}
