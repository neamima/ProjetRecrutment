<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Espace Candidat</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-dark bg-primary mb-4">
    <div class="container">
        <a class="navbar-brand" href="#">JobBoard Candidat</a>
        
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="navbarNav">
            <ul class="navbar-nav ms-auto align-items-center">
                
                <li class="nav-item dropdown me-3">
                    <a class="nav-link position-relative" href="#" id="notifDropdown" role="button" data-bs-toggle="dropdown" aria-expanded="false">
                        <i class="bi bi-bell-fill" style="font-size: 1.2rem; color: white;"></i>
                        
                        <c:if test="${not empty notifications}">
                            <span class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger" style="font-size: 0.6rem;">
                                ${notifications.size()}
                            </span>
                        </c:if>
                    </a>

                    <ul class="dropdown-menu dropdown-menu-end shadow" aria-labelledby="notifDropdown" style="width: 350px; max-height: 400px; overflow-y: auto;">
                        <li><h6 class="dropdown-header">Vos Notifications</h6></li>
                        
                        <c:forEach items="${notifications}" var="notif">
                            <li>
                                <a class="dropdown-item" href="#">
                                    <div class="d-flex align-items-start">
                                        <div class="me-2 mt-1">
                                            <c:choose>
                                                <c:when test="${notif.message.contains('ACCEPTÉE')}"><i class="bi bi-check-circle-fill text-success"></i></c:when>
                                                <c:when test="${notif.message.contains('REFUSÉE')}"><i class="bi bi-x-circle-fill text-danger"></i></c:when>
                                                <c:when test="${notif.message.contains('supprimée')}"><i class="bi bi-trash-fill text-warning"></i></c:when>
                                                <c:otherwise><i class="bi bi-info-circle-fill text-primary"></i></c:otherwise>
                                            </c:choose>
                                        </div>
                                        <div>
                                            <p class="mb-0 text-wrap" style="font-size: 0.9rem; line-height: 1.2;">${notif.message}</p>
                                            <small class="text-muted" style="font-size: 0.75rem;">${notif.dateCreation}</small>
                                        </div>
                                    </div>
                                </a>
                            </li>
                            <li><hr class="dropdown-divider"></li>
                        </c:forEach>

                        <c:if test="${empty notifications}">
                            <li class="text-center p-3 text-muted">
                                <small>Aucune nouvelle notification</small>
                            </li>
                        </c:if>
                    </ul>
                </li>
                <li class="nav-item d-flex align-items-center">
                    <span class="text-white me-3">Bonjour, ${candidate.prenom}</span>
                    <a href="${pageContext.request.contextPath}/logout" class="btn btn-sm btn-light text-primary fw-bold">Déconnexion</a>
                </li>
            </ul>
        </div>
    </div>
</nav>

<div class="container">
    <c:if test="${param.msg == 'updated'}">
        <div class="alert alert-success alert-dismissible fade show">
            Profil mis à jour avec succès !
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <div class="row">
        <div class="col-md-3">
            <div class="list-group shadow-sm">
                <a href="${pageContext.request.contextPath}/candidate/dashboard" class="list-group-item list-group-item-action active">
                    <i class="bi bi-person-circle"></i> Mon Profil
                </a>
                <a href="${pageContext.request.contextPath}/candidate/offers" class="list-group-item list-group-item-action">
                    <i class="bi bi-briefcase"></i> Offres d'emploi
                </a>
                <a href="${pageContext.request.contextPath}/candidate/profile" class="list-group-item list-group-item-action">
                    <i class="bi bi-pencil-square"></i> Modifier mon CV
                </a>
            </div>
        </div>

        <div class="col-md-9">
            <div class="card shadow-sm mb-4">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h3 class="card-title text-primary">${candidate.prenom} ${candidate.nom}</h3>
                        <span class="badge bg-secondary">${candidate.titreProfil != null ? candidate.titreProfil : 'Titre non défini'}</span>
                    </div>
                    
                    <h5 class="text-muted border-bottom pb-2">Mes Compétences</h5>
                    <div class="mb-3">
                        <c:forEach items="${candidate.skills}" var="skill">
                            <span class="badge rounded-pill bg-info text-dark me-1">${skill}</span>
                        </c:forEach>
                        <c:if test="${empty candidate.skills}">
                            <p class="text-muted small">Aucune compétence ajoutée.</p>
                        </c:if>
                    </div>

                    <h5 class="text-muted border-bottom pb-2">Mon CV</h5>
					<div class="p-3 bg-light rounded">
					    <c:if test="${not empty candidate.cvData}">
					        <p><strong>Fichier :</strong> ${candidate.cvFileName}</p>
					        <a href="${pageContext.request.contextPath}/candidate/downloadCV" class="btn btn-danger btn-sm" target="_blank">
					            <i class="bi bi-file-earmark-pdf"></i> Télécharger mon CV
					        </a>
					    </c:if>
					    <c:if test="${empty candidate.cvData}">
					        <p class="text-muted">Aucun CV uploadé.</p>
					        <a href="${pageContext.request.contextPath}/candidate/profile" class="btn btn-sm btn-outline-primary">Ajouter un CV</a>
					    </c:if>
					</div>
					
					<div class="p-3 bg-light rounded">
                        </div>

                    <h5 class="text-muted border-bottom pb-2 mt-4">Mes Documents Complémentaires</h5>
                    <div class="list-group mb-3">
                        <c:forEach items="${candidate.documents}" var="doc">
                            <div class="list-group-item d-flex justify-content-between align-items-center">
                                <span>
                                    <i class="bi bi-file-earmark-text"></i> ${doc.fileName}
                                </span>
                                <a href="${pageContext.request.contextPath}/candidate/downloadDoc?id=${doc.id}" class="btn btn-sm btn-outline-secondary">
                                    <i class="bi bi-download"></i>
                                </a>
                            </div>
                        </c:forEach>
                        <c:if test="${empty candidate.documents}">
                            <p class="text-muted small">Aucun document supplémentaire (Diplômes, Lettres...). <a href="${pageContext.request.contextPath}/candidate/profile">En ajouter ?</a></p>
                        </c:if>
                    </div>
                    <div class="card bg-light">
					    <div class="card-body">
					        <h6>Ajouter un document</h6>
					        <form action="${pageContext.request.contextPath}/candidate/document/add" method="post" enctype="multipart/form-data" class="d-flex gap-2">
					            <input type="file" name="newDocument" class="form-control" required>
					            <button type="submit" class="btn btn-primary">Ajouter</button>
					        </form>
					    </div>
					</div>
                    <hr class="my-4">
                	<div class="text-end">
                        <a href="${pageContext.request.contextPath}/candidate/profile" class="btn btn-outline-primary">Mettre à jour mon profil</a>
                    </div>
                </div>
                
            </div>
            <div class="card shadow-sm mt-4">
				    <div class="card-header bg-white">
				        <h5 class="mb-0">Mes Candidatures</h5>
				    </div>
				    <div class="card-body p-0">
				        <table class="table table-hover mb-0">
				            <thead class="table-light">
				                <tr>
				                    <th>Offre</th>
				                    <th>Entreprise</th>
				                    <th>Date</th>
				                    <th>Statut</th>
				                </tr>
				            </thead>
				            <tbody>
				                <c:forEach items="${myApplications}" var="app">
				                    <tr>
				                        <td><strong>${app.offer.titre}</strong></td>
				                        <td>${app.offer.entreprise.nomEntreprise}</td>
				                        <td>${app.dateCandidature}</td> <td>
				                            <c:choose>
				                                <c:when test="${app.status == 'ACCEPTED'}">
				                                    <span class="badge bg-success">
				                                        <i class="bi bi-check-circle"></i> Retenu
				                                    </span>
				                                </c:when>
				                                <c:when test="${app.status == 'REJECTED'}">
				                                    <span class="badge bg-danger">
				                                        <i class="bi bi-x-circle"></i> Non retenu
				                                    </span>
				                                </c:when>
				                                <c:otherwise>
				                                    <span class="badge bg-warning text-dark">
				                                        <i class="bi bi-hourglass-split"></i> En attente
				                                    </span>
				                                </c:otherwise>
				                            </c:choose>
				                        </td>
				                    </tr>
				                </c:forEach>
				                <c:if test="${empty myApplications}">
				                    <tr>
				                        <td colspan="4" class="text-center text-muted py-3">
				                            Vous n'avez pas encore postulé à des offres.
				                            <br>
				                            <a href="${pageContext.request.contextPath}/candidate/offers" class="btn btn-primary btn-sm mt-2">Voir les offres</a>
				                        </td>
				                    </tr>
				                </c:if>
				            </tbody>
				        </table>
				    </div>
				
                	</div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>