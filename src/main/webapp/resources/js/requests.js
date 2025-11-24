// requests.js removed — Requests feature no longer present.
// Kept as an inert stub to avoid missing-file errors. No runtime behavior.
console.info('requests.js: Requests UI removed.');
const pageItems = filtered.slice(start, end);
pageItems.forEach(r => { if (listEl) listEl.insertAdjacentHTML('beforeend', renderRequestCard(r)); });

if (page >= totalPages) {
    isLastPage = true;
    if (loadMoreContainer) loadMoreContainer.style.display = 'none';
} else {
    isLastPage = false;
    if (loadMoreContainer) loadMoreContainer.style.display = 'block';
}

currentPage = page + 1;
}

function applyFilterToArray(arr, q) {
    if (!q) return arr.slice();
    const qq = q.toLowerCase();
    return arr.filter(x => ((x.title || '').toLowerCase().includes(qq) || (x.description || '').toLowerCase().includes(qq)));
}

function renderRequestCard(r) {
    const status = (r.status || 'open');
    const statusClass = status === 'open' ? 'bg-warning text-dark' : (status === 'fulfilled' ? 'bg-success text-white' : 'bg-secondary text-white');
    const date = r.createdDate ? new Date(r.createdDate).toLocaleDateString() : '';
    const isOwner = window.__CURRENT_USER_ID__ && window.__CURRENT_USER_ID__ === (r.requesterUserId || '');

    return `
                <div class="col-12 col-md-6 col-lg-4">
                    <div class="card skill-card h-100">
                        <div class="skill-header">
                            <div class="d-flex justify-content-between align-items-center">
                                <div class="skill-title">${escapeHtml(r.title)}</div>
                                <div><span class="badge ${statusClass}">${escapeHtml(status)}</span></div>
                            </div>
                            <div class="skill-meta"><small class="text-muted">Posted ${escapeHtml(date)}</small></div>
                        </div>
                        <div class="skill-body">
                            <p class="skill-description">${escapeHtml(r.description || '')}</p>
                                ${r.fulfilledByUserId ? `<div class="mb-2"><small class="text-success">Fulfilled by <a href="${contextPath ? contextPath : ''}/profile.jsp?userId=${r.fulfilledByUserId}">${escapeHtml(r.fulfilledByUserId)}</a> on ${r.fulfilledDate ? escapeHtml(new Date(r.fulfilledDate).toLocaleString()) : ''}</small></div>` : ''}
                            <div><strong>Credits:</strong> ${r.creditsOffered || 0}</div>
                            ${r.preferredDate ? `<p class="card-text mb-2"><small><strong>Date:</strong> ${escapeHtml(r.preferredDate)}</small></p>` : ''}
                            ${r.preferredTime ? `<p class="card-text mb-2"><small><strong>Time:</strong> ${escapeHtml(r.preferredTime)}</small></p>` : ''}
                            <div class="skill-footer mt-auto">
                                <div>
                                    <button class="btn btn-sm btn-outline-primary" onclick="window.location.href='${contextPath ? contextPath : ''}/profile.jsp?userId=${r.requesterUserId}'">View Requester</button>
                                </div>
                                <div>
                                    ${isOwner ? `<button class="btn btn-sm btn-outline-danger" onclick="updateRequestStatus('${r.id}','cancel')">Cancel</button>` : `<button class="btn btn-sm btn-primary" onclick="updateRequestStatus('${r.id}','claim')">Claim</button>`}
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                `;
            }

            window.updateRequestStatus = function(reqId, action) {
                const btn = event.target;
                const originalText = btn.innerHTML;
                btn.disabled = true;
                btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Processing...';

                fetch((contextPath ? contextPath : '') + '/api/requests/' + reqId + '/' + action, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({})
                })
                .then(r => {
                    if (!r.ok) throw new Error('Failed to update request');
                    return r.json();
                })
                .then(data => {
                    if (data.request) {
                        // reload list for simplicity
                        loadRequests();
                        alert('Request updated');
                    } else {
                        alert(data.message || 'Failed to update request');
                        btn.disabled = false;
                        btn.innerHTML = originalText;
                    }
                })
                .catch(err => {
                    console.error('update request err', err);
                    alert('Error updating request.');
                    btn.disabled = false;
                    btn.innerHTML = originalText;
                });
            }

    function escapeHtml(str) { if (!str) return ''; return String(str).replace(/[&<>\"]/g, c => ({ '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;' }[c])); }

    // apply search/load more handlers
    if (applySearch) {
        applySearch.addEventListener('click', function(){
            currentQuery = searchInput.value.trim();
            // reset and render
            currentPage = 1;
            isLastPage = false;
            if (listEl) listEl.innerHTML = '';
            renderPage(1);
        });
    }

    if (loadMoreBtn) {
        loadMoreBtn.addEventListener('click', function(){ loadRequests(false); });
    }

    if (createBtn) {
        createBtn.addEventListener('click', function() {
            const title = document.getElementById('reqTitle').value;
            const description = document.getElementById('reqDescription').value;
            const credits = parseInt(document.getElementById('reqCredits').value || '0', 10);
            const preferredDate = document.getElementById('reqDate').value;
            const preferredTime = document.getElementById('reqTime').value;

            if (!title) { alert('Title is required'); return; }

            createBtn.disabled = true;
            createBtn.innerText = 'Creating...';

            fetch((contextPath ? contextPath : '') + '/api/requests', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ title, description, creditsOffered: credits, preferredDate, preferredTime })
            })
            .then(r => r.json())
            .then(data => {
                createBtn.disabled = false;
                createBtn.innerText = 'Create Request';
                if (data.request) {
                    // close modal if bootstrap present
                    const modalEl = document.getElementById('requestModal');
                    try { var modal = bootstrap.Modal.getInstance(modalEl); if (modal) modal.hide(); } catch(e){}
                    // prepend new request to storedRequests and grid
                    storedRequests.unshift(data.request);
                    if (listEl) {
                        // hide empty
                        if (emptyState) emptyState.style.display = 'none';
                        listEl.insertAdjacentHTML('afterbegin', renderRequestCard(data.request));
                    }
                    // clear form
                    document.getElementById('reqTitle').value = '';
                    document.getElementById('reqDescription').value = '';
                    document.getElementById('reqCredits').value = '';
                    document.getElementById('reqDate').value = '';
                    document.getElementById('reqTime').value = '';
                } else {
                    alert(data.message || 'Failed to create request');
                }
            })
            .catch(err => { console.error(err); alert('Error creating request'); createBtn.disabled = false; createBtn.innerText = 'Create Request'; });
        });
    }

    loadRequests();
});