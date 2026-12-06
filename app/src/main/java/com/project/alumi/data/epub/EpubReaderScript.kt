package com.project.alumi.data.epub

/**
 * The only script allowed on a book page (the page's CSP admits it by nonce; the book's own
 * scripts and inline handlers stay blocked). It reports taps, maps selections to text offsets,
 * draws highlights and finds places in the chapter. Kept small: no libraries, no timers.
 *
 * Offsets count the characters of document.body's text, so a highlight survives a change of
 * font, size, margins or reading mode.
 */
internal object EpubReaderScript {
    const val BRIDGE = "AlumiBridge"

    val source: String = """
(function () {
  'use strict';
  var bridge = window.$BRIDGE;

  function textNodes() {
    var walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, null);
    var nodes = [], node;
    while ((node = walker.nextNode())) nodes.push(node);
    return nodes;
  }

  function offsetOf(container, offset) {
    var range = document.createRange();
    range.setStart(document.body, 0);
    range.setEnd(container, offset);
    return range.toString().length;
  }

  function unwrapAll() {
    var marks = document.querySelectorAll('mark.alumi-hl');
    for (var i = 0; i < marks.length; i++) {
      var mark = marks[i], parent = mark.parentNode;
      while (mark.firstChild) parent.insertBefore(mark.firstChild, mark);
      parent.removeChild(mark);
      parent.normalize();
    }
  }

  function wrap(h) {
    var nodes = textNodes(), pos = 0, parts = [];
    for (var i = 0; i < nodes.length && pos < h.end; i++) {
      var len = nodes[i].nodeValue.length;
      var s = Math.max(h.start, pos), e = Math.min(h.end, pos + len);
      if (s < e && nodes[i].nodeValue.slice(s - pos, e - pos).trim()) parts.push([nodes[i], s - pos, e - pos]);
      pos += len;
    }
    parts.forEach(function (p) {
      var middle = p[0].splitText(p[1]);
      middle.splitText(p[2] - p[1]);
      var mark = document.createElement('mark');
      mark.className = 'alumi-hl alumi-' + h.color;
      mark.setAttribute('data-alumi-id', h.id);
      middle.parentNode.insertBefore(mark, middle);
      mark.appendChild(middle);
    });
  }

  function isPaged() {
    var meta = document.querySelector('meta[name="alumi-mode"]');
    return !!meta && meta.getAttribute('content') === 'paged';
  }

  function reveal(element) {
    if (!element) return false;
    var rect = element.getBoundingClientRect();
    if (isPaged()) {
      var width = window.innerWidth;
      var page = Math.floor((window.scrollX + rect.left + 1) / width);
      window.scrollTo(page * width, 0);
    } else {
      window.scrollTo(0, Math.max(0, window.scrollY + rect.top - window.innerHeight * 0.25));
    }
    return true;
  }

  window.alumi = {
    setHighlights: function (list) {
      unwrapAll();
      list.slice().sort(function (a, b) { return a.start - b.start; }).forEach(wrap);
    },
    captureSelection: function () {
      var selection = window.getSelection();
      if (!selection || selection.isCollapsed || !selection.rangeCount) return null;
      var range = selection.getRangeAt(0);
      var result = {
        start: offsetOf(range.startContainer, range.startOffset),
        end: offsetOf(range.endContainer, range.endOffset),
        text: range.toString()
      };
      selection.removeAllRanges();
      return result.end > result.start ? result : null;
    },
    goToHighlight: function (id) {
      return reveal(document.querySelector('mark[data-alumi-id="' + id + '"]'));
    },
    goToFragment: function (id) {
      return reveal(document.getElementById(id) || document.getElementsByName(id)[0]);
    },
    visibleExcerpt: function () {
      var x = window.innerWidth * 0.15, y = window.innerHeight * 0.12;
      var caret = document.caretRangeFromPoint && document.caretRangeFromPoint(x, y);
      var all = document.body.textContent || '';
      var start = caret ? offsetOf(caret.startContainer, caret.startOffset) : 0;
      while (start > 0 && !/\s/.test(all.charAt(start - 1))) start--;
      return all.substr(start, 220).replace(/\s+/g, ' ').trim().slice(0, 160);
    }
  };

  document.addEventListener('click', function (event) {
    var target = event.target;
    var mark = target.closest && target.closest('mark.alumi-hl');
    if (mark) {
      event.preventDefault();
      bridge.onHighlightTap(mark.getAttribute('data-alumi-id'));
      return;
    }
    var link = target.closest && target.closest('a[href]');
    if (link) {
      event.preventDefault();
      bridge.onLink(link.href);
      return;
    }
    var selection = window.getSelection();
    if (selection && !selection.isCollapsed) return;
    bridge.onTap(event.clientX / window.innerWidth);
  }, true);
})();
"""
}
