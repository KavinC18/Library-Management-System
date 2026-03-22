/* Library Management System — Frontend Logic */
const API = '';
let currentPage = 'dashboard', allBooks = [], allUsers = [];

async function api(url, options = {}) {
    try {
        const res = await fetch(`${API}${url}`, { headers: { 'Content-Type': 'application/json' }, ...options });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || 'Request failed');
        return data;
    } catch (err) { showToast(err.message, 'error'); throw err; }
}

function showToast(message, type = 'success') {
    const c = document.getElementById('toastContainer'), t = document.createElement('div');
    t.className = `toast toast--${type}`;
    const icons = { success: 'check-circle', error: 'exclamation-circle', info: 'info-circle' };
    t.innerHTML = `<i class="fas fa-${icons[type]||'info-circle'}"></i> ${message}`;
    c.appendChild(t); setTimeout(() => t.remove(), 3500);
}

function formatDate(d) {
    if (!d) return '—';
    return new Date(d).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

// Navigation
document.querySelectorAll('.nav-item').forEach(item => {
    item.addEventListener('click', e => { e.preventDefault(); navigateTo(item.dataset.page); });
});
function navigateTo(page) {
    currentPage = page;
    document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
    document.querySelector(`[data-page="${page}"]`).classList.add('active');
    document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
    document.getElementById(`page-${page}`).classList.add('active');
    const titles = { dashboard: 'Dashboard', books: 'Books', users: 'Users', transactions: 'Transactions' };
    document.getElementById('pageTitle').textContent = titles[page] || page;
    loadPageData(page);
    document.getElementById('sidebar').classList.remove('open');
}
function loadPageData(page) {
    switch (page) { case 'dashboard': loadDashboard(); break; case 'books': loadBooks(); break; case 'users': loadUsers(); break; case 'transactions': loadTransactions(); break; }
}
document.getElementById('menuToggle').addEventListener('click', () => document.getElementById('sidebar').classList.toggle('open'));

// Dashboard
async function loadDashboard() {
    try {
        const [books, users, stats, overdue, txStats] = await Promise.all([
            api('/api/books'), api('/api/users'), api('/api/books/stats'), api('/api/transactions/overdue'), api('/api/transactions/stats')
        ]);
        allBooks = books; allUsers = users;
        document.getElementById('statTotalBooks').textContent = stats.overview.total_books || 0;
        document.getElementById('statAvailable').textContent = stats.overview.available_books || 0;
        document.getElementById('statBorrowed').textContent = stats.overview.borrowed_books || 0;
        document.getElementById('statTotalUsers').textContent = users.length || 0;

        const categoryList = document.getElementById('categoryList');
        categoryList.innerHTML = stats.by_category.length === 0 ? '<div class="empty-state"><i class="fas fa-tags"></i><p>No categories</p></div>' :
            stats.by_category.map(c => `<div class="category-item"><span class="category-name"><span class="category-dot category-dot--${c.category.toLowerCase()}"></span>${c.category}</span><span class="category-count">${c.count}</span></div>`).join('');

        const overdueList = document.getElementById('overdueList');
        overdueList.innerHTML = overdue.length === 0 ? '<div class="empty-state"><i class="fas fa-check-circle"></i><p>No overdue books!</p></div>' :
            overdue.map(o => `<div class="overdue-item"><div class="overdue-info"><div class="overdue-book">${o.book_title}</div><div class="overdue-user">${o.user_name} · Due: ${formatDate(o.due_date)}</div></div><span class="overdue-badge">${o.days_overdue}d · ₹${parseFloat(o.estimated_fine).toFixed(0)}</span></div>`).join('');

        const topBooksList = document.getElementById('topBooksList');
        topBooksList.innerHTML = txStats.most_borrowed.length === 0 ? '<div class="empty-state"><i class="fas fa-trophy"></i><p>No data yet</p></div>' :
            txStats.most_borrowed.map((b, i) => `<div class="rank-item"><span class="rank-number">${i+1}</span><div class="rank-info"><div class="rank-title">${b.title}</div><div class="rank-sub">${b.author}</div></div><span class="rank-count">${b.borrow_count}×</span></div>`).join('');

        const records = await api('/api/transactions');
        const recentActivity = document.getElementById('recentActivity');
        recentActivity.innerHTML = records.length === 0 ? '<div class="empty-state"><i class="fas fa-clock"></i><p>No activity</p></div>' :
            records.slice(0, 6).map(r => { const ret = r.return_date !== null; return `<div class="activity-item"><div class="activity-icon ${ret?'activity-icon--return':'activity-icon--issue'}"><i class="fas fa-${ret?'undo':'arrow-right'}"></i></div><div class="activity-text"><strong>${r.user_name}</strong> ${ret?'returned':'borrowed'} <strong>${r.book_title}</strong></div><span class="activity-date">${formatDate(ret?r.return_date:r.issue_date)}</span></div>`; }).join('');
    } catch (err) { console.error('Dashboard error:', err); }
}

// Books
async function loadBooks(category = '', search = '') {
    const body = document.getElementById('booksTableBody');
    body.innerHTML = '<tr><td colspan="7" class="loading-row"><div class="loader"></div></td></tr>';
    try {
        let url = '/api/books'; const params = [];
        if (category) params.push(`category=${encodeURIComponent(category)}`);
        if (search) params.push(`search=${encodeURIComponent(search)}`);
        if (params.length) url += '?' + params.join('&');
        const books = await api(url); allBooks = books;
        if (books.length === 0) { body.innerHTML = '<tr><td colspan="7" class="loading-row"><div class="empty-state"><i class="fas fa-book"></i><p>No books found</p></div></td></tr>'; return; }
        body.innerHTML = books.map(b => `<tr><td>${b.id}</td><td style="color:var(--text-primary);font-weight:500">${b.title}</td><td>${b.author}</td><td>${b.category}</td><td style="font-family:monospace;font-size:0.8rem">${b.isbn||'—'}</td><td><span class="badge ${b.availability?'badge--available':'badge--borrowed'}"><i class="fas fa-${b.availability?'check':'times'}-circle" style="font-size:0.65rem"></i> ${b.availability?'Available':'Borrowed'}</span></td><td><div class="action-btns"><button class="action-btn action-btn--edit" onclick="editBook(${b.id})" title="Edit"><i class="fas fa-pen"></i></button><button class="action-btn action-btn--delete" onclick="deleteBook(${b.id},'${b.title.replace(/'/g,"\\'")}')" title="Delete"><i class="fas fa-trash"></i></button></div></td></tr>`).join('');
    } catch (err) { body.innerHTML = '<tr><td colspan="7" class="loading-row"><p>Error loading books</p></td></tr>'; }
}
document.querySelectorAll('[data-category]').forEach(btn => { btn.addEventListener('click', () => { document.querySelectorAll('[data-category]').forEach(b => b.classList.remove('active')); btn.classList.add('active'); loadBooks(btn.dataset.category); }); });

// Book Modal
const bookModal = document.getElementById('bookModal'), bookForm = document.getElementById('bookForm');
document.getElementById('addBookBtn').addEventListener('click', () => { document.getElementById('bookModalTitle').textContent='Add New Book'; bookForm.reset(); document.getElementById('bookId').value=''; bookModal.classList.add('active'); });
document.getElementById('closeBookModal').addEventListener('click', () => bookModal.classList.remove('active'));
document.getElementById('cancelBookModal').addEventListener('click', () => bookModal.classList.remove('active'));
async function editBook(id) { try { const b = await api(`/api/books/${id}`); document.getElementById('bookModalTitle').textContent='Edit Book'; document.getElementById('bookId').value=b.id; document.getElementById('bookTitle').value=b.title; document.getElementById('bookAuthor').value=b.author; document.getElementById('bookCategory').value=b.category; document.getElementById('bookIsbn').value=b.isbn||''; bookModal.classList.add('active'); } catch(e){} }
async function deleteBook(id, title) { if (!confirm(`Delete "${title}"?`)) return; try { await api(`/api/books/${id}`, {method:'DELETE'}); showToast('Book deleted'); loadBooks(); } catch(e){} }
bookForm.addEventListener('submit', async e => { e.preventDefault(); const id=document.getElementById('bookId').value; const data={title:document.getElementById('bookTitle').value,author:document.getElementById('bookAuthor').value,category:document.getElementById('bookCategory').value,isbn:document.getElementById('bookIsbn').value||null}; try { if(id){await api(`/api/books/${id}`,{method:'PUT',body:JSON.stringify(data)}); showToast('Book updated');} else {await api('/api/books',{method:'POST',body:JSON.stringify(data)}); showToast('Book added');} bookModal.classList.remove('active'); loadBooks(); } catch(e){} });

// Users
async function loadUsers() {
    const body = document.getElementById('usersTableBody');
    body.innerHTML = '<tr><td colspan="6" class="loading-row"><div class="loader"></div></td></tr>';
    try {
        const users = await api('/api/users'); allUsers = users;
        if (users.length===0) { body.innerHTML='<tr><td colspan="6" class="loading-row"><div class="empty-state"><i class="fas fa-users"></i><p>No users</p></div></td></tr>'; return; }
        body.innerHTML = users.map(u => `<tr><td>${u.id}</td><td style="color:var(--text-primary);font-weight:500">${u.name}</td><td>${u.email}</td><td>${u.phone||'—'}</td><td>${formatDate(u.createdAt)}</td><td><div class="action-btns"><button class="action-btn action-btn--history" onclick="showUserHistory(${u.id},'${u.name.replace(/'/g,"\\'")}')" title="History"><i class="fas fa-history"></i></button><button class="action-btn action-btn--edit" onclick="editUser(${u.id})" title="Edit"><i class="fas fa-pen"></i></button><button class="action-btn action-btn--delete" onclick="deleteUser(${u.id},'${u.name.replace(/'/g,"\\'")}')" title="Delete"><i class="fas fa-trash"></i></button></div></td></tr>`).join('');
    } catch (err) { body.innerHTML='<tr><td colspan="6" class="loading-row"><p>Error loading users</p></td></tr>'; }
}

// User Modal
const userModal=document.getElementById('userModal'), userForm=document.getElementById('userForm');
document.getElementById('addUserBtn').addEventListener('click', () => { document.getElementById('userModalTitle').textContent='Add New User'; userForm.reset(); document.getElementById('userId').value=''; userModal.classList.add('active'); });
document.getElementById('closeUserModal').addEventListener('click', () => userModal.classList.remove('active'));
document.getElementById('cancelUserModal').addEventListener('click', () => userModal.classList.remove('active'));
async function editUser(id) { try { const u=await api(`/api/users/${id}`); document.getElementById('userModalTitle').textContent='Edit User'; document.getElementById('userId').value=u.id; document.getElementById('userName').value=u.name; document.getElementById('userEmail').value=u.email; document.getElementById('userPhone').value=u.phone||''; userModal.classList.add('active'); } catch(e){} }
async function deleteUser(id, name) { if(!confirm(`Delete "${name}"?`)) return; try { await api(`/api/users/${id}`,{method:'DELETE'}); showToast('User deleted'); loadUsers(); } catch(e){} }
userForm.addEventListener('submit', async e => { e.preventDefault(); const id=document.getElementById('userId').value; const data={name:document.getElementById('userName').value,email:document.getElementById('userEmail').value,phone:document.getElementById('userPhone').value||null}; try { if(id){await api(`/api/users/${id}`,{method:'PUT',body:JSON.stringify(data)}); showToast('User updated');} else {await api('/api/users',{method:'POST',body:JSON.stringify(data)}); showToast('User added');} userModal.classList.remove('active'); loadUsers(); } catch(e){} });

// User History
async function showUserHistory(userId, userName) {
    const hm=document.getElementById('historyModal'); document.getElementById('historyModalTitle').textContent=`${userName}'s History`; document.getElementById('historyContent').innerHTML='<div class="loader"></div>'; hm.classList.add('active');
    try { const rec=await api(`/api/transactions/history/${userId}`); const c=document.getElementById('historyContent');
        if(rec.length===0){c.innerHTML='<div class="empty-state"><i class="fas fa-book-open"></i><p>No history</p></div>';return;}
        c.innerHTML=`<table class="data-table"><thead><tr><th>Book</th><th>Issued</th><th>Due</th><th>Returned</th><th>Fine</th></tr></thead><tbody>${rec.map(r=>`<tr><td style="color:var(--text-primary);font-weight:500">${r.book_title}</td><td>${formatDate(r.issue_date)}</td><td>${formatDate(r.due_date)}</td><td>${r.return_date?`<span class="badge badge--returned"><i class="fas fa-check-circle" style="font-size:0.65rem"></i> ${formatDate(r.return_date)}</span>`:`<span class="badge badge--active"><i class="fas fa-clock" style="font-size:0.65rem"></i> Active</span>`}</td><td class="${r.fine_amount>0?'fine-amount':'fine-amount--zero'}">${r.fine_amount>0?`₹${parseFloat(r.fine_amount).toFixed(2)}`:'—'}</td></tr>`).join('')}</tbody></table>`;
    } catch(e){}
}
document.getElementById('closeHistoryModal').addEventListener('click', () => document.getElementById('historyModal').classList.remove('active'));

// Transactions
let txFilter = 'all';
async function loadTransactions() {
    const body=document.getElementById('transactionsTableBody');
    body.innerHTML='<tr><td colspan="8" class="loading-row"><div class="loader"></div></td></tr>';
    try {
        let url='/api/transactions'; if(txFilter==='active') url='/api/transactions/active'; else if(txFilter==='overdue') url='/api/transactions/overdue';
        const rec=await api(url);
        if(rec.length===0){body.innerHTML='<tr><td colspan="8" class="loading-row"><div class="empty-state"><i class="fas fa-exchange-alt"></i><p>No records</p></div></td></tr>';return;}
        body.innerHTML=rec.map(r=>{
            const isOverdue=r.days_overdue>0; let badge='';
            if(r.return_date) badge=`<span class="badge badge--returned"><i class="fas fa-check-circle" style="font-size:0.65rem"></i> ${formatDate(r.return_date)}</span>`;
            else badge=isOverdue?`<span class="badge badge--overdue"><i class="fas fa-exclamation-circle" style="font-size:0.65rem"></i> Overdue</span>`:`<span class="badge badge--active"><i class="fas fa-clock" style="font-size:0.65rem"></i> Active</span>`;
            const fine=r.fine_amount||r.estimated_fine||0;
            return `<tr><td>${r.id}</td><td style="color:var(--text-primary);font-weight:500">${r.user_name}</td><td>${r.book_title}</td><td>${formatDate(r.issue_date)}</td><td>${formatDate(r.due_date)}</td><td>${badge}</td><td class="${parseFloat(fine)>0?'fine-amount':'fine-amount--zero'}">${parseFloat(fine)>0?`₹${parseFloat(fine).toFixed(2)}`:'—'}</td><td>${!r.return_date&&r.return_date!==undefined?`<div class="action-btns"><button class="action-btn action-btn--return" onclick="returnBook(${r.id})" title="Return"><i class="fas fa-undo"></i></button></div>`:''}</td></tr>`;
        }).join('');
    } catch(e){body.innerHTML='<tr><td colspan="8" class="loading-row"><p>Error</p></td></tr>';}
}
document.querySelectorAll('[data-txfilter]').forEach(btn=>{btn.addEventListener('click',()=>{document.querySelectorAll('[data-txfilter]').forEach(b=>b.classList.remove('active'));btn.classList.add('active');txFilter=btn.dataset.txfilter;loadTransactions();});});

// Issue Book
const issueModal=document.getElementById('issueModal'), issueForm=document.getElementById('issueForm');
document.getElementById('issueBookBtn').addEventListener('click', async () => {
    try { const [users,books]=await Promise.all([api('/api/users'),api('/api/books')]);
        document.getElementById('issueUserId').innerHTML='<option value="">Choose user...</option>'+users.map(u=>`<option value="${u.id}">${u.name} (${u.email})</option>`).join('');
        document.getElementById('issueBookId').innerHTML='<option value="">Choose book...</option>'+books.filter(b=>b.availability).map(b=>`<option value="${b.id}">${b.title} — ${b.author}</option>`).join('');
        issueModal.classList.add('active');
    } catch(e){}
});
document.getElementById('closeIssueModal').addEventListener('click',()=>issueModal.classList.remove('active'));
document.getElementById('cancelIssueModal').addEventListener('click',()=>issueModal.classList.remove('active'));
issueForm.addEventListener('submit', async e => { e.preventDefault(); const data={user_id:parseInt(document.getElementById('issueUserId').value),book_id:parseInt(document.getElementById('issueBookId').value)}; try { const r=await api('/api/transactions/issue',{method:'POST',body:JSON.stringify(data)}); showToast(r.message); issueModal.classList.remove('active'); loadTransactions(); } catch(e){} });

// Return Book
async function returnBook(id) { if(!confirm('Return this book?')) return; try { const r=await api(`/api/transactions/return/${id}`,{method:'PUT'}); showToast(r.message); loadTransactions(); } catch(e){} }

// Search
let searchTimeout;
document.getElementById('searchInput').addEventListener('input', e => { clearTimeout(searchTimeout); searchTimeout=setTimeout(()=>{ const t=e.target.value.trim(); if(currentPage==='books') loadBooks('',t); else if(t){navigateTo('books');setTimeout(()=>loadBooks('',t),100);} },300); });

// Close modals
document.querySelectorAll('.modal-overlay').forEach(o=>{o.addEventListener('click',e=>{if(e.target===o) o.classList.remove('active');});});
document.addEventListener('keydown', e=>{if(e.key==='Escape') document.querySelectorAll('.modal-overlay.active').forEach(m=>m.classList.remove('active'));});

// Init
document.addEventListener('DOMContentLoaded', () => loadDashboard());
