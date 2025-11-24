<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ include file="WEB-INF/views/common/header.jspf" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Requests Removed</title>
        </head>

        <body>
            <div class="container mt-4">
                <div class="alert alert-info">The Requests feature has been removed. You are being redirected to Offers.</div>
            </div>
            <script>
                // Redirect to offers page
                (function() {
                    const ctx = window.__CONTEXT_PATH__ || '';
                    setTimeout(function() {
                        window.location.href = (ctx ? ctx : '') + '/offers.jsp';
                    }, 700);
                })();
            </script>
        </body>

        </html>
        flex: 1; padding: 1rem; display: flex; flex-direction: column } .skill-description { color: #64748B; margin-bottom: 0.75rem; flex: 1 } .skill-footer { display: flex; justify-content: space-between; align-items: center; padding-top: 0.75rem; border-top:
        1px solid #E2E8F0; margin-top: 0.75rem }
        </style>
        </head>

        <body>
            <div class="container py-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <div>
                        <h1 class="h3">🔎 Skill Requests</h1>
                        <p class="text-muted">Post a request for help and offer credits.</p>
                    </div>
                    <button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#requestModal">➕ Create Request</button>
                </div>

                <div class="mb-3">
                    <div class="row g-2">
                        <div class="col-md-6">
                            <input id="searchInput" class="form-control" placeholder="Search requests..." aria-label="Search requests" />
                        </div>
                        <div class="col-md-2 d-grid">
                            <button id="applySearch" class="btn btn-outline-primary">Search</button>
                        </div>
                    </div>
                </div>

                <div id="requestsGrid" class="row g-4"></div>
                <section id="loadMoreContainer" class="text-center mb-4" style="display:none;">
                    <button id="loadMoreBtn" class="btn btn-secondary">Load more</button>
                </section>
                <output id="emptyState" class="empty-state" style="display: none;" aria-live="polite">
                    <div class="empty-state-icon">📭</div>
                    <div class="empty-state-title">No Requests Yet</div>
                    <p style="margin-bottom: 2rem;">Be the first to ask for help!</p>
                    <button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#requestModal">➕ Create Request</button>
                </output>

                <script>
                    // expose current user id to client (if logged in)
                    window.__CURRENT_USER_ID__ = '<c:out value="${sessionScope.currentUser != null ? sessionScope.currentUser.id : '
                    '}" />';
                </script>

                <!-- Create Request Modal -->
                <div class="modal fade" id="requestModal" tabindex="-1" aria-hidden="true">
                    <div class="modal-dialog modal-lg">
                        <div class="modal-content">
                            <div class="modal-header">
                                <h5 class="modal-title">📣 Create a Skill Request</h5>
                                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                            </div>
                            <div class="modal-body">
                                <form id="requestForm">
                                    <div class="mb-3">
                                        <label for="reqTitle" class="form-label">Title *</label>
                                        <input id="reqTitle" class="form-control" required />
                                    </div>
                                    <div class="mb-3">
                                        <label for="reqDescription" class="form-label">Description</label>
                                        <textarea id="reqDescription" class="form-control" rows="4"></textarea>
                                    </div>
                                    <div class="row">
                                        <div class="col-md-4 mb-3">
                                            <label for="reqCredits" class="form-label">Credits Offered</label>
                                            <input id="reqCredits" type="number" class="form-control" min="0" />
                                        </div>
                                        <div class="col-md-4 mb-3">
                                            <label for="reqDate" class="form-label">Preferred Date</label>
                                            <input id="reqDate" type="date" class="form-control" />
                                        </div>
                                        <div class="col-md-4 mb-3">
                                            <label for="reqTime" class="form-label">Preferred Time</label>
                                            <input id="reqTime" type="time" class="form-control" />
                                        </div>
                                    </div>
                                </form>
                            </div>
                            <div class="modal-footer">
                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                                <button type="button" id="submitRequest" class="btn btn-primary">Create Request</button>
                            </div>
                        </div>
                    </div>
                </div>

                <%@ include file="WEB-INF/views/common/footer.jspf" %>
                    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
                    <script src="resources/js/requests.js"></script>
            </div>
        </body>

        </html>