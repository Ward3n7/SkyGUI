(function () {
	const pages = {};
	const groups = [];
	const pending = Array.isArray(window.__SKYGUI_PENDING_GROUPS) ? window.__SKYGUI_PENDING_GROUPS : [];

	function registerGroup(group) {
		groups.push(group);
		for (const page of group.pages) {
			pages[page.id] = { ...page, groupId: group.id, groupTitle: group.title };
		}
	}

	pending.forEach(registerGroup);
	window.SKYGUI_DOCS = { registerGroup, _pages: pages, _groups: groups };

	const sidebarEl = document.getElementById("left-sidebar");
	const contentEl = document.getElementById("doc-content");
	const tocEl = document.getElementById("right-toc");
	const searchInput = document.getElementById("doc-search");
	const searchResults = document.getElementById("search-results");
	const menuBtn = document.getElementById("mobile-menu-btn");

	const collapsedGroups = new Set();

	function esc(str) {
		return String(str ?? "")
			.replace(/&/g, "&amp;")
			.replace(/</g, "&lt;")
			.replace(/>/g, "&gt;")
			.replace(/"/g, "&quot;");
	}

	function renderInline(text) {
		return esc(text).replace(/`([^`]+)`/g, "<code>$1</code>");
	}

	function linkableType(typeName) {
		if (!typeName) return "";
		const clean = typeName.replace(/<.*?>/g, "").replace(/\[\]/g, "").trim();
		if (pages[clean]) {
			return `<a href="#page/${esc(clean)}">${esc(typeName)}</a>`;
		}
		return `<span>${esc(typeName)}</span>`;
	}

	function buildSidebar(activeId) {
		let html = "";
		for (const group of groups) {
			const isCollapsed = collapsedGroups.has(group.id);
			html += `<div class="nav-group">
				<button class="nav-group-btn" data-group="${esc(group.id)}">
					<span>${esc(group.title)}</span>
					<span>${isCollapsed ? "▸" : "▾"}</span>
				</button>
				<div class="nav-items ${isCollapsed ? "collapsed" : ""}">`;
			for (const p of group.pages) {
				const cls = p.id === activeId ? "nav-link active" : "nav-link";
				html += `<a class="${cls}" href="#page/${esc(p.id)}" title="${esc(p.title)}">${esc(p.navLabel || p.title)}</a>`;
			}
			html += `</div></div>`;
		}
		sidebarEl.innerHTML = html;

		sidebarEl.querySelectorAll(".nav-group-btn").forEach(btn => {
			btn.addEventListener("click", () => {
				const gid = btn.getAttribute("data-group");
				if (collapsedGroups.has(gid)) collapsedGroups.delete(gid);
				else collapsedGroups.add(gid);
				buildSidebar(activeId);
			});
		});

		sidebarEl.querySelectorAll(".nav-link").forEach(link => {
			link.addEventListener("click", () => sidebarEl.classList.remove("open"));
		});
	}

	function renderCodeBlock(code) {
		return `<div class="code-wrap">
			<button class="copy-btn" type="button">Copy</button>
			<pre><code>${esc(code)}</code></pre>
		</div>`;
	}

	function renderApiPage(page, tocItems) {
		let html = "";
		if (page.signature) {
			const srcBadge = page.source
				? `<span class="source-badge" title="Source path in repository">[source: ${esc(page.source)}]</span>`
				: "";
			html += `<div class="sig-box">
				<div>${esc(page.signature)}</div>
				${srcBadge}
			</div>`;
		}

		if (page.inherits) {
			html += `<div class="inherit-line">Hierarchy: ${page.inherits.map(linkableType).join(" → ")}</div>`;
		}

		html += `<p class="summary-lead">${renderInline(page.summary)}</p>`;

		if (page.notes && page.notes.length) {
			for (const note of page.notes) {
				html += `<div class="callout ${note.warn ? "warn" : ""}">${renderInline(note.text)}</div>`;
			}
		}

		if (page.configOption || page.matchRule || page.layoutSummary) {
			html += `<table class="data-table"><tbody>`;
			if (page.matchRule) html += `<tr><th>Title / Menu Matcher</th><td><code>${esc(page.matchRule)}</code></td></tr>`;
			if (page.configOption) html += `<tr><th>Config Toggle</th><td><code>${esc(page.configOption)}</code></td></tr>`;
			if (page.layoutSummary) html += `<tr><th>Layout / Base</th><td>${renderInline(page.layoutSummary)}</td></tr>`;
			html += `</tbody></table>`;
		}

		if (page.parameters && page.parameters.length) {
			tocItems.push({ id: "sec-parameters", label: "Parameters / Constructors", sub: false });
			html += `<h2 id="sec-parameters" class="section-title">Parameters & Constructors</h2>`;
			html += `<ul class="param-list">`;
			for (const p of page.parameters) {
				html += `<li><code>${esc(p.name)}</code> <span class="type-pill">${linkableType(p.type)}</span> — ${renderInline(p.desc)}</li>`;
			}
			html += `</ul>`;
		}

		if (page.fields && page.fields.length) {
			tocItems.push({ id: "sec-fields", label: "Constants & Fields", sub: false });
			html += `<h2 id="sec-fields" class="section-title">Constants, Slots & Fields</h2>`;
			html += `<table class="data-table"><thead><tr><th>Name</th><th>Type / Value</th><th>Description</th></tr></thead><tbody>`;
			for (const f of page.fields) {
				html += `<tr><td><code>${esc(f.name)}</code></td><td><code>${esc(f.type)}</code></td><td>${renderInline(f.desc)}</td></tr>`;
			}
			html += `</tbody></table>`;
		}

		if (page.examples && page.examples.length) {
			tocItems.push({ id: "sec-examples", label: "Examples", sub: false });
			html += `<h2 id="sec-examples" class="section-title">Examples</h2>`;
			for (const ex of page.examples) {
				if (ex.caption) html += `<p>${renderInline(ex.caption)}</p>`;
				html += renderCodeBlock(ex.code);
			}
		}

		if (page.methods && page.methods.length) {
			tocItems.push({ id: "sec-methods", label: "Methods", sub: false });
			html += `<h2 id="sec-methods" class="section-title">Methods</h2>`;
			for (let i = 0; i < page.methods.length; i++) {
				const m = page.methods[i];
				const mid = `m-${m.name.replace(/[^a-zA-Z0-9_-]/g, "")}-${i}`;
				tocItems.push({ id: mid, label: `${m.name}()`, sub: true });
				html += `<div id="${mid}" class="method-block">
					<div class="method-sig">
						<span>${esc(m.sig)}</span>
						${m.mods ? `<span class="method-mods">${esc(m.mods)}</span>` : ""}
					</div>
					<div class="method-body">
						<p>${renderInline(m.desc)}</p>`;
				if (m.params && m.params.length) {
					html += `<div class="meta-heading">Parameters:</div><ul class="param-list">`;
					for (const p of m.params) {
						html += `<li><code>${esc(p.name)}</code> <span class="type-pill">${linkableType(p.type)}</span> — ${renderInline(p.desc)}</li>`;
					}
					html += `</ul>`;
				}
				if (m.returns) {
					html += `<div class="return-type">Return type: ${linkableType(m.returns)}</div>`;
				}
				html += `</div></div>`;
			}
		}

		return html;
	}

	function renderGuidePage(page, tocItems) {
		let html = `<p class="summary-lead">${renderInline(page.summary)}</p>`;
		for (let i = 0; i < page.sections.length; i++) {
			const s = page.sections[i];
			const sid = `sec-${i}`;
			tocItems.push({ id: sid, label: s.heading, sub: false });
			html += `<h2 id="${sid}" class="section-title">${esc(s.heading)}</h2>`;
			if (s.paragraphs) {
				for (const p of s.paragraphs) {
					html += `<p>${renderInline(p)}</p>`;
				}
			}
			if (s.callout) {
				html += `<div class="callout ${s.callout.warn ? "warn" : ""}">${renderInline(s.callout.text)}</div>`;
			}
			if (s.bullets) {
				html += `<ul class="param-list">${s.bullets.map(b => `<li>${renderInline(b)}</li>`).join("")}</ul>`;
			}
			if (s.table) {
				html += `<table class="data-table"><thead><tr>${s.table.headers.map(h => `<th>${esc(h)}</th>`).join("")}</tr></thead><tbody>`;
				for (const row of s.table.rows) {
					html += `<tr>${row.map(cell => `<td>${renderInline(cell)}</td>`).join("")}</tr>`;
				}
				html += `</tbody></table>`;
			}
			if (s.cards) {
				html += `<div class="card-grid">`;
				for (const c of s.cards) {
					html += `<a class="doc-card" href="#page/${esc(c.target)}">
						<div class="doc-card-title">${esc(c.title)}</div>
						<div class="doc-card-desc">${esc(c.desc)}</div>
					</a>`;
				}
				html += `</div>`;
			}
			if (s.code) {
				html += renderCodeBlock(s.code);
			}
		}
		return html;
	}

	function renderPage(pageId, anchorId) {
		const page = pages[pageId] || pages["overview"];
		if (!page) return;

		if (collapsedGroups.has(page.groupId)) {
			collapsedGroups.delete(page.groupId);
		}
		buildSidebar(page.id);

		const tocItems = [{ id: "top-title", label: page.title, sub: false }];
		let body = `<div class="breadcrumbs">
			<a href="#page/overview">SkyGUI Docs</a>
			<span>›</span>
			<span>${esc(page.groupTitle)}</span>
			<span>›</span>
			<span class="breadcrumb-pill">${esc(page.title)}</span>
		</div>
		<h1 id="top-title" class="page-title">${esc(page.title)}</h1>`;

		if (page.kind === "guide") {
			body += renderGuidePage(page, tocItems);
		} else {
			body += renderApiPage(page, tocItems);
		}

		contentEl.innerHTML = body;

		contentEl.querySelectorAll(".copy-btn").forEach(btn => {
			btn.addEventListener("click", () => {
				const code = btn.nextElementSibling.innerText;
				navigator.clipboard?.writeText(code);
				btn.textContent = "Copied!";
				setTimeout(() => { btn.textContent = "Copy"; }, 1200);
			});
		});

		tocEl.innerHTML = `<div class="toc-title">On this page</div>
			<div class="toc-list">
				${tocItems.map((it, idx) => `<a class="toc-link ${it.sub ? "sub" : ""} ${idx === 0 ? "active" : ""}" href="#page/${esc(page.id)}/${esc(it.id)}" data-target="${esc(it.id)}">${esc(it.label)}</a>`).join("")}
			</div>`;

		if (anchorId) {
			const el = document.getElementById(anchorId);
			if (el) el.scrollIntoView({ behavior: "smooth", block: "start" });
		} else {
			window.scrollTo({ top: 0 });
		}
	}

	function parseHash() {
		const raw = window.location.hash || "#page/overview";
		const match = raw.match(/^#page\/([^/]+)(?:\/(.+))?$/);
		if (!match) return { pageId: "overview", anchorId: null };
		return { pageId: decodeURIComponent(match[1]), anchorId: match[2] ? decodeURIComponent(match[2]) : null };
	}

	function navigate() {
		const { pageId, anchorId } = parseHash();
		renderPage(pageId, anchorId);
	}

	function runSearch(q) {
		const query = q.trim().toLowerCase();
		if (!query) {
			searchResults.classList.add("hidden");
			searchResults.innerHTML = "";
			return;
		}
		const hits = [];
		for (const id of Object.keys(pages)) {
			const p = pages[id];
			if (p.title.toLowerCase().includes(query) || (p.summary && p.summary.toLowerCase().includes(query))) {
				hits.push({ pageId: id, anchor: null, title: p.title, sub: p.groupTitle });
			}
			if (p.methods) {
				for (let i = 0; i < p.methods.length; i++) {
					const m = p.methods[i];
					if (m.name.toLowerCase().includes(query) || m.sig.toLowerCase().includes(query)) {
						hits.push({
							pageId: id,
							anchor: `m-${m.name.replace(/[^a-zA-Z0-9_-]/g, "")}-${i}`,
							title: `${p.title}.${m.name}()`,
							sub: m.desc.slice(0, 75)
						});
					}
				}
			}
		}

		if (!hits.length) {
			searchResults.innerHTML = `<div class="search-hit"><div class="search-hit-sub">No matching classes or methods</div></div>`;
		} else {
			searchResults.innerHTML = hits.slice(0, 18).map(h => {
				const href = h.anchor ? `#page/${esc(h.pageId)}/${esc(h.anchor)}` : `#page/${esc(h.pageId)}`;
				return `<a class="search-hit" href="${href}">
					<div class="search-hit-title">${esc(h.title)}</div>
					<div class="search-hit-sub">${esc(h.sub)}</div>
				</a>`;
			}).join("");
		}
		searchResults.classList.remove("hidden");
	}

	searchInput.addEventListener("input", e => runSearch(e.target.value));
	searchResults.addEventListener("click", () => {
		searchResults.classList.add("hidden");
	});
	document.addEventListener("click", e => {
		if (!e.target.closest(".search-wrap")) searchResults.classList.add("hidden");
	});
	document.addEventListener("keydown", e => {
		if (e.key === "/" && document.activeElement !== searchInput) {
			e.preventDefault();
			searchInput.focus();
		} else if (e.key === "Escape") {
			searchResults.classList.add("hidden");
			searchInput.blur();
		}
	});
	menuBtn.addEventListener("click", () => sidebarEl.classList.toggle("open"));
	window.addEventListener("hashchange", navigate);
	window.addEventListener("DOMContentLoaded", navigate);
})();
