<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Inscription Entreprise</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<div class="container mt-5">
    <div class="row justify-content-center">
        <div class="col-md-8">
            <div class="card shadow">
                <div class="card-header bg-dark text-white">
                    <h3 class="mb-0">Espace Recruteur</h3>
                </div>
                <div class="card-body">
                    <form action="${pageContext.request.contextPath}/register" method="post">
                        <input type="hidden" name="type" value="entreprise">

                        <h5 class="text-dark mt-3">Compte Utilisateur</h5>
                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Email Pro</label>
                                <input type="email" name="email" class="form-control" required>
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Mot de passe</label>
                                <input type="password" name="password" class="form-control" required>
                            </div>
                        </div>

                        <h5 class="text-dark mt-3">L'Entreprise</h5>
                        <div class="mb-3">
                            <label class="form-label">Nom de l'entreprise</label>
                            <input type="text" name="nomEntreprise" class="form-control" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Secteur d'activité</label>
                            <input type="text" name="secteurActivite" class="form-control">
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Description courte</label>
                            <textarea name="description" class="form-control" rows="3"></textarea>
                        </div>

                        <div class="d-grid gap-2 mt-4">
                            <button type="submit" class="btn btn-dark btn-lg">Créer mon espace Recruteur</button>
                            <a href="${pageContext.request.contextPath}/login" class="btn btn-link">J'ai déjà un compte</a>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>