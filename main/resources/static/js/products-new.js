/**
 * 商品登録ページのJavaScript
 * フォームの送信をfetch APIで処理する
 */

document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('product-form');
    form.addEventListener('submit', handleSubmit);
});

/**
 * フォーム送信を処理する
 */
async function handleSubmit(event) {
    event.preventDefault(); // HTMLのデフォルト送信を無効化

    const productCode = document.getElementById('productCode').value.trim();
    const productName = document.getElementById('productName').value.trim();
    const unit = document.getElementById('unit').value.trim();
    const description = document.getElementById('description').value.trim();

    // リクエストデータを組み立てる
    const requestData = {
        productCode,
        productName,
        unit,
        description: description || null
    };

    try {
        const response = await fetch('/api/products', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(requestData)
        });

        const result = await response.json();

        if (result.success) {
            // 成功したら商品一覧ページに戻る
            showMessage('success', result.message);
            setTimeout(() => {
                window.location.href = '/products';
            }, 1000);
        } else {
            showMessage('error', result.message);
        }

    } catch (error) {
        console.error('商品登録に失敗しました:', error);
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
