document.addEventListener('DOMContentLoaded', function() {
            const offersGrid = document.getElementById('offersGrid');
            const emptyState = document.getElementById('emptyState');
            const loadMoreContainer = document.getElementById('loadMoreContainer');
            const loadMoreBtn = document.getElementById('loadMoreBtn');
            const searchInput = document.getElementById('searchInput');
            const filterCategory = document.getElementById('filterCategory');
            const filterLevel = document.getElementById('filterLevel');
            const applyFilters = document.getElementById('applyFilters');

            const contextPath = window.__CONTEXT_PATH__ || '';

            let currentPage = 1;
            const pageSize = 9;
            let isLastPage = false;
            let isLoading = false;
            let currentQuery = '';
            let currentCategory = '';
            let currentLevel = '';

            function buildUrl(page) {
                const params = new URLSearchParams();
                params.set('page', page);
                params.set('pageSize', pageSize);
                if (currentQuery) params.set('q', currentQuery);
                if (currentCategory) params.set('category', currentCategory);
                if (currentLevel) params.set('level', currentLevel);
                return (contextPath ? contextPath : '') + '/api/skills?' + params.toString();
            }

            function loadOffers(reset) {
                if (reset) {
                    currentPage = 1;
                    isLastPage = false;
                    offersGrid.innerHTML = '';
                }
                if (isLastPage || isLoading) return;

                isLoading = true;
                const url = buildUrl(currentPage);
                loadMoreBtn && (loadMoreBtn.disabled = true);
                loadMoreBtn && (loadMoreBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Loading...');

                fetch(url)
                    .then(r => {
                        if (!r.ok) throw new Error('Network response was not ok');
                        return r.json();
                    })
                    .then(data => {
                        const skills = data.skills || [];
                        const total = data.total || 0;
                        const totalPages = data.totalPages || 1;

                        if (skills.length === 0 && currentPage === 1) {
                            offersGrid.style.display = 'none';
                            emptyState.style.display = 'block';
                            loadMoreContainer.style.display = 'none';
                            return;
                        }

                        emptyState.style.display = 'none';
                        // let Bootstrap grid handle layout (do not force display)
                        offersGrid.style.display = '';

                        skills.forEach(s => {
                            offersGrid.insertAdjacentHTML('beforeend', renderSkillCard(s));
                        });

                        if (currentPage >= totalPages) {
                            isLastPage = true;
                            loadMoreContainer.style.display = 'none';
                        } else {
                            isLastPage = false;
                            loadMoreContainer.style.display = 'block';
                        }

                        currentPage++;
                    })
                    .catch(err => {
                        console.error('load offers err', err);
                        if (currentPage === 1) {
                            offersGrid.innerHTML = '<div class="col-12 alert alert-danger">Failed to load offers. Please try again.</div>';
                            emptyState.style.display = 'none';
                        } else {
                            loadMoreBtn && (loadMoreBtn.innerHTML = 'Failed to load. Try again');
                        }
                    })
                    .finally(() => {
                        isLoading = false;
                        loadMoreBtn && (loadMoreBtn.disabled = false);
                        loadMoreBtn && (loadMoreBtn.innerHTML = 'Load more');
                    });
            }

            function renderSkillCard(s) {
                const categoryEmojis = {
                    'academic': '📚',
                    'creative': '🎨',
                    'technical': '💻',
                    'language': '🌐',
                    'sport': '⚽',
                    'music': '🎵',
                    'other': '⭐'
                };

                const emoji = categoryEmojis[s.category] || '⭐';
                const levelColors = {
                    'beginner': 'text-success',
                    'intermediate': 'text-info',
                    'advanced': 'text-warning',
                    'expert': 'text-danger'
                };

                const levelColor = levelColors[s.skillLevel] || 'text-secondary';
                const tags = s.tags ? s.tags.split(',').slice(0, 2).map(t => t.trim()) : [];
                const avgRating = s.avgRating || s.avgRating === 0 ? s.avgRating : null;
                const reviewCount = s.reviewCount || 0;

                const ratingHtml = avgRating ? `<div style="margin-top:6px;"><strong style="font-size:0.95rem;">${avgRating.toFixed(1)}</strong> · ${reviewCount} review${reviewCount!==1?'s':''} • ${renderStars(avgRating)}</div>` : `<div style="margin-top:6px; color:#94A3B8;">No reviews yet</div>`;

                return `
        <div class="col-12 col-md-6 col-lg-4">
            <div class="card skill-card">
                <div class="skill-header">
                    <div class="skill-title"><a href="#" onclick="openSkillDetail('${s.id}');return false;" style="text-decoration:none;color:inherit;">${emoji} ${escapeHtml(s.title)}</a></div>
                    <div class="skill-meta">
                        <span class="meta-badge">${escapeHtml(s.category)}</span>
                        <span class="meta-badge ${levelColor}">${s.skillLevel}</span>
                    </div>
                </div>
                <div class="skill-body">
                    <p class="skill-description">${escapeHtml(s.description)}</p>
                    ${tags.length > 0 ? `<div style="display: flex; gap: 0.5rem; flex-wrap: wrap; margin-top: auto;">
                        ${tags.map(t => `<span style="background: #F0F4F8; padding: 0.25rem 0.75rem; border-radius: 9999px; font-size: 0.85rem; color: #64748B;">#${escapeHtml(t)}</span>`).join('')}
                    </div>` : ''}
                    ${ratingHtml}
                </div>
                <div class="skill-footer">
                    <div class="skill-rate">${s.hourlyRate} <span style="font-size: 0.75rem; font-weight: 600;">credits/hr</span></div>
                    <div style="display:flex; gap:8px; align-items:center;">
                        <button class="btn-request" onclick="requestSkill('${s.id}', '${escapeHtml(s.title)}')">
                        Request
                    </button>
                        <button class="btn btn-outline-secondary" style="height:38px;" onclick="openReviewModal('${s.id}', '${escapeHtml(s.title)}')">✍️ Review</button>
                    </div>
                </div>
            </div>
        </div>
        `;
    }

    function renderStars(avg) {
        const full = Math.floor(avg);
        const half = avg - full >= 0.5;
        let html = '';
        for (let i=0;i<full;i++) html += '★';
        if (half) html += '☆';
        while (html.length < 5) html += '☆';
        return `<span style="color:#F59E0B; margin-left:6px;">${html}</span>`;
    }

    // Current skill being shown in detail modal
    window.currentDetailSkillId = null;
    window.currentDetailTitle = '';

    window.openSkillDetail = function(skillId) {
        window.currentDetailSkillId = skillId;
        // Fetch skill details
        fetch((contextPath ? contextPath : '') + '/api/skills/' + skillId)
            .then(r => r.json())
            .then(data => {
                const skill = data.skill || data;
                document.getElementById('detailTitle').textContent = skill.title || 'Skill';
                document.getElementById('detailDescription').textContent = skill.description || '';
                const avg = skill.avgRating || skill.avgRating === 0 ? skill.avgRating : null;
                const count = skill.reviewCount || 0;
                const meta = document.getElementById('detailMeta');
                if (avg) {
                    meta.innerHTML = `<strong>${avg.toFixed(1)}</strong> · ${count} review${count!==1?'s':''} • ${renderStars(avg)}`;
                } else {
                    meta.innerHTML = `<span style="color:#94A3B8;">No reviews yet</span>`;
                }
                window.currentDetailTitle = skill.title || '';
                // Load reviews for this skill
                loadReviewsForSkill(skillId);
                // Show modal
                const modalEl = document.getElementById('skillDetailModal');
                const modal = bootstrap.Modal.getInstance(modalEl) || new bootstrap.Modal(modalEl);
                modal.show();
            }).catch(err => { console.error('failed to load skill detail', err); alert('Failed to load skill details'); });
    }

    function loadReviewsForSkill(skillId) {
        const contextPath = window.location.pathname.split('/').slice(0,2).join('/');
        const reviewsContainer = document.getElementById('reviewsList');
        reviewsContainer.innerHTML = '<div class="text-muted">Loading reviews...</div>';
        fetch((contextPath ? contextPath : '') + '/api/ratings?skillId=' + skillId)
            .then(r => r.json())
            .then(data => {
                const ratings = data.ratings || [];
                if (ratings.length === 0) {
                    reviewsContainer.innerHTML = '<div class="text-muted">No reviews yet.</div>';
                    return;
                }
                reviewsContainer.innerHTML = '';
                ratings.forEach(r => {
                    const div = document.createElement('div');
                    div.style.padding = '0.75rem 0';
                    div.style.borderBottom = '1px solid #E6EEF8';
                    div.innerHTML = `
                        <div style="display:flex;justify-content:space-between;align-items:center;">
                            <div><strong>User ${escapeHtml(r.reviewerUserId)}</strong><div style="color:#94A3B8;font-size:0.85rem;">${new Date(r.createdDate).toLocaleString()}</div></div>
                            <div style="text-align:right;">${renderStars(r.rating)}<div style="font-size:0.9rem;color:#64748B;">${r.rating}/5</div></div>
                        </div>
                        <div style="margin-top:0.5rem;color:#475569;">${escapeHtml(r.comment)}</div>
                    `;
                    reviewsContainer.appendChild(div);
                });
            }).catch(err => { console.error('load reviews err', err); reviewsContainer.innerHTML = '<div class="text-muted">Failed to load reviews</div>'; });
    }

    function escapeHtml(str) {
        if (!str) return '';
        return str.replace(/[&<>\"]/g, function(c) {
            return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c];
        });
    }

    window.requestSkill = function(skillId, skillTitle) {
        const contextPath = window.__CONTEXT_PATH__ || '';
        
        // Open a modal/prompt for requesting the skill
        const hoursRequested = prompt('How many hours are you requesting?', '1');
        if (!hoursRequested) return;
        
        const notesInput = prompt('Any notes for the tutor? (optional)', '');
        
        // For now, assume 10 credits per hour (can be customized per skill)
        const creditsNeeded = parseInt(hoursRequested) * 10;
        
        const payload = {
            skillId: skillId,
            tutorId: null, // We'll determine this from the skill; for now leave as null for demo
            hours: parseInt(hoursRequested),
            credits: creditsNeeded,
            sessionDate: null,
            sessionTime: null,
            notes: notesInput || ''
        };

        fetch((contextPath ? contextPath : '') + '/api/transactions', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        })
        .then(r => r.json())
        .then(data => {
            if (data.transaction) {
                alert(`Request sent! ${creditsNeeded} credits will be held until the tutor responds.`);
                // optionally reload transactions on the page
            } else {
                alert(data.message || 'Failed to create request');
            }
        })
        .catch(err => {
            console.error('request error', err);
            alert('Error sending request');
        });
    };

    document.getElementById('submitOffer').addEventListener('click', function() {
        const url = contextPath ? contextPath + '/api/skills' : '/api/skills';
        const submitBtn = this;
        const originalText = submitBtn.innerHTML;
        
        const payload = {
            title: document.getElementById('title').value,
            description: document.getElementById('description').value,
            category: document.getElementById('category').value,
            hourlyRate: parseInt(document.getElementById('hourlyRate').value || '0', 10),
            skillLevel: document.getElementById('skillLevel').value,
            tags: document.getElementById('tags').value
        };

        if (!payload.title || !payload.description || !payload.category || !payload.hourlyRate || !payload.skillLevel) {
            alert('Please fill in all required fields');
            return;
        }

        submitBtn.disabled = true;
        submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Creating...';

        fetch(url, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            })
            .then(r => {
                if (!r.ok) throw new Error('Failed to create skill');
                return r.json();
            })
            .then(data => {
                if (data.skill) {
                    const modalEl = document.getElementById('offerModal');
                    const modal = bootstrap.Modal.getInstance(modalEl) || new bootstrap.Modal(modalEl);
                    modal.hide();
                    document.getElementById('offerForm').reset();
                    // Prepend the new skill so creator sees it immediately
                    try {
                        if (offersGrid) {
                            // ensure empty state hidden
                            const emptyStateEl = document.getElementById('emptyState');
                            if (emptyStateEl) emptyStateEl.style.display = 'none';
                            // let Bootstrap grid handle layout
                            offersGrid.style.display = '';

                            // Normalize the created skill object so renderSkillCard has consistent fields
                            const created = Object.assign({}, data.skill, { avgRating: null, reviewCount: 0 });
                            // Prepend so creator sees it immediately
                            offersGrid.insertAdjacentHTML('afterbegin', renderSkillCard(created));
                            // Briefly highlight the new card so it's obvious
                            try {
                                const firstCard = offersGrid.querySelector('.col-12');
                                if (firstCard) {
                                    firstCard.style.transition = 'box-shadow 0.25s ease, transform 0.25s ease';
                                    firstCard.style.boxShadow = '0 20px 30px rgba(99,102,241,0.12)';
                                    firstCard.style.transform = 'translateY(-6px)';
                                    setTimeout(() => {
                                        firstCard.style.boxShadow = '';
                                        firstCard.style.transform = '';
                                    }, 700);
                                }
                            } catch (e) { /* ignore */ }
                        }
                    } catch (e) { console.warn('failed to prepend created skill', e); }
                    alert('Skill offer created successfully!');
                } else {
                    alert(data.message || 'Failed to create skill');
                }
            })
            .catch(err => { 
                console.error('create offer err', err);
                alert('Error creating offer. Please try again.'); 
            })
            .finally(() => {
                submitBtn.disabled = false;
                submitBtn.innerHTML = originalText;
            });
    });

    // filters/apply
    applyFilters.addEventListener('click', function(){
        currentQuery = searchInput.value.trim();
        currentCategory = filterCategory.value;
        currentLevel = filterLevel.value;
        loadOffers(true);
    });

    loadMoreBtn && loadMoreBtn.addEventListener('click', function(){
        loadOffers(false);
    });

    // initial load
    loadOffers(true);
});