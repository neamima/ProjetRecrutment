<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Modifier l'offre</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container mt-5">
    <div class="row justify-content-center">
        <div class="col-md-8">
            <div class="card shadow">
                <div class="card-header bg-warning text-dark">
                    <h4 class="mb-0">Modifier l'offre</h4>
                </div>
                <div class="card-body">
                    <form action="${pageContext.request.contextPath}/entreprise/offer/update" method="post">
                        <input type="hidden" name="id" value="${offer.id}">
                        
                        <div class="mb-3">
                            <label class="form-label">Titre du poste</label>
                            <input type="text" name="titre" class="form-control" value="${offer.titre}" required>
                        </div>

                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Type de contrat</label>
                                <select name="typeContrat" class="form-select">
                                    <option value="CDI" ${offer.typeContrat == 'CDI' ? 'selected' : ''}>CDI</option>
                                    <option value="CDD" ${offer.typeContrat == 'CDD' ? 'selected' : ''}>CDD</option>
                                    <option value="Freelance" ${offer.typeContrat == 'Freelance' ? 'selected' : ''}>Freelance</option>
                                    <option value="Stage" ${offer.typeContrat == 'Stage' ? 'selected' : ''}>Stage</option>
                                </select>
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Lieu</label>
                                <input type="text" name="lieu" class="form-control" value="${offer.lieu}" required>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Salaire</label>
                            <input type="text" name="salaire" class="form-control" value="${offer.salaire}">
                        </div>
                        
                        <div class="mb-3">
                            <label class="form-label">Compétences (Séparées par des virgules)</label>
                            <input type="text" name="skills" class="form-control" 
                                   value="${String.join(', ', offer.requiredSkills)}" 
                                   placeholder="Java, SQL, Spring Boot, React...">
                            <div class="form-text">Ces mots-clés serviront à calculer la compatibilité des candidats avec l'offre.</div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Description</label>
                            <textarea name="description" class="form-control" rows="6" required>${offer.description}</textarea>
                        </div>

                        <div class="d-flex justify-content-between">
                            <a href="${pageContext.request.contextPath}/entreprise/dashboard" class="btn btn-secondary">Annuler</a>
                            <button type="submit" class="btn btn-warning px-4">Sauvegarder les modifications</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>