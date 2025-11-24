document.addEventListener('DOMContentLoaded', function() {
    window.openReviewModal = function(skillId, skillTitle) {
        document.getElementById('reviewSkillId').value = skillId;
        document.getElementById('reviewComment').value = '';
        document.getElementById('reviewRating').value = '5';
        document.getElementById('reviewModalLabel').textContent = `✍️ Leave a Review for ${skillTitle}`;
        const modalEl = document.getElementById('reviewModal');
        const modal = bootstrap.Modal.getInstance(modalEl) || new bootstrap.Modal(modalEl);
        modal.show();
    };

    document.getElementById('submitReview').addEventListener('click', function() {
        const skillId = document.getElementById('reviewSkillId').value;
        const rating = parseInt(document.getElementById('reviewRating').value, 10);
        const comment = document.getElementById('reviewComment').value;
        if (!skillId || !rating) { alert('Missing required fields'); return; }
        const payload = { skillId: skillId, rating: rating, comment: comment };
        const contextPath = window.location.pathname.split('/').slice(0, 2).join('/');
        fetch(contextPath + '/api/ratings', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        }).then(r => r.json()).then(data => {
            // close modal
            const modalEl = document.getElementById('reviewModal');
            const modal = bootstrap.Modal.getInstance(modalEl) || new bootstrap.Modal(modalEl);
            modal.hide();
            // refresh offers/skills list
            if (window.loadOffers) window.loadOffers();
            alert('Thanks for your review!');
        }).catch(err => {
            console.error('submit review err', err);
            alert('Failed to submit review');
        });
    });
});