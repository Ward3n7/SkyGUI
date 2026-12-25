(function () {
	const pages = {};
	const groups = [];
	const pending = Array.isArray(window.__SKYGUI_PENDING_GROUPS) ? window.__SKYGUI_PENDING_GROUPS : [];
	let mermaidInitialized = false;

	function registerGroup(group) {
		groups.push(group);
		for (const page of group.pages) {
			pages[page.id] = { ...page, groupId: group.id, groupTitle: group.title };
		}
	}

	pending.forEach(registerGroup);
	window.SKYGUI_DOCS = {
		registerGroup,
		attachClassArchitecture(id, architecture) {
			if (pages[id]) {
				pages[id].architecture = architecture;
			}
		},
		_pages: pages,
		_groups: groups
	};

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
		return esc(text)
			.replace(/`([^`]+)`/g, "<code>$1</code>")
			.replace(/\*\*([\s\S]+?)\*\*/g, "<strong>$1</strong>");
	}

	function linkableType(typeName) {
		if (!typeName) return "";
		const clean = typeName.replace(/<.*?>/g, "").replace(/\[\]/g, "").trim();
		if (pages[clean]) {
			return `<a href="#page/${esc(clean)}">${esc(typeName)}</a>`;
		}
		return `<span>${esc(typeName)}</span>`;
	}

	function resolveNavKey(page) {
		if (!page) return "overview";
		if (page.id === "overview") return "overview";
		if (page.id === "contributors") return "contributors";
		if (page.groupId === "architecture-overview") return "architecture";
		if (page.groupId === "getting-started") return "tutorials";
		if (page.groupId && page.groupId.startsWith("screens-")) return "screens";
		return "api";
	}

	function updateTopNav(page) {
		const activeNav = resolveNavKey(page);
		document.querySelectorAll(".topnav a[data-nav]").forEach(a => {
			a.classList.toggle("active", a.getAttribute("data-nav") === activeNav);
		});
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

	function renderMermaidBlock(code, title, caption) {
		const safeTitle = title || "Mermaid Diagram";
		return `<div class="mermaid-card" data-zoom="1" data-title="${esc(safeTitle)}">
			<div class="mermaid-toolbar">
				<span class="mermaid-title">${esc(safeTitle)}</span>
				<div class="mermaid-actions">
					<span class="mermaid-zoom-group" aria-label="Diagram zoom">
						<button class="mermaid-btn mermaid-zoom-out" type="button" title="Zoom out">-</button>
						<button class="mermaid-btn mermaid-zoom-label mermaid-zoom-reset" type="button" title="Reset zoom">100%</button>
						<button class="mermaid-btn mermaid-zoom-in" type="button" title="Zoom in">+</button>
					</span>
					<button class="mermaid-btn mermaid-expand" type="button" title="Open interactive pan & zoom viewer">Expand</button>
					<button class="mermaid-btn mermaid-toggle-src" type="button">Source</button>
					<button class="mermaid-btn mermaid-copy" type="button">Copy Mermaid</button>
				</div>
			</div>
			${caption ? `<p class="mermaid-caption">${renderInline(caption)}</p>` : ""}
			<div class="mermaid-viewport" title="Click diagram to open zoom & pan viewer">
				<div class="mermaid">${esc(code)}</div>
			</div>
			<pre class="mermaid-source hidden"><code>${esc(code)}</code></pre>
		</div>`;
	}

	function renderArchitectureSection(page, tocItems) {
		const arch = page.architecture;
		if (!arch || !arch.mermaid) {
			return "";
		}
		tocItems.push({ id: "sec-architecture", label: "Architecture", sub: false });
		let html = `<h2 id="sec-architecture" class="section-title">Architecture</h2>`;
		if (arch.overview) {
			html += `<p class="arch-lead">${renderInline(arch.overview)}</p>`;
		}
		if (arch.collaborators && arch.collaborators.length) {
			html += `<div class="collab-row"><span class="collab-label">Collaborators:</span>`;
			for (const c of arch.collaborators) {
				if (pages[c]) {
					html += `<a class="collab-pill" href="#page/${esc(c)}">${esc(c)}</a>`;
				} else {
					html += `<span class="collab-pill">${esc(c)}</span>`;
				}
			}
			html += `</div>`;
		}
		if (arch.bullets && arch.bullets.length) {
			html += `<ul class="param-list">${arch.bullets.map(b => `<li>${renderInline(b)}</li>`).join("")}</ul>`;
		}
		html += renderMermaidBlock(arch.mermaid, `${page.title} — Architecture Diagram`, arch.caption || "");
		return html;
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

		html += renderArchitectureSection(page, tocItems);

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
			if (s.mermaid) {
				const diagrams = Array.isArray(s.mermaid) ? s.mermaid : [s.mermaid];
				for (const d of diagrams) {
					if (typeof d === "string") {
						html += renderMermaidBlock(d, `${s.heading} Diagram`, "");
					} else {
						html += renderMermaidBlock(d.code, d.title || s.heading, d.caption || "");
					}
				}
			}
			if (s.code) {
				html += renderCodeBlock(s.code);
			}
		}
		return html;
	}

	async function renderMermaidDiagrams() {
		const nodes = Array.from(contentEl.querySelectorAll(".mermaid"));
		if (!nodes.length) return;

		if (typeof window.mermaid === "undefined") {
			nodes.forEach(node => showMermaidFallback(node, "Mermaid library did not load (offline or blocked CDN). Showing Mermaid source."));
			return;
		}

		if (!mermaidInitialized) {
			window.mermaid.initialize({
				startOnLoad: false,
				theme: "base",
				securityLevel: "loose",
				themeVariables: {
					primaryColor: "#fff7ed",
					primaryTextColor: "#0f172a",
					primaryBorderColor: "#ea580c",
					lineColor: "#475569",
					secondaryColor: "#eff6ff",
					secondaryBorderColor: "#2563eb",
					tertiaryColor: "#f8fafc",
					tertiaryBorderColor: "#94a3b8",
					noteBkgColor: "#fefce8",
					noteBorderColor: "#eab308",
					fontFamily: "-apple-system, BlinkMacSystemFont, Segoe UI, Roboto, Inter, sans-serif",
					fontSize: "13px"
				},
				flowchart: {
					useMaxWidth: true,
					htmlLabels: true,
					curve: "basis"
				},
				sequence: {
					useMaxWidth: true,
					mirrorActors: false
				}
			});
			mermaidInitialized = true;
		}

		for (const node of nodes) {
			try {
				await window.mermaid.run({ nodes: [node] });
			} catch (err) {
				showMermaidFallback(node, `Diagram render error: ${err?.message || err}`);
			}
		}
	}

	function showMermaidFallback(node, message) {
		const card = node.closest(".mermaid-card");
		if (!card) return;
		const viewport = card.querySelector(".mermaid-viewport");
		const src = card.querySelector(".mermaid-source");
		if (viewport) viewport.style.display = "none";
		if (src) src.classList.remove("hidden");
		if (!card.querySelector(".mermaid-fallback-note")) {
			const note = document.createElement("div");
			note.className = "mermaid-fallback-note";
			note.textContent = message;
			card.appendChild(note);
		}
	}

	// --- Interactive Mermaid Inline Zoom & Fullscreen Pan/Zoom Modal ---

	let modalEl = null;
	const modalState = {
		scale: 1,
		panX: 0,
		panY: 0,
		dragging: false,
		dragStartX: 0,
		dragStartY: 0,
		startPanX: 0,
		startPanY: 0,
		sourceCode: ""
	};

	function ensureDiagramModal() {
		if (modalEl) return modalEl;
		const el = document.createElement("div");
		el.id = "diagram-modal";
		el.className = "diagram-modal hidden";
		el.innerHTML = `<div class="diagram-modal-bar">
			<div class="diagram-modal-meta">
				<span class="diagram-modal-title"></span>
				<span class="diagram-modal-hint">Scroll to zoom · Drag to pan · Double-click to fit · Esc to close</span>
			</div>
			<div class="mermaid-actions">
				<span class="mermaid-zoom-group">
					<button class="mermaid-btn modal-zoom-out" type="button" title="Zoom out">-</button>
					<button class="mermaid-btn mermaid-zoom-label modal-zoom-reset" type="button" title="Reset 100%">100%</button>
					<button class="mermaid-btn modal-zoom-in" type="button" title="Zoom in">+</button>
				</span>
				<button class="mermaid-btn modal-fit" type="button">Fit</button>
				<button class="mermaid-btn modal-copy" type="button">Copy Mermaid</button>
				<button class="mermaid-btn modal-close" type="button">Close (Esc)</button>
			</div>
		</div>
		<div class="diagram-modal-stage">
			<div class="diagram-modal-canvas"></div>
		</div>`;
		document.body.appendChild(el);
		modalEl = el;

		const stage = el.querySelector(".diagram-modal-stage");
		el.querySelector(".modal-close").addEventListener("click", closeDiagramModal);
		el.querySelector(".modal-zoom-in").addEventListener("click", () => zoomModalAtCenter(1.25));
		el.querySelector(".modal-zoom-out").addEventListener("click", () => zoomModalAtCenter(0.8));
		el.querySelector(".modal-zoom-reset").addEventListener("click", () => setModalZoomCentered(1));
		el.querySelector(".modal-fit").addEventListener("click", fitDiagramToModal);
		el.querySelector(".modal-copy").addEventListener("click", e => {
			navigator.clipboard?.writeText(modalState.sourceCode);
			e.target.textContent = "Copied!";
			setTimeout(() => { e.target.textContent = "Copy Mermaid"; }, 1200);
		});

		stage.addEventListener("wheel", e => {
			e.preventDefault();
			const rect = stage.getBoundingClientRect();
			const factor = e.deltaY < 0 ? 1.14 : 1 / 1.14;
			zoomModalAround(e.clientX - rect.left, e.clientY - rect.top, modalState.scale * factor);
		}, { passive: false });

		stage.addEventListener("mousedown", e => {
			if (e.button !== 0) return;
			modalState.dragging = true;
			modalState.dragStartX = e.clientX;
			modalState.dragStartY = e.clientY;
			modalState.startPanX = modalState.panX;
			modalState.startPanY = modalState.panY;
			stage.classList.add("dragging");
		});

		window.addEventListener("mousemove", e => {
			if (!modalState.dragging) return;
			modalState.panX = modalState.startPanX + (e.clientX - modalState.dragStartX);
			modalState.panY = modalState.startPanY + (e.clientY - modalState.dragStartY);
			applyModalTransform();
		});

		window.addEventListener("mouseup", () => {
			if (!modalState.dragging) return;
			modalState.dragging = false;
			stage.classList.remove("dragging");
		});

		stage.addEventListener("dblclick", fitDiagramToModal);
		return el;
	}

	function applyModalTransform() {
		if (!modalEl) return;
		const canvas = modalEl.querySelector(".diagram-modal-canvas");
		const label = modalEl.querySelector(".modal-zoom-reset");
		if (canvas) {
			canvas.style.transform = `translate(${modalState.panX}px, ${modalState.panY}px) scale(${modalState.scale})`;
		}
		if (label) {
			label.textContent = `${Math.round(modalState.scale * 100)}%`;
		}
	}

	function zoomModalAround(stageX, stageY, nextScale) {
		const clamped = Math.max(0.25, Math.min(6.0, nextScale));
		const ratio = clamped / modalState.scale;
		modalState.panX = stageX - (stageX - modalState.panX) * ratio;
		modalState.panY = stageY - (stageY - modalState.panY) * ratio;
		modalState.scale = clamped;
		applyModalTransform();
	}

	function zoomModalAtCenter(factor) {
		if (!modalEl) return;
		const stage = modalEl.querySelector(".diagram-modal-stage");
		zoomModalAround(stage.clientWidth / 2, stage.clientHeight / 2, modalState.scale * factor);
	}

	function setModalZoomCentered(targetScale) {
		if (!modalEl) return;
		const stage = modalEl.querySelector(".diagram-modal-stage");
		const canvas = modalEl.querySelector(".diagram-modal-canvas");
		modalState.scale = Math.max(0.25, Math.min(6.0, targetScale));
		modalState.panX = (stage.clientWidth - canvas.offsetWidth * modalState.scale) / 2;
		modalState.panY = (stage.clientHeight - canvas.offsetHeight * modalState.scale) / 2;
		applyModalTransform();
	}

	function fitDiagramToModal() {
		if (!modalEl) return;
		const stage = modalEl.querySelector(".diagram-modal-stage");
		const canvas = modalEl.querySelector(".diagram-modal-canvas");
		const w = Math.max(1, canvas.offsetWidth);
		const h = Math.max(1, canvas.offsetHeight);
		const pad = 40;
		const fitScale = Math.min((stage.clientWidth - pad) / w, (stage.clientHeight - pad) / h, 2.5);
		setModalZoomCentered(Math.max(0.25, fitScale));
	}

	function openDiagramModal(card) {
		const svg = card?.querySelector(".mermaid svg");
		if (!svg) return;
		const modal = ensureDiagramModal();
		const titleEl = modal.querySelector(".diagram-modal-title");
		const canvas = modal.querySelector(".diagram-modal-canvas");

		titleEl.textContent = card.getAttribute("data-title") || "Architecture Diagram";
		modalState.sourceCode = card.querySelector(".mermaid-source code")?.innerText || "";

		const clone = svg.cloneNode(true);
		const vb = svg.viewBox?.baseVal;
		const natW = (vb && vb.width > 0) ? vb.width : svg.getBoundingClientRect().width;
		const natH = (vb && vb.height > 0) ? vb.height : svg.getBoundingClientRect().height;
		clone.removeAttribute("style");
		if (natW > 0) clone.setAttribute("width", String(Math.round(natW)));
		if (natH > 0) clone.setAttribute("height", String(Math.round(natH)));

		canvas.innerHTML = "";
		canvas.appendChild(clone);
		modal.classList.remove("hidden");
		requestAnimationFrame(fitDiagramToModal);
	}

	function closeDiagramModal() {
		if (!modalEl) return;
		modalEl.classList.add("hidden");
		modalState.dragging = false;
	}

	function setInlineZoom(card, nextZoom) {
		const clamped = Math.max(0.5, Math.min(3.0, Math.round(nextZoom * 100) / 100));
		const viewport = card?.querySelector(".mermaid-viewport");
		const svg = card?.querySelector(".mermaid svg");
		const label = card?.querySelector(".mermaid-zoom-label");
		if (!card || !viewport || !svg) return;

		if (!svg.dataset.naturalWidth) {
			const vb = svg.viewBox?.baseVal;
			const baseW = (vb && vb.width > 0) ? vb.width : svg.getBoundingClientRect().width;
			svg.dataset.naturalWidth = String(Math.max(100, Math.round(baseW)));
		}

		card.setAttribute("data-zoom", String(clamped));
		if (label) label.textContent = `${Math.round(clamped * 100)}%`;

		if (clamped === 1) {
			viewport.classList.remove("zoomed");
			svg.style.width = "";
		} else {
			viewport.classList.add("zoomed");
			svg.style.width = `${Math.round(Number(svg.dataset.naturalWidth) * clamped)}px`;
		}
	}

	function attachDiagramControls() {
		contentEl.querySelectorAll(".mermaid-copy").forEach(btn => {
			btn.addEventListener("click", () => {
				const card = btn.closest(".mermaid-card");
				const code = card?.querySelector(".mermaid-source code")?.innerText || "";
				navigator.clipboard?.writeText(code);
				btn.textContent = "Copied!";
				setTimeout(() => { btn.textContent = "Copy Mermaid"; }, 1200);
			});
		});

		contentEl.querySelectorAll(".mermaid-toggle-src").forEach(btn => {
			btn.addEventListener("click", () => {
				const card = btn.closest(".mermaid-card");
				const src = card?.querySelector(".mermaid-source");
				if (!src) return;
				const shown = !src.classList.toggle("hidden");
				btn.textContent = shown ? "Hide Source" : "Source";
			});
		});

		contentEl.querySelectorAll(".mermaid-zoom-in").forEach(btn => {
			btn.addEventListener("click", () => {
				const card = btn.closest(".mermaid-card");
				const cur = Number(card?.getAttribute("data-zoom") || "1");
				setInlineZoom(card, cur + 0.25);
			});
		});

		contentEl.querySelectorAll(".mermaid-zoom-out").forEach(btn => {
			btn.addEventListener("click", () => {
				const card = btn.closest(".mermaid-card");
				const cur = Number(card?.getAttribute("data-zoom") || "1");
				setInlineZoom(card, cur - 0.25);
			});
		});

		contentEl.querySelectorAll(".mermaid-zoom-reset").forEach(btn => {
			btn.addEventListener("click", () => {
				setInlineZoom(btn.closest(".mermaid-card"), 1);
			});
		});

		contentEl.querySelectorAll(".mermaid-expand").forEach(btn => {
			btn.addEventListener("click", () => openDiagramModal(btn.closest(".mermaid-card")));
		});

		contentEl.querySelectorAll(".mermaid-viewport").forEach(vp => {
			vp.addEventListener("click", () => openDiagramModal(vp.closest(".mermaid-card")));
		});
	}

	function renderPage(pageId, anchorId) {
		const page = pages[pageId] || pages["overview"];
		if (!page) return;

		if (collapsedGroups.has(page.groupId)) {
			collapsedGroups.delete(page.groupId);
		}
		buildSidebar(page.id);
		updateTopNav(page);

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

		attachDiagramControls();

		tocEl.innerHTML = `<div class="toc-title">On this page</div>
			<div class="toc-list">
				${tocItems.map((it, idx) => `<a class="toc-link ${it.sub ? "sub" : ""} ${idx === 0 ? "active" : ""}" href="#page/${esc(page.id)}/${esc(it.id)}" data-target="${esc(it.id)}">${esc(it.label)}</a>`).join("")}
			</div>`;

		renderMermaidDiagrams();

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
			if (p.title.toLowerCase().includes(query)
					|| (p.summary && p.summary.toLowerCase().includes(query))
					|| (p.architecture && p.architecture.overview && p.architecture.overview.toLowerCase().includes(query))) {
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
			if (modalEl && !modalEl.classList.contains("hidden")) {
				closeDiagramModal();
				return;
			}
			searchResults.classList.add("hidden");
			searchInput.blur();
		}
	});
	menuBtn.addEventListener("click", () => sidebarEl.classList.toggle("open"));
	window.addEventListener("hashchange", navigate);
	window.addEventListener("DOMContentLoaded", navigate);
})();
