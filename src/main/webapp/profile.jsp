<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ include file="WEB-INF/views/common/header.jspf" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Profile - SkillSwap</title>
            <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
            <link href="resources/css/custom.css" rel="stylesheet">
            <style>
                .profile-header {
                    padding: 2rem 0;
                    background: linear-gradient(135deg, #F8FAFC 0%, #F0F4F8 100%);
                    border-bottom: 1px solid #E2E8F0;
                    margin-bottom: 2rem;
                }
                
                .profile-title {
                    font-size: 1.75rem;
                    font-weight: 700;
                    margin-bottom: 0;
                }
                
                .profile-card {
                    position: relative;
                }
                
                .profile-card::before {
                    content: '';
                    position: absolute;
                    top: 0;
                    left: 0;
                    right: 0;
                    height: 4px;
                    background: linear-gradient(90deg, #6366F1 0%, #8B5CF6 100%);
                    border-radius: 1rem 1rem 0 0;
                }
                
                .profile-sidebar {
                    text-align: center;
                }
                
                .profile-info {
                    margin-top: 1.5rem;
                }
                
                .profile-info h4 {
                    font-weight: 700;
                    color: #1E293B;
                    margin-bottom: 0.5rem;
                }
                
                .profile-info p {
                    color: #64748B;
                    margin-bottom: 0.25rem;
                }
                
                .form-section-title {
                    font-size: 1.25rem;
                    font-weight: 700;
                    color: #1E293B;
                    margin-bottom: 1.5rem;
                    padding-bottom: 1rem;
                    border-bottom: 2px solid #E2E8F0;
                }
                
                .save-feedback {
                    display: inline-block;
                    padding: 0.5rem 1rem;
                    background: #DCFCE7;
                    color: #166534;
                    border-radius: 0.5rem;
                    font-weight: 600;
                    margin-left: 1rem;
                }
                
                .btn-save {
                    background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
                    border: none;
                    padding: 0.75rem 2rem;
                    border-radius: 0.5rem;
                    color: white;
                    font-weight: 600;
                    transition: all 0.3s ease;
                }
                
                .btn-save:hover {
                    transform: translateY(-2px);
                    box-shadow: 0 8px 16px rgba(99, 102, 241, 0.3);
                }
            </style>
        </head>

        <body>
            <div class="profile-header">
                <div class="container">
                    <h1 class="profile-title">👤 My Profile</h1>
                </div>
            </div>

            <div class="container" style="margin-bottom: 4rem;">
                <div class="row g-4">
                    <div class="col-lg-4">
                        <div class="card profile-card">
                            <div class="card-body text-center" style="padding-top: 2rem;">
                                <div id="avatar" class="mb-3">
                                    <!-- Avatar image or initials -->
                                </div>
                                <div style="margin-top:0.5rem;">
                                    <form id="avatarForm" enctype="multipart/form-data">
                                        <input type="file" id="avatarFile" name="avatar" accept="image/*" class="form-control form-control-sm mb-2">
                                        <button type="button" id="uploadAvatarBtn" class="btn btn-outline-secondary btn-sm">Upload Avatar</button>
                                    </form>
                                </div>
                                <div class="profile-info">
                                    <h4 id="fullName">-</h4>
                                    <p id="email">-</p>
                                    <p id="university">-</p>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="col-lg-8">
                        <div class="card profile-card">
                            <div class="card-body" style="padding-top: 2rem;">
                                <h5 class="form-section-title">✏️ Edit Profile</h5>
                                <form id="profileForm">
                                    <div class="mb-3">
                                        <label for="fullNameInput" class="form-label">Full Name</label>
                                        <input type="text" id="fullNameInput" name="fullName" class="form-control" placeholder="Enter your full name">
                                    </div>
                                    <div class="mb-3">
                                        <label for="universityInput" class="form-label">University</label>
                                        <input type="text" id="universityInput" name="university" class="form-control" placeholder="e.g., MIT, Stanford">
                                    </div>
                                    <div class="mb-3">
                                        <label for="bioInput" class="form-label">Bio</label>
                                        <textarea id="bioInput" name="bio" class="form-control" rows="4" placeholder="Tell us about yourself..."></textarea>
                                    </div>
                                    <div class="d-flex align-items-center gap-2">
                                        <button type="submit" class="btn btn-save">💾 Save Changes</button>
                                        <span id="saveMsg" class="save-feedback" style="display:none">✓ Saved successfully!</span>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <%@ include file="WEB-INF/views/common/footer.jspf" %>
                <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
                <script src="resources/js/profile.js"></script>
        </body>

        </html>