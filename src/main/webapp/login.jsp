<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Login - SkillSwap</title>
        <!-- Bootstrap CSS -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css">
        <!-- Custom CSS -->
        <link href="resources/css/custom.css" rel="stylesheet">
        <style>
            .auth-wrapper {
                min-height: 100vh;
                display: flex;
                align-items: center;
                justify-content: center;
                background: linear-gradient(135deg, #F8FAFC 0%, #F0F4F8 100%);
            }
            
            .auth-container {
                width: 100%;
                max-width: 420px;
                padding: 2rem;
            }
            
            .auth-card {
                background: white;
                border-radius: 1rem;
                box-shadow: 0 20px 25px rgba(0, 0, 0, 0.1);
                padding: 2.5rem;
                border: 1px solid #E2E8F0;
            }
            
            .auth-header {
                text-align: center;
                margin-bottom: 2rem;
            }
            
            .brand-logo {
                font-size: 2.5rem;
                margin-bottom: 1rem;
            }
            
            .auth-title {
                font-size: 1.75rem;
                font-weight: 700;
                color: #1E293B;
                margin-bottom: 0.5rem;
            }
            
            .auth-subtitle {
                color: #64748B;
                font-size: 0.95rem;
                margin-bottom: 2rem;
            }
            
            .form-group {
                margin-bottom: 1.5rem;
            }
            
            .form-label {
                font-weight: 600;
                margin-bottom: 0.5rem;
                color: #1E293B;
            }
            
            .form-control {
                padding: 0.75rem 1rem;
                border-radius: 0.5rem;
                border: 1px solid #E2E8F0;
                transition: all 0.3s ease;
            }
            
            .form-control:focus {
                border-color: #6366F1;
                box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
            }
            
            .btn-login {
                background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
                border: none;
                padding: 0.75rem;
                font-weight: 700;
                border-radius: 0.5rem;
                transition: all 0.3s ease;
                color: white;
                width: 100%;
            }
            
            .btn-login:hover {
                transform: translateY(-2px);
                box-shadow: 0 8px 16px rgba(99, 102, 241, 0.3);
            }
            
            .form-check {
                margin-bottom: 1.5rem;
            }
            
            .auth-footer {
                text-align: center;
                margin-top: 2rem;
                padding-top: 1.5rem;
                border-top: 1px solid #E2E8F0;
            }
            
            .auth-footer a {
                color: #6366F1;
                text-decoration: none;
                font-weight: 600;
                transition: color 0.3s ease;
            }
            
            .auth-footer a:hover {
                color: #4F46E5;
            }
            
            .error-message {
                background-color: #FEE2E2;
                color: #991B1B;
                padding: 0.75rem 1rem;
                border-radius: 0.5rem;
                margin-bottom: 1.5rem;
                border: 1px solid #FECACA;
                display: none;
            }
        </style>
    </head>

    <body>
        <div class="auth-wrapper">
            <div class="auth-container">
                <div class="auth-card">
                    <div class="auth-header">
                        <div class="brand-logo"><i class="bi bi-mortarboard-fill" style="font-size:2.5rem;color:#334155"></i></div>
                        <h1 class="auth-title">SkillSwap</h1>
                        <p class="auth-subtitle">Share your skills, learn new ones</p>
                    </div>

                    <div class="error-message" id="errorMessage"></div>

                    <form id="loginForm">
                        <div class="form-group">
                            <label for="email" class="form-label">Email Address</label>
                            <input type="email" class="form-control" id="email" name="email" required placeholder="you@example.com">
                        </div>
                        <div class="form-group">
                            <label for="password" class="form-label">Password</label>
                            <input type="password" class="form-control" id="password" name="password" required placeholder="Enter your password">
                        </div>
                        <div class="form-check">
                            <input type="checkbox" class="form-check-input" id="rememberMe" name="rememberMe">
                            <label class="form-check-label" for="rememberMe">Remember me</label>
                        </div>
                        <button type="submit" class="btn btn-login">Sign In</button>
                    </form>

                    <div class="auth-footer">
                        Don't have an account? <a href="register.jsp">Create one</a>
                    </div>
                </div>
            </div>
        </div>

        <!-- Bootstrap Bundle with Popper -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
        <script>
            document.getElementById('loginForm').addEventListener('submit', function(e) {
                e.preventDefault();

                const formData = {
                    email: document.getElementById('email').value,
                    password: document.getElementById('password').value,
                    rememberMe: document.getElementById('rememberMe').checked
                };

                // Use absolute path with context
                const contextPath = '<%=request.getContextPath()%>';
                const loginUrl = contextPath + '/api/auth/login';

                console.log('Logging in to:', loginUrl);
                console.log('Form data:', formData);

                fetch(loginUrl, {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json'
                        },
                        body: JSON.stringify(formData)
                    })
                    .then(response => {
                        console.log('Response status:', response.status);
                        return response.json();
                    })
                    .then(data => {
                        console.log('Response data:', data);
                        if (data.success) {
                            window.location.href = contextPath + '/dashboard.jsp';
                        } else {
                            const errorDiv = document.getElementById('errorMessage');
                            errorDiv.textContent = data.message || 'Login failed';
                            errorDiv.style.display = 'block';
                        }
                    })
                    .catch(error => {
                        console.error('Error:', error);
                        const errorDiv = document.getElementById('errorMessage');
                        errorDiv.textContent = 'An error occurred. Please try again.';
                        errorDiv.style.display = 'block';
                    });
            });
        </script>
    </body>

    </html>