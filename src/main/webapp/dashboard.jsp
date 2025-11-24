<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ include file="WEB-INF/views/common/header.jspf" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Dashboard - SkillSwap</title>
            <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
            <link href="resources/css/custom.css" rel="stylesheet">
            <style>
                .hero {
                    padding: 3rem 0;
                }
                
                .hero h1 {
                    font-size: 2rem;
                    font-weight: 700;
                    background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
                    -webkit-background-clip: text;
                    -webkit-text-fill-color: transparent;
                    background-clip: text;
                    margin-bottom: 2rem;
                }
                
                .card-grid {
                    gap: 2rem;
                }
                
                .stat-card {
                    position: relative;
                    overflow: hidden;
                }
                
                .stat-card::before {
                    content: '';
                    position: absolute;
                    top: 0;
                    left: 0;
                    right: 0;
                    height: 4px;
                    background: linear-gradient(90deg, #6366F1 0%, #8B5CF6 100%);
                }
                
                .stat-value {
                    font-size: 2rem;
                    font-weight: 700;
                    color: #6366F1;
                    margin: 1rem 0;
                }
                
                .stat-label {
                    font-size: 0.95rem;
                    color: #64748B;
                    font-weight: 600;
                    text-transform: uppercase;
                    letter-spacing: 0.05em;
                }
                
                .action-buttons {
                    display: flex;
                    gap: 1rem;
                    flex-wrap: wrap;
                    margin-top: 2rem;
                }
                
                .action-btn {
                    padding: 0.75rem 1.5rem;
                    border-radius: 0.5rem;
                    font-weight: 600;
                    text-decoration: none;
                    transition: all 0.3s ease;
                    display: inline-flex;
                    align-items: center;
                    gap: 0.5rem;
                }
                
                .action-btn-primary {
                    background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
                    color: white;
                }
                
                .action-btn-primary:hover {
                    transform: translateY(-2px);
                    box-shadow: 0 8px 16px rgba(99, 102, 241, 0.3);
                }
                
                .action-btn-secondary {
                    background: white;
                    color: #6366F1;
                    border: 2px solid #6366F1;
                }
                
                .action-btn-secondary:hover {
                    background: #F8FAFC;
                    transform: translateY(-2px);
                }
            </style>
        </head>

        <body>
            <div class="container hero">
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                    <c:choose>
                        <c:when test="${not empty sessionScope.currentUser}">
                            <div id="greeting" class="mb-4">
                                <div>
                                    <h1>Welcome back, <span class="text-primary"><c:out value="${fn:split(sessionScope.currentUser.fullName,' ')[0]}"/></span></h1>
                                    <p class="text-muted">Ready to share your skills and learn something new?</p>
                                </div>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div id="greeting" class="mb-4">
                                <!-- Greeting populated by JS -->
                            </div>
                        </c:otherwise>
                    </c:choose>

                    <div class="row card-grid">
                        <div class="col-12 col-md-6 col-lg-4">
                            <div class="card stat-card">
                                <div class="card-body">
                                    <div class="stat-label">💰 Your Credits</div>
                                    <div id="credits" class="stat-value">0</div>
                                    <p class="card-text text-muted">Available for trading</p>
                                </div>
                            </div>
                        </div>
                        <div class="col-12 col-md-6 col-lg-4">
                            <div class="card stat-card">
                                <div class="card-body">
                                    <div class="stat-label">📚 Skills Offered</div>
                                    <div class="stat-value">0</div>
                                    <p class="card-text text-muted">Waiting to be discovered</p>
                                </div>
                            </div>
                        </div>
                        <!-- Pending Requests stat removed (Requests feature disabled) -->
                    </div>

                    <div class="action-buttons">
                        <a href="<%=request.getContextPath()%>/offers.jsp" class="action-btn action-btn-primary">
                        ➕ Offer a Skill
                    </a>
                        <a href="<%=request.getContextPath()%>/offers.jsp" class="action-btn action-btn-secondary">
                        🔄 Browse Skills
                    </a>
                    </div>
            </div>

            <%@ include file="WEB-INF/views/common/footer.jspf" %>
                <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
                <script>
                    // Fetch current user data from API and render greeting
                    const contextPath = '<%=request.getContextPath()%>';
                    fetch(contextPath + '/api/dashboard')
                        .then(resp => resp.json())
                        .then(data => {
                            if (data && data.user) {
                                const user = data.user;
                                const greeting = document.getElementById('greeting');
                                greeting.innerHTML = `
                                    <div>
                                        <h1>Welcome back <span class="text-primary">${user.fullName}</span></h1>
                                        <p class="text-muted">Ready to share your skills and learn something new?</p>
                                    </div>
                                `;
                                document.getElementById('credits').innerText = user.credits;
                            } else {
                                document.getElementById('greeting').innerHTML = `
                                    <div>
                                        <h1>Welcome to <span class="text-primary">SkillSwap</span> 🎓</h1>
                                        <p class="text-muted">Connect with learners and share your expertise</p>
                                    </div>
                                `;
                            }
                        })
                        .catch(err => {
                            console.error('Dashboard API error', err);
                            document.getElementById('greeting').innerHTML = `
                                <div>
                                    <h1>Welcome to <span class="text-primary">SkillSwap</span> 🎓</h1>
                                    <p class="text-muted">Connect with learners and share your expertise</p>
                                </div>
                            `;
                        });
                </script>
        </body>

        </html>