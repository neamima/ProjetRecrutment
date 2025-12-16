<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Dashboard Entreprise</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
    <div class="container">
        <a class="navbar-brand" href="#">Recrut'App Entreprise</a>
        <div class="d-flex align-items-center">
            <span class="text-white me-3">Bonjour, ${entreprise.nomEntreprise}</span>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-danger btn-sm">Déconnexion</a>
        </div>
    </div>
</nav>

<div class="container">
    <c:if test="${param.msg == 'offerCreated'}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            Offre publiée avec succès !
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <div class="row">
        <div class="col-md-3">
            <div class="card shadow-sm mb-3">
                <div class="list-group list-group-flush">
                    <a href="${pageContext.request.contextPath}/entreprise/dashboard" class="list-group-item list-group-item-action active">
                        <i class="bi bi-speedometer2"></i> Tableau de bord
                    </a>
                    <a href="${pageContext.request.contextPath}/entreprise/offer/create" class="list-group-item list-group-item-action">
                        <i class="bi bi-plus-circle"></i> Publier une offre
                    </a>
                    <!-- <a href="${pageContext.request.contextPath}/entreprise/search" class="list-group-item list-group-item-action">
                        <i class="bi bi-search"></i> Chercher des profils
                    </a> -->
                </div>
            </div>
        </div>

        <div class="col-md-9">
            <div class="row mb-4">
                <div class="col-md-6">
                    <div class="card text-white bg-primary shadow-sm h-100">
                        <div class="card-body">
                            <h5 class="card-title">Offres Actives</h5>
                            <h2 class="display-4">${offers.size()}</h2>
                        </div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="card text-white bg-success shadow-sm h-100">
                        <div class="card-body">
                            <h5 class="card-title">Candidatures Reçues</h5>
                            <h2 class="display-4">${applications.size()}</h2> </div>
                    </div>
                </div>
            </div>

            <div class="card shadow-sm">
                <div class="card-header bg-white d-flex justify-content-between align-items-center">
                    <h5 class="mb-0">Mes Offres Publiées</h5>
                    <a href="${pageContext.request.contextPath}/entreprise/offer/create" class="btn btn-primary btn-sm">Nouvelle Offre</a>
                </div>
                <div class="card-body p-0">
                    <table class="table table-hover mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>Titre</th>
                                <th>Type</th>
                                <th>Lieu</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                      
                        <tbody>
						    <c:forEach items="${offers}" var="offer">
						        <tr>
						            <td>
						                <strong>${offer.titre}</strong><br>
						                <small class="text-muted">Publié le : ${offer.dateCreation }</small>
						            </td>
						            <td><span class="badge bg-info text-dark">${offer.typeContrat}</span></td>
						            <td>${offer.lieu}</td>
						            <td>
						                <div class="btn-group" role="group">
						                    <a href="${pageContext.request.contextPath}/entreprise/offer/candidates?id=${offer.id}" 
						                       class="btn btn-sm btn-primary" title="Voir les candidatures">
						                       <i class="bi bi-people"></i> Candidats
						                    </a>
						
						                    <a href="${pageContext.request.contextPath}/entreprise/offer/edit?id=${offer.id}" 
						                       class="btn btn-sm btn-outline-secondary" title="Modifier">
						                       <i class="bi bi-pencil"></i>
						                    </a>
						
						                    <form action="${pageContext.request.contextPath}/entreprise/offer/delete" method="post" style="display:inline;"
						                          onsubmit="return confirm('Êtes-vous sûr de vouloir supprimer cette offre ? Cette action est irréversible.');">
						                        <input type="hidden" name="id" value="${offer.id}">
						                        <button type="submit" class="btn btn-sm btn-outline-danger" title="Supprimer">
						                            <i class="bi bi-trash"></i>
						                        </button>
						                    </form>
						                </div>
						            </td>
						        </tr>
						    </c:forEach>
						    <c:if test="${empty offers}">
						        <tr>
						            <td colspan="4" class="text-center py-4 text-muted">
						                Aucune offre publiée pour le moment.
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