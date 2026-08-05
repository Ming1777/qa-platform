const state = {
    user: null,
    currentTab: "recommended",
    keyword: "",
    articleMap: new Map(),
    expandedArticles: new Set()
};

const $ = (selector) => document.querySelector(selector);

function formDataToObject(form) {
    return Object.fromEntries(new FormData(form).entries());
}

async function request(url, options = {}) {
    const response = await fetch(url, options);
    const text = await response.text();
    if (!response.ok) {
        throw new Error(text || `request failed: ${response.status}`);
    }
    try {
        return JSON.parse(text);
    } catch {
        return text;
    }
}

function showMessage(text) {
    const message = $("#message");
    message.textContent = text;
    message.hidden = false;
    clearTimeout(showMessage.timer);
    showMessage.timer = setTimeout(() => {
        message.hidden = true;
    }, 2600);
}

function showRegisterPanel() {
    $("#loginPanel").classList.add("hidden");
    $("#registerPanel").classList.remove("hidden");
}

function showLoginPanel() {
    $("#registerPanel").classList.add("hidden");
    $("#loginPanel").classList.remove("hidden");
}

function displayName(user) {
    return user?.nickname || user?.username || "未登录";
}

function avatarHtml(avatar, name, className) {
    const safeName = escapeHtml(name || "用户");
    if (avatar) {
        return `<span class="${className}"><img src="${escapeHtml(avatar)}" alt="${safeName}"></span>`;
    }
    return `<span class="${className}">${safeName.slice(0, 1)}</span>`;
}

function updateProfileView() {
    $("#loginState").textContent = state.user ? `${displayName(state.user)} 已登录` : "未登录";
    $("#profileName").textContent = state.user ? displayName(state.user) : "未登录";
    $("#profileAvatar").innerHTML = state.user?.avatar
        ? `<img src="${escapeHtml(state.user.avatar)}" alt="${escapeHtml(displayName(state.user))}">`
        : escapeHtml(displayName(state.user)).slice(0, 1);
}

function enterMainPage(user) {
    state.user = user;
    updateProfileView();
    $("#authScreen").classList.add("hidden");
    $("#mainScreen").classList.remove("hidden");
}

function logout() {
    state.user = null;
    state.currentTab = "recommended";
    state.keyword = "";
    updateProfileView();
    $("#mainScreen").classList.add("hidden");
    $("#authScreen").classList.remove("hidden");
    showLoginPanel();
}

function requireLogin() {
    if (!state.user || !state.user.id) {
        alert("请先登录");
        return false;
    }
    return true;
}

function isAdminUser(user) {
    return user?.username === "admin";
}

function canDeleteArticle(article) {
    return state.user
        && (isAdminUser(state.user) || Number(article.userId) === Number(state.user.id));
}

function canDeleteComment(comment, article) {
    return state.user
        && (isAdminUser(state.user)
            || Number(comment.userId) === Number(state.user.id)
            || Number(article?.userId) === Number(state.user.id));
}

function articleAuthorName(article) {
    return article.nickname || article.username || `用户 ${article.userId}`;
}

function commentAuthorName(comment) {
    return comment.nickname || comment.username || `用户 ${comment.userId}`;
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;")
        .replaceAll("'", "&#039;");
}

function inlineImagePattern() {
    return /!\[([^\]]*)\]\(([^)]+)\)/g;
}

function articlePlainText(content) {
    return String(content || "")
        .replace(inlineImagePattern(), "")
        .replace(/\s+/g, " ")
        .trim();
}

function renderTextBlocks(text) {
    return String(text || "")
        .split(/\n{2,}/)
        .map((block) => block.trim())
        .filter(Boolean)
        .map((block) => `<p>${escapeHtml(block).replaceAll("\n", "<br>")}</p>`)
        .join("");
}

function renderRichArticleContent(content) {
    const pattern = inlineImagePattern();
    let html = "";
    let lastIndex = 0;
    let match = pattern.exec(content);

    while (match) {
        html += renderTextBlocks(content.slice(lastIndex, match.index));
        html += `
            <figure class="article-inline-image">
                <img src="${escapeHtml(match[2])}" alt="${escapeHtml(match[1] || "正文图片")}">
            </figure>
        `;
        lastIndex = pattern.lastIndex;
        match = pattern.exec(content);
    }

    html += renderTextBlocks(content.slice(lastIndex));
    return html;
}

function tagsHtml(tags) {
    if (!tags) {
        return "";
    }
    return tags.split(",")
        .map((tag) => tag.trim())
        .filter(Boolean)
        .map((tag) => `<span class="tag">${escapeHtml(tag)}</span>`)
        .join("");
}

function formatTime(value) {
    return value ? String(value).replace("T", " ").slice(0, 16) : "";
}

function renderEmpty(container, text) {
    container.innerHTML = `<div class="empty">${text}</div>`;
}

function showArticleEditor() {
    switchTab("write");
    $("#articleEditor").scrollIntoView({behavior: "smooth", block: "start"});
}

function isRecommended(article) {
    return Number(article.agreeCount || 0) >= 100 || Number(article.manualRecommend || 0) === 1;
}

function articleContentHtml(article) {
    const summary = article.summary?.trim() || "";
    const content = article.content || "";
    const plainText = articlePlainText(content);
    const limit = 30;
    const articleId = Number(article.id);
    const expanded = state.expandedArticles.has(articleId);
    const needCollapse = plainText.length > limit;
    const displayContent = needCollapse && !expanded
        ? `<p>${escapeHtml(plainText.slice(0, limit))}...</p>`
        : renderRichArticleContent(content);
    const summaryHtml = summary ? `<p class="article-summary">${escapeHtml(summary)}</p>` : "";
    const contentHtml = content ? `
        <div class="article-content">
            ${displayContent}
            ${needCollapse ? `<button class="text-link-btn" type="button" data-action="article-toggle-full" data-id="${article.id}">${expanded ? "收起全文" : "查看全文"}</button>` : ""}
        </div>
    ` : "";

    return summaryHtml + contentHtml;
}

function articleCard(article) {
    const cover = article.cover ? `
        <figure class="article-cover">
            <img src="${escapeHtml(article.cover)}" alt="${escapeHtml(article.title)}">
        </figure>
    ` : "";
    const recommendBadge = isRecommended(article) ? `<span class="recommend-badge">推荐</span>` : "";
    const adminButton = isAdminUser(state.user)
        ? `<button type="button" data-action="article-recommend" data-id="${article.id}">${Number(article.manualRecommend || 0) === 1 ? "取消推荐" : "设为推荐"}</button>`
        : "";
    const deleteButton = canDeleteArticle(article)
        ? `<button class="danger-btn" type="button" data-action="article-delete" data-id="${article.id}">删除</button>`
        : "";

    return `
        <article class="article-card">
            <div class="article-body">
                <div class="article-main">
                    <div class="author-row">
                        ${avatarHtml(article.avatar, articleAuthorName(article), "avatar")}
                        <span>${escapeHtml(articleAuthorName(article))}</span>
                        ${recommendBadge}
                    </div>
                    <h2>${escapeHtml(article.title)}</h2>
                    ${articleContentHtml(article)}
                    <div class="meta-row">
                        <span>ID ${article.id}</span>
                        <span>点赞 ${article.agreeCount ?? 0}</span>
                        <span>评论 ${article.commentCount ?? 0}</span>
                        ${tagsHtml(article.tags)}
                    </div>
                </div>
                ${cover}
            </div>
            <div class="article-actions">
                <button type="button" data-action="article-like" data-id="${article.id}">点赞 ${article.agreeCount ?? 0}</button>
                <button type="button" data-action="article-comments" data-id="${article.id}">评论 ${article.commentCount ?? 0}</button>
                ${adminButton}
                ${deleteButton}
            </div>
            <section class="comment-panel hidden" id="comments-${article.id}">
                <div class="comment-list" data-comment-list="${article.id}"></div>
                <form class="comment-form" data-article-id="${article.id}">
                    <div class="comment-compose">
                        <input name="content" type="text" placeholder="写下你的评论" required>
                        <label class="file-action-btn comment-image-btn" for="commentImage-${article.id}">图片</label>
                        <input id="commentImage-${article.id}" class="file-input-hidden" name="imageFile" type="file" accept="image/*">
                    </div>
                    <button type="submit">发布评论</button>
                </form>
            </section>
        </article>
    `;
}

function renderArticles(containerSelector, articles, emptyText) {
    const container = $(containerSelector);
    state.articleMap.clear();
    articles.forEach((article) => state.articleMap.set(Number(article.id), article));
    if (!articles.length) {
        renderEmpty(container, emptyText);
        return;
    }
    container.innerHTML = articles.map(articleCard).join("");
}

function renderComments(articleId, article, comments) {
    const list = document.querySelector(`[data-comment-list="${articleId}"]`);
    if (!list) {
        return;
    }

    if (!comments.length) {
        list.innerHTML = `<div class="comment-empty">暂无评论</div>`;
        return;
    }

    list.innerHTML = comments.map((comment) => {
        const deleteButton = canDeleteComment(comment, article)
            ? `<button class="danger-btn comment-delete-btn" type="button" data-action="comment-delete" data-id="${comment.id}" data-article-id="${articleId}">删除</button>`
            : "";
        const commentImage = comment.image ? `
            <figure class="comment-image">
                <img src="${escapeHtml(comment.image)}" alt="评论图片">
            </figure>
        ` : "";
        return `
            <div class="comment-item">
                <div class="comment-head">
                    ${avatarHtml(comment.avatar, commentAuthorName(comment), "comment-avatar")}
                    <strong>${escapeHtml(commentAuthorName(comment))}</strong>
                    <span>${escapeHtml(formatTime(comment.createTime))}</span>
                    <button class="comment-like-btn" type="button" data-action="comment-like" data-id="${comment.id}" data-article-id="${articleId}">点赞 ${comment.likeCount ?? 0}</button>
                    ${deleteButton}
                </div>
                <div class="comment-content">${escapeHtml(comment.content)}</div>
                ${commentImage}
            </div>
        `;
    }).join("");
}

async function loadArticleComments(articleId) {
    const article = state.articleMap.get(Number(articleId));
    const comments = await request(`/comments/ARTICLE/${articleId}`);
    renderComments(articleId, article, comments);
}

async function toggleComments(articleId) {
    const panel = $(`#comments-${articleId}`);
    if (!panel) {
        return;
    }

    panel.classList.toggle("hidden");
    if (!panel.classList.contains("hidden")) {
        await loadArticleComments(articleId);
    }
}

async function login(form) {
    const data = formDataToObject(form);

    try {
        const result = await request("/user/login", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify(data)
        });

        if (result !== "login success") {
            alert("登录失败");
            return;
        }

        const user = await request(`/user/${encodeURIComponent(data.username)}`);
        enterMainPage(user);
        await refreshCurrentTab();
    } catch {
        alert("登录失败");
    }
}

async function register(form) {
    const data = formDataToObject(form);
    const result = await request("/user/register", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(data)
    });

    if (result === "register success") {
        alert("注册成功，请登录");
        form.reset();
        showLoginPanel();
    } else {
        alert("注册失败");
    }
}

async function readImageFromInput(input) {
    const file = input?.files?.[0];
    if (!file) {
        return "";
    }
    if (file.size > 1024 * 1024) {
        alert("图片请控制在 1MB 以内");
        throw new Error("image too large");
    }
    return new Promise((resolve, reject) => {
        const reader = new FileReader();
        reader.onload = () => resolve(reader.result);
        reader.onerror = reject;
        reader.readAsDataURL(file);
    });
}

async function readCoverFile(form) {
    return readImageFromInput(form.querySelector("input[name='coverFile']"));
}

function insertTextAtCursor(textarea, text) {
    const start = textarea.selectionStart ?? textarea.value.length;
    const end = textarea.selectionEnd ?? textarea.value.length;
    textarea.value = `${textarea.value.slice(0, start)}${text}${textarea.value.slice(end)}`;
    textarea.selectionStart = start + text.length;
    textarea.selectionEnd = start + text.length;
    textarea.focus();
}

async function insertArticleInlineImage(input) {
    const image = await readImageFromInput(input);
    if (!image) {
        return;
    }

    const textarea = $("#articleContentInput");
    insertTextAtCursor(textarea, `\n![图片](${image})\n`);
    input.value = "";
}

async function updateAvatar(input) {
    if (!requireLogin()) {
        input.value = "";
        return;
    }

    const avatar = await readImageFromInput(input);
    if (!avatar) {
        return;
    }

    const result = await request(`/user/${state.user.id}/avatar`, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({avatar})
    });

    if (result !== "avatar updated") {
        alert("头像更新失败");
        return;
    }

    state.user.avatar = avatar;
    updateProfileView();
    input.value = "";
    showMessage("头像已更新");
}

async function createArticle(form) {
    if (!requireLogin()) {
        return;
    }

    const data = formDataToObject(form);
    const coverImage = await readCoverFile(form);
    await request("/articles", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({
            userId: state.user.id,
            title: data.title,
            summary: data.summary,
            content: data.content,
            cover: coverImage,
            tags: data.tags
        })
    });

    form.reset();
    showMessage("文章发布成功");
    switchTab("articles");
    await loadArticles();
}

async function createComment(form) {
    if (!requireLogin()) {
        return;
    }

    const articleId = form.dataset.articleId;
    const content = form.elements.content.value.trim();
    const image = await readImageFromInput(form.querySelector("input[name='imageFile']"));
    if (!content) {
        alert("请输入评论内容");
        return;
    }

    const result = await request("/comments", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({
            userId: state.user.id,
            targetType: "ARTICLE",
            targetId: Number(articleId),
            content,
            image
        })
    });

    if (result !== "comment created") {
        alert("评论发布失败");
        return;
    }

    form.reset();
    showMessage("评论发布成功");
    await refreshCurrentTab();
    const panel = $(`#comments-${articleId}`);
    if (panel) {
        panel.classList.remove("hidden");
        await loadArticleComments(articleId);
    }
}

async function deleteComment(commentId, articleId) {
    if (!requireLogin()) {
        return;
    }

    const result = await request(`/comments/${commentId}?userId=${state.user.id}`, {method: "DELETE"});
    if (result === "forbidden") {
        alert("没有删除权限");
        return;
    }
    if (result === "comment not found") {
        showMessage("评论不存在");
        return;
    }

    showMessage("评论已删除");
    await refreshCurrentTab();
    const panel = $(`#comments-${articleId}`);
    if (panel) {
        panel.classList.remove("hidden");
        await loadArticleComments(articleId);
    }
}

async function likeComment(commentId, articleId) {
    if (!requireLogin()) {
        return;
    }

    const result = await request(`/comments/${commentId}/like?userId=${state.user.id}`, {method: "POST"});
    if (result === "forbidden") {
        alert("请先登录");
        return;
    }
    if (result === "comment not found") {
        showMessage("评论不存在");
        return;
    }

    showMessage(result === "comment unliked" ? "已取消点赞" : "点赞成功");
    await loadArticleComments(articleId);
}

async function loadRecommended() {
    const articles = await request("/articles/recommended");
    renderArticles("#recommendedList", articles, "暂无推荐文章");
}

async function loadArticles() {
    const url = state.keyword ? `/articles?keyword=${encodeURIComponent(state.keyword)}` : "/articles";
    const articles = await request(url);
    renderArticles("#articleList", articles, state.keyword ? "没有搜索到相关文章" : "暂无文章");
}

async function likeArticle(id) {
    if (!requireLogin()) {
        return;
    }
    const result = await request(`/articles/${id}/like?userId=${state.user.id}`, {method: "POST"});
    if (result === "forbidden") {
        alert("请先登录");
        return;
    }
    if (result === "article not found") {
        showMessage("文章不存在");
        return;
    }
    showMessage(result === "article unliked" ? "已取消点赞" : "点赞成功");
    await refreshCurrentTab();
}

async function recommendArticle(id) {
    const result = await request(`/articles/${id}/recommend?userId=${state.user.id}`, {method: "POST"});
    if (result === "forbidden") {
        alert("没有权限");
        return;
    }
    if (result === "article not found") {
        showMessage("文章不存在");
        return;
    }
    showMessage(result === "article unrecommended" ? "已取消推荐" : "已设为推荐");
    await refreshCurrentTab();
}

async function deleteArticle(id) {
    if (!requireLogin()) {
        return;
    }
    const result = await request(`/articles/${id}?userId=${state.user.id}`, {method: "DELETE"});
    if (result === "forbidden") {
        alert("没有删除权限");
        return;
    }
    if (result === "article not found") {
        showMessage("文章不存在");
        return;
    }
    showMessage("文章已删除");
    await refreshCurrentTab();
}

async function toggleArticleFull(id) {
    const articleId = Number(id);
    if (state.expandedArticles.has(articleId)) {
        state.expandedArticles.delete(articleId);
    } else {
        state.expandedArticles.add(articleId);
    }
    await refreshCurrentTab();
}

function switchTab(tabName) {
    state.currentTab = tabName;
    document.querySelectorAll(".tab").forEach((tab) => {
        tab.classList.toggle("active", tab.dataset.tab === tabName);
    });
    $("#topWriteBtn").classList.toggle("active", tabName === "write");
    document.querySelectorAll(".view").forEach((view) => view.classList.remove("active"));
    $(`#${tabName}View`).classList.add("active");
}

async function refreshCurrentTab() {
    if (state.currentTab === "recommended") {
        await loadRecommended();
    } else if (state.currentTab === "articles") {
        await loadArticles();
    }
}

function bindEvents() {
    $("#showRegisterBtn").addEventListener("click", showRegisterPanel);
    $("#backLoginBtn").addEventListener("click", showLoginPanel);
    $("#logoutBtn").addEventListener("click", logout);
    $("#refreshBtn").addEventListener("click", refreshCurrentTab);
    $("#avatarInput").addEventListener("change", async (event) => {
        await updateAvatar(event.currentTarget);
    });
    $("#articleInlineImageInput").addEventListener("change", async (event) => {
        await insertArticleInlineImage(event.currentTarget);
    });
    $("#topWriteBtn").addEventListener("click", async () => {
        showArticleEditor();
    });

    $("#startWriteBtn").addEventListener("click", async () => {
        showArticleEditor();
    });

    $("#loginForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        await login(event.currentTarget);
    });

    $("#registerForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        await register(event.currentTarget);
    });

    $("#articleForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        await createArticle(event.currentTarget);
    });

    $("#searchForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        state.keyword = $("#searchInput").value.trim();
        switchTab("articles");
        await loadArticles();
    });

    document.querySelectorAll(".tab").forEach((tab) => {
        tab.addEventListener("click", async () => {
            if (!tab.dataset.tab) {
                return;
            }
            if (tab.dataset.tab === "recommended") {
                state.keyword = "";
                $("#searchInput").value = "";
            }
            switchTab(tab.dataset.tab);
            await refreshCurrentTab();
        });
    });

    document.body.addEventListener("submit", async (event) => {
        const form = event.target.closest(".comment-form");
        if (!form) {
            return;
        }
        event.preventDefault();
        await createComment(form);
    });

    document.body.addEventListener("click", async (event) => {
        const button = event.target.closest("button[data-action]");
        if (!button) {
            return;
        }

        const {action, id, articleId} = button.dataset;
        if (action === "article-like") {
            await likeArticle(id);
        }
        if (action === "article-toggle-full") {
            await toggleArticleFull(id);
        }
        if (action === "article-comments") {
            await toggleComments(id);
        }
        if (action === "article-recommend") {
            await recommendArticle(id);
        }
        if (action === "article-delete") {
            await deleteArticle(id);
        }
        if (action === "comment-delete") {
            await deleteComment(id, articleId);
        }
        if (action === "comment-like") {
            await likeComment(id, articleId);
        }
    });
}

function init() {
    bindEvents();
    updateProfileView();
}

init();
