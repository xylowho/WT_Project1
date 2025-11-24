<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Register - SkillSwap</title>
        <!-- Bootstrap CSS -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <!-- Custom CSS -->
        <link href="resources/css/custom.css" rel="stylesheet">
        <style>
            .auth-wrapper {
                min-height: 100vh;
                display: flex;
                align-items: center;
                justify-content: center;
                background: linear-gradient(135deg, #F8FAFC 0%, #F0F4F8 100%);
                padding: 2rem 0;
            }
            
            .auth-container {
                width: 100%;
                max-width: 500px;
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
            
            .form-control,
            .form-select {
                padding: 0.75rem 1rem;
                border-radius: 0.5rem;
                border: 1px solid #E2E8F0;
                transition: all 0.3s ease;
            }
            
            .form-control:focus,
            .form-select:focus {
                border-color: #6366F1;
                box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
            }
            
            .btn-register {
                background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
                border: none;
                padding: 0.75rem;
                font-weight: 700;
                border-radius: 0.5rem;
                transition: all 0.3s ease;
                color: white;
                width: 100%;
            }
            
            .btn-register:hover {
                transform: translateY(-2px);
                box-shadow: 0 8px 16px rgba(99, 102, 241, 0.3);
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
            
            .success-message {
                background-color: #DCFCE7;
                color: #166534;
                padding: 0.75rem 1rem;
                border-radius: 0.5rem;
                margin-bottom: 1.5rem;
                border: 1px solid #BBF7D0;
                display: none;
            }
        </style>
    </head>

    <body>
        <div class="auth-wrapper">
            <div class="auth-container">
                <div class="auth-card">
                    <div class="auth-header">
                        <div class="brand-logo">🎓</div>
                        <h1 class="auth-title">Join SkillSwap</h1>
                        <p class="auth-subtitle">Create your account to start sharing skills</p>
                    </div>

                    <div class="error-message" id="errorMessage"></div>
                    <div class="success-message" id="successMessage"></div>

                    <form id="registerForm">
                        <div class="form-group">
                            <label for="email" class="form-label">Email Address</label>
                            <input type="email" class="form-control" id="email" name="email" required placeholder="you@example.com">
                        </div>

                        <div class="form-group">
                            <label for="fullName" class="form-label">Full Name</label>
                            <input type="text" class="form-control" id="fullName" name="fullName" required placeholder="John Doe" minlength="2">
                        </div>

                        <div class="form-group">
                            <label for="password" class="form-label">Password</label>
                            <input type="password" class="form-control" id="password" name="password" required placeholder="Enter a strong password" minlength="6">
                        </div>

                        <div class="form-group">
                            <label for="confirmPassword" class="form-label">Confirm Password</label>
                            <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" required placeholder="Confirm your password" minlength="6">
                        </div>

                        <button type="submit" class="btn btn-register">Create Account</button>
                    </form>

                    <div class="auth-footer">
                        Already have an account? <a href="login.jsp">Sign in</a>
                    </div>
                </div>
            </div>
        </div>

        <!-- Bootstrap Bundle with Popper -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>

        <script>
            document.getElementById('registerForm').addEventListener('submit', function(e) {
                e.preventDefault();

                const email = document.getElementById('email').value;
                const fullName = document.getElementById('fullName').value;
                const password = document.getElementById('password').value;
                const confirmPassword = document.getElementById('confirmPassword').value;
                const errorDiv = document.getElementById('errorMessage');
                const successDiv = document.getElementById('successMessage');

                // Validation
                if (!email || !fullName || !password || !confirmPassword) {
                    errorDiv.textContent = 'Please fill in all fields';
                    errorDiv.style.display = 'block';
                    successDiv.style.display = 'none';
                    return;
                }

                if (password !== confirmPassword) {
                    errorDiv.textContent = 'Passwords do not match';
                    errorDiv.style.display = 'block';
                    successDiv.style.display = 'none';
                    return;
                }

                if (password.length < 6) {
                    errorDiv.textContent = 'Password must be at least 6 characters';
                    errorDiv.style.display = 'block';
                    successDiv.style.display = 'none';
                    return;
                }

                const contextPath = '<%=request.getContextPath()%>';
                const registerUrl = contextPath + '/api/auth/register';

                const formData = {
                    email: email,
                    fullName: fullName,
                    password: password
                };

                fetch(registerUrl, {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json'
                        },
                        body: JSON.stringify(formData)
                    })
                    .then(response => response.json())
                    .then(data => {
                        if (data.success) {
                            successDiv.textContent = 'Account created successfully! Redirecting to login...';
                            successDiv.style.display = 'block';
                            errorDiv.style.display = 'none';
                            setTimeout(() => {
                                window.location.href = contextPath + '/login.jsp';
                            }, 2000);
                        } else {
                            errorDiv.textContent = data.message || 'Registration failed';
                            errorDiv.style.display = 'block';
                            successDiv.style.display = 'none';
                        }
                    })
                    .catch(error => {
                        console.error('Error:', error);
                        errorDiv.textContent = 'An error occurred. Please try again.';
                        errorDiv.style.display = 'block';
                        successDiv.style.display = 'none';
                    });
            });
        </script>
    </body>

    </html>