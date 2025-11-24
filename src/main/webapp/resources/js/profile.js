document.addEventListener('DOMContentLoaded', function() {
    function fetchProfile() {
        fetch('/api/profile')
            .then(r => r.json())
            .then(data => {
                if (data && data.user) {
                    const u = data.user;
                    document.getElementById('fullName').innerText = u.fullName || '-';
                    document.getElementById('email').innerText = u.email || '-';
                    document.getElementById('university').innerText = u.university || '-';
                    document.getElementById('fullNameInput').value = u.fullName || '';
                    document.getElementById('universityInput').value = u.university || '';
                    document.getElementById('bioInput').value = u.bio || '';
                    // avatar initials
                    const avatarEl = document.getElementById('avatar');
                    if (u.avatarUrl) {
                        avatarEl.innerHTML = `<img src="${u.avatarUrl}" alt="avatar" style="width:96px;height:96px;border-radius:50%;object-fit:cover;">`;
                    } else {
                        const initials = u.fullName ? u.fullName.split(' ').map(s => s[0]).slice(0, 2).join('') : 'U';
                        avatarEl.innerText = initials.toUpperCase();
                    }
                } else {
                    window.location.href = '/login.jsp';
                }
            })
            .catch(err => console.error('profile fetch err', err));
    }

    fetchProfile();

    document.getElementById('profileForm').addEventListener('submit', function(e) {
        e.preventDefault();
        const payload = {
            fullName: document.getElementById('fullNameInput').value,
            university: document.getElementById('universityInput').value,
            bio: document.getElementById('bioInput').value
        };
        fetch('/api/profile', {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            })
            .then(r => r.json())
            .then(data => {
                if (data.success) {
                    document.getElementById('saveMsg').style.display = 'inline';
                    setTimeout(() => { document.getElementById('saveMsg').style.display = 'none'; }, 2000);
                    fetchProfile();
                } else {
                    alert(data.message || 'Failed to save');
                }
            })
            .catch(err => {
                console.error('save err', err);
                alert('Error saving profile');
            });
    });

    // Avatar upload
    document.getElementById('uploadAvatarBtn').addEventListener('click', function() {
        const fileInput = document.getElementById('avatarFile');
        if (!fileInput.files || fileInput.files.length === 0) { alert('Choose an image file first'); return; }
        const fd = new FormData();
        fd.append('avatar', fileInput.files[0]);
        fetch('/api/upload/avatar', { method: 'POST', body: fd })
            .then(r => r.json())
            .then(data => {
                if (data && data.success) {
                    fetchProfile();
                    alert('Avatar uploaded');
                } else {
                    alert(data.message || 'Upload failed');
                }
            }).catch(err => { console.error('upload err', err);
                alert('Upload failed'); });
    });
});