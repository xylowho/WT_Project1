<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ include file="WEB-INF/views/common/header.jspf" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Leaderboard - SkillSwap</title>
            <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
            <link href="resources/css/custom.css" rel="stylesheet">
            <style>
                .page-header {
                    padding: 2rem 0;
                    background: linear-gradient(135deg, #F8FAFC 0%, #F0F4F8 100%);
                    border-bottom: 1px solid #E2E8F0;
                    margin-bottom: 2rem;
                }
                
                .page-title {
                    font-size: 1.75rem;
                    font-weight: 700;
                    margin-bottom: 0;
                }
                
                .leaderboard-tabs {
                    margin-bottom: 2rem;
                }
                
                .leaderboard-card {
                    background: white;
                    border-radius: 0.75rem;
                    overflow: hidden;
                    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
                    margin-bottom: 2rem;
                }
                
                .rank-item {
                    display: flex;
                    align-items: center;
                    padding: 1rem;
                    border-bottom: 1px solid #E2E8F0;
                    transition: all 0.3s ease;
                    animation: slideIn 0.5s ease-out;
                }
                
                .rank-item:hover {
                    background: #F8FAFC;
                    transform: translateX(4px);
                }
                
                .rank-item:last-child {
                    border-bottom: none;
                }
                
                .rank-badge {
                    min-width: 50px;
                    height: 50px;
                    border-radius: 50%;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    font-weight: 700;
                    color: white;
                    font-size: 1.25rem;
                    margin-right: 1rem;
                }
                
                .rank-1 {
                    background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
                }
                
                .rank-2 {
                    background: linear-gradient(135deg, #C0C0C0 0%, #A9A9A9 100%);
                }
                
                .rank-3 {
                    background: linear-gradient(135deg, #CD7F32 0%, #8B4513 100%);
                }
                
                .rank-default {
                    background: linear-gradient(135deg, #6366F1 0%, #4F46E5 100%);
                }
                
                .rank-info {
                    flex: 1;
                }
                
                .rank-name {
                    font-weight: 600;
                    margin-bottom: 0.25rem;
                    font-size: 1.1rem;
                }
                
                .rank-title {
                    font-size: 0.875rem;
                    color: #64748B;
                    margin-bottom: 0.25rem;
                }
                
                .rank-stats {
                    font-size: 0.875rem;
                    color: #94A3B8;
                }
                
                .rank-score {
                    text-align: right;
                    min-width: 120px;
                }
                
                .score-value {
                    font-weight: 700;
                    font-size: 1.25rem;
                    color: #1E293B;
                    margin-bottom: 0.25rem;
                }
                
                .score-label {
                    font-size: 0.75rem;
                    color: #94A3B8;
                    text-transform: uppercase;
                    letter-spacing: 0.05em;
                }
                
                .crown {
                    display: inline-block;
                    margin-right: 0.5rem;
                    font-size: 1.5rem;
                }
                
                .filter-section {
                    background: white;
                    padding: 1.5rem;
                    border-radius: 0.75rem;
                    margin-bottom: 2rem;
                    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
                }
            </style>
        </head>

        <body>
            <div class="container mt-5">
                <div class="page-header">
                    <div class="container">
                        <h1 class="page-title">🏆 Leaderboard</h1>
                        <p class="text-muted mt-2">Top performers in the SkillSwap community</p>
                    </div>
                </div>

                <div class="container">
                    <div class="filter-section">
                        <h5 class="mb-3">Filter by Category</h5>
                        <div class="btn-group" role="group" aria-label="Leaderboard filters">
                            <button type="button" class="btn btn-outline-primary active filter-btn" data-filter="all" aria-pressed="true">All</button>
                            <button type="button" class="btn btn-outline-primary filter-btn" data-filter="credits" aria-pressed="false">Credits Earned</button>
                            <button type="button" class="btn btn-outline-primary filter-btn" data-filter="skills" aria-pressed="false">Skills Offered</button>
                            <button type="button" class="btn btn-outline-primary filter-btn" data-filter="rating" aria-pressed="false">Top Rated</button>
                        </div>
                    </div>

                    <!-- Credits Leaderboard -->
                    <div class="leaderboard-card" id="creditsBoard">
                        <div class="p-3 bg-light border-bottom">
                            <h5 class="mb-0">💰 Credits Earned</h5>
                        </div>
                        <div id="creditsList"></div>
                    </div>

                    <!-- Skills Leaderboard -->
                    <div class="leaderboard-card" id="skillsBoard">
                        <div class="p-3 bg-light border-bottom">
                            <h5 class="mb-0">⭐ Skills Offered</h5>
                        </div>
                        <div id="skillsList"></div>
                    </div>

                    <!-- Rating Leaderboard -->
                    <div class="leaderboard-card" id="ratingBoard">
                        <div class="p-3 bg-light border-bottom">
                            <h5 class="mb-0">🌟 Top Rated Users</h5>
                        </div>
                        <div id="ratingList"></div>
                    </div>

                    <!-- User Achievements -->
                    <div class="leaderboard-card">
                        <div class="p-3 bg-light border-bottom">
                            <h5 class="mb-0">🎖️ Your Achievements</h5>
                        </div>
                        <div id="achievementsList" class="p-3">
                            <p class="text-muted">Loading your achievements...</p>
                        </div>
                    </div>
                </div>
            </div>

            <script>
                const contextPath = window.__CONTEXT_PATH__ || '';
                let leaderboardData = {
                    credits: [],
                    skills: [],
                    rating: []
                };

                async function loadLeaderboard() {
                    try {
                        const response = await fetch(`${contextPath}/api/leaderboard`);
                        if (!response.ok) throw new Error('Failed to load leaderboard');
                        leaderboardData = await response.json();
                        renderLeaderboard('all');
                    } catch (error) {
                        console.error('Error loading leaderboard:', error);
                        document.getElementById('creditsList').innerHTML = '<div class="alert alert-danger m-3">Failed to load leaderboard</div>';
                    }
                }

                function renderLeaderboard(filter) {
                    if (filter === 'all' || filter === 'credits') renderCredits();
                    if (filter === 'all' || filter === 'skills') renderSkills();
                    if (filter === 'all' || filter === 'rating') renderRating();
                }

                function escapeHtml(str) {
                    if (!str) return '';
                    return ('' + str).replace(/[&<>"']/g, function(m) {
                        return ({
                            '&': '&amp;',
                            '<': '&lt;',
                            '>': '&gt;',
                            '"': '&quot;',
                            "'": '&#39;'
                        })[m];
                    });
                }

                function renderCredits() {
                    var html = leaderboardData.credits.map(function(user, idx) {
                        var badge = idx === 0 ? 'rank-1' : idx === 1 ? 'rank-2' : idx === 2 ? 'rank-3' : 'rank-default';
                        var crown = '';
                        if (idx < 3) {
                            if (idx === 0) crown = '<span class="crown">👑</span>';
                            else if (idx === 1) crown = '<span class="crown">🥈</span>';
                            else crown = '<span class="crown">🥉</span>';
                        }
                        var name = escapeHtml(user.fullName || user.username || '');
                        return '<div class="rank-item">' +
                            '<div class="rank-badge ' + badge + '">' + (idx + 1) + '</div>' +
                            '<div class="rank-info">' +
                            '<div class="rank-name">' + crown + name + '</div>' +
                            '<div class="rank-stats">' + (user.skillsOffered || 0) + ' skills | ' + (user.reviews || 0) + ' reviews</div>' +
                            '</div>' +
                            '<div class="rank-score">' +
                            '<div class="score-value">' + (user.creditsEarned || 0) + '</div>' +
                            '<div class="score-label">Credits</div>' +
                            '</div>' +
                            '</div>';
                    }).join('');
                    document.getElementById('creditsList').innerHTML = html || '<div class="p-3 text-muted">No data available</div>';
                }

                function renderSkills() {
                    var html = leaderboardData.skills.map(function(user, idx) {
                        var badge = idx === 0 ? 'rank-1' : idx === 1 ? 'rank-2' : idx === 2 ? 'rank-3' : 'rank-default';
                        var crown = '';
                        if (idx < 3) {
                            if (idx === 0) crown = '<span class="crown">👑</span>';
                            else if (idx === 1) crown = '<span class="crown">🥈</span>';
                            else crown = '<span class="crown">🥉</span>';
                        }
                        var name = escapeHtml(user.fullName || user.username || '');
                        return '<div class="rank-item">' +
                            '<div class="rank-badge ' + badge + '">' + (idx + 1) + '</div>' +
                            '<div class="rank-info">' +
                            '<div class="rank-name">' + crown + name + '</div>' +
                            '<div class="rank-stats">' + ((user.averageRating || 0)) + ' ⭐ | ' + (user.reviews || 0) + ' reviews</div>' +
                            '</div>' +
                            '<div class="rank-score">' +
                            '<div class="score-value">' + (user.skillsOffered || 0) + '</div>' +
                            '<div class="score-label">Skills</div>' +
                            '</div>' +
                            '</div>';
                    }).join('');
                    document.getElementById('skillsList').innerHTML = html || '<div class="p-3 text-muted">No data available</div>';
                }

                function renderRating() {
                    var html = leaderboardData.rating.map(function(user, idx) {
                        var badge = idx === 0 ? 'rank-1' : idx === 1 ? 'rank-2' : idx === 2 ? 'rank-3' : 'rank-default';
                        var crown = '';
                        if (idx < 3) {
                            if (idx === 0) crown = '<span class="crown">👑</span>';
                            else if (idx === 1) crown = '<span class="crown">🥈</span>';
                            else crown = '<span class="crown">🥉</span>';
                        }
                        var name = escapeHtml(user.fullName || user.username || '');
                        var avg = (user.averageRating || 0);
                        return '<div class="rank-item">' +
                            '<div class="rank-badge ' + badge + '">' + (idx + 1) + '</div>' +
                            '<div class="rank-info">' +
                            '<div class="rank-name">' + crown + name + '</div>' +
                            '<div class="rank-stats">' + (user.skillsOffered || 0) + ' skills | ' + (user.creditsEarned || 0) + ' credits earned</div>' +
                            '</div>' +
                            '<div class="rank-score">' +
                            '<div class="score-value">' + (avg.toFixed ? avg.toFixed(1) : avg) + '</div>' +
                            '<div class="score-label">Rating</div>' +
                            '</div>' +
                            '</div>';
                    }).join('');
                    document.getElementById('ratingList').innerHTML = html || '<div class="p-3 text-muted">No data available</div>';
                }

                // Filter buttons
                document.querySelectorAll('.filter-btn').forEach(btn => {
                    btn.addEventListener('click', function() {
                        document.querySelectorAll('.filter-btn').forEach(b => {
                            b.classList.remove('active');
                            b.setAttribute('aria-pressed', 'false');
                        });
                        this.classList.add('active');
                        this.setAttribute('aria-pressed', 'true');
                        renderLeaderboard(this.dataset.filter);
                    });
                });

                // Load on page load
                document.addEventListener('DOMContentLoaded', loadLeaderboard);
            </script>
        </body>

        </html>