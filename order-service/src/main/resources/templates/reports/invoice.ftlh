<!DOCTYPE html>
<html lang="uk"><head><meta charset="UTF-8"/><#include "_style.ftlh"></head>
<body>
<h1>Рахунок за замовлення №${invoice.number}</h1>
<p class="muted">Магазин іграшок · ${invoice.createdAt}</p>
<p>Покупець: <strong>${invoice.customer}</strong><br/>Статус: ${invoice.status?string}</p>
<table><thead><tr><th>Іграшка</th><th>Кількість</th><th>Ціна</th><th>Сума</th></tr></thead>
<tbody><#list invoice.items as item><tr><td>${item.name}</td><td>${item.quantity}</td><td>${item.unitPrice}</td><td>${item.lineTotal}</td></tr></#list></tbody></table>
<p class="total">Разом: ${invoice.total}</p>
</body></html>
