function refreshCaptcha() {
    const captchaId = Math.random().toString(36).slice(2) + Date.now();
    const captchaIdInput = document.getElementById('captchaId');
    const captchaImage = document.getElementById('captchaImage');
    const captchaInput = document.getElementById('captchaInput');
    if (captchaIdInput && captchaImage) {
        captchaIdInput.value = captchaId;
        captchaImage.src = '/captcha?captchaId=' + captchaId + '&t=' + Date.now();
        if (captchaInput) {
            captchaInput.value = '';
        }
    }
}

function recalcSaleAmount() {
    let total = 0;
    document.querySelectorAll('.sale-item-row').forEach(row => {
        const select = row.querySelector('.sale-product');
        const quantityInput = row.querySelector('.sale-quantity');
        const subtotalCell = row.querySelector('.sale-subtotal');
        const option = select && select.selectedOptions.length ? select.selectedOptions[0] : null;
        const price = option ? Number(option.dataset.price || 0) : 0;
        const quantity = Number(quantityInput ? quantityInput.value || 0 : 0);
        const subtotal = price * quantity;
        total += subtotal;
        if (subtotalCell) {
            subtotalCell.textContent = subtotal.toFixed(2);
        }
    });
    const discount = Number(document.getElementById('discount')?.value || 0);
    const paid = Math.max(total - discount, 0);
    const totalEl = document.getElementById('totalAmount');
    const paidEl = document.getElementById('paidAmount');
    if (totalEl) totalEl.textContent = total.toFixed(2);
    if (paidEl) paidEl.textContent = paid.toFixed(2);
}

function recalcPurchaseAmount() {
    let total = 0;
    document.querySelectorAll('.purchase-item-row').forEach(row => {
        const quantity = Number(row.querySelector('.purchase-quantity')?.value || 0);
        const price = Number(row.querySelector('.purchase-price')?.value || 0);
        const subtotal = quantity * price;
        total += subtotal;
        const subtotalCell = row.querySelector('.purchase-subtotal');
        if (subtotalCell) {
            subtotalCell.textContent = subtotal.toFixed(2);
        }
    });
    const totalEl = document.getElementById('purchaseTotalAmount');
    if (totalEl) {
        totalEl.textContent = total.toFixed(2);
    }
}

document.addEventListener('DOMContentLoaded', () => {
    refreshCaptcha();
    document.querySelectorAll('.sale-product, .sale-quantity, #discount').forEach(el => {
        el.addEventListener('change', recalcSaleAmount);
        el.addEventListener('input', recalcSaleAmount);
    });
    document.querySelectorAll('.purchase-quantity, .purchase-price').forEach(el => {
        el.addEventListener('change', recalcPurchaseAmount);
        el.addEventListener('input', recalcPurchaseAmount);
    });
    recalcSaleAmount();
    recalcPurchaseAmount();
});
