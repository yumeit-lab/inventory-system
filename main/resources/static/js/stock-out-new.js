/**
 * 出庫登録ページのJavaScript
 * 商品選択後に現在在庫数を表示し、在庫不足チェックはサーバー側で行う
 */

// 在庫情報のキャッシュ（商品選択時に取得した在庫一覧）
let inventoryCache = [];

document.addEventListener('DOMContentLoaded', async () => {
    // 商品一覧と在庫情報を並行して取得する
    await Promise.all([loadProductOptions(), loadInventoryCache()]);

    // 今日の日付をデフォルト値に設定する
    const today = new Date().toISOString().split('T')[0];
    document.getElementById('stockDate').value = today;

    // 商品選択時に現在在庫数を表示する
    document.getElementById('productId').addEventListener('change', showCurrentStock);

    const form = document.getElementById('stock-out-form');
    form.addEventListener('submit', handleSubmit);
});

/**
 * 商品一覧をセレクトボックスに設定する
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
 * 在庫照会APIから在庫情報を取得してキャッシュに保存する
 */
async function loadInventoryCache() {
    try {
        const response = await fetch('/api/inventory');
        inventoryCache = await response.json();
    } catch (error) {
        console.error('在庫情報の取得に失敗しました:', error);
    }
}

/**
 * 商品選択時に現在在庫数を表示する
 */
function showCurrentStock() {
    const productId = parseInt(document.getElementById('productId').value);
    const infoDiv = document.getElementById('current-stock-info');
    const stockValueSpan = document.getElementById('current-stock-value');

    if (!productId) {
        infoDiv.style.display = 'none';
        return;
    }

    // キャッシュから該当商品の在庫情報を検索する
    const inventoryItem = inventoryCache.find(item => item.productId === productId);
    if (inventoryItem) {
        const stockText = `${inventoryItem.currentStock} ${inventoryItem.unit}`;
        stockValueSpan.textContent = stockText;
        // 在庫が少ない場合は赤色で表示する
        stockValueSpan.style.color = inventoryItem.currentStock <= 10 ? '#e74c3c' : '#27ae60';
        infoDiv.style.display = 'block';
    } else {
        infoDiv.style.display = 'none';
    }
}

/**
 * フォーム送信を処理する（出庫登録API呼び出し）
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
        const response = await fetch('/api/stock-out', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(requestData)
        });

        const result = await response.json();

        if (result.success) {
            showMessage('success', result.message);
            setTimeout(() => {
                window.location.href = '/stock-out';
            }, 1000);
        } else {
            // 在庫不足エラーも含めてエラーメッセージを表示する
            showMessage('error', result.message);
        }

    } catch (error) {
        console.error('出庫登録に失敗しました:', error);
        showMessage('error', 'サーバーとの通信に失敗しました');
    }
}

function showMessage(type, text) {
    const msg = document.getElementById('message');
    msg.textContent = text;
    msg.className = 'message ' + (type === 'success' ? 'message-success' : 'message-error');
}
