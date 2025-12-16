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

    <div class="row mb-4">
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
                                        <form action="${pageContext.request.contextPath}/admin/user/delete" method="post"
                                              onsubmit="return confirm('Attention: Supprimer l\'entreprise supprimera aussi ses offres !');">
                                            <input type="hidden" name="id" value="${e.id}">
                                            <button type="submit" class="btn btn-sm btn-danger">
                                                <i class="bi bi-trash"></i> Supprimer
                                            </button>
                                        </form>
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