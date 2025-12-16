<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Modifier Profil</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<div class="container mt-5">
    <div class="row justify-content-center">
        <div class="col-md-8">
            <div class="card shadow">
                <div class="card-header bg-white">
                    <h4>Mettre à jour mon profil</h4>
                </div>
                <div class="card-body">
                    <form action="${pageContext.request.contextPath}/candidate/profile/update" method="post" enctype="multipart/form-data">
                        
                        <div class="row mb-3">
                            <div class="col">
                                <label class="form-label">Prénom</label>
                                <input type="text" name="prenom" class="form-control" value="${candidate.prenom}" required>
                            </div>
                            <div class="col">
                                <label class="form-label">Nom</label>
                                <input type="text" name="nom" class="form-control" value="${candidate.nom}" required>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Titre du profil</label>
                            <input type="text" name="titreProfil" class="form-control" value="${candidate.titreProfil}" placeholder="Ex: Développeur Java Junior">
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Compétences (Séparées par des virgules)</label>
                            <input type="text" name="skills" class="form-control" 
                                   value="${String.join(', ', candidate.skills)}" 
                                   placeholder="Java, SQL, Spring Boot, React...">
                            <div class="form-text">Ces mots-clés serviront à calculer votre compatibilité avec les offres.</div>
                        </div>

                        <div class="mb-3">
				            <label class="form-label">Votre CV (Format PDF)</label>
				            <input type="file" name="cvFile" class="form-control" accept="application/pdf">
				            
				            <c:if test="${not empty candidate.cvFileName}">
				                <div class="form-text text-success">
				                    Fichier actuel : ${candidate.cvFileName}
				                </div>
				            </c:if>
				        </div>

                        <div class="d-flex justify-content-between">
                            <a href="${pageContext.request.contextPath}/candidate/dashboard" class="btn btn-secondary">Annuler</a>
                            <button type="submit" class="btn btn-success">Enregistrer les modifications</button>
                        </div>
                    </form>
                </div>
                <hr class="my-5">

				<div class="card shadow-sm mb-5">
				    <div class="card-header bg-secondary text-white">
				        <h5 class="mb-0">Mes Diplômes & Certifications</h5>
				    </div>
				    <div class="card-body">
				        
				        <div class="mb-4">
				            <h6>Documents enregistrés (${candidate.documents.size()} / 5) :</h6>
				            <ul class="list-group">
				                <c:forEach items="${candidate.documents}" var="doc">
				                    <li class="list-group-item d-flex justify-content-between align-items-center">
				                        <span>
				                            <i class="bi bi-file-earmark-text"></i> ${doc.fileName}
				                        </span>
				                        <div>
				                            <a href="${pageContext.request.contextPath}/candidate/document/download?id=${doc.id}" target="_blank" class="btn btn-sm btn-outline-primary">Voir</a>
				                            
				                            <form action="${pageContext.request.contextPath}/candidate/document/delete" method="post" style="display:inline;">
				                                <input type="hidden" name="docId" value="${doc.id}">
				                                <button type="submit" class="btn btn-sm btn-outline-danger" onclick="return confirm('Supprimer ce document ?');">
				                                    <i class="bi bi-trash"></i>
				                                </button>
				                            </form>
				                        </div>
				                    </li>
				                </c:forEach>
				                <c:if test="${empty candidate.documents}">
				                    <li class="list-group-item text-muted">Aucun document supplémentaire.</li>
				                </c:if>
				            </ul>
				        </div>
				
				        <c:if test="${candidate.documents.size() < 5}">
				            <form action="${pageContext.request.contextPath}/candidate/document/add" method="post" enctype="multipart/form-data" class="row g-2 align-items-center">
				                <div class="col-auto">
				                    <label class="col-form-label">Ajouter un fichier :</label>
				                </div>
				                <div class="col-auto">
				                    <input type="file" name="docFile" class="form-control" required>
				                </div>
				                <div class="col-auto">
				                    <button type="submit" class="btn btn-success">Uploader</button>
				                </div>
				            </form>
				        </c:if>
				        <c:if test="${candidate.documents.size() >= 5}">
				            <div class="alert alert-warning">Vous avez atteint la limite de 5 documents. Supprimez-en un pour en ajouter un nouveau.</div>
				        </c:if>
				    </div>
				</div>
            </div>
        </div>
    </div>
</div>

</body>
</html>