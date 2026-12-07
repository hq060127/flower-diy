/* DIY 搭配交互：选花、选包装、选贺卡、实时预览、价格与提交流程 */
(function () {
    'use strict';

    var form = document.getElementById('builderForm');
    if (!form) {
        return;
    }

    var MAX_STEMS = 30;
    var MAX_PER_FLOWER = 20;

    var flowers = new Map();
    var wrappings = new Map();
    var cards = new Map();
    var selected = new Map();
    var currentWrapping = null;
    var currentCard = null;

    var stage = document.getElementById('stage');
    var itemsInput = document.getElementById('itemsInput');
    var wrappingInput = document.getElementById('wrappingInput');
    var cardInput = document.getElementById('cardInput');
    var selectedList = document.getElementById('selectedList');
    var hint = document.getElementById('builderHint');
    var hintTimer = null;

    /* ---------- 从页面卡片中读取花材/包装/贺卡数据 ---------- */
    document.querySelectorAll('.pick-item').forEach(function (el) {
        flowers.set(el.dataset.id, {
            id: el.dataset.id,
            name: el.dataset.name,
            price: parseFloat(el.dataset.price) || 0,
            image: el.dataset.image,
            color: el.dataset.color,
            stock: parseInt(el.dataset.stock, 10) || 0,
            category: el.dataset.category
        });
    });

    document.querySelectorAll('.wrap-pick').forEach(function (el) {
        wrappings.set(el.dataset.id, {
            id: el.dataset.id,
            name: el.dataset.name,
            price: parseFloat(el.dataset.price) || 0,
            wrapColor: el.dataset.wrap,
            accentColor: el.dataset.accent,
            ribbonColor: el.dataset.ribbon
        });
    });

    document.querySelectorAll('.card-pick').forEach(function (el) {
        var code = el.dataset.card || '';
        if (code) {
            cards.set(code, {
                code: code,
                name: el.dataset.name,
                price: parseFloat(el.dataset.price) || 0
            });
        }
    });

    function parsePreset() {
        var raw = itemsInput.value || '';
        raw.split(',').forEach(function (part) {
            var pair = part.split(':');
            if (pair.length === 2) {
                var id = pair[0].trim();
                var qty = parseInt(pair[1], 10);
                if (flowers.has(id) && qty > 0) {
                    selected.set(id, Math.min(qty, MAX_PER_FLOWER));
                }
            }
        });
        var wrapId = wrappingInput.value;
        if (wrapId && wrappings.has(wrapId)) {
            currentWrapping = wrappings.get(wrapId);
        }
        var cardCode = cardInput ? cardInput.value : '';
        if (cardCode && cards.has(cardCode)) {
            currentCard = cards.get(cardCode);
        }
    }

    function totalStems() {
        var total = 0;
        selected.forEach(function (qty) {
            total += qty;
        });
        return total;
    }

    function flowerSubtotal() {
        var total = 0;
        selected.forEach(function (qty, id) {
            total += flowers.get(id).price * qty;
        });
        return total;
    }

    function money(value) {
        return '¥' + value.toFixed(2);
    }

    function showHint(text) {
        if (!hint) {
            return;
        }
        hint.textContent = text;
        hint.style.opacity = '1';
        clearTimeout(hintTimer);
        hintTimer = setTimeout(function () {
            hint.style.opacity = '0';
        }, 2600);
    }

    function buildStems() {
        var stems = [];
        selected.forEach(function (qty, id) {
            var flower = flowers.get(id);
            for (var i = 0; i < qty && stems.length < 21; i++) {
                stems.push({id: id, img: flower.image, color: flower.color});
            }
        });
        return stems;
    }

    function render() {
        var total = totalStems();

        document.querySelectorAll('.pick-item').forEach(function (el) {
            var qty = selected.get(el.dataset.id) || 0;
            el.classList.toggle('on', qty > 0);
            var badge = el.querySelector('.pick-qty span');
            if (badge) {
                badge.textContent = qty;
            }
        });

        document.querySelectorAll('.wrap-pick').forEach(function (el) {
            el.classList.toggle('on', !!currentWrapping && el.dataset.id === currentWrapping.id);
        });

        document.querySelectorAll('.card-pick').forEach(function (el) {
            var code = el.dataset.card || '';
            el.classList.toggle('on', code === (currentCard ? currentCard.code : ''));
        });

        BouquetPreview.render(stage, buildStems(), currentWrapping, currentCard ? currentCard.code : null);

        var wrap = currentWrapping;
        var wrapPrice = wrap ? wrap.price : 0;
        var cardPrice = currentCard ? currentCard.price : 0;
        var sub = flowerSubtotal();
        document.getElementById('stemCount').textContent = total;
        document.getElementById('flowerSubtotal').textContent = money(sub);
        document.getElementById('wrappingPrice').textContent = wrap ? money(wrapPrice) : '未选择';
        document.getElementById('cardPrice').textContent = currentCard
            ? currentCard.name + ' ' + money(cardPrice) : '不加贺卡';
        document.getElementById('totalPrice').textContent = money(sub + wrapPrice + cardPrice);
        document.getElementById('stageName').textContent = total > 0 ? total + ' 支花材' : '等待挑选';

        selectedList.innerHTML = '';
        if (selected.size === 0) {
            var emptyChip = document.createElement('span');
            emptyChip.className = 'sel-chip empty';
            emptyChip.textContent = '还没有挑选花材';
            selectedList.appendChild(emptyChip);
        } else {
            selected.forEach(function (qty, id) {
                var flower = flowers.get(id);
                var chip = document.createElement('span');
                chip.className = 'sel-chip';
                var img = document.createElement('img');
                img.src = flower.image;
                img.alt = flower.name;
                var text = document.createElement('span');
                text.textContent = flower.name + ' ';
                var strong = document.createElement('b');
                strong.textContent = '×' + qty;
                chip.appendChild(img);
                chip.appendChild(text);
                chip.appendChild(strong);
                selectedList.appendChild(chip);
            });
        }
        if (currentCard) {
            var cardChip = document.createElement('span');
            cardChip.className = 'sel-chip card-chip';
            cardChip.textContent = '贺卡：' + currentCard.name;
            selectedList.appendChild(cardChip);
        }

        var parts = [];
        selected.forEach(function (qty, id) {
            parts.push(id + ':' + qty);
        });
        itemsInput.value = parts.join(',');
        wrappingInput.value = wrap ? wrap.id : '';
        if (cardInput) {
            cardInput.value = currentCard ? currentCard.code : '';
        }

        var step1 = document.getElementById('step1');
        var step2 = document.getElementById('step2');
        var step3 = document.getElementById('step3');
        step1.classList.toggle('active', total === 0);
        step1.classList.toggle('done', total > 0);
        step2.classList.toggle('active', total > 0 && !wrap);
        step2.classList.toggle('done', !!wrap);
        step3.classList.toggle('active', total > 0 && !!wrap);
    }

    function addFlower(id, delta) {
        var flower = flowers.get(id);
        if (!flower) {
            return;
        }
        var qty = selected.get(id) || 0;
        var total = totalStems();
        if (delta > 0) {
            if (total >= MAX_STEMS) {
                showHint('一束花最多 ' + MAX_STEMS + ' 支，可以先去结账哦');
                return;
            }
            if (qty >= MAX_PER_FLOWER) {
                showHint('同一种花材最多 ' + MAX_PER_FLOWER + ' 支');
                return;
            }
            if (flower.stock > 0 && qty >= flower.stock) {
                showHint('【' + flower.name + '】库存仅剩 ' + flower.stock + ' 支');
                return;
            }
        }
        qty += delta;
        if (qty <= 0) {
            selected.delete(id);
        } else {
            selected.set(id, qty);
        }
        render();
    }

    parsePreset();

    document.querySelectorAll('.pick-item').forEach(function (el) {
        var id = el.dataset.id;
        var plus = el.querySelector('[data-act="plus"]');
        var minus = el.querySelector('[data-act="minus"]');
        if (plus) {
            plus.addEventListener('click', function (e) {
                e.stopPropagation();
                addFlower(id, 1);
            });
        }
        if (minus) {
            minus.addEventListener('click', function (e) {
                e.stopPropagation();
                addFlower(id, -1);
            });
        }
        el.addEventListener('click', function () {
            addFlower(id, 1);
        });
    });

    document.querySelectorAll('.wrap-pick').forEach(function (el) {
        el.addEventListener('click', function () {
            var wrap = wrappings.get(el.dataset.id);
            if (currentWrapping && currentWrapping.id === wrap.id) {
                currentWrapping = null;
            } else {
                currentWrapping = wrap;
            }
            render();
        });
    });

    document.querySelectorAll('.card-pick').forEach(function (el) {
        el.addEventListener('click', function () {
            var code = el.dataset.card || '';
            if (!code) {
                currentCard = null;
            } else if (currentCard && currentCard.code === code) {
                currentCard = null;
            } else {
                currentCard = cards.get(code);
            }
            render();
        });
    });

    var tabs = document.querySelectorAll('.pick-tabs button[data-tab]');
    tabs.forEach(function (tab) {
        tab.addEventListener('click', function () {
            tabs.forEach(function (t) {
                t.classList.remove('active');
            });
            tab.classList.add('active');
            document.querySelectorAll('.pick-pane').forEach(function (pane) {
                pane.classList.toggle('active', pane.dataset.pane === tab.dataset.tab);
            });
        });
    });

    var categoryChips = document.getElementById('catChips');
    if (categoryChips) {
        var seenCategories = [];
        document.querySelectorAll('#flowerList .pick-item').forEach(function (item) {
            var cat = item.dataset.category;
            if (cat && seenCategories.indexOf(cat) === -1) {
                seenCategories.push(cat);
            }
        });
        seenCategories.forEach(function (cat) {
            var chip = document.createElement('button');
            chip.type = 'button';
            chip.dataset.cat = cat;
            chip.textContent = cat;
            categoryChips.appendChild(chip);
        });
    }

    document.querySelectorAll('.cat-chips button').forEach(function (btn) {
        btn.addEventListener('click', function () {
            document.querySelectorAll('.cat-chips button').forEach(function (b) {
                b.classList.remove('active');
            });
            btn.classList.add('active');
            var cat = btn.dataset.cat;
            document.querySelectorAll('#flowerList .pick-item').forEach(function (item) {
                item.style.display = (!cat || cat === 'all' || item.dataset.category === cat) ? 'flex' : 'none';
            });
        });
    });

    var resetBtn = document.getElementById('resetBtn');
    if (resetBtn) {
        resetBtn.addEventListener('click', function () {
            if (!confirm('确定要清空当前搭配，重新选择吗？')) {
                return;
            }
            selected.clear();
            currentWrapping = null;
            currentCard = null;
            var nameInput = form.querySelector('[name="name"]');
            var remarkInput = form.querySelector('[name="remark"]');
            if (nameInput) {
                nameInput.value = '';
            }
            if (remarkInput) {
                remarkInput.value = '';
            }
            render();
            showHint('已清空，重新搭配一束吧');
        });
    }

    form.addEventListener('submit', function (e) {
        if (totalStems() === 0) {
            e.preventDefault();
            showHint('请至少挑选一支花材');
            return;
        }
        if (!currentWrapping) {
            e.preventDefault();
            showHint('请先选择一个包装袋');
            return;
        }
        itemsInput.value = Array.from(selected.entries()).map(function (entry) {
            return entry[0] + ':' + entry[1];
        }).join(',');
        if (cardInput) {
            cardInput.value = currentCard ? currentCard.code : '';
        }
    });

    render();
})();
