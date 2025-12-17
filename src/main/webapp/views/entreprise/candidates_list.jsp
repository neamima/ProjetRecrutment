<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Candidatures - ${offer.titre}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<c:set var="showActionColumn" value="false" />
<c:forEach items="${applications}" var="app">
    <c:if test="${app.status == 'PENDING'}">
        <c:set var="showActionColumn" value="true" />
    </c:if>
</c:forEach>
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
                        <th>Statut Actuel</th>
                        <c:if test="${showActionColumn}">
				            <th>Action</th>
				        </c:if>
                    </tr>
                </thead>
                <tbody>
				    <c:forEach items="${applications}" var="app">
				        <tr>
				            <td>
				                <div class="progress" style="height: 25px;">
								    <div class="progress-bar ${app.matchingScore == 0 ? 'text-dark' : (app.matchingScore >= 75 ? 'bg-success' : (app.matchingScore >= 40 ? 'bg-warning' : 'bg-danger'))}" 
								         role="progressbar" 
								         style="width: ${app.matchingScore}%; min-width: 2em; ${app.matchingScore == 0 ? 'background-color: transparent;' : ''}">
								         
								        ${app.matchingScore.intValue()}%
								    </div>
								</div>
				            </td>
				            
				            <td>
							    <c:choose>
							        <c:when test="${app.isVisible}">
							            <span class="fw-bold text-success">
							                ${app.candidate.prenom} ${app.candidate.nom}
							            </span>
							            <br><small class="text-muted">${app.candidate.email}</small>
							            
							            <div class="mt-2">
							                <small class="fw-bold text-dark">Documents :</small>
							                <br>
							                <a href="${pageContext.request.contextPath}/candidate/downloadCV?id=${app.candidate.id}" target="_blank" class="badge bg-primary text-decoration-none mb-1">
							                    <i class="bi bi-file-earmark-pdf"></i> CV Principal
							                </a>
							                
							                <c:forEach items="${app.candidate.documents}" var="doc">
							                    <a href="${pageContext.request.contextPath}/candidate/downloadDoc?id=${doc.id}" class="badge bg-secondary text-decoration-none mb-1">
							                        <i class="bi bi-paperclip"></i> ${doc.fileName}
							                    </a>
							                </c:forEach>
							            </div>
							
							        </c:when>
							        <c:otherwise>
							            <span class="fw-bold fst-italic text-secondary">Candidat #${app.candidate.id}</span>
							            <br><span class="badge bg-secondary">Profil Masqué</span>
							        </c:otherwise>
							    </c:choose>
							</td>
				
				            <td>${app.candidate.titreProfil}</td>
				
				            <td>${app.dateCandidature}</td>
				
				            <td>
				                <c:choose>
				                    <c:when test="${app.status == 'ACCEPTED'}"><span class="badge bg-success">Accepté</span></c:when>
				                    <c:when test="${app.status == 'REJECTED'}"><span class="badge bg-danger">Rejeté</span></c:when>
				                    <c:otherwise><span class="badge bg-warning text-dark">À l'étude</span></c:otherwise>
				                </c:choose>
				            </td>
							<c:if test="${showActionColumn}">
					            <td>
					                <div class="d-flex gap-2">
					
					                    <c:if test="${app.status == 'PENDING'}">
					                        <form action="${pageContext.request.contextPath}/entreprise/application/status" method="post">
					                            <input type="hidden" name="appId" value="${app.id}">
					                            <input type="hidden" name="status" value="ACCEPTED">
					                            <button type="submit" class="btn btn-sm btn-success" title="Dévoiler et Accepter">
					                                <i class="bi bi-eye">Accepter</i>
					                            </button>
					                        </form>
					
					                        <form action="${pageContext.request.contextPath}/entreprise/application/status" method="post">
					                            <input type="hidden" name="appId" value="${app.id}">
					                            <input type="hidden" name="status" value="REJECTED">
					                            <button type="submit" class="btn btn-sm btn-danger" title="Rejeter">
					                                <i class="bi bi-x-lg">Refuser</i>
					                            </button>
					                        </form>
					                    </c:if>
					                </div>
					            </td>	
				            </c:if>
				        </tr>
				    </c:forEach>
				</tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>