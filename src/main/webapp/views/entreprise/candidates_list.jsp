<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Candidatures - ${offer.titre}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<div class="container mt-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h3>Candidats pour : <span class="text-primary">${offer.titre}</span></h3>
        <a href="${pageContext.request.contextPath}/entreprise/dashboard" class="btn btn-outline-secondary">Retour</a>
    </div>

    <div class="card shadow-sm">
        <div class="card-body p-0">
            <table class="table table-hover mb-0">
                <thead class="table-light">
                    <tr>
                        <th>Score</th>
                        <th>Candidat</th>
                        <th>Titre</th>
                        <th>Date</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${applications}" var="app">
                        <tr>
                            <td>
                                <c:choose>
                                    <c:when test="${app.matchingScore >= 80}">
                                        <span class="badge bg-success">${app.matchingScore.intValue()}%</span>
                                    </c:when>
                                    <c:when test="${app.matchingScore >= 50}">
                                        <span class="badge bg-warning text-dark">${app.matchingScore.intValue()}%</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-danger">${app.matchingScore.intValue()}%</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>${app.candidate.prenom} ${app.candidate.nom}</td>
                            <td>${app.candidate.titreProfil}</td>
                            <td>${app.dateCandidature}</td> <td>
                                <a href="${pageContext.request.contextPath}/candidate/downloadCV?id=${app.candidate.id}" target="_blank" class="btn btn-sm btn-outline-primary">
                                    Voir CV
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty applications}">
                        <tr>
                            <td colspan="5" class="text-center py-4 text-muted">Aucun candidat pour le moment.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>