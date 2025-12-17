<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Administration - JobBoard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
</head>
<body class="bg-light">

<nav class="navbar navbar-dark bg-danger mb-4">
    <div class="container">
        <a class="navbar-brand" href="#">Administration JobBoard</a>
        <div class="d-flex align-items-center">
            <span class="text-white me-3">Admin</span>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-sm btn-light text-danger">Déconnexion</a>
        </div>
    </div>
</nav>

<div class="container">
    
    <c:if test="${param.msg == 'deleted'}">
        <div class="alert alert-success alert-dismissible fade show">
            Utilisateur supprimé avec succès.
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>
    <c:if test="${param.error == 'constraint'}">
        <div class="alert alert-danger alert-dismissible fade show">
            Impossible de supprimer cet utilisateur (il possède des données liées importantes).
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <!--  <div class="row mb-4">
        <div class="col-md-6">
            <div class="card text-white bg-info shadow-sm">
                <div class="card-body">
                    <h3 class="card-title">${nbCandidates}</h3>
                    <p class="card-text">Candidats Inscrits</p>
                </div>
            </div>
        </div>
        <div class="col-md-6">
            <div class="card text-white bg-dark shadow-sm">
                <div class="card-body">
                    <h3 class="card-title">${nbEntreprises}</h3>
                    <p class="card-text">Entreprises Partenaires</p>
                </div>
            </div>
        </div>
    </div>-->
    
    <div class="row mb-4">
	    <div class="col-md-3">
	        <div class="card text-white bg-info shadow-sm h-100">
	            <div class="card-body">
	                <h3 class="card-title">${nbCandidates}</h3>
	                <p class="card-text">Candidats</p>
	            </div>
	        </div>
	    </div>
	    <div class="col-md-3">
	        <div class="card text-white bg-dark shadow-sm h-100">
	            <div class="card-body">
	                <h3 class="card-title">${nbEntreprises}</h3>
	                <p class="card-text">Entreprises</p>
	            </div>
	        </div>
	    </div>
	    <div class="col-md-3">
	        <div class="card text-white bg-primary shadow-sm h-100">
	            <div class="card-body">
	                <h3 class="card-title">${nbOffers}</h3>
	                <p class="card-text">Offres Publiées</p>
	            </div>
	        </div>
	    </div>
	    <div class="col-md-3">
	        <div class="card text-white bg-warning shadow-sm h-100">
	            <div class="card-body">
	                <h3 class="card-title">${nbApps}</h3>
	                <p class="card-text">Candidatures</p>
	            </div>
	        </div>
	    </div>
	</div>

    <div class="card shadow">
        <div class="card-header bg-white">
            <ul class="nav nav-tabs card-header-tabs" id="adminTab" role="tablist">
                <li class="nav-item">
                    <button class="nav-link active" id="candidates-tab" data-bs-toggle="tab" data-bs-target="#candidates" type="button">
                        <i class="bi bi-person"></i> Candidats
                    </button>
                </li>
                <li class="nav-item">
                    <button class="nav-link" id="entreprises-tab" data-bs-toggle="tab" data-bs-target="#entreprises" type="button">
                        <i class="bi bi-building"></i> Entreprises
                    </button>
                </li>
                <li class="nav-item">
	                <button class="nav-link" data-bs-toggle="tab" data-bs-target="#offers" type="button">
	                    <i class="bi bi-briefcase"></i> Offres
	                </button>
	            </li>
	            <li class="nav-item">
	                <button class="nav-link" data-bs-toggle="tab" data-bs-target="#applications" type="button">
	                    <i class="bi bi-file-earmark-person"></i> Candidatures
	                </button>
	            </li>
            </ul>
        </div>
        
        <div class="card-body">
            <div class="tab-content" id="adminTabContent">
                
                <div class="tab-pane fade show active" id="candidates" role="tabpanel">
                    <table class="table table-striped table-hover">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>État</th>
                                <th>Nom Complet</th>
                                <th>Titre</th>
                                <th>Email</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${candidates}" var="c">
                                <tr>
                                    <td>#${c.id}</td>
                                    <td>
						                <c:choose>
						                    <c:when test="${c.isActive}">
						                        <span class="badge bg-success">Actif</span>
						                    </c:when>
						                    <c:otherwise>
						                        <span class="badge bg-warning text-dark">En attente</span>
						                    </c:otherwise>
						                </c:choose>
						            </td>
                                    <td>${c.prenom} ${c.nom}</td>
                                    <td>${c.titreProfil}</td>
                                    <td>${c.email}</td>
                                    <td>
						                <div class="btn-group">
						                    
						                    <c:if test="${!c.isActive}">
						                        <form action="${pageContext.request.contextPath}/admin/user/activate" method="post" style="display:inline;">
						                            <input type="hidden" name="id" value="${c.id}">
						                            <button type="submit" class="btn btn-sm btn-success" title="Approuver l'utilisateur">
						                                <i class="bi bi-check-lg"></i> Valider
						                            </button>
						                        </form>
						                    </c:if>
						
						                    <form action="${pageContext.request.contextPath}/admin/user/delete" method="post" 
						                          onsubmit="return confirm('Supprimer ce compte ?');" style="display:inline;">
						                        <input type="hidden" name="id" value="${c.id}">
						                        <button type="submit" class="btn btn-sm btn-outline-danger ms-1">
						                            <i class="bi bi-trash"></i>
						                        </button>
						                    </form>
						                </div>
						            </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>

                <div class="tab-pane fade" id="entreprises" role="tabpanel">
                    <table class="table table-striped table-hover">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Entreprise</th>
                                <th>Secteur</th>
                                <th>Email Contact</th>
                                <th>Offres</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${entreprises}" var="e">
                                <tr>
                                    <td>#${e.id}</td>
                                    <td><strong>${e.nomEntreprise}</strong></td>
                                    <td>${e.secteurActivite}</td>
                                    <td>${e.email}</td>
                                    <td><span class="badge bg-secondary">${e.offers.size()} offres</span></td>
                                    <td>
						                <div class="btn-group">
						                    
						                    <c:if test="${!e.isActive}">
						                        <form action="${pageContext.request.contextPath}/admin/user/activate" method="post" style="display:inline;">
						                            <input type="hidden" name="id" value="${e.id}">
						                            <button type="submit" class="btn btn-sm btn-success" title="Approuver l'utilisateur">
						                                <i class="bi bi-check-lg"></i> Valider
						                            </button>
						                        </form>
						                    </c:if>
						
						                    <form action="${pageContext.request.contextPath}/admin/user/delete" method="post" 
						                          onsubmit="return confirm('Supprimer ce compte ?');" style="display:inline;">
						                        <input type="hidden" name="id" value="${e.id}">
						                        <button type="submit" class="btn btn-sm btn-outline-danger ms-1">
						                            <i class="bi bi-trash"></i>
						                        </button>
						                    </form>
						                </div>
						            </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
				<div class="tab-pane fade" id="offers" role="tabpanel">
	                <table class="table table-striped table-hover">
	                    <thead>
	                        <tr>
	                            <th>ID</th>
	                            <th>Titre</th>
	                            <th>Entreprise</th>
	                            <th>Lieu</th>
	                            <th>Contrat</th>
	                            <th>Action</th>
	                        </tr>
	                    </thead>
	                    <tbody>
	                        <c:forEach items="${offers}" var="o">
	                            <tr>
	                                <td>#${o.id}</td>
	                                <td><strong>${o.titre}</strong></td>
	                                <td>${o.entreprise.nomEntreprise}</td>
	                                <td>${o.lieu}</td>
	                                <td><span class="badge bg-secondary">${o.typeContrat}</span></td>
	                                <td>
	                                    <form action="${pageContext.request.contextPath}/admin/offer/delete" method="post"
	                                          onsubmit="return confirm('Supprimer cette offre (et ses candidatures) ?');">
	                                        <input type="hidden" name="id" value="${o.id}">
	                                        <button type="submit" class="btn btn-sm btn-outline-danger">
	                                            <i class="bi bi-trash"></i>
	                                        </button>
	                                    </form>
	                                </td>
	                            </tr>
	                        </c:forEach>
	                    </tbody>
	                </table>
	            </div>
	            <div class="tab-pane fade" id="applications" role="tabpanel">
	                <table class="table table-striped table-hover">
	                    <thead>
	                        <tr>
	                            <th>ID</th>
	                            <th>Candidat</th>
	                            <th>Offre (Entreprise)</th>
	                            <th>Score</th>
	                            <th>Statut</th>
	                            <th>Action</th>
	                        </tr>
	                    </thead>
	                    <tbody>
	                        <c:forEach items="${applications}" var="app">
	                            <tr>
	                                <td>#${app.id}</td>
	                                <td>${app.candidate.prenom} ${app.candidate.nom}</td>
	                                <td>
	                                    ${app.offer.titre} <br>
	                                    <small class="text-muted">(${app.offer.entreprise.nomEntreprise})</small>
	                                </td>
	                                <td>
	                                    <span class="badge ${app.matchingScore >= 50 ? 'bg-success' : 'bg-danger'}">
	                                        ${app.matchingScore.intValue()}%
	                                    </span>
	                                </td>
	                                <td>
	                                    <c:choose>
	                                        <c:when test="${app.status == 'ACCEPTED'}"><span class="badge bg-success">Accepté</span></c:when>
	                                        <c:when test="${app.status == 'REJECTED'}"><span class="badge bg-danger">Refusé</span></c:when>
	                                        <c:otherwise><span class="badge bg-warning text-dark">En attente</span></c:otherwise>
	                                    </c:choose>
	                                </td>
	                                <td>
		                                <div class="d-flex gap-2">
		                                <c:choose>
		                                	<c:when test="${!app.isVisible}">
						                        <form action="${pageContext.request.contextPath}/admin/application/devoile" method="post">
						                            <input type="hidden" name="id" value="${app.id}">
						                            <input type="hidden" name="status" value="ACCEPTED">
						                            <button type="submit" class="btn btn-sm btn-success" title="Dévoiler et Accepter">
						                                <i class="bi bi-eye">Dévoiler</i>
						                            </button>
						                        </form>
						                    </c:when>
						                    <c:otherwise>
						                    	<form action="${pageContext.request.contextPath}/admin/application/cache" method="post">
						                            <input type="hidden" name="id" value="${app.id}">
						                            <input type="hidden" name="status" value="ACCEPTED">
						                            <button type="submit" class="btn btn-sm btn-outline-danger" title="Cacher">
													    <i class="bi bi-eye-slash"> Cacher</i>
													</button>
						                        </form>
						                    </c:otherwise>
					                    </c:choose>
		                                    <form action="${pageContext.request.contextPath}/admin/application/delete" method="post"
		                                          onsubmit="return confirm('Supprimer cette candidature ?');">
		                                        <input type="hidden" name="id" value="${app.id}">
		                                        <button type="submit" class="btn btn-sm btn-outline-danger">
		                                            <i class="bi bi-trash"></i>
		                                        </button>
		                                    </form>
		                                </div> 
	                                </td>
	                            </tr>
	                        </c:forEach>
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