<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head><title>Inscription</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"></head>
<body class="bg-light">
<div class="container mt-5 text-center">
    <h2>Bienvenue</h2>
    <p class="lead">Quel type de compte souhaitez-vous créer ?</p>
    <div class="row justify-content-center mt-4">
        <div class="col-md-4">
            <a href="${pageContext.request.contextPath}/register?type=candidate" class="btn btn-primary btn-lg w-100 p-4">
                Je suis un <strong>Candidat</strong><br><small>Je cherche un emploi</small>
            </a>
        </div>
        <div class="col-md-4">
            <a href="${pageContext.request.contextPath}/register?type=entreprise" class="btn btn-dark btn-lg w-100 p-4">
                Je suis une <strong>Entreprise</strong><br><small>Je veux recruter</small>
            </a>
        </div>
    </div>
    <div class="mt-4"><a href="${pageContext.request.contextPath}/login">J'ai déjà un compte</a></div>
</div>
</body>
</html>