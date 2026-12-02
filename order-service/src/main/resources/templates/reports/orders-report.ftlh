<!DOCTYPE html>
<html lang="uk"><head><meta charset="UTF-8"/><#include "_style.ftlh"></head>
<body>
<h1>Звіт по замовленнях</h1>
<p class="muted">Сформовано: ${generatedAt}</p>
<table><thead><tr><th>№</th><th>Користувач</th><th>Дата</th><th>Статус</th><th>Сума</th></tr></thead>
<tbody><#list orders as order><tr><td>${order.id}</td><td>${order.customer}</td><td>${order.createdAt}</td><td>${order.status?string}</td><td>${order.total}</td></tr></#list></tbody></table>
</body></html>
