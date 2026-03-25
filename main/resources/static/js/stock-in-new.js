/**
 * 入庫登録ページのJavaScript
 * 商品セレクトボックスを動的に生成し、入庫登録APIを呼び出す
 */

document.addEventListener('DOMContentLoaded', async () => {
    // 商品一覧をAPIから取得してセレクトボックスに表示する
    await loadProductOptions();

    // 今日の日付をデフォルト値に設定する
    const today = new Date().toISOString().split('T')[0];
    document.getElementById('stockDate').value = today;

    const form = document.getElementById('stock-in-form');
    form.addEventListener('submit', handleSubmit);
});

/**
 * 商品一覧をAPIから取得してセレクトボックスに設定する
 */
async function loadProductOptions() {
    try {
        const response = await fetch('/api/products');
        const products = await response.json();

        const select = document.getElementById('productId');
        products.forEach(p => {
            const option = document.createElement('option');
            option.value = p.id;
            option.textContent = `${p.productCode} - ${p.productName}（${p.unit}）`;
            select.appendChild(option);
        });

    } catch (error) {
        console.error('商品一覧の取得に失敗しました:', error);
    }
}

/**
 * フォーム送信を処理する
 */
async function handleSubmit(event) {
    event.preventDefault();

    const productId = parseInt(document.getElementById('productId').value);
    const quantity = parseInt(document.getElementById('quantity').value);
    const stockDate = document.getElementById('stockDate').value;
    const note = document.getElementById('note').value.trim();

    const requestData = {
        productId: isNaN(productId) ? null : productId,
        quantity: isNaN(quantity) ? null : quantity,
        stockDate,
        note: note || null
    };

    try {
        const response = await fetch('/api/stock-in', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(requestData)
        });

        const result = await response.json();

        if (result.success) {
            showMessage('success', result.message);
            setTimeout(() => {
                window.location.href = '/stock-in';
            }, 1000);
        } else {
            showMessage('error', result.message);
        }

    } catch (error) {
        console.error('入庫登録に失敗しました:', error);
        showMessage('error', 'サーバーとの通信に失敗しました');
    }
}

function showMessage(type, text) {
    const msg = document.getElementById('message');
    msg.textContent = text;
    msg.className = 'message ' + (type === 'success' ? 'message-success' : 'message-error');
}
