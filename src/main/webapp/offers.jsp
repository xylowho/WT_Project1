<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ include file="WEB-INF/views/common/header.jspf" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Offers - SkillSwap</title>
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
                    font-size: 2rem;
                    font-weight: 700;
                    margin-bottom: 0.5rem;
                }
                
                .page-subtitle {
                    color: #64748B;
                }
                
                .skill-card {
                    transition: all 0.3s ease;
                    height: 100%;
                    display: flex;
                    flex-direction: column;
                }
                
                .skill-card:hover {
                    transform: translateY(-8px);
                    box-shadow: 0 20px 25px rgba(0, 0, 0, 0.1);
                }
                
                .skill-header {
                    padding: 1.5rem;
                    border-bottom: 1px solid #E2E8F0;
                }
                
                .skill-title {
                    font-size: 1.25rem;
                    font-weight: 700;
                    margin-bottom: 0.5rem;
                }
                
                .skill-meta {
                    display: flex;
                    gap: 0.75rem;
                    flex-wrap: wrap;
                    margin-top: 0.75rem;
                }
                
                .meta-badge {
                    display: inline-flex;
                    align-items: center;
                    gap: 0.25rem;
                    padding: 0.25rem 0.75rem;
                    background: linear-gradient(135deg, #F0F4F8, #E2E8F0);
                    border-radius: 9999px;
                    font-size: 0.85rem;
                    color: #475569;
                    font-weight: 500;
                }
                
                .skill-body {
                    flex: 1;
                    padding: 1.5rem;
                    display: flex;
                    flex-direction: column;
                }
                
                .skill-description {
                    color: #64748B;
                    margin-bottom: 1rem;
                    flex: 1;
                }
                
                .skill-footer {
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    padding-top: 1rem;
                    border-top: 1px solid #E2E8F0;
                    margin-top: 1rem;
                }
                
                .skill-rate {
                    font-size: 1.5rem;
                    font-weight: 700;
                    color: #6366F1;
                }
                
                .btn-request {
                    background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
                    border: none;
                    padding: 0.5rem 1.25rem;
                    border-radius: 0.5rem;
                    color: white;
                    font-weight: 600;
                    transition: all 0.3s ease;
                    cursor: pointer;
                }
                
                .btn-request:hover {
                    transform: translateY(-2px);
                    box-shadow: 0 8px 16px rgba(99, 102, 241, 0.3);
                }
                
                .empty-state {
                    text-align: center;
                    padding: 4rem 2rem;
                    color: #64748B;
                }
                
                .empty-state-icon {
                    font-size: 4rem;
                    margin-bottom: 1rem;
                }
                
                .empty-state-title {
                    font-size: 1.5rem;
                    font-weight: 700;
                    color: #1E293B;
                    margin-bottom: 0.5rem;
                }
            </style>
        </head>

        <body>
            <div class="page-header">
                <div class="container">
                    <div class="d-flex justify-content-between align-items-center">
                        <div>
                            <h1 class="page-title">📚 Skill Offers</h1>
                            <p class="page-subtitle">Browse and offer your skills to the community</p>
                        </div>
                        <button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#offerModal">
                        <span aria-label="create">➕</span> Offer a Skill
                    </button>
                    </div>
                </div>
            </div>
            <div class="container">
                <div class="mb-4">
                    <fieldset>
                        <legend class="visually-hidden">Search and Filter Offers</legend>
                        <div class="row g-2 align-items-center">
                            <div class="col-md-5">
                                <label for="searchInput" class="form-label">Search</label>
                                <input id="searchInput" class="form-control" placeholder="Search skills, descriptions, tags..." aria-label="Search skills" />
                            </div>
                            <div class="col-md-3">
                                <label for="filterCategory" class="form-label">Category</label>
                                <select id="filterCategory" class="form-select" aria-label="Filter by category">
                                    <option value="">All categories</option>
                                    <option value="academic">Academic</option>
                                    <option value="creative">Creative</option>
                                    <option value="technical">Technical</option>
                                    <option value="language">Language</option>
                                    <option value="sport">Sport</option>
                                    <option value="music">Music</option>
                                    <option value="other">Other</option>
                                </select>
                            </div>
                            <div class="col-md-2">
                                <label for="filterLevel" class="form-label">Level</label>
                                <select id="filterLevel" class="form-select" aria-label="Filter by skill level">
                                    <option value="">Any level</option>
                                    <option value="beginner">Beginner</option>
                                    <option value="intermediate">Intermediate</option>
                                    <option value="advanced">Advanced</option>
                                    <option value="expert">Expert</option>
                                </select>
                            </div>
                            <div class="col-md-2 d-grid">
                                <label for="applyFilters" class="form-label">&nbsp;</label>
                                <button id="applyFilters" class="btn btn-outline-primary" aria-label="Apply filters">Apply</button>
                            </div>
                        </div>
                    </fieldset>
                </div>

                <section id="offersGrid" class="row g-4" style="margin-bottom: 1.5rem;" aria-label="Available skills">
                    <!-- Skill cards inserted here -->
                </section>

                <section id="loadMoreContainer" class="text-center mb-4" style="display:none;" aria-label="Pagination">
                    <button id="loadMoreBtn" class="btn btn-secondary" aria-label="Load more skills">Load more</button>
                </section>

                <output id="emptyState" class="empty-state" style="display: none;" aria-live="polite">
                    <div class="empty-state-icon">📭</div>
                    <div class="empty-state-title">No Skills Available Yet</div>
                    <p style="margin-bottom: 2rem;">Be the first to offer your skills!</p>
                    <button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#offerModal">
                        ➕ Offer a Skill
                    </button>
                </div>
            </div>

            <!-- Offer Modal -->
            <div class="modal fade" id="offerModal" tabindex="-1" aria-labelledby="offerModalLabel" aria-hidden="true">
                <div class="modal-dialog modal-lg">
                    <div class="modal-content">
                        <div class="modal-header">
                            <h5 class="modal-title" id="offerModalLabel">📝 Create a New Skill Offer</h5>
                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                        </div>
                        <div class="modal-body" style="padding: 2rem;">
                            <form id="offerForm">
                                <div class="mb-3">
                                    <label for="title" class="form-label">Skill Title *</label>
                                    <input type="text" id="title" name="title" class="form-control" placeholder="e.g., Python Programming" required>
                                </div>
                                <div class="mb-3">
                                    <label for="description" class="form-label">Description *</label>
                                    <textarea id="description" name="description" class="form-control" rows="4" placeholder="Describe what you'll teach..." required></textarea>
                                </div>
                                <div class="row">
                                    <div class="col-md-6">
                                        <div class="mb-3">
                                            <label for="category" class="form-label">Category *</label>
                                            <select id="category" name="category" class="form-select" required>
                                                <option value="">Select a category</option>
                                                <option value="academic">Academic</option>
                                                <option value="creative">Creative</option>
                                                <option value="technical">Technical</option>
                                                <option value="language">Language</option>
                                                <option value="sport">Sport</option>
                                                <option value="music">Music</option>
                                                <option value="other">Other</option>
                                            </select>
                                        </div>
                                    </div>
                                    <div class="col-md-6">
                                        <div class="mb-3">
                                            <label for="skillLevel" class="form-label">Your Level *</label>
                                            <select id="skillLevel" name="skillLevel" class="form-select" required>
                                                <option value="">Select level</option>
                                                <option value="beginner">Beginner</option>
                                                <option value="intermediate">Intermediate</option>
                                                <option value="advanced">Advanced</option>
                                                <option value="expert">Expert</option>
                                            </select>
                                        </div>
                                    </div>
                                </div>
                                <div class="mb-3">
                                    <label for="hourlyRate" class="form-label">Hourly Rate (credits) *</label>
                                    <input type="number" id="hourlyRate" name="hourlyRate" class="form-control" min="1" placeholder="10" required>
                                </div>
                                <div class="mb-3">
                                    <label for="tags" class="form-label">Tags (comma separated)</label>
                                    <input type="text" id="tags" name="tags" class="form-control" placeholder="e.g., web development, beginner-friendly, async">
                                </div>
                            </form>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                            <button type="button" id="submitOffer" class="btn btn-primary">Create Offer</button>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Review Modal -->
            <div class="modal fade" id="reviewModal" tabindex="-1" aria-labelledby="reviewModalLabel" aria-hidden="true">
                <div class="modal-dialog">
                    <div class="modal-content">
                        <div class="modal-header">
                            <h5 class="modal-title" id="reviewModalLabel">✍️ Leave a Review</h5>
                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                        </div>
                        <div class="modal-body">
                            <form id="reviewForm">
                                <input type="hidden" id="reviewSkillId">
                                <div class="mb-3">
                                    <label for="reviewRating" class="form-label">Rating</label>
                                    <select id="reviewRating" class="form-select">
                                        <option value="5">5 - Excellent</option>
                                        <option value="4">4 - Very Good</option>
                                        <option value="3">3 - Good</option>
                                        <option value="2">2 - Fair</option>
                                        <option value="1">1 - Poor</option>
                                    </select>
                                </div>
                                <div class="mb-3">
                                    <label for="reviewComment" class="form-label">Comment</label>
                                    <textarea id="reviewComment" class="form-control" rows="4" placeholder="Share your thoughts..."></textarea>
                                </div>
                            </form>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                            <button type="button" id="submitReview" class="btn btn-primary">Submit Review</button>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Skill Detail Modal (shows full reviews) -->
            <div class="modal fade" id="skillDetailModal" tabindex="-1" aria-labelledby="skillDetailModalLabel" aria-hidden="true">
                <div class="modal-dialog modal-lg modal-dialog-scrollable">
                    <div class="modal-content">
                        <div class="modal-header">
                            <h5 class="modal-title" id="skillDetailModalLabel">Skill Details</h5>
                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                        </div>
                        <div class="modal-body">
                            <div id="skillDetailContent">
                                <h4 id="detailTitle">Skill</h4>
                                <p id="detailDescription" class="text-muted"></p>
                                <div id="detailMeta" style="margin-bottom:1rem;color:#64748B;"></div>
                                <hr />
                                <h6>Reviews</h6>
                                <div id="reviewsList">
                                    <div class="text-muted">Loading reviews...</div>
                                </div>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                            <button type="button" class="btn btn-primary" onclick="openReviewModal(currentDetailSkillId, currentDetailTitle)">Leave a Review</button>
                        </div>
                    </div>
                </div>
            </div>

            <%@ include file="WEB-INF/views/common/footer.jspf" %>
                <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
                <script src="resources/js/reviews.js"></script>
                <script src="resources/js/offers.js"></script>
        </body>

        </html>