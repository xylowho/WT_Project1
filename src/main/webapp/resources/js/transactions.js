document.addEventListener('DOMContentLoaded', function() {
            const contextPath = window.__CONTEXT_PATH__ || '';
            const listEl = document.getElementById('transactionsList');
            const filterBtns = document.querySelectorAll('[data-filter-role]');
            let currentFilter = 'all';

            function loadTransactions(filter = 'all') {
                // Show loading state
                listEl && (listEl.innerHTML = '<div class="col-12"><div class="spinner-border" role="status"><span class="visually-hidden">Loading...</span></div></div>');

                let url = (contextPath ? contextPath : '') + '/api/transactions';
                if (filter !== 'all') {
                    url += '?role=' + filter;
                }

                fetch(url)
                    .then(r => {
                        if (!r.ok) throw new Error('Network response was not ok');
                        return r.json();
                    })
                    .then(data => {
                        const tx = data.transactions || [];
                        if (tx.length === 0) {
                            listEl && (listEl.innerHTML = '<div class="col-12 text-center text-muted py-4">No transactions found.</div>');
                            return;
                        }
                        listEl && (listEl.innerHTML = '');
                        tx.forEach(t => {
                            const item = renderTransactionCard(t);
                            listEl && listEl.insertAdjacentHTML('beforeend', item);
                        });
                    })
                    .catch(err => {
                        console.error('load tx err', err);
                        listEl && (listEl.innerHTML = '<div class="col-12"><div class="alert alert-danger">Failed to load transactions. Please try again.</div></div>');
                    });
            }

            function renderTransactionCard(t) {
                const statusClass = getStatusBadgeClass(t.status);
                const statusLabel = t.status.charAt(0).toUpperCase() + t.status.slice(1);
                const date = new Date(t.createdDate).toLocaleDateString();

                return `
            <div class="col-12 col-md-6 col-lg-4">
                <div class="card h-100 transaction-card">
                    <div class="card-header ${statusClass}">
                        <div class="d-flex justify-content-between align-items-center">
                            <span class="badge bg-light text-dark">${statusLabel}</span>
                            <small>${date}</small>
                        </div>
                    </div>
                    <div class="card-body">
                        <h6 class="card-title">${escapeHtml(t.skillTitle || t.skillId)}</h6>
                        <p class="card-text mb-2"><small><strong>Hours:</strong> ${t.hours}</small></p>
                        <p class="card-text mb-2"><small><strong>Credits:</strong> ${t.credits}</small></p>
                        ${t.sessionDate ? `<p class="card-text mb-3"><small><strong>Date:</strong> ${escapeHtml(t.sessionDate)}</small></p>` : ''}
                        ${t.notes ? `<p class="card-text mb-3"><small class="text-muted"><em>"${escapeHtml(t.notes)}"</em></small></p>` : ''}
                        <div class="d-grid gap-2">
                            ${renderActionButtons(t)}
                        </div>
                    </div>
                </div>
            </div>
        `;
    }

    function getStatusBadgeClass(status) {
        switch(status) {
            case 'pending': return 'bg-warning text-dark';
            case 'accepted': return 'bg-info text-white';
            case 'completed': return 'bg-success text-white';
            case 'rejected': return 'bg-danger text-white';
            case 'cancelled': return 'bg-secondary text-white';
            default: return 'bg-secondary text-white';
        }
    }

    function renderActionButtons(t) {
        let html = '';
        if (t.status === 'pending') {
            html += `<button class="btn btn-sm btn-success" onclick="updateTransactionStatus('${t.id}', 'accept')">Accept</button>`;
            html += `<button class="btn btn-sm btn-outline-danger" onclick="updateTransactionStatus('${t.id}', 'reject')">Reject</button>`;
        } else if (t.status === 'accepted') {
            html += `<button class="btn btn-sm btn-primary" onclick="updateTransactionStatus('${t.id}', 'complete')">Mark Complete</button>`;
        }
        return html || '<small class="text-muted">No actions available</small>';
    }

    window.updateTransactionStatus = function(txId, action) {
        const btn = event.target;
        const originalText = btn.innerHTML;
        btn.disabled = true;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Loading...';

        fetch((contextPath ? contextPath : '') + '/api/transactions/' + txId + '/' + action, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({})
        })
        .then(r => {
            if (!r.ok) throw new Error('Failed to update transaction');
            return r.json();
        })
        .then(data => {
            if (data.transaction) {
                loadTransactions(currentFilter);
                alert('Transaction updated successfully!');
            } else {
                alert(data.message || 'Failed to update transaction');
            }
        })
        .catch(err => {
            console.error('update transaction err', err);
            alert('Error updating transaction. Please try again.');
            btn.disabled = false;
            btn.innerHTML = originalText;
        });
    };

    function escapeHtml(str) { 
        if (!str) return ''; 
        return String(str).replace(/[&<>"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c])); 
    }

    // Filter buttons
    filterBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            filterBtns.forEach(b => b.classList.remove('active'));
            this.classList.add('active');
            currentFilter = this.getAttribute('data-filter-role');
            loadTransactions(currentFilter);
        });
    });

    // Initial load
    loadTransactions();
});