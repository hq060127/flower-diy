/* 成品花束实时预览：整枝花（花头 + 花茎 + 叶片）插入包装，可选贺卡 */
(function () {
    'use strict';

    var HEAD = 66;
    var CENTER = 190;
    var STEM_BOTTOM = 330;
    var ROW_TOPS = [54, 116, 178];
    var ROW_SPACING = [54, 46, 38];
    var ROW_SCALE = [0.92, 0.97, 1];
    var MAX_DISPLAY = 21;

    /* 从前排（最多 9 支）往后排分配，前排优先 */
    function buildRows(total) {
        var caps = [9, 7, 5];
        var rest = total;
        var counts = [];
        for (var i = 0; i < caps.length; i++) {
            var take = Math.min(caps[i], rest);
            counts.push(take);
            rest -= take;
        }
        counts.reverse(); // 变成 上、中、下（前排最后）
        return counts;
    }

    function ensureCard(art) {
        var card = art.querySelector('.gift-card');
        if (!card) {
            card = document.createElement('div');
            card.innerHTML = '<span class="gc-top"></span>'
                + '<span class="gc-text">花 语</span>'
                + '<span class="gc-heart">♥</span>'
                + '<span class="gc-line"></span>'
                + '<span class="gc-line short"></span>';
            art.appendChild(card);
        }
        return card;
    }

    function render(stage, stems, wrap, cardCode) {
        var art = stage.querySelector('.bouquet-art');
        if (!art) {
            return;
        }
        var heads = art.querySelector('.heads');
        var empty = art.querySelector('.stage-empty');
        var ribbon = art.querySelector('.ribbon');
        var card = ensureCard(art);

        stage.style.setProperty('--wrap', (wrap && wrap.wrapColor) || '#EADBC8');
        stage.style.setProperty('--accent', (wrap && wrap.accentColor) || '#D8C3A5');
        stage.style.setProperty('--ribbon', (wrap && wrap.ribbonColor) || '#B08968');

        card.className = cardCode ? 'gift-card card-' + cardCode : 'gift-card hide';

        if (!stems || stems.length === 0) {
            heads.innerHTML = '';
            if (empty) {
                empty.style.display = 'grid';
            }
            if (ribbon) {
                ribbon.classList.add('hide');
            }
            return;
        }
        if (empty) {
            empty.style.display = 'none';
        }
        if (ribbon) {
            ribbon.classList.toggle('hide', !wrap);
        }

        var shown = stems.slice(0, MAX_DISPLAY);
        var counts = buildRows(shown.length);
        var index = 0;

        counts.forEach(function (count, row) {
            if (count <= 0) {
                return;
            }
            var spacing = ROW_SPACING[row];
            var scale = ROW_SCALE[row];
            var y = ROW_TOPS[row];
            for (var i = 0; i < count; i++) {
                var offset = i - (count - 1) / 2;
                var x = CENTER + offset * spacing - HEAD / 2;
                var curve = Math.abs(offset) * 3;
                var tilt = offset * 0.6;
                var stem = shown[index];
                var node = heads.children[index];
                if (!node) {
                    node = document.createElement('div');
                    node.className = 'stem-node';
                    node.innerHTML = '<i class="stalk"></i><i class="head"></i>';
                    heads.appendChild(node);
                }
                var stalk = node.querySelector('.stalk');
                var head = node.querySelector('.head');
                var bg = 'url("' + stem.img + '")';
                if (head.style.backgroundImage !== bg) {
                    head.style.backgroundImage = bg;
                }
                node.dataset.flower = String(stem.id);
                node.style.left = x + 'px';
                node.style.top = (y + curve) + 'px';
                node.style.zIndex = String(row * 20 + i + 2);
                node.style.transform = 'rotate(' + tilt + 'deg)';
                head.style.width = HEAD + 'px';
                head.style.height = HEAD + 'px';
                head.style.transform = 'scale(' + scale + ')';
                /* 所有花茎在包装内部收拢到同一个捆扎点，像真的一束花 */
                var centerX = x + HEAD / 2;
                var centerY = y + curve + HEAD / 2;
                var dx = CENTER - centerX;
                var dy = STEM_BOTTOM - centerY;
                var length = Math.max(Math.sqrt(dx * dx + dy * dy), 60);
                var angle = -Math.atan2(dx, dy) * 180 / Math.PI;
                stalk.style.height = length + 'px';
                stalk.style.transform = 'rotate(' + angle + 'deg)';
                index++;
            }
        });

        while (heads.children.length > index) {
            heads.removeChild(heads.lastElementChild);
        }
    }

    window.BouquetPreview = { render: render };
})();
