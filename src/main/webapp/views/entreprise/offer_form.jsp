<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Publier une offre</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<div class="container mt-5">
    <div class="row justify-content-center">
        <div class="col-md-8">
            <div class="card shadow">
                <div class="card-header bg-primary text-white">
                    <h4 class="mb-0">Publier une nouvelle offre</h4>
                </div>
                <div class="card-body">
                    <form action="${pageContext.request.contextPath}/entreprise/offer/create" method="post">
                        
                        <div class="mb-3">
                            <label class="form-label">Titre du poste</label>
                            <input type="text" name="titre" class="form-control" placeholder="ex: Développeur Fullstack Java" required>
                        </div>

                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Type de contrat</label>
                                <select name="typeContrat" class="form-select">
                                    <option value="CDI">CDI</option>
                                    <option value="CDD">CDD</option>
                                    <option value="Freelance">Freelance</option>
                                    <option value="Stage">Stage</option>
                                    <option value="Alternance">Alternance</option>
                                </select>
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Lieu</label>
                                <input type="text" name="lieu" class="form-control" placeholder="ex: Paris, Télétravail..." required>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Salaire (Optionnel)</label>
                            <input type="text" name="salaire" class="form-control" placeholder="ex: 45k - 55k">
                        </div>
                        
                        <div class="mb-3">
                            <label class="form-label">Compétences (Séparées par des virgules)</label>
                            <input type="text" name="skills" class="form-control" 
                                   placeholder="Java, SQL, Spring Boot, React...">
                            <div class="form-text">Ces mots-clés serviront à calculer la compatibilité des candidats avec l'offre.</div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Description du poste</label>
                            <textarea name="description" class="form-control" rows="6" required></textarea>
                            <div class="form-text">Détaillez les missions et les compétences requises.</div>
                        </div>

                        <div class="d-flex justify-content-between">
                            <a href="${pageContext.request.contextPath}/entreprise/dashboard" class="btn btn-secondary">Annuler</a>
                            <button type="submit" class="btn btn-success px-4">Publier l'offre</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

</body>
</html>