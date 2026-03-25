/**
 * 商品編集ページのJavaScript
 * URLパラメータからIDを取得して既存データを読み込み、更新APIを呼び出す
 */

// URLパラメータから商品IDを取得する
const productId = new URLSearchParams(window.location.search).get('id');

document.addEventListener('DOMContentLoaded', () => {
    if (!productId) {
        showMessage('error', '商品IDが指定されていません');
        return;
    }

    // 既存データを読み込んでフォームに表示する
    loadProduct();

    const form = document.getElementById('product-form');
    form.addEventListener('submit', handleSubmit);
});

/**
 * APIから商品データを取得してフォームに表示する
 */
async function loadProduct() {
    try {
        const response = await fetch(`/api/products/${productId}`);
        if (response.status === 404) {
            showMessage('error', '指定された商品が見つかりません');
            return;
        }

        const product = await response.json();

        // フォームに現在のデータをセットする
        document.getElementById('productCode').value = product.productCode;
        document.getElementById('productName').value = product.productName;
        document.getElementById('unit').value = product.unit;
        document.getElementById('description').value = product.description || '';

    } catch (error) {
        console.error('商品データの取得に失敗しました:', error);
        showMessage('error', 'データの読み込みに失敗しました');
    }
}

/**
 * フォーム送信を処理する（更新API呼び出し）
 */
async function handleSubmit(event) {
    event.preventDefault();

    const productName = document.getElementById('productName').value.trim();
    const unit = document.getElementById('unit').value.trim();
    const description = document.getElementById('description').value.trim();

    // 商品コードは更新対象外（読み取り専用のため送信しない）
    const requestData = {
        productName,
        unit,
        description: description || null
    };

    try {
        const response = await fetch(`/api/products/${productId}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(requestData)
        });

        const result = await response.json();

        if (result.success) {
            showMessage('success', result.message);
            setTimeout(() => {
                window.location.href = '/products';
            }, 1000);
        } else {
            showMessage('error', result.message);
        }

    } catch (error) {
        console.error('商品更新に失敗しました:', error);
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
}
