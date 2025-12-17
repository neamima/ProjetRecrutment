<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Offres d'emploi</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<div class="container mt-3">
    <c:if test="${not empty param.msg}">
        <div class="alert alert-success alert-dismissible fade show">
            ${param.msg} <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>
</div>

<nav class="navbar navbar-dark bg-primary mb-4">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/candidate/dashboard">JobBoard Candidat</a>
        <a href="${pageContext.request.contextPath}/candidate/dashboard" class="btn btn-outline-light btn-sm">Retour Dashboard</a>
    </div>
</nav>

<div class="container">
    <h3 class="mb-4">Offres disponibles</h3>

    <div class="row">
        <c:forEach items="${offers}" var="offer">
            <div class="col-md-6 mb-4">
                <div class="card shadow-sm h-100">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-start">
                            <h5 class="card-title text-primary">${offer.titre}</h5>
                            <span class="badge bg-success">${offer.typeContrat}</span>
                        </div>
                        <h6 class="card-subtitle mb-2 text-muted">
						    <i class="bi bi-building"></i> 
						    Entreprise Confidentielle
						    <span class="mx-1">•</span>
						    <small>${offer.entreprise.secteurActivite}</small> 
						    <span class="mx-1">•</span>
						    ${offer.lieu}
						</h6>
                        <p class="card-text mt-3">
                            ${offer.description}
                        </p>
                        <c:if test="${not empty offer.salaire}">
                            <p class="text-dark fw-bold"><small>Salaire : ${offer.salaire}</small></p>
                        </c:if>
                    </div>
                    <div class="card-footer bg-white border-top-0">
					    <c:choose>
					        
					        <c:when test="${appliedOfferIds.contains(offer.id)}">
					            <button class="btn btn-secondary w-100" disabled>
					                <i class="bi bi-check-circle"></i> Déjà postulé
					            </button>
					        </c:when>
					
					        <c:otherwise>
					            <form action="${pageContext.request.contextPath}/application/apply" method="post">
					                <input type="hidden" name="offerId" value="${offer.id}">
					                <button type="submit" class="btn btn-outline-primary w-100" 
					                        onclick="return confirm('Voulez-vous vraiment postuler à cette offre ?');">
					                    Postuler maintenant
					                </button>
					            </form>
					        </c:otherwise>
					        
					    </c:choose>
					</div>
                </div>
            </div>
        </c:forEach>

        <c:if test="${empty offers}">
            <div class="col-12">
                <div class="alert alert-warning text-center">
                    Aucune offre d'emploi disponible pour le moment.
                </div>
            </div>
        </c:if>
    </div>
</div>

</body>
</html>