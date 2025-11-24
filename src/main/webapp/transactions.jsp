<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ include file="WEB-INF/views/common/header.jspf" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Transactions - SkillSwap</title>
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
                
                .section-title {
                    font-size: 1.25rem;
                    font-weight: 700;
                    color: #1E293B;
                    margin-bottom: 1.5rem;
                    padding-bottom: 1rem;
                    border-bottom: 2px solid #E2E8F0;
                }
                
                .request-card {
                    background: linear-gradient(135deg, #F8FAFC 0%, #F0F4F8 100%);
                    border: 1px solid #E2E8F0;
                    border-radius: 1rem;
                    padding: 2rem;
                    margin-bottom: 2rem;
                }
                
                .request-grid {
                    display: grid;
                    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
                    gap: 1rem;
                    margin-bottom: 1.5rem;
                }
                
                .form-group-item {
                    .form-group-item {
                        display: flex;
                        flex-direction: column;
                    }
                    .form-group-item label {
                        font-weight: 600;
                        margin-bottom: 0.5rem;
                        color: #1E293B;
                    }
                    .btn-request {
                        background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
                        border: none;
                        padding: 0.75rem 2rem;
                        border-radius: 0.5rem;
                        color: white;
                        font-weight: 600;
                        transition: all 0.3s ease;
                    }
                    .btn-request:hover {
                        transform: translateY(-2px);
                        box-shadow: 0 8px 16px rgba(99, 102, 241, 0.3);
                    }
                    .transaction-item {
                        background: white;
                        border: 1px solid #E2E8F0;
                        border-radius: 0.75rem;
                        padding: 1.5rem;
                        margin-bottom: 1rem;
                        transition: all 0.3s ease;
                    }
                    .transaction-item:hover {
                        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
                    }
                    .transaction-header {
                        display: flex;
                        justify-content: space-between;
                        align-items: center;
                        margin-bottom: 1rem;
                    }
                    .transaction-status {
                        display: inline-block;
                        padding: 0.5rem 1rem;
                        border-radius: 9999px;
                        font-size: 0.875rem;
                        font-weight: 600;
                    }
                    .status-pending {
                        background: #FEF3C7;
                        color: #92400E;
                    }
                    .status-accepted {
                        background: #DBEAFE;
                        color: #1E40AF;
                    }
                    .status-completed {
                        background: #DCFCE7;
                        color: #166534;
                    }
                    .status-rejected {
                        background: #FEE2E2;
                        color: #991B1B;
                    }
                    .transaction-details {
                        display: grid;
                        grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
                        gap: 1rem;
                        margin: 1rem 0;
                        padding: 1rem 0;
                        border-top: 1px solid #E2E8F0;
                        border-bottom: 1px solid #E2E8F0;
                    }
                    .detail-item {
                        display: flex;
                        flex-direction: column;
                    }
                    .detail-label {
                        font-size: 0.875rem;
                        color: #64748B;
                        font-weight: 600;
                        margin-bottom: 0.25rem;
                    }
                    .detail-value {
                        font-size: 1rem;
                        font-weight: 600;
                        color: #1E293B;
                    }
                    .transaction-actions {
                        display: flex;
                        gap: 0.75rem;
                        flex-wrap: wrap;
                        margin-top: 1rem;
                    }
                    .btn-action {
                        padding: 0.5rem 1rem;
                        border: none;
                        border-radius: 0.5rem;
                        font-weight: 600;
                        cursor: pointer;
                        font-size: 0.875rem;
                        transition: all 0.3s ease;
                    }
                    .btn-accept {
                        background: #DCFCE7;
                        color: #166534;
                    }
                    .btn-accept:hover {
                        background: #BBF7D0;
                    }
                    .btn-reject {
                        background: #FEE2E2;
                        color: #991B1B;
                    }
                    .btn-reject:hover {
                        background: #FECACA;
                    }
                    .btn-complete {
                        background: #DBEAFE;
                        color: #1E40AF;
                    }
                    .btn-complete:hover {
                        background: #BAE6FD;
                    }
                    .empty-message {
                        text-align: center;
                        padding: 3rem 2rem;
                        color: #64748B;
                        background: #F8FAFC;
                        border-radius: 0.75rem;
                        border: 1px solid #E2E8F0;
                    }
                    .empty-message-icon {
                        font-size: 2rem;
                        margin-bottom: 0.5rem;
                    }
            </style>
        </head>

        <body>
            <div class="container mt-4">
                <h2>Transactions</h2>

                <!-- Request form removed — requests have their own page at /requests.jsp -->

                <div>
                    <h5>Your Transactions</h5>
                    <div id="transactionsList"></div>
                </div>
            </div>

            <%@ include file="WEB-INF/views/common/footer.jspf" %>
                <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
                <script src="resources/js/transactions.js"></script>
        </body>

        </html>