(function() {
  'use strict';

  // ----- 学習記録モーダル & EXP/LEVEL UP トースト -----
  (function() {
    var modal = document.getElementById('recordModal');
    var openBtn = document.getElementById('openRecordModal');
    var closeBtn = document.getElementById('closeRecordModal');
    var cancelBtn = document.getElementById('cancelRecord');
    function openModal() { if (modal) modal.classList.add('show'); }
    function closeModal() { if (modal) modal.classList.remove('show'); }
    if (openBtn) openBtn.addEventListener('click', openModal);
    if (closeBtn) closeBtn.addEventListener('click', closeModal);
    if (cancelBtn) cancelBtn.addEventListener('click', closeModal);
    if (modal) modal.addEventListener('click', function(e) { if (e.target === modal) closeModal(); });

    var data = window.__HOME_PAGE_DATA__ || {};
    var recordedExp = data.recordedExp;
    var levelUp = data.levelUp;
    var newLevel = data.newLevel;
    var expToNextLevel = data.expToNextLevel;
    if (recordedExp != null && recordedExp > 0) {
      var toast = document.getElementById('expToast');
      var text = document.getElementById('expToastText');
      var levelUpEl = document.getElementById('levelUpToast');
      var levelUpSub = document.getElementById('levelUpSub');
      if (toast && text) {
        text.textContent = recordedExp + ' 分入力 → ' + recordedExp + ' EXP GET!';
        if (levelUp && levelUpEl && levelUpSub) {
          levelUpEl.classList.remove('hidden');
          levelUpSub.textContent = '次のレベルまで ' + (expToNextLevel != null ? expToNextLevel : '') + ' EXP';
          levelUpSub.classList.remove('hidden');
        }
        toast.classList.remove('hidden');
        setTimeout(function() {
          toast.classList.add('hidden');
          if (levelUpEl) levelUpEl.classList.add('hidden');
          if (levelUpSub) levelUpSub.classList.add('hidden');
        }, 3500);
      }
    }
  })();

  // ----- ヘッダーアイコン変更ダイアログ -----
  (function() {
    var trigger = document.getElementById('header-icon-trigger');
    var dialog = document.getElementById('icon-change-dialog');
    var form = document.getElementById('header-icon-form');
    var input = document.getElementById('header-icon-input');
    var confirmBtn = dialog && dialog.querySelector('.icon-change-dialog-confirm');
    var cancelBtn = dialog && dialog.querySelector('.icon-change-dialog-cancel');
    var backdrop = dialog && dialog.querySelector('.icon-change-dialog-backdrop');

    function openDialog() {
      if (dialog) dialog.classList.remove('hidden');
    }
    function closeDialog() {
      if (dialog) dialog.classList.add('hidden');
    }

    if (trigger) {
      trigger.addEventListener('click', function(e) {
        e.preventDefault();
        openDialog();
      });
    }
    if (confirmBtn && input) {
      confirmBtn.addEventListener('click', function() {
        closeDialog();
        input.click();
      });
    }
    if (cancelBtn) cancelBtn.addEventListener('click', closeDialog);
    if (backdrop) backdrop.addEventListener('click', closeDialog);

    if (form && input) {
      input.addEventListener('change', function() {
        if (input.files && input.files.length > 0) form.submit();
      });
    }
  })();

  // ----- たき火メンバーアイコン バウンス -----
  (function() {
    var AVATAR_SIZE = 40;
    var HALF = AVATAR_SIZE / 2;
    var COLLISION_RADIUS = 21;
    var SPEED_MIN = 0.08;
    var SPEED_MAX = 0.28;

    function getSectionRects(section) {
      var sr = section.getBoundingClientRect();
      var rects = { section: { x: 0, y: 0, w: sr.width, h: sr.height } };
      var btn = document.getElementById('openRecordModal');
      if (btn) {
        var br = btn.getBoundingClientRect();
        rects.button = {
          x: br.left - sr.left,
          y: br.top - sr.top,
          w: br.width + 4,
          h: br.height + 4
        };
        rects.bottomBound = br.top - sr.top - 2;
      } else {
        rects.bottomBound = sr.height;
      }
      var tabs = document.getElementById('main-tabs');
      if (tabs) {
        var tr = tabs.getBoundingClientRect();
        if (tr.bottom > sr.top) {
          rects.tabs = {
            x: tr.left - sr.left,
            y: 0,
            w: tr.width,
            h: Math.min(tr.bottom - sr.top, sr.height) + 4
          };
        }
      }
      return rects;
    }

    function overlaps(ax, ay, aw, ah, bx, by, bw, bh) {
      return !(ax + aw <= bx || ax >= bx + bw || ay + ah <= by || ay >= by + bh);
    }

    function bounceOffForbidden(avatar, rects) {
      ['button', 'tabs'].forEach(function(key) {
        var r = rects[key];
        if (!r || !overlaps(avatar.x, avatar.y, AVATAR_SIZE, AVATAR_SIZE, r.x, r.y, r.w, r.h)) return;
        var ax = avatar.x, ay = avatar.y;
        var penLeft = (r.x + r.w) - ax;
        var penRight = (ax + AVATAR_SIZE) - r.x;
        var penTop = (r.y + r.h) - ay;
        var penBottom = (ay + AVATAR_SIZE) - r.y;
        var minPen = Math.min(penLeft, penRight, penTop, penBottom);
        if (minPen === penLeft) { avatar.x = r.x + r.w; avatar.vx = Math.abs(avatar.vx); }
        else if (minPen === penRight) { avatar.x = r.x - AVATAR_SIZE; avatar.vx = -Math.abs(avatar.vx); }
        else if (minPen === penTop) { avatar.y = r.y + r.h; avatar.vy = Math.abs(avatar.vy); }
        else { avatar.y = r.y - AVATAR_SIZE; avatar.vy = -Math.abs(avatar.vy); }
      });
    }

    function circlesOverlap(ax, ay, bx, by) {
      var dx = (bx + HALF) - (ax + HALF);
      var dy = (by + HALF) - (ay + HALF);
      return dx * dx + dy * dy < (2 * COLLISION_RADIUS) * (2 * COLLISION_RADIUS);
    }

    function bounceAvatars(avatars) {
      var maxIter = 10;
      var iter = 0;
      var anyOverlap;
      do {
        anyOverlap = false;
        for (var i = 0; i < avatars.length; i++) {
          for (var j = i + 1; j < avatars.length; j++) {
            var a = avatars[i], b = avatars[j];
            if (!circlesOverlap(a.x, a.y, b.x, b.y)) continue;
            anyOverlap = true;
            var dx = (b.x + HALF) - (a.x + HALF);
            var dy = (b.y + HALF) - (a.y + HALF);
            var dist = Math.sqrt(dx * dx + dy * dy) || 0.01;
            var nx = dx / dist, ny = dy / dist;
            var overlap = 2 * COLLISION_RADIUS - dist;
            a.x -= nx * overlap / 2;
            a.y -= ny * overlap / 2;
            b.x += nx * overlap / 2;
            b.y += ny * overlap / 2;
            var vaN = a.vx * nx + a.vy * ny;
            var vbN = b.vx * nx + b.vy * ny;
            a.vx += (vbN - vaN) * nx;
            a.vy += (vbN - vaN) * ny;
            b.vx += (vaN - vbN) * nx;
            b.vy += (vaN - vbN) * ny;
          }
        }
        iter++;
      } while (anyOverlap && iter < maxIter);
    }

    function tick(avatars, rects) {
      var s = rects.section;
      avatars.forEach(function(a) {
        a.x += a.vx;
        a.y += a.vy;
        if (a.x <= 0) { a.x = 0; a.vx = Math.abs(a.vx); }
        if (a.x >= s.w - AVATAR_SIZE) { a.x = s.w - AVATAR_SIZE; a.vx = -Math.abs(a.vx); }
        if (a.y <= 0) { a.y = 0; a.vy = Math.abs(a.vy); }
        var maxY = (rects.bottomBound !== undefined ? rects.bottomBound : s.h) - AVATAR_SIZE;
        if (a.y >= maxY) { a.y = maxY; a.vy = -Math.abs(a.vy); }
        bounceOffForbidden(a, rects);
      });
      bounceAvatars(avatars);
      avatars.forEach(function(a) {
        a.el.style.left = a.x + 'px';
        a.el.style.top = a.y + 'px';
      });
    }

    function randomInRange(lo, hi) {
      return lo + Math.random() * (hi - lo);
    }

    function startBouncing() {
      var section = document.getElementById('learning-section');
      var container = document.getElementById('campfire-members');
      if (!section || !container) return;
      var avatarsEl = container.querySelectorAll('.campfire-member-avatar');
      if (avatarsEl.length === 0) return;

      var rects = getSectionRects(section);
      var s = rects.section;
      var maxY = (rects.bottomBound !== undefined ? rects.bottomBound : s.h) - AVATAR_SIZE - 4;
      var avatars = [];

      for (var i = 0; i < avatarsEl.length; i++) {
        var el = avatarsEl[i];
        var x, y, ok;
        for (var tryCount = 0; tryCount < 50; tryCount++) {
          x = randomInRange(4, s.w - AVATAR_SIZE - 4);
          y = randomInRange(4, Math.max(4, maxY));
          ok = true;
          if (rects.button && overlaps(x, y, AVATAR_SIZE, AVATAR_SIZE, rects.button.x, rects.button.y, rects.button.w, rects.button.h)) ok = false;
          if (rects.tabs && overlaps(x, y, AVATAR_SIZE, AVATAR_SIZE, rects.tabs.x, rects.tabs.y, rects.tabs.w, rects.tabs.h)) ok = false;
          for (var j = 0; j < avatars.length; j++) {
            if (overlaps(x, y, AVATAR_SIZE, AVATAR_SIZE, avatars[j].x, avatars[j].y, AVATAR_SIZE, AVATAR_SIZE)) ok = false;
          }
          if (ok) break;
        }
        var angle = randomInRange(0, Math.PI * 2);
        var speed = randomInRange(SPEED_MIN, SPEED_MAX);
        avatars.push({
          el: el,
          x: x,
          y: y,
          vx: Math.cos(angle) * speed,
          vy: Math.sin(angle) * speed
        });
        el.style.left = x + 'px';
        el.style.top = y + 'px';
      }

      function loop() {
        if (!document.getElementById('learning-section') || !document.getElementById('campfire-members')) return;
        rects = getSectionRects(section);
        tick(avatars, rects);
        requestAnimationFrame(loop);
      }
      requestAnimationFrame(loop);
    }

    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', startBouncing);
    } else {
      startBouncing();
    }
  })();
})();
